package com.claviger.primalmagickextended.common.dungeons.affixes;

import com.claviger.primalmagickextended.common.dungeons.DungeonTiers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import java.util.List;

/** An inclusive tier range, written as {@code [min, max]}. */
public record TierRange(int min, int max) {
    public static final Codec<TierRange> CODEC = Codec.intRange(DungeonTiers.MIN, DungeonTiers.MAX).listOf().comapFlatMap(
            list -> list.size() == 2 && list.get(0) <= list.get(1)
                    ? DataResult.success(new TierRange(list.get(0), list.get(1)))
                    : DataResult.error(() -> "tiers must be [min, max] with min <= max, got " + list),
            range -> List.of(range.min(), range.max()));

    public boolean contains(int tier) {
        return tier >= this.min && tier <= this.max;
    }
}
