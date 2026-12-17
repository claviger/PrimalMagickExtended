package com.claviger.primalmagickextended.common.dungeons;

import com.claviger.primalmagickextended.common.features.FeaturePMX;
import com.claviger.primalmagickextended.common.tags.StructureTagsPMX;
import com.claviger.primalmagickextended.platform.ServicesPMX;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.function.IntUnaryOperator;

/**
 * Decides whether a structure may start in a chunk: blimps never, tiered dungeons only outside their tier's radius
 * around the protection centre, anything else always.
 */
public final class StructurePlacementFilter {
    private StructurePlacementFilter() {}

    /** The entry point used by the mixins. */
    public static boolean isAllowed(Holder<Structure> structure, ResourceKey<Level> dimension, ChunkPos start) {
        if (!ServicesPMX.CONFIG.isFeatureEnabled(FeaturePMX.DUNGEONS)) {
            return true;
        }
        int tier = tierOf(structure);
        if (tier == DungeonTiers.UNTIERED) {
            return true;
        }
        return isAllowed(tier, start, DungeonWorld.protectionCenter(dimension), ServicesPMX.CONFIG::dungeonsRadius);
    }

    /** The tier of a structure from the tier tags; the highest tier wins if a structure is in two. */
    public static int tierOf(Holder<Structure> structure) {
        if (structure.is(StructureTagsPMX.WDA_DISABLED)) {
            return DungeonTiers.DISABLED;
        }
        for (int tier = DungeonTiers.MAX; tier >= DungeonTiers.MIN; tier--) {
            if (structure.is(StructureTagsPMX.wdaTier(tier))) {
                return tier;
            }
        }
        return DungeonTiers.UNTIERED;
    }

    /**
     * The rule itself. Distance is horizontal, from the centre of the start chunk. A start exactly at the radius is
     * allowed.
     */
    public static boolean isAllowed(int tier, ChunkPos start, BlockPos center, IntUnaryOperator radiusForTier) {
        if (tier == DungeonTiers.DISABLED) {
            return false;
        }
        if (!DungeonTiers.isTier(tier)) {
            return true;
        }
        long radius = radiusForTier.applyAsInt(tier);
        if (radius <= 0) {
            return true;
        }
        long dx = ((long) start.x() << 4) + 8 - center.getX();
        long dz = ((long) start.z() << 4) + 8 - center.getZ();
        return dx * dx + dz * dz >= radius * radius;
    }
}
