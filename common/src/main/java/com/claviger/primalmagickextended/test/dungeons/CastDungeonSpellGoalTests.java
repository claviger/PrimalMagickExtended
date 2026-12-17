package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.CastDungeonSpellGoal;
import com.claviger.primalmagickextended.common.dungeons.DungeonSpells;
import com.claviger.primalmagickextended.common.dungeons.affixes.AffixSpell;
import com.claviger.primalmagickextended.common.dungeons.affixes.SpellVehicleKind;
import com.verdantartifice.primalmagick.common.entities.projectiles.SpellProjectileEntity;
import com.verdantartifice.primalmagick.common.sources.Sources;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Tests the dungeon spell-casting goal's aim and its cast behaviour on a live mob.
 */
public class CastDungeonSpellGoalTests extends AbstractBaseTest {
    public static void spell_goal_aims_at_the_target(GameTestHelper helper) {
        float[] east = CastDungeonSpellGoal.aimAngles(Vec3.ZERO, new Vec3(10, 0, 0));
        assertTrue(helper, Math.abs(east[0] - -90F) < 0.01F, "yaw toward +X is -90, got " + east[0]);
        assertTrue(helper, Math.abs(east[1]) < 0.01F, "level pitch, got " + east[1]);
        float[] south = CastDungeonSpellGoal.aimAngles(Vec3.ZERO, new Vec3(0, 0, 10));
        assertTrue(helper, Math.abs(Mth.wrapDegrees(south[0])) < 0.01F, "yaw toward +Z is 0, got " + south[0]);
        float[] north = CastDungeonSpellGoal.aimAngles(Vec3.ZERO, new Vec3(0, 0, -10));
        assertTrue(helper, Math.abs(Math.abs(Mth.wrapDegrees(north[0])) - 180F) < 0.01F, "yaw toward -Z is 180, got " + north[0]);
        float[] up = CastDungeonSpellGoal.aimAngles(Vec3.ZERO, new Vec3(0, 10, 10));
        assertTrue(helper, Math.abs(up[1] - -45F) < 0.01F, "pitch up 45 is -45, got " + up[1]);

        // The angles must point the way Minecraft turns rotations into a direction
        List<Vec3> targets = List.of(new Vec3(10, 0, 0), new Vec3(-10, 0, 0), new Vec3(0, 0, 10), new Vec3(0, 0, -10),
                new Vec3(3, 4, -7), new Vec3(-6, -2, 5));
        for (Vec3 target : targets) {
            float[] angles = CastDungeonSpellGoal.aimAngles(Vec3.ZERO, target);
            Vec3 direction = Vec3.directionFromRotation(angles[1], angles[0]);
            assertTrue(helper, direction.distanceTo(target.normalize()) < 1.0E-4D, "angles toward " + target + " point along " + direction);
        }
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

    /**
     * Checks the flight model against a real Primal Magick spell projectile launched by Primal Magick's own cast, so a
     * change to the launch point, the launch speed or the physics in either mod fails here.
     */
    public static void projectile_model_matches_real_flight(GameTestHelper helper) {
        var caster = helper.spawnWithNoFreeWill(EntityType.SKELETON, new BlockPos(2, 1, 2));
        // Look straight up, so the projectile stays in this test's column
        caster.setYRot(0F);
        caster.setYHeadRot(0F);
        caster.setXRot(-90F);
        caster.xRotO = -90F;
        var spell = DungeonSpells.damageSpell("Test Missile", Sources.EARTH, false, 1);
        spell.cast(helper.getLevel(), caster, ItemStack.EMPTY);
        List<SpellProjectileEntity> launched = projectilesOf(helper, caster);
        assertValueEqual(helper, 1, launched.size(), "one projectile launched");
        SpellProjectileEntity projectile = launched.getFirst();
        double startY = projectile.getY();
        assertTrue(helper, Math.abs(startY - (caster.getEyeY() - CastDungeonSpellGoal.LAUNCH_DROP)) < 1.0E-3D,
                "launches from eye height minus 0.1, got " + startY + " for eyes at " + caster.getEyeY());
        double speed = projectile.getDeltaMovement().length();
        assertTrue(helper, Math.abs(speed - CastDungeonSpellGoal.PROJECTILE_SPEED) < 1.0E-3D, "launch speed is 1.5, got " + speed);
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

    /**
     * A 15-tick telegraph (the tier 4 and 5 value) ends on a full AI tick, and the next tick only ticks running goals.
     * The goal must still cast exactly once.
     */
    public static void spell_goal_casts_once_per_telegraph(GameTestHelper helper) {
        LivingEntity target = target(helper, new BlockPos(7, 1, 2));
        Skeleton caster = helper.spawn(EntityType.SKELETON, new BlockPos(1, 1, 2));
        CastDungeonSpellGoal goal = castWith(helper, caster, target, spell(20, 15));
        Set<UUID> seen = trackProjectiles(helper, caster);
        helper.runAtTickTime(70, () -> {
            assertValueEqual(helper, 1, seen.size(), "projectiles cast");
            long now = helper.getLevel().getGameTime();
            assertTrue(helper, goal.getNextCastTime() > now + 100, "cooldown applied");
            helper.succeed();
        });
    }

    /** Breaking line of sight during the telegraph makes the cast fizzle, and the cooldown still applies. */
    public static void spell_goal_fizzles_without_line_of_sight(GameTestHelper helper) {
        LivingEntity target = target(helper, new BlockPos(7, 1, 2));
        Skeleton caster = helper.spawn(EntityType.SKELETON, new BlockPos(1, 1, 2));
        CastDungeonSpellGoal goal = castWith(helper, caster, target, spell(20, 40));
        Set<UUID> seen = trackProjectiles(helper, caster);
        // The goal starts just after tick 5; wall off the target well before its 40-tick telegraph ends
        helper.runAtTickTime(15, () -> {
            for (int y = 1; y <= 4; y++) {
                for (int z = 0; z <= 4; z++) {
                    helper.setBlock(4, y, z, Blocks.STONE);
                }
            }
        });
        helper.runAtTickTime(80, () -> {
            assertValueEqual(helper, 0, seen.size(), "projectiles cast");
            long now = helper.getLevel().getGameTime();
            assertTrue(helper, goal.getNextCastTime() > now + 100, "cooldown applied after the fizzle, next cast at "
                    + goal.getNextCastTime() + ", now " + now);
            helper.succeed();
        });
    }

    /**
     * A long shot arcs well above the line of sight. Under a low ceiling the arc hits the ceiling, so the mob holds its
     * cast; the open lane beside it is the control and casts once.
     */
    public static void spell_goal_holds_fire_when_arc_is_blocked(GameTestHelper helper) {
        // Lane z=2 gets a ceiling at y=4, which clears the straight eye line (about 2.7) but not the arc (about 4.4)
        for (int x = 3; x <= 23; x++) {
            for (int z = 1; z <= 3; z++) {
                helper.setBlock(x, 4, z, Blocks.STONE);
            }
        }
        AffixSpell longShot = spell(30, 15);
        Skeleton covered = helper.spawn(EntityType.SKELETON, new BlockPos(1, 1, 2));
        CastDungeonSpellGoal coveredGoal = castWith(helper, covered, target(helper, new BlockPos(25, 1, 2)), longShot);
        Skeleton open = helper.spawn(EntityType.SKELETON, new BlockPos(1, 1, 6));
        castWith(helper, open, target(helper, new BlockPos(25, 1, 6)), longShot);
        Set<UUID> coveredSeen = trackProjectiles(helper, covered);
        Set<UUID> openSeen = trackProjectiles(helper, open);
        helper.runAtTickTime(70, () -> {
            assertTrue(helper, covered.getSensing().hasLineOfSight(covered.getTarget()), "the covered lane still has line of sight");
            assertValueEqual(helper, 1, openSeen.size(), "projectiles cast in the open lane");
            assertValueEqual(helper, 0, coveredSeen.size(), "projectiles cast under the ceiling");
            long now = helper.getLevel().getGameTime();
            assertTrue(helper, coveredGoal.getNextCastTime() <= now + 10, "the covered caster only backs off briefly, it didn't fizzle a cast");
            helper.succeed();
        });
    }

    /**
     * The goal claims no control flags, so it runs beside the mob's own attack. A witch's {@code RangedAttackGoal} is
     * priority 2 with MOVE and LOOK, the same priority as this goal, so a goal that claimed LOOK could never start.
     * The witch keeps all its own goals here; only its target goals are cleared, so the target stays fixed.
     */
    public static void spell_goal_runs_alongside_a_witchs_own_attack(GameTestHelper helper) {
        LivingEntity target = target(helper, new BlockPos(19, 1, 2));
        Witch witch = helper.spawn(EntityType.WITCH, new BlockPos(1, 1, 2));
        witch.targetSelector.removeAllGoals(goal -> true);
        witch.goalSelector.addGoal(CastDungeonSpellGoal.PRIORITY, new CastDungeonSpellGoal(witch, spell(30, 15)));
        helper.runAtTickTime(5, () -> witch.setTarget(target));
        // Only spell projectiles count; the witch's own potions are a different entity
        Set<UUID> seen = trackProjectiles(helper, witch);
        helper.runAtTickTime(50, () -> {
            assertValueEqual(helper, 1, seen.size(), "spell projectiles cast by the witch");
            helper.succeed();
        });
    }

    private static AffixSpell spell(int range, int telegraphTicks) {
        return new AffixSpell(Sources.EARTH.getId(), SpellVehicleKind.PROJECTILE, 1, 1F, false, range, 200, telegraphTicks);
    }

    /** A stationary target that doesn't burn in daylight. */
    private static LivingEntity target(GameTestHelper helper, BlockPos pos) {
        Skeleton target = helper.spawnWithNoFreeWill(EntityType.SKELETON, pos);
        target.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CARVED_PUMPKIN));
        return target;
    }

    /**
     * Strips the caster's own AI down to the spell goal, so it stands still, and gives it the target on tick 5.
     * <p>
     * A mob ticks all its goals on alternate AI ticks, except in its first two ticks, which are all full ticks. Waiting
     * until tick 5 means the goal starts on a regular full tick, so a 15-tick telegraph always ends on a full tick with a
     * running-goals-only tick right after it: the case that cast twice before the fix.
     */
    private static CastDungeonSpellGoal castWith(GameTestHelper helper, Mob caster, LivingEntity target, AffixSpell spell) {
        // The pumpkin stops it burning; equipping re-adds the skeleton's weapon goal, so clear the goals afterwards
        caster.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.CARVED_PUMPKIN));
        caster.goalSelector.removeAllGoals(goal -> true);
        caster.targetSelector.removeAllGoals(goal -> true);
        CastDungeonSpellGoal goal = new CastDungeonSpellGoal(caster, spell);
        caster.goalSelector.addGoal(CastDungeonSpellGoal.PRIORITY, goal);
        helper.runAtTickTime(5, () -> caster.setTarget(target));
        return goal;
    }

    /**
     * Records the spell projectiles the caster launches, checked every tick. Every target here is at least 6 blocks
     * away, so a projectile flies for several ticks before it can hit anything and none slip past the check.
     */
    private static Set<UUID> trackProjectiles(GameTestHelper helper, Mob caster) {
        Set<UUID> seen = new HashSet<>();
        helper.onEachTick(() -> projectilesOf(helper, caster).forEach(projectile -> seen.add(projectile.getUUID())));
        return seen;
    }

    private static List<SpellProjectileEntity> projectilesOf(GameTestHelper helper, Mob caster) {
        return helper.getLevel().getEntitiesOfClass(SpellProjectileEntity.class, helper.getBounds().inflate(8D),
                projectile -> projectile.getOwner() == caster);
    }
}
