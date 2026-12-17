package com.claviger.primalmagickextended.common.dungeons;

import com.claviger.primalmagickextended.platform.ServicesPMX;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The running server, tracked so worldgen code (which has no level to hand) can find the world spawn.
 */
public final class DungeonWorld {
    private static volatile @Nullable MinecraftServer server;

    private DungeonWorld() {}

    /** Set when a server is about to start (before any level exists) and cleared when it stops. */
    public static void setServer(@Nullable MinecraftServer running) {
        server = running;
    }

    public static @Nullable MinecraftServer server() {
        return server;
    }

    /**
     * The point dungeon radii are measured from: the overworld spawn from level data, or (0,0) in other dimensions,
     * with no server, or when the config says so. Reads level data rather than {@code ServerLevel.getRespawnData()},
     * which stays at (0,0) until world creation finishes.
     */
    public static BlockPos protectionCenter(ResourceKey<Level> dimension) {
        MinecraftServer current = server;
        if (current != null && Level.OVERWORLD.equals(dimension) && ServicesPMX.CONFIG.dungeonsCenterOnWorldSpawn()) {
            return current.getWorldData().overworldData().getRespawnData().pos();
        }
        return BlockPos.ZERO;
    }
}
