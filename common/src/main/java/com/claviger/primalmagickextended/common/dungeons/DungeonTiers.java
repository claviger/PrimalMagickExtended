package com.claviger.primalmagickextended.common.dungeons;

/**
 * Dungeon tier numbers shared by structure placement, loot and mob magic. Tiers run from 1 (no buffed mobs) to 5
 * (Heavenly Challenger, Aviary).
 */
public final class DungeonTiers {
    public static final int MIN = 1;
    public static final int MAX = 5;
    /** A structure this feature doesn't know about; it's left alone. */
    public static final int UNTIERED = 0;
    /** A structure that never generates (the blimps). */
    public static final int DISABLED = -1;

    private static final int[] DEFAULT_RADII = {0, 1000, 1000, 2000, 3000};

    private DungeonTiers() {}

    public static boolean isTier(int tier) {
        return tier >= MIN && tier <= MAX;
    }

    /** The default minimum distance, in blocks, from the protection centre to the start of a dungeon of this tier. */
    public static int defaultRadius(int tier) {
        if (!isTier(tier)) {
            throw new IllegalArgumentException("No dungeon tier " + tier);
        }
        return DEFAULT_RADII[tier - 1];
    }
}
