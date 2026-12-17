package com.claviger.primalmagickextended.common.loot;

import com.claviger.primalmagickextended.ConstantsPMX;
import com.claviger.primalmagickextended.PrimalMagickExtended;
import com.claviger.primalmagickextended.common.loot.conditions.DungeonMobCondition;
import com.claviger.primalmagickextended.common.loot.conditions.PlayerKnowsCondition;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registrations of the mod's loot item conditions.
 */
public class LootConditionsPMXNeoforge {
    private static final DeferredRegister<MapCodec<? extends LootItemCondition>> LOOT_CONDITIONS = DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, ConstantsPMX.MOD_ID);

    public static void init() {
        LOOT_CONDITIONS.register(PrimalMagickExtended.getEventBus());
    }

    public static final DeferredHolder<MapCodec<? extends LootItemCondition>, MapCodec<PlayerKnowsCondition>> PLAYER_KNOWS = LOOT_CONDITIONS.register("player_knows", () -> PlayerKnowsCondition.MAP_CODEC);
    public static final DeferredHolder<MapCodec<? extends LootItemCondition>, MapCodec<DungeonMobCondition>> DUNGEON_MOB = LOOT_CONDITIONS.register("dungeon_mob", () -> DungeonMobCondition.MAP_CODEC);
}
