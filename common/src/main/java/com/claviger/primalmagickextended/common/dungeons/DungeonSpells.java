package com.claviger.primalmagickextended.common.dungeons;

import com.verdantartifice.primalmagick.common.sources.Source;
import com.verdantartifice.primalmagick.common.spells.SpellPackage;
import com.verdantartifice.primalmagick.common.spells.SpellPropertiesPM;
import com.verdantartifice.primalmagick.common.spells.payloads.SpellPayloadsPM;
import com.verdantartifice.primalmagick.common.spells.vehicles.BoltSpellVehicle;
import com.verdantartifice.primalmagick.common.spells.vehicles.ConfiguredSpellVehicle;
import com.verdantartifice.primalmagick.common.spells.vehicles.ProjectileSpellVehicle;

/**
 * Builds the damage spells dungeon casters and loot scrolls use.
 */
public final class DungeonSpells {
    /** Bolt range property; reach is 6 + 2 * range blocks, so 16 blocks. */
    public static final int BOLT_RANGE = 5;

    private DungeonSpells() {}

    /**
     * A single-target damage spell of the given source.
     *
     * @param power Primal Magick spell power, 1-5
     */
    public static SpellPackage damageSpell(String name, Source source, boolean bolt, int power) {
        ConfiguredSpellVehicle.Builder vehicle = SpellPackage.builder().name(name).vehicle()
                .type(bolt ? BoltSpellVehicle.INSTANCE : ProjectileSpellVehicle.INSTANCE);
        if (bolt) {
            vehicle.with(SpellPropertiesPM.RANGE.get(), BOLT_RANGE);
        }
        return vehicle.end()
                .payload().type(SpellPayloadsPM.getSpellDamagePayload(source)).with(SpellPropertiesPM.POWER.get(), power).end()
                .build();
    }

    /** "Earth Missile", "Void Bolt", ... Primal Magick shows spell names literally. */
    public static String nameFor(Source source, boolean bolt) {
        String path = source.getId().getPath();
        return Character.toUpperCase(path.charAt(0)) + path.substring(1) + (bolt ? " Bolt" : " Missile");
    }
}
