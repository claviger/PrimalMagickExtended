package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.CastDungeonSpellGoal;
import com.claviger.primalmagickextended.common.dungeons.DungeonSpells;
import com.verdantartifice.primalmagick.common.entities.projectiles.SpellProjectileEntity;
import com.verdantartifice.primalmagick.common.sources.Sources;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

/**
 * Tests the dungeon spell-casting goal's aim.
 */
public class CastDungeonSpellGoalTests extends AbstractBaseTest {
    public static void spell_goal_aims_at_the_target(GameTestHelper helper) {
        float[] east = CastDungeonSpellGoal.aimAngles(Vec3.ZERO, new Vec3(10, 0, 0));
        assertTrue(helper, Math.abs(east[0] - -90F) < 0.01F, "yaw toward +X is -90, got " + east[0]);
        assertTrue(helper, Math.abs(east[1]) < 0.01F, "level pitch, got " + east[1]);
        float[] up = CastDungeonSpellGoal.aimAngles(Vec3.ZERO, new Vec3(0, 10, 10));
        assertTrue(helper, Math.abs(up[1] - -45F) < 0.01F, "pitch up 45 is -45, got " + up[1]);
        helper.succeed();
    }

    public static void projectile_aim_compensates_for_drop(GameTestHelper helper) {
        // Why compensation is needed: a level shot has fallen more than 4 blocks by 20 blocks out
        assertTrue(helper, CastDungeonSpellGoal.heightAt(0D, 20D) < -4D, "level shot drops");
        double[][] cases = {{8, 0}, {16, 0}, {24, 0}, {28, 0}, {24, 6}, {24, -6}, {16, 4}};
        for (double[] c : cases) {
            double pitch = CastDungeonSpellGoal.launchPitch(c[0], c[1]);
            assertFalse(helper, Double.isNaN(pitch), "reachable: " + c[0] + "," + c[1]);
            double height = CastDungeonSpellGoal.heightAt(pitch, c[0]);
            assertTrue(helper, Math.abs(height - c[1]) < 0.1D, "hits " + c[0] + "," + c[1] + " at pitch " + pitch + ", got " + height);
        }
        assertTrue(helper, Double.isNaN(CastDungeonSpellGoal.launchPitch(28D, 12D)), "out of reach");
        assertTrue(helper, Double.isNaN(CastDungeonSpellGoal.launchPitch(40D, 0D)), "too far");

        Vec3 launch = new Vec3(0, 0, 0);
        float[] aim = CastDungeonSpellGoal.projectileAim(launch, new Vec3(20, 0, 0)).orElseThrow();
        assertTrue(helper, aim[1] < -5F, "aims above the target, got pitch " + aim[1]);
        helper.succeed();
    }

    /** Checks the flight model against a real Primal Magick spell projectile, so a physics change in either mod fails here. */
    public static void projectile_model_matches_real_flight(GameTestHelper helper) {
        var caster = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(2, 1, 2));
        var spell = DungeonSpells.damageSpell("Test Missile", Sources.EARTH, false, 1);
        var projectile = new SpellProjectileEntity(helper.getLevel(), caster, spell, null);
        projectile.shoot(0D, 1D, 0D, (float) CastDungeonSpellGoal.PROJECTILE_SPEED, 0F);
        helper.getLevel().addFreshEntity(projectile);
        double startY = projectile.getY();
        helper.runAfterDelay(6, () -> {
            int ticks = projectile.tickCount;
            assertTrue(helper, ticks > 0 && projectile.isAlive(), "projectile still flying");
            double expected = CastDungeonSpellGoal.flightAfter(90D, ticks)[1];
            double actual = projectile.getY() - startY;
            assertTrue(helper, Math.abs(actual - expected) < 0.01D, "after " + ticks + " ticks rose " + actual + ", model says " + expected);
            projectile.discard();
            helper.succeed();
        });
    }
}
