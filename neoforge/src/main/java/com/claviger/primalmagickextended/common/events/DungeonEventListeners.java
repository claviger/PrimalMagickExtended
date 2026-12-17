package com.claviger.primalmagickextended.common.events;

import com.claviger.primalmagickextended.ConstantsPMX;
import com.claviger.primalmagickextended.common.dungeons.DungeonMobs;
import com.claviger.primalmagickextended.common.dungeons.DungeonWorld;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * NeoForge listeners for the When Dungeons Arise integration. Each one hands plain values to common code.
 */
@EventBusSubscriber(modid = ConstantsPMX.MOD_ID)
public class DungeonEventListeners {
    /** Fires before any level is created, so worldgen can find the server during the first chunk generation. */
    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        DungeonWorld.setServer(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        DungeonWorld.setServer(null);
        DungeonMobs.clearPending();
    }

    /** Spawners, trial spawners and structure templates. During worldgen this only touches the entity, so it's safe. */
    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        DungeonMobs.onFinalizeSpawn(event.getEntity(), event.getSpawnType());
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide()) {
            DungeonMobs.onJoin(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        DungeonMobs.resolvePending();
    }
}
