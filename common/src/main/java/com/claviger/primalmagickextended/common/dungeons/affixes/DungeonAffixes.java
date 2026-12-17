package com.claviger.primalmagickextended.common.dungeons.affixes;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Chooses a dungeon mob's affixes.
 */
public final class DungeonAffixes {
    public static final List<EquipmentSlot> ARMOR_SLOTS = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);

    /** An affix and its registry id. */
    public record Candidate(Identifier id, DungeonAffix affix) {}

    private DungeonAffixes() {}

    /** Normal affix rolls by tier: none below 3; 3: 40% for one; 4: one plus 30% for a second; 5: two. */
    public static int budget(int tier, RandomSource random) {
        return switch (tier) {
            case 3 -> random.nextFloat() < 0.4F ? 1 : 0;
            case 4 -> 1 + (random.nextFloat() < 0.3F ? 1 : 0);
            case 5 -> 2;
            default -> 0;
        };
    }

    /**
     * Rolls a mob's affixes. Normal rolls never pick the boss group. A named mob (a WDA mini-boss) at tier 3+ gets one
     * extra roll that can pick any eligible affix, the boss group included. No two affixes share an exclusive group.
     */
    public static List<Candidate> roll(List<Candidate> eligible, int tier, boolean named, RandomSource random) {
        List<Candidate> chosen = new ArrayList<>();
        int rolls = budget(tier, random);
        for (int i = 0; i < rolls; i++) {
            pick(eligible, chosen, false, random).ifPresent(chosen::add);
        }
        if (named && tier >= 3) {
            pick(eligible, chosen, true, random).ifPresent(chosen::add);
        }
        return chosen;
    }

    /** Affixes this mob can roll in this structure at this tier. */
    public static List<Candidate> eligible(Registry<DungeonAffix> registry, Mob mob, int tier, Holder<Structure> structure) {
        return registry.listElements()
                .filter(ref -> fits(ref.value(), mob, tier, structure))
                .map(ref -> new Candidate(ref.key().identifier(), ref.value()))
                .toList();
    }

    private static boolean fits(DungeonAffix affix, Mob mob, int tier, Holder<Structure> structure) {
        return affix.tiers().contains(tier)
                && mob.is(affix.entities())
                && affix.structures().map(structure::is).orElse(true)
                && (affix.weaponEnchantments().isEmpty() || !mob.getMainHandItem().isEmpty())
                && (affix.armorEnchantments().isEmpty() || ARMOR_SLOTS.stream().anyMatch(slot -> !mob.getItemBySlot(slot).isEmpty()));
    }

    private static Optional<Candidate> pick(List<Candidate> eligible, List<Candidate> chosen, boolean allowBoss, RandomSource random) {
        List<Candidate> pool = eligible.stream()
                .filter(candidate -> allowBoss || !candidate.affix().isBossOnly())
                .filter(candidate -> chosen.stream().noneMatch(other -> conflicts(candidate, other)))
                .toList();
        int total = pool.stream().mapToInt(candidate -> candidate.affix().weight()).sum();
        if (total <= 0) {
            return Optional.empty();
        }
        int roll = random.nextInt(total);
        for (Candidate candidate : pool) {
            roll -= candidate.affix().weight();
            if (roll < 0) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    private static boolean conflicts(Candidate a, Candidate b) {
        return a.id().equals(b.id()) || (a.affix().exclusiveGroup().isPresent() && a.affix().exclusiveGroup().equals(b.affix().exclusiveGroup()));
    }
}
