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
        assertTrue(helper, loot.stream().anyMatch(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().equals("theory_notes")), "fallbacks appear");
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
