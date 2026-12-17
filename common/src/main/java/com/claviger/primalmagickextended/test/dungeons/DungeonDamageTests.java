package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.DungeonDamage;
import com.claviger.primalmagickextended.common.dungeons.DungeonMob;
import com.claviger.primalmagickextended.common.dungeons.affixes.DungeonAffixesPMX;
import com.claviger.primalmagickextended.platform.ServicesPMX;
import com.claviger.primalmagickextended.common.util.ResourceUtilsPMX;
import com.verdantartifice.primalmagick.common.damagesource.DamageSourcesPM;
import com.verdantartifice.primalmagick.common.effects.EffectsPM;
import com.verdantartifice.primalmagick.common.sources.Sources;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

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
