package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.CastDungeonSpellGoal;
import com.claviger.primalmagickextended.common.dungeons.DungeonMob;
import com.claviger.primalmagickextended.common.dungeons.DungeonMobs;
import com.claviger.primalmagickextended.common.dungeons.affixes.DungeonAffixes;
import com.claviger.primalmagickextended.common.dungeons.affixes.DungeonAffixesPMX;
import com.claviger.primalmagickextended.common.loot.conditions.DungeonMobCondition;
import com.claviger.primalmagickextended.common.registries.RegistryKeysPMX;
import com.claviger.primalmagickextended.common.util.ResourceUtilsPMX;
import com.claviger.primalmagickextended.platform.ServicesPMX;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.List;

/**
 * Tests marking and affixing dungeon mobs. Structure lookup needs WDA and is covered by the manual test plan.
 */
public class DungeonMobTests extends AbstractBaseTest {
    public static void spawner_mobs_and_their_mounts_are_marked_pending(GameTestHelper helper) {
        var spider = helper.spawnWithNoFreeWill(EntityType.SPIDER, new BlockPos(1, 2, 1));
        var skeleton = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 2, 1));
        skeleton.startRiding(spider);
        DungeonMobs.onFinalizeSpawn(skeleton, EntitySpawnReason.SPAWNER);
        assertTrue(helper, ServicesPMX.CAPABILITIES.dungeonMob(skeleton).map(DungeonMob::pending).orElse(false), "rider pending");
        assertTrue(helper, ServicesPMX.CAPABILITIES.dungeonMob(spider).map(DungeonMob::pending).orElse(false), "mount pending");

        var natural = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 2, 2));
        DungeonMobs.onFinalizeSpawn(natural, EntitySpawnReason.NATURAL);
        assertTrue(helper, ServicesPMX.CAPABILITIES.dungeonMob(natural).isEmpty(), "natural spawns are not marked");
        helper.succeed();
    }

    public static void pending_mobs_outside_dungeons_lose_the_mark(GameTestHelper helper) {
        var zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 1));
        ServicesPMX.CAPABILITIES.setDungeonMob(zombie, DungeonMob.PENDING);
        DungeonMobs.resolve(zombie, helper.getLevel());
        assertTrue(helper, ServicesPMX.CAPABILITIES.dungeonMob(zombie).isEmpty(), "mark cleared");
        helper.succeed();
    }

    public static void stack_primary_ignores_non_mob_passengers(GameTestHelper helper) {
        var skeleton = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 2, 1));
        var stand = helper.spawn(EntityType.ARMOR_STAND, new BlockPos(1, 2, 1));
        assertTrue(helper, stand.startRiding(skeleton, true, false), "armor stand rides the skeleton");
        ServicesPMX.CAPABILITIES.setDungeonMob(skeleton, DungeonMob.PENDING);
        DungeonMobs.settle(skeleton, 4, structure(helper));
        assertPrimary(helper, skeleton, "skeleton carrying a non-mob");
        assertTrue(helper, ServicesPMX.CAPABILITIES.dungeonMob(stand).isEmpty(), "the armor stand isn't marked");
        helper.succeed();
    }

    public static void stack_primary_is_the_mob_with_the_most_affixes(GameTestHelper helper) {
        var skeleton = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 2, 1));
        skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
        var parrot = helper.spawnWithNoFreeWill(EntityType.PARROT, new BlockPos(1, 2, 1));
        assertTrue(helper, parrot.startRiding(skeleton, true, false), "parrot rides the skeleton");
        ServicesPMX.CAPABILITIES.setDungeonMob(skeleton, DungeonMob.PENDING);
        ServicesPMX.CAPABILITIES.setDungeonMob(parrot, DungeonMob.PENDING);
        // Resolving from the rider settles the whole stack; the later call for the skeleton is a no-op
        DungeonMobs.settle(parrot, 4, structure(helper));
        DungeonMobs.settle(skeleton, 4, structure(helper));
        assertPrimary(helper, skeleton, "skeleton carrying a parrot");
        assertCompanion(helper, parrot, "parrot on a skeleton");
        helper.succeed();
    }

    public static void jockey_rider_is_the_stack_primary(GameTestHelper helper) {
        var spider = helper.spawnWithNoFreeWill(EntityType.SPIDER, new BlockPos(1, 2, 1));
        var skeleton = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 2, 1));
        assertTrue(helper, skeleton.startRiding(spider), "skeleton rides the spider");
        ServicesPMX.CAPABILITIES.setDungeonMob(spider, DungeonMob.PENDING);
        ServicesPMX.CAPABILITIES.setDungeonMob(skeleton, DungeonMob.PENDING);
        DungeonMobs.settle(spider, 4, structure(helper));
        assertPrimary(helper, skeleton, "skeleton riding a spider");
        assertCompanion(helper, spider, "spider under a skeleton");
        helper.succeed();
    }

    public static void lone_dungeon_mob_is_primary(GameTestHelper helper) {
        var strider = helper.spawnWithNoFreeWill(EntityType.STRIDER, new BlockPos(1, 2, 1));
        ServicesPMX.CAPABILITIES.setDungeonMob(strider, DungeonMob.PENDING);
        DungeonMobs.settle(strider, 4, structure(helper));
        assertPrimary(helper, strider, "lone strider");

        JsonObject withoutFlag = new JsonObject();
        withoutFlag.addProperty("tier", 4);
        withoutFlag.add("affixes", new JsonArray());
        assertFalse(helper, DungeonMob.MAP_CODEC.codec().parse(JsonOps.INSTANCE, withoutFlag).getOrThrow().companion(),
                "a mark without the field isn't a companion");
        helper.succeed();
    }

    private static Holder<Structure> structure(GameTestHelper helper) {
        return helper.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(BuiltinStructures.STRONGHOLD);
    }

    private static void assertPrimary(GameTestHelper helper, Mob mob, String label) {
        DungeonMob mark = ServicesPMX.CAPABILITIES.dungeonMob(mob).orElseThrow();
        assertFalse(helper, mark.pending(), label + ": resolved");
        assertValueEqual(helper, 4, mark.tier(), label + ": tier");
        assertFalse(helper, mark.companion(), label + ": primary, not a companion");
        assertTrue(helper, new DungeonMobCondition(4, 4).test(LootConditionTests.mobKill(helper, mob, null)), label + ": rolls mob drops");
    }

    private static void assertCompanion(GameTestHelper helper, Mob mob, String label) {
        DungeonMob mark = ServicesPMX.CAPABILITIES.dungeonMob(mob).orElseThrow();
        assertFalse(helper, mark.pending(), label + ": resolved");
        assertValueEqual(helper, 4, mark.tier(), label + ": tier");
        assertTrue(helper, mark.companion(), label + ": companion");
        assertTrue(helper, mark.affixes().isEmpty(), label + ": no affixes");
        assertFalse(helper, new DungeonMobCondition(4, 4).test(LootConditionTests.mobKill(helper, mob, null)), label + ": rolls no mob drops");
    }

    public static void missing_affix_ids_are_skipped(GameTestHelper helper) {
        var skeleton = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 2, 1));
        ServicesPMX.CAPABILITIES.setDungeonMob(skeleton, new DungeonMob(5, false,
                List.of(ResourceUtilsPMX.loc("removed_by_a_datapack"), DungeonAffixesPMX.VOIDCALLER_T5.identifier())));
        assertValueEqual(helper, 1, DungeonMobs.affixesOf(skeleton).size(), "only the affix still in the registry");
        assertTrue(helper, DungeonMobs.spellOf(skeleton).isPresent(), "spell from the remaining affix");

        var zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(2, 2, 2));
        ServicesPMX.CAPABILITIES.setDungeonMob(zombie, new DungeonMob(5, false, List.of(ResourceUtilsPMX.loc("removed_by_a_datapack"))));
        assertTrue(helper, DungeonMobs.affixesOf(zombie).isEmpty(), "no affixes left");
        DungeonMobs.ensureSpellGoal(zombie);
        assertFalse(helper, zombie.goalSelector.getAvailableGoals().stream().anyMatch(g -> g.getGoal() instanceof CastDungeonSpellGoal),
                "no spell goal without a spell");
        helper.succeed();
    }

    public static void spell_goal_is_added_once(GameTestHelper helper) {
        var skeleton = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 2, 1));
        ServicesPMX.CAPABILITIES.setDungeonMob(skeleton, new DungeonMob(5, false, List.of(DungeonAffixesPMX.VOIDCALLER_T5.identifier())));
        DungeonMobs.ensureSpellGoal(skeleton);
        DungeonMobs.ensureSpellGoal(skeleton);
        long goals = skeleton.goalSelector.getAvailableGoals().stream().filter(g -> g.getGoal() instanceof CastDungeonSpellGoal).count();
        assertValueEqual(helper, 1L, goals, "exactly one casting goal");
        helper.succeed();
    }

    public static void affixes_enchant_name_and_lock_drops(GameTestHelper helper) {
        var zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 1));
        zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        var access = helper.getLevel().registryAccess();
        var rending = access.lookupOrThrow(RegistryKeysPMX.DUNGEON_AFFIXES).getOrThrow(DungeonAffixesPMX.RENDING_T4);
        DungeonMobs.applyAffixes(zombie, List.of(new DungeonAffixes.Candidate(DungeonAffixesPMX.RENDING_T4.identifier(), rending.value())));

        var rendingEnchant = access.lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath("primalmagick", "rending")));
        assertValueEqual(helper, 3, EnchantmentHelper.getItemEnchantmentLevel(rendingEnchant, zombie.getMainHandItem()), "Rending III");
        assertValueEqual(helper, 0F, zombie.getDropChances().byEquipment(EquipmentSlot.MAINHAND), "enchanted weapon never drops");
        assertTrue(helper, zombie.hasCustomName(), "named for its affix");
        helper.succeed();
    }

    public static void affixes_keep_upside_down_names(GameTestHelper helper) {
        var access = helper.getLevel().registryAccess();
        var warded = access.lookupOrThrow(RegistryKeysPMX.DUNGEON_AFFIXES).getOrThrow(DungeonAffixesPMX.WARDED_T4);
        List<DungeonAffixes.Candidate> affixes = List.of(new DungeonAffixes.Candidate(DungeonAffixesPMX.WARDED_T4.identifier(), warded.value()));
        for (String name : List.of("Dinnerbone", "Grumm")) {
            var skeleton = helper.spawnWithNoFreeWill(EntityType.WITHER_SKELETON, new BlockPos(1, 2, 1));
            skeleton.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            skeleton.setCustomName(Component.literal(name));
            DungeonMobs.applyAffixes(skeleton, affixes);
            assertValueEqual(helper, name, skeleton.getCustomName().getString(), name + " keeps its name");
            assertTrue(helper, skeleton.getItemBySlot(EquipmentSlot.CHEST).isEnchanted(), name + " still gets the affix");
        }
        var boss = helper.spawnWithNoFreeWill(EntityType.WITHER_SKELETON, new BlockPos(1, 2, 1));
        boss.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        boss.setCustomName(Component.literal("Foundry Guardian"));
        DungeonMobs.applyAffixes(boss, affixes);
        String bossName = boss.getCustomName().getString();
        assertTrue(helper, bossName.startsWith("Foundry Guardian (") && bossName.endsWith(")"), "other names get the affix added, got " + bossName);
        helper.succeed();
    }
}
