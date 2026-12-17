package com.claviger.primalmagickextended.common.dungeons;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * Marks a mob from a When Dungeons Arise dungeon.
 *
 * @param tier    the dungeon tier, or 0 while pending
 * @param pending true from spawn until the next server tick finds which dungeon (if any) the mob is in
 * @param affixes ids of the mob's dungeon affixes
 * @param companion true for a mob that shares a vehicle stack (a jockey, a mob carrying another mob) with the stack's
 *                  primary mob. A stack counts as one unit: companions get the tier but no affixes, and only the primary
 *                  rolls dungeon mob drops.
 */
public record DungeonMob(int tier, boolean pending, List<Identifier> affixes, boolean companion) {
    public static final DungeonMob NONE = new DungeonMob(0, false, List.of());
    public static final DungeonMob PENDING = new DungeonMob(0, true, List.of());

    public static final MapCodec<DungeonMob> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.optionalFieldOf("tier", 0).forGetter(DungeonMob::tier),
            Codec.BOOL.optionalFieldOf("pending", false).forGetter(DungeonMob::pending),
            Identifier.CODEC.listOf().optionalFieldOf("affixes", List.of()).forGetter(DungeonMob::affixes),
            Codec.BOOL.optionalFieldOf("companion", false).forGetter(DungeonMob::companion)
    ).apply(instance, DungeonMob::new));

    public DungeonMob {
        affixes = List.copyOf(affixes);
    }

    /** A mark for a mob that isn't a companion. */
    public DungeonMob(int tier, boolean pending, List<Identifier> affixes) {
        this(tier, pending, affixes, false);
    }

    /** Whether this is a real mark rather than the attachment default. Only real marks are saved. */
    public boolean isPresent() {
        return this.pending || this.tier > 0;
    }

    /** Whether the mob's dungeon tier is known. */
    public boolean isResolved() {
        return !this.pending && this.tier > 0;
    }
}
