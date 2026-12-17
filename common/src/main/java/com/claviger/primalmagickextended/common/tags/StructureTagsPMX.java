package com.claviger.primalmagickextended.common.tags;

import com.claviger.primalmagickextended.common.util.ResourceUtilsPMX;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.List;

/**
 * Structure tags for the When Dungeons Arise integration. Every entry is optional, so the tags load (empty) when
 * WDA is absent.
 */
public class StructureTagsPMX {
    public static final TagKey<Structure> WDA_DISABLED = tag("wda/disabled");
    public static final TagKey<Structure> WDA_NETHER_THEMED = tag("wda/nether_themed");
    private static final List<TagKey<Structure>> WDA_TIERS = List.of(tag("wda/tier_1"), tag("wda/tier_2"), tag("wda/tier_3"),
            tag("wda/tier_4"), tag("wda/tier_5"));

    /** The tag of a dungeon tier, 1-5. */
    public static TagKey<Structure> wdaTier(int tier) {
        return WDA_TIERS.get(tier - 1);
    }

    private static TagKey<Structure> tag(String name) {
        return TagKey.create(Registries.STRUCTURE, ResourceUtilsPMX.loc(name));
    }
}
