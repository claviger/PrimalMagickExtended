package com.claviger.primalmagickextended.common.dungeons.affixes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A magical trait a dungeon mob can roll. One JSON file per affix in the {@code primalmagickextended:dungeon_affix}
 * datapack registry.
 *
 * @param entities           mobs that can roll it
 * @param structures         if present, only mobs in these structures can roll it
 * @param tiers              dungeon tiers it can appear at
 * @param weight             relative chance among eligible affixes
 * @param exclusiveGroup     at most one affix per group on a mob; the group "boss" only comes from a named mob's extra roll
 * @param weaponEnchantments enchantments added to the mob's main-hand item
 * @param armorEnchantments  enchantments added to each armour piece the mob wears
 * @param effects            effects the mob wears
 * @param onHitEffects       effects its melee hits apply
 * @param spell              a spell it casts
 * @param namePrefix         translation key of the name prefix ("Bloodcaller"); empty for none
 */
public record DungeonAffix(TagKey<EntityType<?>> entities, Optional<TagKey<Structure>> structures, TierRange tiers, int weight,
                           Optional<String> exclusiveGroup, Map<ResourceKey<Enchantment>, Integer> weaponEnchantments,
                           Map<ResourceKey<Enchantment>, Integer> armorEnchantments, List<AffixEffect> effects, List<OnHitEffect> onHitEffects,
                           Optional<AffixSpell> spell, String namePrefix) {
    public static final String BOSS_GROUP = "boss";

    private static final Identifier BLOOD = Identifier.fromNamespaceAndPath("primalmagick", "blood");

    private static final Codec<Map<ResourceKey<Enchantment>, Integer>> ENCHANTMENTS =
            Codec.unboundedMap(ResourceKey.codec(Registries.ENCHANTMENT), Codec.intRange(1, 10));

    public static final Codec<DungeonAffix> CODEC = RecordCodecBuilder.<DungeonAffix>create(instance -> instance.group(
            TagKey.hashedCodec(Registries.ENTITY_TYPE).fieldOf("entities").forGetter(DungeonAffix::entities),
            TagKey.hashedCodec(Registries.STRUCTURE).optionalFieldOf("structures").forGetter(DungeonAffix::structures),
            TierRange.CODEC.fieldOf("tiers").forGetter(DungeonAffix::tiers),
            Codec.intRange(1, 1000).fieldOf("weight").forGetter(DungeonAffix::weight),
            Codec.STRING.optionalFieldOf("exclusive_group").forGetter(DungeonAffix::exclusiveGroup),
            ENCHANTMENTS.optionalFieldOf("weapon_enchantments", Map.of()).forGetter(DungeonAffix::weaponEnchantments),
            ENCHANTMENTS.optionalFieldOf("armor_enchantments", Map.of()).forGetter(DungeonAffix::armorEnchantments),
            AffixEffect.CODEC.listOf().optionalFieldOf("effects", List.of()).forGetter(DungeonAffix::effects),
            OnHitEffect.CODEC.listOf().optionalFieldOf("on_hit_effects", List.of()).forGetter(DungeonAffix::onHitEffects),
            AffixSpell.CODEC.optionalFieldOf("spell").forGetter(DungeonAffix::spell),
            Codec.STRING.optionalFieldOf("name_prefix", "").forGetter(DungeonAffix::namePrefix)
    ).apply(instance, DungeonAffix::new)).validate(DungeonAffix::validate);

    public boolean isBossOnly() {
        return this.exclusiveGroup.filter(BOSS_GROUP::equals).isPresent();
    }

    /** Primal Magick bolts reach at most 16 blocks. */
    public static final int MAX_BOLT_RANGE = 16;

    /**
     * Hitscan bolts can't be dodged once cast, so they are limited: tier 5 only, at most {@link #MAX_BOLT_RANGE}
     * blocks of range, never armour piercing and never Blood (which bypasses armour by its own damage type).
     */
    private static DataResult<DungeonAffix> validate(DungeonAffix affix) {
        Optional<AffixSpell> bolt = affix.spell().filter(spell -> spell.vehicle() == SpellVehicleKind.BOLT);
        if (bolt.isEmpty()) {
            return DataResult.success(affix);
        }
        AffixSpell spell = bolt.get();
        if (affix.tiers().min() < 5) {
            return DataResult.error(() -> "bolt spells are allowed only at tier 5, got tiers " + affix.tiers().min() + "-" + affix.tiers().max());
        }
        if (spell.range() > MAX_BOLT_RANGE) {
            return DataResult.error(() -> "bolt spells reach at most " + MAX_BOLT_RANGE + " blocks, got range " + spell.range());
        }
        if (spell.pierceArmor()) {
            return DataResult.error(() -> "bolt spells must not pierce armor");
        }
        if (spell.source().equals(BLOOD)) {
            return DataResult.error(() -> "bolt spells must not use the blood source");
        }
        return DataResult.success(affix);
    }
}
