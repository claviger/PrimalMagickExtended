package com.claviger.primalmagickextended.common.registries;

import com.claviger.primalmagickextended.ConstantsPMX;
import com.claviger.primalmagickextended.common.dungeons.affixes.DungeonAffix;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

/**
 * Registers the mod's datapack registries. Dungeon affixes are server-only, so the registry isn't synced.
 */
@EventBusSubscriber(modid = ConstantsPMX.MOD_ID)
public class DataPackRegistriesPMXNeoforge {
    @SubscribeEvent
    public static void onNewDatapackRegistries(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(RegistryKeysPMX.DUNGEON_AFFIXES, DungeonAffix.CODEC);
    }
}
