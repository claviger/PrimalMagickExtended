package com.claviger.primalmagickextended.common.dungeons.affixes;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

/** How a dungeon spell travels: a dodgeable projectile, or a hitscan bolt (tier 5 only). */
public enum SpellVehicleKind implements StringRepresentable {
    PROJECTILE("projectile"),
    BOLT("bolt");

    public static final Codec<SpellVehicleKind> CODEC = StringRepresentable.fromEnum(SpellVehicleKind::values);

    private final String name;

    SpellVehicleKind(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
