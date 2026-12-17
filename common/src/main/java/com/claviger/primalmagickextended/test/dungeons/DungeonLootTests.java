package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.DungeonLootKeys;
import com.verdantartifice.primalmagick.common.research.ResearchEntries;
import com.verdantartifice.primalmagick.common.research.ResearchManager;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Tests the research-aware dungeon loot tables.
 */
public class DungeonLootTests extends AbstractBaseTest {
    private static final Set<String> NEVER = Set.of("primalmagick:hallowed_orb", "primalmagick:hallowood_sapling");

    /** Items only a player who knows the matching research may find in tier 5 treasure. */
    private static final Predicate<ItemStack> GATED_T5 = stack -> {
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return id.startsWith("primalmagick:essence_crystal_") || id.startsWith("primalmagick:essence_cluster_")
                || id.equals("primalmagick:hexium_ingot") || id.equals("primalmagick:hexium_nugget")
                || id.equals("primalmagick:rune_power") || id.equals("primalmagick:rune_grace")
                || id.equals("primalmagick:rune_blood") || id.equals("primalmagick:rune_infernal") || id.equals("primalmagick:rune_void")
                || id.equals("primalmagick:hallowsteel_ingot") || id.equals("primalmagick:essence_shard_hallowed")
                || id.matches("primalmagick:essence_(dust|shard)_(blood|infernal|void)");
    };

    public static void dungeon_loot_never_includes_hallowed_unlocks(GameTestHelper helper) {
        Player expert = makeMockServerPlayer(helper);
        ResearchManager.forceGrantAll(expert);
        Player novice = makeMockServerPlayer(helper);
        for (ResourceKey<LootTable> key : DungeonLootKeys.all()) {
            int times = key.equals(DungeonLootKeys.treasure(5)) || key.equals(DungeonLootKeys.HALLOWED_HINTS) ? 300 : 40;
            for (Player player : new Player[]{expert, novice, null}) {
                for (ItemStack stack : roll(helper, key, player, times)) {
                    String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                    assertFalse(helper, NEVER.contains(id), key.identifier() + " produced " + id);
                }
            }
        }
        helper.succeed();
    }

    public static void gated_loot_falls_back_for_novices(GameTestHelper helper) {
        List<ItemStack> loot = roll(helper, DungeonLootKeys.treasure(5), makeMockServerPlayer(helper), 300);
        loot.stream().filter(GATED_T5).findFirst().ifPresent(stack ->
                helper.fail("a novice found gated " + BuiltInRegistries.ITEM.getKey(stack.getItem())));
        // Tier 5 only gives a hexium wand cap as the fallback for a player without hexium research
        assertTrue(helper, loot.stream().anyMatch(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().equals("hexium_wand_cap_item")), "fallbacks appear");
        helper.succeed();
    }

    public static void gated_loot_skips_items_the_player_cannot_use(GameTestHelper helper) {
        // Discoveries alone, with no runeworking, hallowsteel or supreme runeworking research
        Player novice = makeMockServerPlayer(helper);
        ResearchManager.forceGrantWithAllParents(novice, ResearchEntries.DISCOVER_BLOOD);
        ResearchManager.forceGrantWithAllParents(novice, ResearchEntries.DISCOVER_HALLOWED);
        Set<String> unusable = Set.of("primalmagick:rune_unattuned", "primalmagick:rune_blood", "primalmagick:rune_infernal",
                "primalmagick:rune_void", "primalmagick:rune_grace", "primalmagick:hallowsteel_ingot");
        List<ItemStack> all = new ArrayList<>();
        for (int tier = 2; tier <= 5; tier++) {
            List<ItemStack> loot = roll(helper, DungeonLootKeys.treasure(tier), novice, 300);
            for (ItemStack stack : loot) {
                String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                assertFalse(helper, unusable.contains(id), "tier " + tier + " gave a novice " + id);
            }
            all.addAll(loot);
        }
        for (ItemStack stack : roll(helper, DungeonLootKeys.HALLOWED_KNOWN, novice, 300)) {
            String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            assertFalse(helper, unusable.contains(id), "hallowed finds gave a novice " + id);
        }
        // Discovering one Forbidden source is enough for its dust, without the discover_forbidden flag
        assertTrue(helper, all.stream().anyMatch(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().equals("essence_dust_blood")), "blood dust for a blood discoverer");

        // Runes are gated on their own research, not the runeworking tier: a master runeworker hasn't learned the power rune
        Player master = makeMockServerPlayer(helper);
        ResearchManager.forceGrantWithAllParents(master, ResearchEntries.MASTER_RUNEWORKING);
        assertFalse(helper, ResearchManager.isResearchComplete(master, ResearchEntries.RUNE_POWER), "master doesn't know the power rune");
        List<ItemStack> masterLoot = roll(helper, DungeonLootKeys.treasure(5), master, 300);
        assertFalse(helper, masterLoot.stream().anyMatch(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().equals("rune_power")), "no power rune for a master who hasn't learned it");
        // The rune line was reached and fell through to unattuned runes
        assertTrue(helper, masterLoot.stream().anyMatch(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().equals("rune_unattuned")), "unattuned runes for a runeworker");
        helper.succeed();
    }

    public static void gated_loot_falls_back_without_a_player(GameTestHelper helper) {
        roll(helper, DungeonLootKeys.treasure(5), null, 300).stream().filter(GATED_T5).findFirst().ifPresent(stack ->
                helper.fail("a hopper found gated " + BuiltInRegistries.ITEM.getKey(stack.getItem())));
        helper.succeed();
    }

    public static void gated_loot_rewards_experts(GameTestHelper helper) {
        Player expert = makeMockServerPlayer(helper);
        ResearchManager.forceGrantWithAllParents(expert, ResearchEntries.HEXIUM);
        ResearchManager.forceGrantWithAllParents(expert, ResearchEntries.CRYSTAL_SYNTHESIS);
        List<ItemStack> loot = roll(helper, DungeonLootKeys.treasure(5), expert, 300);
        assertTrue(helper, loot.stream().anyMatch(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().equals("hexium_ingot")), "hexium for a hexium expert");
        assertTrue(helper, loot.stream().anyMatch(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().startsWith("essence_crystal_")), "crystals for a crystal expert");
        helper.succeed();
    }

    static List<ItemStack> roll(GameTestHelper helper, ResourceKey<LootTable> key, @Nullable Player player, int times) {
        LootTable table = helper.getLevel().getServer().reloadableRegistries().getLootTable(key);
        if (table == LootTable.EMPTY) {
            helper.fail("missing loot table " + key.identifier());
        }
        List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < times; i++) {
            LootParams params = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .withOptionalParameter(LootContextParams.THIS_ENTITY, player)
                    .create(LootContextParamSets.CHEST);
            out.addAll(table.getRandomItems(params));
        }
        return out;
    }
}
