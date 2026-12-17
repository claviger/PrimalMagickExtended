package com.claviger.primalmagickextended.common.dungeons;

import com.claviger.primalmagickextended.common.dungeons.affixes.AffixSpell;
import com.claviger.primalmagickextended.common.dungeons.affixes.SpellVehicleKind;
import com.verdantartifice.primalmagick.common.sources.Source;
import com.verdantartifice.primalmagick.common.sources.Sources;
import com.verdantartifice.primalmagick.common.spells.SpellPackage;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Optional;

/**
 * Lets a dungeon mob with a spell affix cast it: telegraph, aim, cast, cool down.
 * <p>
 * The goal claims no control flags, so it runs alongside the mob's own movement, look and attack goals instead of
 * interrupting them. It sets the mob's rotation itself in the same tick as the cast, which is all Primal Magick's aim needs.
 */
public class CastDungeonSpellGoal extends Goal {
    public static final int PRIORITY = 2;

    /** Primal Magick's spell projectile: launch speed ({@code ProjectileSpellVehicle}) and arrow physics ({@code AbstractArrow}). */
    public static final double PROJECTILE_SPEED = 1.5D;
    public static final double GRAVITY = 0.05D;
    public static final double DRAG = 0.99D;
    /** The projectile spawns this far below the caster's eyes. */
    public static final double LAUNCH_DROP = 0.1D;
    private static final double MIN_PITCH = -45D;
    private static final double MAX_PITCH = 45D;
    private static final int MAX_FLIGHT_TICKS = 200;
    /** Ticks to wait before trying again when the target can't be hit, so a blocked mob doesn't re-run the aim every tick. */
    private static final int BLOCKED_RETRY_TICKS = 10;

    private final Mob mob;
    private final AffixSpell spell;
    private final @Nullable SpellPackage spellPackage;
    private final int color;
    private long nextCastTime;
    private int telegraphLeft = -1;
    private @Nullable LivingEntity target;

    public CastDungeonSpellGoal(Mob mob, AffixSpell spell) {
        this.mob = mob;
        this.spell = spell;
        Source source = Sources.get(spell.source());
        boolean bolt = spell.vehicle() == SpellVehicleKind.BOLT;
        this.spellPackage = source == null ? null : DungeonSpells.damageSpell(DungeonSpells.nameFor(source, bolt), source, bolt, spell.power());
        this.color = source == null ? 0xFFFFFF : source.getColor();
        this.setFlags(EnumSet.noneOf(Goal.Flag.class));
    }

    private boolean isBolt() {
        return this.spell.vehicle() == SpellVehicleKind.BOLT;
    }

    private int effectiveRange() {
        // Primal Magick bolts reach 6 + 2 * range blocks
        return this.isBolt() ? Math.min(this.spell.range(), 6 + 2 * DungeonSpells.BOLT_RANGE) : this.spell.range();
    }

    @Override
    public boolean canUse() {
        // Mob magic can be turned off while the mob is loaded; the goal stays, but it never casts
        if (!DungeonMobs.isActive()) {
            return false;
        }
        LivingEntity candidate = this.mob.getTarget();
        if (this.spellPackage == null || candidate == null || !candidate.isAlive()) {
            return false;
        }
        if (this.mob.level().getGameTime() < this.nextCastTime) {
            return false;
        }
        double range = this.effectiveRange();
        if (this.mob.distanceToSqr(candidate) > range * range || !this.mob.getSensing().hasLineOfSight(candidate)) {
            return false;
        }
        if (this.aimAt(candidate).isEmpty()) {
            this.nextCastTime = this.mob.level().getGameTime() + BLOCKED_RETRY_TICKS;
            return false;
        }
        this.target = candidate;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return DungeonMobs.isActive() && this.telegraphLeft >= 0 && this.target != null && this.target.isAlive() && this.mob.getTarget() == this.target;
    }

    @Override
    public void start() {
        this.telegraphLeft = this.spell.telegraphTicks();
        this.mob.level().playSound(null, this.mob.getX(), this.mob.getY(), this.mob.getZ(), SoundEvents.EVOKER_PREPARE_ATTACK,
                this.mob.getSoundSource(), 1.0F, 1.0F);
    }

    @Override
    public void stop() {
        this.telegraphLeft = -1;
        this.target = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    /** Game time before which this goal won't start another cast. */
    public long getNextCastTime() {
        return this.nextCastTime;
    }

    @Override
    public void tick() {
        // Mob.serverAiStep ticks running goals on alternate ticks without checking canContinueToUse, so a goal that
        // has already cast (telegraphLeft -1) can be ticked once more before it's stopped. Without this, it casts twice.
        // The same gap means a goal can tick once after mob magic is turned off, before canContinueToUse stops it.
        if (!DungeonMobs.isActive() || this.telegraphLeft < 0 || this.target == null || this.spellPackage == null) {
            return;
        }
        this.mob.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
        if (this.mob.level() instanceof ServerLevel level) {
            level.sendParticles(new DustParticleOptions(this.color, 1.0F), this.mob.getX(), this.mob.getY(0.6D), this.mob.getZ(),
                    3, 0.3D, 0.4D, 0.3D, 0.0D);
        }
        if (--this.telegraphLeft > 0) {
            return;
        }
        if (this.mob.getSensing().hasLineOfSight(this.target)) {
            Optional<float[]> aim = this.aimAt(this.target);
            if (aim.isPresent()) {
                this.face(aim.get());
                this.spellPackage.cast(this.mob.level(), this.mob, ItemStack.EMPTY);
            }
        }
        this.nextCastTime = this.mob.level().getGameTime() + this.spell.cooldownTicks();
        this.telegraphLeft = -1;
    }

    /**
     * {yaw, pitch} that sends this mob's spell into the target's centre, or empty if a block is in the way.
     * <p>
     * A bolt is Primal Magick's raycast, which stops at block outlines ({@code AbstractRaycastSpellVehicle} clips with
     * {@code Block.OUTLINE}), so cobwebs, torches, lanterns and chains stop it even where the mob can see through them.
     * A projectile is empty if it can't reach the target or its arc would hit a block on the way.
     */
    private Optional<float[]> aimAt(LivingEntity target) {
        Vec3 eyes = this.mob.getEyePosition();
        Vec3 centre = target.getBoundingBox().getCenter();
        if (this.isBolt()) {
            boolean blocked = this.mob.level().clip(new ClipContext(eyes, centre, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this.mob))
                    .getType() != HitResult.Type.MISS;
            return blocked ? Optional.empty() : Optional.of(aimAngles(eyes, centre));
        }
        Vec3 launch = eyes.subtract(0D, LAUNCH_DROP, 0D);
        return projectileAim(launch, centre).filter(aim -> trajectoryClear(this.mob.level(), this.mob, launch, aim, centre));
    }

    /** Primal Magick aims along the caster's view vector, which uses head yaw and pitch at partial tick 1. */
    private void face(float[] angles) {
        this.mob.setYRot(angles[0]);
        this.mob.setYHeadRot(angles[0]);
        this.mob.setXRot(angles[1]);
        this.mob.yRotO = angles[0];
        this.mob.xRotO = angles[1];
    }

    /** {yaw, pitch} in Minecraft's convention for looking in a straight line from one point at another. */
    public static float[] aimAngles(Vec3 from, Vec3 to) {
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float pitch = (float) -(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG);
        return new float[]{yaw, pitch};
    }

    /** {yaw, pitch} that lands a spell projectile launched at {@code launch} on {@code target}, or empty if out of reach. */
    public static Optional<float[]> projectileAim(Vec3 launch, Vec3 target) {
        double dx = target.x - launch.x;
        double dz = target.z - launch.z;
        double elevation = launchPitch(Math.sqrt(dx * dx + dz * dz), target.y - launch.y);
        if (Double.isNaN(elevation)) {
            return Optional.empty();
        }
        // Minecraft pitch is negative when looking up
        return Optional.of(new float[]{aimAngles(launch, target)[0], (float) -elevation});
    }

    /**
     * Elevation in degrees (positive is up) at which a spell projectile passes through a point {@code distance} blocks
     * away horizontally and {@code dy} blocks above the launch point; NaN if no elevation from -45 to 45 degrees
     * reaches it. Height at a fixed distance rises with elevation over that range, so bisection finds the low arc.
     */
    public static double launchPitch(double distance, double dy) {
        if (distance < 0.5D) {
            return dy >= 0D ? MAX_PITCH : MIN_PITCH;
        }
        double highest = heightAt(MAX_PITCH, distance);
        double lowest = heightAt(MIN_PITCH, distance);
        if (Double.isNaN(highest) || highest < dy || (!Double.isNaN(lowest) && lowest > dy)) {
            return Double.NaN;
        }
        double low = MIN_PITCH;
        double high = MAX_PITCH;
        for (int i = 0; i < 40; i++) {
            double mid = (low + high) / 2D;
            double height = heightAt(mid, distance);
            if (Double.isNaN(height) || height < dy) {
                low = mid;
            } else {
                high = mid;
            }
        }
        return (low + high) / 2D;
    }

    /** Height relative to launch when the projectile has travelled {@code distance} blocks horizontally; NaN if it never gets there. */
    public static double heightAt(double pitchDegrees, double distance) {
        double angle = Math.toRadians(pitchDegrees);
        double vx = PROJECTILE_SPEED * Math.cos(angle);
        double vy = PROJECTILE_SPEED * Math.sin(angle);
        double x = 0D;
        double y = 0D;
        for (int tick = 0; tick < MAX_FLIGHT_TICKS; tick++) {
            double nextX = x + vx;
            double nextY = y + vy;
            if (nextX >= distance) {
                return y + (distance - x) / (nextX - x) * (nextY - y);
            }
            x = nextX;
            y = nextY;
            vx *= DRAG;
            vy = vy * DRAG - GRAVITY;
        }
        return Double.NaN;
    }

    /**
     * Whether a spell projectile launched from {@code launch} at {@code aim} ({yaw, pitch}) reaches {@code target}'s
     * horizontal distance without hitting a block. Steps the same per-tick motion as {@code AbstractArrow.tick} and clips
     * each step against block collision shapes, the way the real projectile does; the last step stops at the target.
     */
    public static boolean trajectoryClear(Level level, Entity shooter, Vec3 launch, float[] aim, Vec3 target) {
        double distance = horizontalDistance(launch, target);
        Vec3 position = launch;
        Vec3 velocity = Vec3.directionFromRotation(aim[1], aim[0]).scale(PROJECTILE_SPEED);
        for (int tick = 0; tick < MAX_FLIGHT_TICKS; tick++) {
            Vec3 next = position.add(velocity);
            double travelled = horizontalDistance(launch, position);
            double nextTravelled = horizontalDistance(launch, next);
            boolean last = nextTravelled >= distance;
            Vec3 end = last && nextTravelled > travelled
                    ? position.add(velocity.scale((distance - travelled) / (nextTravelled - travelled)))
                    : next;
            if (level.clip(new ClipContext(position, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter)).getType() != HitResult.Type.MISS) {
                return false;
            }
            if (last) {
                return true;
            }
            position = next;
            velocity = velocity.scale(DRAG).subtract(0D, GRAVITY, 0D);
        }
        return false;
    }

    private static double horizontalDistance(Vec3 from, Vec3 to) {
        double dx = to.x - from.x;
        double dz = to.z - from.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    /** {horizontal distance, height} relative to launch after {@code ticks} ticks of flight, following {@code AbstractArrow.tick}. */
    public static double[] flightAfter(double pitchDegrees, int ticks) {
        double angle = Math.toRadians(pitchDegrees);
        double vx = PROJECTILE_SPEED * Math.cos(angle);
        double vy = PROJECTILE_SPEED * Math.sin(angle);
        double x = 0D;
        double y = 0D;
        for (int tick = 0; tick < ticks; tick++) {
            x += vx;
            y += vy;
            vx *= DRAG;
            vy = vy * DRAG - GRAVITY;
        }
        return new double[]{x, y};
    }
}
