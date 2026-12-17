package com.claviger.primalmagickextended.common.registries;

import com.claviger.primalmagickextended.common.dungeons.affixes.DungeonAffix;
import com.claviger.primalmagickextended.common.util.ResourceUtilsPMX;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/**
 * Keys of the mod's own registries.
 */
public class RegistryKeysPMX {
    /** Datapack registry of dungeon mob affixes: {@code data/<ns>/primalmagickextended/dungeon_affix/*.json}. */
    public static final ResourceKey<Registry<DungeonAffix>> DUNGEON_AFFIXES = ResourceKey.createRegistryKey(ResourceUtilsPMX.loc("dungeon_affix"));
}
