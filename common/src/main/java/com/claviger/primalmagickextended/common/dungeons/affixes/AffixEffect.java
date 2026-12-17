package com.claviger.primalmagickextended.common.dungeons.affixes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

/** A mob effect the affixed mob wears. A duration of -1 is infinite. */
public record AffixEffect(ResourceKey<MobEffect> id, int amplifier, int duration) {
    /** A positive tick count, or -1 for infinite. */
    private static final Codec<Integer> DURATION = Codec.INT.validate(duration -> duration == MobEffectInstance.INFINITE_DURATION || duration > 0
            ? DataResult.success(duration)
            : DataResult.error(() -> "effect duration must be positive or -1 (infinite), got " + duration));

    public static final Codec<AffixEffect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceKey.codec(Registries.MOB_EFFECT).fieldOf("id").forGetter(AffixEffect::id),
            Codec.intRange(0, 9).optionalFieldOf("amplifier", 0).forGetter(AffixEffect::amplifier),
            DURATION.optionalFieldOf("duration", MobEffectInstance.INFINITE_DURATION).forGetter(AffixEffect::duration)
    ).apply(instance, AffixEffect::new));
}
