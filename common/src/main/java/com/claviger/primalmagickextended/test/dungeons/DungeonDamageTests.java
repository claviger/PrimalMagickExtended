package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.DungeonDamage;
import com.claviger.primalmagickextended.common.dungeons.DungeonMob;
import com.claviger.primalmagickextended.common.dungeons.affixes.DungeonAffixesPMX;
import com.claviger.primalmagickextended.platform.ServicesPMX;
import com.claviger.primalmagickextended.common.util.ResourceUtilsPMX;
import com.claviger.primalmagickextended.test.familiars.FamiliarTestUtils;
import com.verdantartifice.primalmagick.common.entities.EntityTypesPM;
import com.verdantartifice.primalmagick.common.damagesource.DamageSourcesPM;
import com.verdantartifice.primalmagick.common.effects.EffectsPM;
import com.verdantartifice.primalmagick.common.sources.Sources;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Tests dungeon spell damage rules.
 */
public class DungeonDamageTests extends AbstractBaseTest {
    public static void difficulty_scaling_matches_vanilla(GameTestHelper helper) {
        assertValueEqual(helper, 7.5F, DungeonDamage.scaleForDifficulty(13F, Difficulty.EASY), "easy");
        assertValueEqual(helper, 1F, DungeonDamage.scaleForDifficulty(1F, Difficulty.EASY), "easy never raises damage");
        assertValueEqual(helper, 13F, DungeonDamage.scaleForDifficulty(13F, Difficulty.NORMAL), "normal");
        assertValueEqual(helper, 19.5F, DungeonDamage.scaleForDifficulty(13F, Difficulty.HARD), "hard");
        assertValueEqual(helper, 0F, DungeonDamage.scaleForDifficulty(13F, Difficulty.PEACEFUL), "peaceful");
        helper.succeed();
    }

    public static void dungeon_spells_use_affix_damage_against_players(GameTestHelper helper) {
        var caster = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 2, 1));
        ServicesPMX.CAPABILITIES.setDungeonMob(caster, new DungeonMob(5, false, List.of(DungeonAffixesPMX.VOIDCALLER_T5.identifier())));
        var player = makeMockServerPlayer(helper);
        var source = DamageSourcesPM.sorcery(helper.getLevel().registryAccess(), Sources.VOID, caster);

        var result = DungeonDamage.evaluate(source, player, 6.5F, Difficulty.NORMAL, 1.0D);
        assertValueEqual(helper, DungeonDamage.Outcome.PLAYER, result.outcome(), "player outcome");
        assertValueEqual(helper, 13F, result.amount(), "voidcaller player damage");
        assertTrue(helper, result.pierceArmor(), "voidcaller pierces armour");

        assertValueEqual(helper, 6.5F, DungeonDamage.evaluate(source, player, 6.5F, Difficulty.NORMAL, 0.5D).amount(), "scale config applies");
        helper.succeed();
    }

    public static void dungeon_spells_do_not_hurt_other_mobs(GameTestHelper helper) {
        var caster = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 2, 1));
        ServicesPMX.CAPABILITIES.setDungeonMob(caster, new DungeonMob(5, false, List.of(DungeonAffixesPMX.VOIDCALLER_T5.identifier())));
        var bystander = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 2, 3));
        var source = DamageSourcesPM.sorcery(helper.getLevel().registryAccess(), Sources.VOID, caster);
        assertValueEqual(helper, DungeonDamage.Outcome.CANCEL, DungeonDamage.evaluate(source, bystander, 16F, Difficulty.NORMAL, 1.0D).outcome(), "cancelled");

        // Through the real event path: the zombie takes nothing
        float before = bystander.getHealth();
        bystander.hurtServer(helper.getLevel(), source, 16F);
        assertValueEqual(helper, before, bystander.getHealth(), "bystander health");
        helper.succeed();
    }

    public static void other_damage_is_left_alone(GameTestHelper helper) {
        var unmarked = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 2, 1));
        var player = makeMockServerPlayer(helper);
        var spell = DamageSourcesPM.sorcery(helper.getLevel().registryAccess(), Sources.VOID, unmarked);
        assertValueEqual(helper, DungeonDamage.Outcome.UNCHANGED, DungeonDamage.evaluate(spell, player, 6.5F, Difficulty.NORMAL, 1.0D).outcome(), "unmarked caster");

        var marked = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 2, 3));
        ServicesPMX.CAPABILITIES.setDungeonMob(marked, new DungeonMob(5, false, List.of(DungeonAffixesPMX.VOIDCALLER_T5.identifier())));
        var melee = helper.getLevel().damageSources().mobAttack(marked);
        assertValueEqual(helper, DungeonDamage.Outcome.UNCHANGED, DungeonDamage.evaluate(melee, player, 5F, Difficulty.NORMAL, 1.0D).outcome(), "melee");
        helper.succeed();
    }

    /**
     * Through the real damage path: the spell's player damage replaces Primal Magick's halved amount and vanilla's own
     * difficulty scaling, and armour-piercing spells ignore armour points.
     */
    public static void dungeon_spells_hit_players_through_the_damage_event(GameTestHelper helper) {
        var level = helper.getLevel();
        float expected = DungeonDamage.scaleForDifficulty(13F, level.getDifficulty());
        if (expected <= 0F) {
            // Peaceful: vanilla zeroes player damage before the event fires, so there's nothing to check
            helper.succeed();
            return;
        }
        var voidcaller = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 2, 1));
        ServicesPMX.CAPABILITIES.setDungeonMob(voidcaller, new DungeonMob(5, false, List.of(DungeonAffixesPMX.VOIDCALLER_T5.identifier())));
        var stormcaller = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(3, 2, 3));
        ServicesPMX.CAPABILITIES.setDungeonMob(stormcaller, new DungeonMob(4, false, List.of(DungeonAffixesPMX.STORMCALLER_T4.identifier())));

        // Voidcaller pierces armour. Stormcaller doesn't (Blood would be no use here: Primal Magick tags Blood sorcery
        // as bypassing armour on its own)
        ServerPlayer pierced = armoredPlayer(helper);
        float before = pierced.getHealth();
        pierced.hurtServer(level, DamageSourcesPM.sorcery(level.registryAccess(), Sources.VOID, null, voidcaller), 2F);
        assertValueEqual(helper, before - expected, pierced.getHealth(), "piercing spell ignores armour and replaces the amount");

        ServerPlayer armored = armoredPlayer(helper);
        before = armored.getHealth();
        armored.hurtServer(level, DamageSourcesPM.sorcery(level.registryAccess(), Sources.SKY, null, stormcaller), 2F);
        float taken = before - armored.getHealth();
        float unarmored = DungeonDamage.scaleForDifficulty(11F, level.getDifficulty());
        assertTrue(helper, taken > 0F && taken < unarmored, "armour still reduces a non-piercing spell, took " + taken + " of " + unarmored);
        helper.succeed();
    }

    public static void on_hit_effects_apply_to_direct_melee_only(GameTestHelper helper) {
        var attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 1));
        ServicesPMX.CAPABILITIES.setDungeonMob(attacker, new DungeonMob(5, false, List.of(DungeonAffixesPMX.ENDERLOCKED_T5.identifier())));
        var enderlock = EffectsPM.ENDERLOCK.getHolder();

        // A spell or projectile hit has a different direct entity (none, for a bolt), so it applies nothing
        var ranged = DamageSourcesPM.sorcery(helper.getLevel().registryAccess(), Sources.VOID, null, attacker);
        var rangedTarget = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(3, 2, 3));
        for (int i = 0; i < 64; i++) {
            DungeonDamage.onDamageDealt(ranged, rangedTarget, true);
        }
        assertFalse(helper, rangedTarget.hasEffect(enderlock), "ranged hits apply no on-hit effect");

        // Enderlocked has a 50% chance per melee hit
        var melee = helper.getLevel().damageSources().mobAttack(attacker);
        var meleeTarget = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(1, 2, 3));
        for (int i = 0; i < 64 && !meleeTarget.hasEffect(enderlock); i++) {
            DungeonDamage.onDamageDealt(melee, meleeTarget, true);
        }
        assertTrue(helper, meleeTarget.hasEffect(enderlock), "melee hits apply the on-hit effect");
        helper.succeed();
    }

    /**
     * With mob magic off, affixed mobs keep their marks but neither the damage override nor on-hit effects apply. The
     * config can't be changed from common test code, so this passes the gate in directly; the public entry points pass
     * {@code DungeonMobs.isActive()}.
     */
    public static void dungeon_damage_is_inert_when_mob_magic_is_off(GameTestHelper helper) {
        var caster = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 2, 1));
        ServicesPMX.CAPABILITIES.setDungeonMob(caster, new DungeonMob(5, false, List.of(DungeonAffixesPMX.VOIDCALLER_T5.identifier())));
        var spell = DamageSourcesPM.sorcery(helper.getLevel().registryAccess(), Sources.VOID, caster);
        var player = makeMockServerPlayer(helper);
        var bystander = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 2, 3));
        assertValueEqual(helper, DungeonDamage.Outcome.UNCHANGED, DungeonDamage.evaluate(spell, player, 6.5F, Difficulty.NORMAL, 1.0D, false).outcome(),
                "player damage left to Primal Magick");
        assertValueEqual(helper, DungeonDamage.Outcome.UNCHANGED, DungeonDamage.evaluate(spell, bystander, 16F, Difficulty.NORMAL, 1.0D, false).outcome(),
                "mob damage not cancelled");

        var attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 3));
        ServicesPMX.CAPABILITIES.setDungeonMob(attacker, new DungeonMob(5, false, List.of(DungeonAffixesPMX.ENDERLOCKED_T5.identifier())));
        var target = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(3, 2, 1));
        var melee = helper.getLevel().damageSources().mobAttack(attacker);
        for (int i = 0; i < 64; i++) {
            DungeonDamage.onDamageDealt(melee, target, false);
        }
        assertFalse(helper, target.hasEffect(EffectsPM.ENDERLOCK.getHolder()), "no on-hit effect");
        helper.succeed();
    }

    /** Player pets and Primal Magick companions take Primal Magick's own spell damage instead of being spared. */
    public static void dungeon_spells_hurt_player_pets_and_companions(GameTestHelper helper) {
        var level = helper.getLevel();
        var caster = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(1, 2, 1));
        ServicesPMX.CAPABILITIES.setDungeonMob(caster, new DungeonMob(5, false, List.of(DungeonAffixesPMX.VOIDCALLER_T5.identifier())));
        var source = DamageSourcesPM.sorcery(level.registryAccess(), Sources.VOID, null, caster);
        ServerPlayer owner = FamiliarTestUtils.placePlayer(helper, makeMockServerPlayer(helper, true), new Vec3(2.5D, 2.0D, 2.5D));

        var wolf = FamiliarTestUtils.tamedWolf(helper, owner, new Vec3(3.5D, 2.0D, 1.5D));
        assertValueEqual(helper, DungeonDamage.Outcome.UNCHANGED, DungeonDamage.evaluate(source, wolf, 4F, Difficulty.NORMAL, 1.0D).outcome(), "pet outcome");
        float before = wolf.getHealth();
        wolf.hurtServer(level, source, 4F);
        assertTrue(helper, wolf.getHealth() < before, "pet takes Primal Magick's damage");

        var golem = helper.spawnWithNoFreeWill(EntityTypesPM.PRIMALITE_GOLEM.get(), new BlockPos(1, 2, 3));
        golem.setCompanionOwner(owner);
        assertValueEqual(helper, DungeonDamage.Outcome.UNCHANGED, DungeonDamage.evaluate(source, golem, 4F, Difficulty.NORMAL, 1.0D).outcome(), "companion outcome");
        before = golem.getHealth();
        golem.hurtServer(level, source, 4F);
        assertTrue(helper, golem.getHealth() < before, "companion takes Primal Magick's damage");

        var wildGolem = helper.spawnWithNoFreeWill(EntityTypesPM.PRIMALITE_GOLEM.get(), new BlockPos(3, 2, 3));
        assertValueEqual(helper, DungeonDamage.Outcome.CANCEL, DungeonDamage.evaluate(source, wildGolem, 4F, Difficulty.NORMAL, 1.0D).outcome(), "ownerless golem");
        helper.succeed();
    }

    /**
     * Through the real damage path: a dungeon mob's melee hits apply its on-hit effect, even when Resistance soaks up
     * the whole hit. Other damage types from the same mob, like thorns, don't.
     */
    public static void on_hit_effects_apply_through_the_damage_event(GameTestHelper helper) {
        var level = helper.getLevel();
        var attacker = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 1));
        ServicesPMX.CAPABILITIES.setDungeonMob(attacker, new DungeonMob(5, false, List.of(DungeonAffixesPMX.ENDERLOCKED_T5.identifier())));
        var enderlock = EffectsPM.ENDERLOCK.getHolder();

        var thornsTarget = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(3, 2, 1));
        for (int i = 0; i < 16; i++) {
            thornsTarget.invulnerableTime = 0;
            thornsTarget.hurtServer(level, level.damageSources().thorns(attacker), 0.5F);
        }
        assertFalse(helper, thornsTarget.hasEffect(enderlock), "thorns applies no on-hit effect");

        var target = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(1, 2, 3));
        for (int i = 0; i < 16 && !target.hasEffect(enderlock); i++) {
            target.invulnerableTime = 0;
            target.hurtServer(level, level.damageSources().mobAttack(attacker), 1F);
        }
        assertTrue(helper, target.hasEffect(enderlock), "melee hit applies the on-hit effect");

        var resistant = helper.spawnWithNoFreeWill(EntityType.VILLAGER, new BlockPos(3, 2, 3));
        resistant.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, MobEffectInstance.INFINITE_DURATION, 4));
        float before = resistant.getHealth();
        for (int i = 0; i < 16 && !resistant.hasEffect(enderlock); i++) {
            resistant.invulnerableTime = 0;
            resistant.hurtServer(level, level.damageSources().mobAttack(attacker), 1F);
        }
        assertValueEqual(helper, before, resistant.getHealth(), "Resistance V soaks up the hits");
        assertTrue(helper, resistant.hasEffect(enderlock), "a fully soaked hit still lands");
        helper.succeed();
    }

    /** Only a hit a shield fully blocked fails to land; full absorption by armour, wards or Resistance still lands. */
    public static void only_a_full_shield_block_stops_on_hit_effects(GameTestHelper helper) {
        assertTrue(helper, DungeonDamage.hitLanded(0F, 3F), "ordinary hit");
        assertTrue(helper, DungeonDamage.hitLanded(0F, 0F), "hit soaked up by a ward or Resistance");
        assertTrue(helper, DungeonDamage.hitLanded(2F, 1F), "hit a shield partly blocked");
        assertFalse(helper, DungeonDamage.hitLanded(3F, 0F), "hit a shield fully blocked");
        helper.succeed();
    }

    /**
     * A mock player with 20 armour points and no other protection. Mock players start in the test server's creative
     * mode, and a server player is invulnerable until its client reports it has loaded or the load timeout runs out, so
     * this drops the creative invulnerability and runs the timeout out.
     */
    private static ServerPlayer armoredPlayer(GameTestHelper helper) {
        ServerPlayer player = makeMockServerPlayer(helper);
        player.getAbilities().invulnerable = false;
        for (int i = 0; i < ServerGamePacketListenerImpl.CLIENT_LOADED_TIMEOUT_TIME; i++) {
            player.connection.tickClientLoadTimeout();
        }
        player.getAttribute(Attributes.ARMOR).addTransientModifier(
                new AttributeModifier(ResourceUtilsPMX.loc("test_armor"), 20.0D, AttributeModifier.Operation.ADD_VALUE));
        return player;
    }
}
