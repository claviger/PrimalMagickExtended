package com.claviger.primalmagickextended.common.dungeons.affixes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

/**
 * A spell the affixed mob casts.
 *
 * @param source         Primal Magick source id; picks the damage payload
 * @param power          Primal Magick spell power, 1-5; sets damage against non-players
 * @param playerDamage   damage to players before armour, replacing Primal Magick's own (halved) player damage
 * @param pierceArmor    whether armour points are ignored against players: PMX zeroes the armour step of the damage for this
 *                       spell (Protection and Magick Protection still apply). Blood spells ignore armour regardless,
 *                       because Primal Magick tags {@code sorcery_blood} as {@code minecraft:bypasses_armor}, so Blood
 *                       affixes set this to say so
 * @param range          casting range in blocks
 * @param cooldownTicks  ticks between casts
 * @param telegraphTicks ticks of warning particles and sound before each cast
 */
public record AffixSpell(Identifier source, SpellVehicleKind vehicle, int power, float playerDamage, boolean pierceArmor, int range,
                         int cooldownTicks, int telegraphTicks) {
    public static final Codec<AffixSpell> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("source").forGetter(AffixSpell::source),
            SpellVehicleKind.CODEC.optionalFieldOf("vehicle", SpellVehicleKind.PROJECTILE).forGetter(AffixSpell::vehicle),
            Codec.intRange(1, 5).fieldOf("power").forGetter(AffixSpell::power),
            Codec.floatRange(0F, 100F).fieldOf("player_damage").forGetter(AffixSpell::playerDamage),
            Codec.BOOL.optionalFieldOf("pierce_armor", false).forGetter(AffixSpell::pierceArmor),
            Codec.intRange(4, 64).optionalFieldOf("range", 20).forGetter(AffixSpell::range),
            Codec.intRange(10, 1200).optionalFieldOf("cooldown_ticks", 80).forGetter(AffixSpell::cooldownTicks),
            Codec.intRange(0, 100).optionalFieldOf("telegraph_ticks", 20).forGetter(AffixSpell::telegraphTicks)
    ).apply(instance, AffixSpell::new));
}
