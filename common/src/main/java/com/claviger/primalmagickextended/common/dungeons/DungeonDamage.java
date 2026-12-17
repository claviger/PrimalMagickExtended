package com.claviger.primalmagickextended.common.dungeons;

import com.claviger.primalmagickextended.common.dungeons.affixes.AffixSpell;
import com.claviger.primalmagickextended.common.dungeons.affixes.OnHitEffect;
import com.verdantartifice.primalmagick.common.entities.companions.AbstractCompanionEntity;
import com.verdantartifice.primalmagick.common.tags.DamageTypeTagsPM;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

/**
 * Damage rules for dungeon spells and affix on-hit effects. Both are gated on {@link DungeonMobs#isActive()}, so turning
 * mob magic off in the config also stops mobs that already carry affixes from using them.
 */
public final class DungeonDamage {
    public enum Outcome { UNCHANGED, PLAYER, CANCEL }

    public record Result(Outcome outcome, float amount, boolean pierceArmor) {
        static final Result UNCHANGED = new Result(Outcome.UNCHANGED, 0F, false);
        static final Result CANCEL = new Result(Outcome.CANCEL, 0F, false);
    }

    private DungeonDamage() {}

    /**
     * Decides what happens to incoming damage.
     *
     * @param amount     the amount the event carries now
     * @param difficulty the target level's difficulty
     * @param scale      the spellDamageScale server setting
     */
    public static Result evaluate(DamageSource source, LivingEntity target, float amount, Difficulty difficulty, double scale) {
        return evaluate(source, target, amount, difficulty, scale, DungeonMobs.isActive());
    }

    /**
     * Decides what happens to incoming damage, with the feature gate passed in. Tests use this to check the gate
     * without changing the server config.
     *
     * @param active whether dungeon mob magic is on ({@link DungeonMobs#isActive()})
     */
    public static Result evaluate(DamageSource source, LivingEntity target, float amount, Difficulty difficulty, double scale, boolean active) {
        if (!active || !source.is(DamageTypeTagsPM.IS_SORCERY)) {
            return Result.UNCHANGED;
        }
        Entity causing = source.getEntity();
        if (causing == null) {
            return Result.UNCHANGED;
        }
        Optional<AffixSpell> spell = DungeonMobs.spellOf(causing);
        if (spell.isEmpty()) {
            return Result.UNCHANGED;
        }
        if (target instanceof Player) {
            float damage = scaleForDifficulty((float) (spell.get().playerDamage() * scale), difficulty);
            return new Result(Outcome.PLAYER, damage, spell.get().pierceArmor());
        }
        if (isPlayerOwned(target)) {
            return Result.UNCHANGED;
        }
        return Result.CANCEL;
    }

    /**
     * Whether a target is a player's pet or companion, which takes Primal Magick's own spell damage. Primal Magick's
     * companions (pixies, enchanted golems) aren't {@link OwnableEntity}, so they're checked separately.
     */
    private static boolean isPlayerOwned(LivingEntity target) {
        if (target instanceof OwnableEntity ownable && ownable.getOwner() instanceof Player) {
            return true;
        }
        return target instanceof AbstractCompanionEntity companion && companion.getCompanionOwner() != null;
    }

    /**
     * Vanilla's difficulty scaling for damage to players from a living non-player
     * ({@code Player.hurtServer} applies it before NeoForge's incoming-damage event, and setting the amount replaces it).
     */
    public static float scaleForDifficulty(float amount, Difficulty difficulty) {
        return switch (difficulty) {
            case PEACEFUL -> 0F;
            case EASY -> Math.min(amount / 2F + 1F, amount);
            case NORMAL -> amount;
            case HARD -> amount * 1.5F;
        };
    }

    /**
     * Applies a dungeon mob's on-hit effects after a direct melee hit lands. Only mob melee damage counts (the
     * {@code mob_attack} types, which mob melee and spear stabs use), so spells, projectiles, explosions, thorns and
     * weapon-specific types such as a mace smash don't.
     */
    public static void onDamageDealt(DamageSource source, LivingEntity target) {
        onDamageDealt(source, target, DungeonMobs.isActive());
    }

    /**
     * Applies a dungeon mob's on-hit effects after a direct melee hit lands, with the feature gate passed in. Tests use
     * this to check the gate without changing the server config.
     *
     * @param active whether dungeon mob magic is on ({@link DungeonMobs#isActive()})
     */
    public static void onDamageDealt(DamageSource source, LivingEntity target, boolean active) {
        Entity attacker = source.getEntity();
        if (!active || attacker == null || source.getDirectEntity() != attacker || !isMelee(source)) {
            return;
        }
        var effects = target.level().registryAccess().lookupOrThrow(Registries.MOB_EFFECT);
        for (var affix : DungeonMobs.affixesOf(attacker)) {
            for (OnHitEffect onHit : affix.onHitEffects()) {
                if (target.getRandom().nextFloat() < onHit.chance()) {
                    effects.get(onHit.id()).ifPresent(holder ->
                            target.addEffect(new MobEffectInstance(holder, onHit.duration(), onHit.amplifier()), attacker));
                }
            }
        }
    }

    private static boolean isMelee(DamageSource source) {
        return source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO);
    }

    /**
     * Whether a hit counts as landing for on-hit effects. Like vanilla, only a hit a shield fully blocked doesn't; a hit
     * that armour, a ward or Resistance soaks up entirely still lands.
     *
     * @param blocked   damage a shield blocked
     * @param inflicted damage inflicted after every reduction
     */
    public static boolean hitLanded(float blocked, float inflicted) {
        return blocked <= 0F || inflicted > 0F;
    }
}
