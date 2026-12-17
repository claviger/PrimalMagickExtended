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
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;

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

    public static void mounts_take_the_tier_but_not_the_mob_drops(GameTestHelper helper) {
        var spider = helper.spawnWithNoFreeWill(EntityType.SPIDER, new BlockPos(1, 2, 1));
        var skeleton = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 2, 1));
        skeleton.startRiding(spider);
        ServicesPMX.CAPABILITIES.setDungeonMob(spider, DungeonMob.PENDING);
        ServicesPMX.CAPABILITIES.setDungeonMob(skeleton, DungeonMob.PENDING);
        var structure = helper.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(BuiltinStructures.STRONGHOLD);
        DungeonMobs.settle(spider, 4, structure);
        DungeonMobs.settle(skeleton, 4, structure);

        DungeonMob mountMark = ServicesPMX.CAPABILITIES.dungeonMob(spider).orElseThrow();
        assertTrue(helper, mountMark.mount(), "spider marked as a mount");
        assertValueEqual(helper, 4, mountMark.tier(), "mount keeps the tier");
        assertTrue(helper, mountMark.affixes().isEmpty(), "mount has no affixes");
        DungeonMob riderMark = ServicesPMX.CAPABILITIES.dungeonMob(skeleton).orElseThrow();
        assertFalse(helper, riderMark.mount(), "rider is not a mount");
        assertValueEqual(helper, 4, riderMark.tier(), "rider tier");

        var tier4 = new DungeonMobCondition(4, 4);
        assertFalse(helper, tier4.test(LootConditionTests.mobKill(helper, spider, null)), "the mount rolls no mob drops");
        assertTrue(helper, tier4.test(LootConditionTests.mobKill(helper, skeleton, null)), "the rider rolls mob drops");

        // Marks saved before the mount flag existed load as non-mounts
        JsonObject old = new JsonObject();
        old.addProperty("tier", 4);
        old.add("affixes", new JsonArray());
        assertFalse(helper, DungeonMob.MAP_CODEC.codec().parse(JsonOps.INSTANCE, old).getOrThrow().mount(), "old marks default to not a mount");
        helper.succeed();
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
}
