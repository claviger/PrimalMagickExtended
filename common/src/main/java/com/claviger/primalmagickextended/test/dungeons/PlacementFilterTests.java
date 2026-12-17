package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.DungeonTiers;
import com.claviger.primalmagickextended.common.dungeons.DungeonWorld;
import com.claviger.primalmagickextended.common.dungeons.StructurePlacementFilter;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;

import java.util.function.IntUnaryOperator;

/**
 * Tests the spawn safe-zone rule.
 */
public class PlacementFilterTests extends AbstractBaseTest {
    private static final IntUnaryOperator DEFAULTS = DungeonTiers::defaultRadius;

    public static void placement_filter_applies_tier_radii(GameTestHelper helper) {
        BlockPos center = BlockPos.ZERO;
        // A start chunk's centre is (16x + 8, 16z + 8). Chunk 62 has centre x = 1000.
        assertTrue(helper, StructurePlacementFilter.isAllowed(1, new ChunkPos(0, 0), center, DEFAULTS), "tier 1 at spawn");
        assertFalse(helper, StructurePlacementFilter.isAllowed(2, new ChunkPos(0, 0), center, DEFAULTS), "tier 2 at spawn");
        assertFalse(helper, StructurePlacementFilter.isAllowed(2, new ChunkPos(61, 0), center, DEFAULTS), "tier 2 just inside 1000");
        assertTrue(helper, StructurePlacementFilter.isAllowed(2, new ChunkPos(62, 0), center, DEFAULTS), "tier 2 at exactly 1000");
        assertFalse(helper, StructurePlacementFilter.isAllowed(4, new ChunkPos(62, 0), center, DEFAULTS), "tier 4 at 1000");
        assertFalse(helper, StructurePlacementFilter.isAllowed(5, new ChunkPos(-150, -100), center, DEFAULTS), "tier 5 about 2900 away");
        assertTrue(helper, StructurePlacementFilter.isAllowed(5, new ChunkPos(-190, 0), center, DEFAULTS), "tier 5 about 3030 away");
        assertTrue(helper, StructurePlacementFilter.isAllowed(5, new ChunkPos(0, 0), center, tier -> 0), "a zero radius allows everything");
        // The centre moves with spawn
        assertTrue(helper, StructurePlacementFilter.isAllowed(2, new ChunkPos(0, 0), new BlockPos(2000, 64, 0), DEFAULTS), "far from a moved spawn");
        helper.succeed();
    }

    public static void placement_filter_refuses_disabled_and_ignores_untiered(GameTestHelper helper) {
        assertFalse(helper, StructurePlacementFilter.isAllowed(DungeonTiers.DISABLED, new ChunkPos(10_000, 10_000), BlockPos.ZERO, DEFAULTS), "disabled anywhere");
        assertTrue(helper, StructurePlacementFilter.isAllowed(DungeonTiers.UNTIERED, new ChunkPos(0, 0), BlockPos.ZERO, DEFAULTS), "untiered at spawn");
        var village = helper.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(BuiltinStructures.VILLAGE_PLAINS);
        assertValueEqual(helper, DungeonTiers.UNTIERED, StructurePlacementFilter.tierOf(village), "a vanilla village is untiered");
        assertTrue(helper, StructurePlacementFilter.isAllowed(village, Level.OVERWORLD, new ChunkPos(0, 0)), "a vanilla village at spawn");
        helper.succeed();
    }

    public static void protection_center_follows_dimension(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        assertTrue(helper, DungeonWorld.server() == server, "the running server is tracked");
        assertValueEqual(helper, BlockPos.ZERO, DungeonWorld.protectionCenter(Level.NETHER), "nether centre");
        assertValueEqual(helper, BlockPos.ZERO, DungeonWorld.protectionCenter(Level.END), "end centre");
        assertValueEqual(helper, server.getWorldData().overworldData().getRespawnData().pos(), DungeonWorld.protectionCenter(Level.OVERWORLD), "overworld centre");
        helper.succeed();
    }
}
