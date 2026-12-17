package com.claviger.primalmagickextended.common.loot.conditions;

import com.claviger.primalmagickextended.common.dungeons.DungeonMob;
import com.claviger.primalmagickextended.common.dungeons.DungeonTiers;
import com.claviger.primalmagickextended.platform.ServicesPMX;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * True if the loot's entity (the killed mob) is a resolved dungeon mob with a tier in [min_tier, max_tier]. Companions
 * never match: a vehicle stack counts as one unit, so it rolls dungeon mob drops once, from its primary mob.
 */
public record DungeonMobCondition(int minTier, int maxTier) implements LootItemCondition {
    public static final MapCodec<DungeonMobCondition> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.intRange(DungeonTiers.MIN, DungeonTiers.MAX).fieldOf("min_tier").forGetter(DungeonMobCondition::minTier),
            Codec.intRange(DungeonTiers.MIN, DungeonTiers.MAX).optionalFieldOf("max_tier", DungeonTiers.MAX).forGetter(DungeonMobCondition::maxTier)
    ).apply(instance, DungeonMobCondition::new));

    @Override
    public MapCodec<DungeonMobCondition> codec() {
        return MAP_CODEC;
    }

    @Override
    public boolean test(LootContext context) {
        return ServicesPMX.CAPABILITIES.dungeonMob(context.getOptionalParameter(LootContextParams.THIS_ENTITY))
                .filter(DungeonMob::isResolved)
                .filter(mark -> !mark.companion())
                .map(mark -> mark.tier() >= this.minTier && mark.tier() <= this.maxTier)
                .orElse(false);
    }

    /** For datagen. */
    public static LootItemCondition.Builder between(int minTier, int maxTier) {
        return () -> new DungeonMobCondition(minTier, maxTier);
    }
}
