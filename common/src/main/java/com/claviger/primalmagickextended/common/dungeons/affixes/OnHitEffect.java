package com.claviger.primalmagickextended.common.dungeons.affixes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;

/** A mob effect the affixed mob's melee hits apply to their target, with a chance per hit. */
public record OnHitEffect(ResourceKey<MobEffect> id, int amplifier, int duration, float chance) {
    public static final Codec<OnHitEffect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceKey.codec(Registries.MOB_EFFECT).fieldOf("id").forGetter(OnHitEffect::id),
            Codec.intRange(0, 9).optionalFieldOf("amplifier", 0).forGetter(OnHitEffect::amplifier),
            Codec.intRange(1, 72000).fieldOf("duration").forGetter(OnHitEffect::duration),
            Codec.floatRange(0F, 1F).optionalFieldOf("chance", 1F).forGetter(OnHitEffect::chance)
    ).apply(instance, OnHitEffect::new));
}
