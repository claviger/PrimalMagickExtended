package com.claviger.primalmagickextended.common.dungeons.affixes;

import com.claviger.primalmagickextended.common.registries.RegistryKeysPMX;
import com.claviger.primalmagickextended.common.tags.EntityTypeTagsPMX;
import com.claviger.primalmagickextended.common.tags.StructureTagsPMX;
import com.claviger.primalmagickextended.common.util.ResourceUtilsPMX;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The shipped dungeon affixes. Each tier variant is its own entry so levels and damage stay plain data.
 * Player damage follows the spec's table: tier 3 about 7, tier 4 about 11 (9 for Blood, which bypasses armour by
 * Primal Magick's own damage type), tier 5 13-16, and 12 for the tier 5 Sky bolt, which can't be dodged once cast.
 */
public class DungeonAffixesPMX {
    public static final List<ResourceKey<DungeonAffix>> KEYS = new ArrayList<>();

    private static final String WEAPON = "weapon";
    private static final String SPELL = "spell";

    public static final ResourceKey<DungeonAffix> RENDING_T3 = key("rending_t3");
    public static final ResourceKey<DungeonAffix> RENDING_T4 = key("rending_t4");
    public static final ResourceKey<DungeonAffix> RENDING_T5 = key("rending_t5");
    public static final ResourceKey<DungeonAffix> LEECHING_T3 = key("leeching_t3");
    public static final ResourceKey<DungeonAffix> LEECHING_T4 = key("leeching_t4");
    public static final ResourceKey<DungeonAffix> LEECHING_T5 = key("leeching_t5");
    public static final ResourceKey<DungeonAffix> EARTHCALLER_T3 = key("earthcaller_t3");
    public static final ResourceKey<DungeonAffix> EARTHCALLER_T4 = key("earthcaller_t4");
    public static final ResourceKey<DungeonAffix> TIDECALLER_T3 = key("tidecaller_t3");
    public static final ResourceKey<DungeonAffix> TIDECALLER_T4 = key("tidecaller_t4");
    public static final ResourceKey<DungeonAffix> STORMCALLER_T3 = key("stormcaller_t3");
    public static final ResourceKey<DungeonAffix> STORMCALLER_T4 = key("stormcaller_t4");
    public static final ResourceKey<DungeonAffix> STORMLORD_T5 = key("stormlord_t5");
    public static final ResourceKey<DungeonAffix> BLOODCALLER_T4 = key("bloodcaller_t4");
    public static final ResourceKey<DungeonAffix> BLOODCALLER_T5 = key("bloodcaller_t5");
    public static final ResourceKey<DungeonAffix> VOIDCALLER_T5 = key("voidcaller_t5");
    public static final ResourceKey<DungeonAffix> SUNFIRE_T4 = key("sunfire_t4");
    public static final ResourceKey<DungeonAffix> SUNFIRE_T5 = key("sunfire_t5");
    public static final ResourceKey<DungeonAffix> WARDED_T4 = key("warded_t4");
    public static final ResourceKey<DungeonAffix> WARDED_T5 = key("warded_t5");
    public static final ResourceKey<DungeonAffix> ENDERLOCKED_T4 = key("enderlocked_t4");
    public static final ResourceKey<DungeonAffix> ENDERLOCKED_T5 = key("enderlocked_t5");
    public static final ResourceKey<DungeonAffix> SPELLBREAKER = key("spellbreaker");

    public static void bootstrap(BootstrapContext<DungeonAffix> context) {
        context.register(RENDING_T3, weapon(3, "rending", 2, "rending", 10));
        context.register(RENDING_T4, weapon(4, "rending", 3, "rending", 10));
        context.register(RENDING_T5, weapon(5, "rending", 4, "rending", 10));
        context.register(LEECHING_T3, weapon(3, "lifesteal", 2, "leeching", 8));
        context.register(LEECHING_T4, weapon(4, "lifesteal", 3, "leeching", 8));
        context.register(LEECHING_T5, weapon(5, "lifesteal", 4, "leeching", 8));

        context.register(EARTHCALLER_T3, caster(3, "earth", 7F, false, "earthcaller", 6));
        context.register(EARTHCALLER_T4, caster(4, "earth", 11F, false, "earthcaller", 6));
        context.register(TIDECALLER_T3, caster(3, "sea", 7F, false, "tidecaller", 6));
        context.register(TIDECALLER_T4, caster(4, "sea", 11F, false, "tidecaller", 6));
        context.register(STORMCALLER_T3, caster(3, "sky", 7F, false, "stormcaller", 6));
        context.register(STORMCALLER_T4, caster(4, "sky", 11F, false, "stormcaller", 6));
        context.register(STORMLORD_T5, bolt());
        context.register(BLOODCALLER_T4, caster(4, "blood", 9F, true, "bloodcaller", 8));
        context.register(BLOODCALLER_T5, caster(5, "blood", 13F, true, "bloodcaller", 8));
        context.register(VOIDCALLER_T5, caster(5, "void", 13F, true, "voidcaller", 8));
        context.register(SUNFIRE_T4, sunfire(4, 11F));
        // Only rolls if a datapack tags a tier 5 structure as wda/nether_themed; no shipped one is
        context.register(SUNFIRE_T5, sunfire(5, 16F));

        context.register(WARDED_T4, warded(4, 1));
        context.register(WARDED_T5, warded(5, 2));
        context.register(ENDERLOCKED_T4, onHit(new TierRange(4, 4), "enderlock", 100, 0.5F, EntityTypeTagsPMX.DUNGEON_MELEE, Optional.of("on_hit"), "enderlocked", 6));
        context.register(ENDERLOCKED_T5, onHit(new TierRange(5, 5), "enderlock", 100, 0.5F, EntityTypeTagsPMX.DUNGEON_MELEE, Optional.of("on_hit"), "enderlocked", 6));
        // Every named WDA mob (the mini-bosses) is in a tier 3 or 4 dungeon, so the boss affix spans tiers 4-5
        context.register(SPELLBREAKER, onHit(new TierRange(4, 5), "mana_impedance", 200, 0.5F, EntityTypeTagsPMX.DUNGEON_AFFIXABLE, Optional.of(DungeonAffix.BOSS_GROUP), "spellbreaker", 10));
    }

    private static DungeonAffix weapon(int tier, String enchantment, int level, String prefix, int weight) {
        return new DungeonAffix(EntityTypeTagsPMX.DUNGEON_MELEE, Optional.empty(), new TierRange(tier, tier), weight, Optional.of(WEAPON),
                Map.of(enchantment(enchantment), level), Map.of(), List.of(), List.of(), Optional.empty(), prefixKey(prefix));
    }

    private static DungeonAffix caster(int tier, String source, float playerDamage, boolean pierce, String prefix, int weight) {
        return new DungeonAffix(EntityTypeTagsPMX.DUNGEON_CASTERS, Optional.empty(), new TierRange(tier, tier), weight, Optional.of(SPELL),
                Map.of(), Map.of(), List.of(), List.of(), Optional.of(spell(tier, source, playerDamage, pierce)), prefixKey(prefix));
    }

    /**
     * A Sky bolt: hitscan, so it can't be dodged once it fires. Less damage than a tier 5 projectile, a long telegraph
     * (break line of sight or get past 16 blocks to make it fizzle) and a long cooldown. Primal Magick bolts reach at
     * most 16 blocks.
     */
    private static DungeonAffix bolt() {
        AffixSpell spell = new AffixSpell(pm("sky"), SpellVehicleKind.BOLT, 4, 12F, false, 16, 120, 30);
        return new DungeonAffix(EntityTypeTagsPMX.DUNGEON_CASTERS, Optional.empty(), new TierRange(5, 5), 6, Optional.of(SPELL),
                Map.of(), Map.of(), List.of(), List.of(), Optional.of(spell), prefixKey("stormlord"));
    }

    /** Fire casters for Nether-built dungeons; they also wear permanent fire resistance. */
    private static DungeonAffix sunfire(int tier, float playerDamage) {
        Optional<TagKey<Structure>> netherThemed = Optional.of(StructureTagsPMX.WDA_NETHER_THEMED);
        return new DungeonAffix(EntityTypeTagsPMX.DUNGEON_CASTERS, netherThemed, new TierRange(tier, tier), 12, Optional.of(SPELL),
                Map.of(), Map.of(), List.of(new AffixEffect(vanillaEffect("fire_resistance"), 0, MobEffectInstance.INFINITE_DURATION)), List.of(),
                Optional.of(spell(tier, "infernal", playerDamage, false)), prefixKey("sunfire"));
    }

    private static DungeonAffix warded(int tier, int level) {
        return new DungeonAffix(EntityTypeTagsPMX.DUNGEON_ARMORED, Optional.empty(), new TierRange(tier, tier), 8, Optional.of("ward"),
                Map.of(), Map.of(enchantment("magick_protection"), level), List.of(), List.of(), Optional.empty(), prefixKey("warded"));
    }

    private static DungeonAffix onHit(TierRange tiers, String effect, int duration, float chance, TagKey<EntityType<?>> entities, Optional<String> group,
                                      String prefix, int weight) {
        return new DungeonAffix(entities, Optional.empty(), tiers, weight, group, Map.of(), Map.of(), List.of(),
                List.of(new OnHitEffect(pmEffect(effect), 0, duration, chance)), Optional.empty(), prefixKey(prefix));
    }

    /** Spell power, range, cooldown and telegraph scale with tier. */
    private static AffixSpell spell(int tier, String source, float playerDamage, boolean pierce) {
        return switch (tier) {
            case 3 -> new AffixSpell(pm(source), SpellVehicleKind.PROJECTILE, 2, playerDamage, pierce, 20, 100, 20);
            case 4 -> new AffixSpell(pm(source), SpellVehicleKind.PROJECTILE, 3, playerDamage, pierce, 24, 80, 15);
            default -> new AffixSpell(pm(source), SpellVehicleKind.PROJECTILE, 4, playerDamage, pierce, 28, 60, 15);
        };
    }

    private static ResourceKey<Enchantment> enchantment(String path) {
        return ResourceKey.create(Registries.ENCHANTMENT, pm(path));
    }

    private static ResourceKey<MobEffect> pmEffect(String path) {
        return ResourceKey.create(Registries.MOB_EFFECT, pm(path));
    }

    private static ResourceKey<MobEffect> vanillaEffect(String path) {
        return ResourceKey.create(Registries.MOB_EFFECT, Identifier.withDefaultNamespace(path));
    }

    private static Identifier pm(String path) {
        return Identifier.fromNamespaceAndPath("primalmagick", path);
    }

    public static String prefixKey(String name) {
        return "affix.primalmagickextended." + name;
    }

    private static ResourceKey<DungeonAffix> key(String name) {
        ResourceKey<DungeonAffix> key = ResourceKey.create(RegistryKeysPMX.DUNGEON_AFFIXES, ResourceUtilsPMX.loc(name));
        KEYS.add(key);
        return key;
    }
}
