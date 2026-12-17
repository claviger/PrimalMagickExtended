package com.claviger.primalmagickextended.common.dungeons;

import com.claviger.primalmagickextended.common.dungeons.affixes.AffixSpell;
import com.claviger.primalmagickextended.common.dungeons.affixes.DungeonAffix;
import com.claviger.primalmagickextended.common.dungeons.affixes.DungeonAffixes;
import com.claviger.primalmagickextended.common.features.FeaturePMX;
import com.claviger.primalmagickextended.common.registries.RegistryKeysPMX;
import com.claviger.primalmagickextended.platform.ServicesPMX;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Marks mobs from When Dungeons Arise spawners and templates, works out their dungeon tier, and gives them affixes.
 * All methods run on the server thread.
 * <p>
 * Everything read back from a mob's saved mark is looked up leniently: a datapack can remove an affix, and turning the
 * feature off empties the affix registry, but the mob keeps its stored ids. Missing entries are skipped.
 */
public final class DungeonMobs {
    private static final Set<EntitySpawnReason> DUNGEON_REASONS = EnumSet.of(EntitySpawnReason.SPAWNER, EntitySpawnReason.TRIAL_SPAWNER,
            EntitySpawnReason.STRUCTURE);
    private static final Deque<Entity> PENDING = new ArrayDeque<>();
    /** The names vanilla renders upside down ({@code LivingEntityRenderer.isUpsideDownName}). */
    private static final Set<String> UPSIDE_DOWN_NAMES = Set.of("Dinnerbone", "Grumm");

    private DungeonMobs() {}

    public static boolean isActive() {
        return ServicesPMX.CONFIG.isFeatureEnabled(FeaturePMX.DUNGEONS) && ServicesPMX.CONFIG.dungeonsMobMagic();
    }

    /** Marks a mob from a spawner or structure, with every mob in its vehicle stack, as pending. */
    public static void onFinalizeSpawn(Mob mob, EntitySpawnReason reason) {
        if (!isActive() || !DUNGEON_REASONS.contains(reason)) {
            return;
        }
        mob.getRootVehicle().getSelfAndPassengers().forEach(entity -> {
            if (entity instanceof Mob && ServicesPMX.CAPABILITIES.dungeonMob(entity).isEmpty()) {
                ServicesPMX.CAPABILITIES.setDungeonMob(entity, DungeonMob.PENDING);
            }
        });
    }

    /**
     * Queues pending mobs for resolution and gives resolved casters their spell goal. Goals aren't saved, so a mob
     * loaded from a chunk needs it again; {@link #ensureSpellGoal} adds it at most once. The goal is added even while mob
     * magic is off: it checks {@link #isActive()} itself, so turning mob magic back on takes effect at once.
     */
    public static void onJoin(Entity entity) {
        ServicesPMX.CAPABILITIES.dungeonMob(entity).ifPresent(mark -> {
            if (mark.pending()) {
                if (isActive()) {
                    PENDING.add(entity);
                }
            } else if (entity instanceof Mob mob) {
                ensureSpellGoal(mob);
            }
        });
    }

    /** Resolves every queued mob. Called at the end of each server tick, outside chunk loading. */
    public static void resolvePending() {
        Entity entity;
        while ((entity = PENDING.poll()) != null) {
            if (!entity.isRemoved() && entity.level() instanceof ServerLevel level) {
                resolve(entity, level);
            }
        }
    }

    public static void clearPending() {
        PENDING.clear();
    }

    /**
     * Finds the dungeon a pending mob is in and resolves its whole vehicle stack: records tier and affixes, or clears
     * the marks if the stack isn't in a tiered dungeon.
     */
    public static void resolve(Entity entity, ServerLevel level) {
        if (!isPending(entity)) {
            return;
        }
        StructureStart start = level.structureManager().getStructureWithPieceAt(entity.blockPosition(),
                holder -> DungeonTiers.isTier(StructurePlacementFilter.tierOf(holder)));
        if (!start.isValid()) {
            pendingStack(entity).forEach(ServicesPMX.CAPABILITIES::clearDungeonMob);
            return;
        }
        Holder<Structure> structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).wrapAsHolder(start.getStructure());
        settle(entity, StructurePlacementFilter.tierOf(structure), structure);
    }

    /**
     * Records the tier of every pending mob in an entity's vehicle stack, treating the stack as one unit. One primary
     * mob, the one with the most eligible affixes (ties go to the topmost rider), rolls affixes and keeps the dungeon
     * mob drops. Every other pending mob in the stack becomes a companion: the tier, no affixes, no drops. Entities that
     * aren't mobs (potions, fireworks, boats) don't count. Whichever stack member resolves first settles them all; the
     * rest are no longer pending, so they're skipped.
     */
    public static void settle(Entity entity, int tier, Holder<Structure> structure) {
        List<Mob> members = pendingStack(entity);
        if (members.isEmpty()) {
            return;
        }
        Optional<Registry<DungeonAffix>> registry = affixRegistry(entity);
        Mob primary = null;
        List<DungeonAffixes.Candidate> primaryEligible = List.of();
        int primaryDepth = -1;
        for (Mob member : members) {
            List<DungeonAffixes.Candidate> eligible = registry.map(r -> DungeonAffixes.eligible(r, member, tier, structure)).orElse(List.of());
            int depth = depthOf(member);
            if (primary == null || eligible.size() > primaryEligible.size() || (eligible.size() == primaryEligible.size() && depth > primaryDepth)) {
                primary = member;
                primaryEligible = eligible;
                primaryDepth = depth;
            }
        }
        for (Mob member : members) {
            if (member == primary) {
                List<DungeonAffixes.Candidate> chosen = DungeonAffixes.roll(primaryEligible, tier, member.hasCustomName(), member.getRandom());
                applyAffixes(member, chosen);
                List<Identifier> affixIds = chosen.stream().map(DungeonAffixes.Candidate::id).toList();
                ServicesPMX.CAPABILITIES.setDungeonMob(member, new DungeonMob(tier, false, affixIds, false));
                ensureSpellGoal(member);
            } else {
                ServicesPMX.CAPABILITIES.setDungeonMob(member, new DungeonMob(tier, false, List.of(), true));
            }
        }
    }

    private static boolean isPending(Entity entity) {
        return ServicesPMX.CAPABILITIES.dungeonMob(entity).map(DungeonMob::pending).orElse(false);
    }

    /** The pending mobs in an entity's vehicle stack, root first. */
    private static List<Mob> pendingStack(Entity entity) {
        return entity.getRootVehicle().getSelfAndPassengers()
                .filter(member -> member instanceof Mob && isPending(member))
                .map(member -> (Mob) member)
                .toList();
    }

    /** How many vehicles are below this entity; the topmost rider is deepest. */
    private static int depthOf(Entity entity) {
        int depth = 0;
        for (Entity vehicle = entity.getVehicle(); vehicle != null; vehicle = vehicle.getVehicle()) {
            depth++;
        }
        return depth;
    }

    /** Applies the affixes' enchantments, effects and name. Doesn't touch the attachment. */
    public static void applyAffixes(Mob mob, List<DungeonAffixes.Candidate> affixes) {
        RegistryAccess access = mob.level().registryAccess();
        Component prefix = null;
        for (DungeonAffixes.Candidate candidate : affixes) {
            DungeonAffix affix = candidate.affix();
            affix.weaponEnchantments().forEach((key, level) -> enchant(access, mob, EquipmentSlot.MAINHAND, key, level));
            affix.armorEnchantments().forEach((key, level) -> DungeonAffixes.ARMOR_SLOTS.forEach(slot -> enchant(access, mob, slot, key, level)));
            affix.effects().forEach(effect -> access.lookupOrThrow(Registries.MOB_EFFECT).get(effect.id())
                    .ifPresent(holder -> mob.addEffect(new MobEffectInstance(holder, effect.duration(), effect.amplifier()))));
            if (prefix == null && !affix.namePrefix().isEmpty()) {
                prefix = Component.translatable(affix.namePrefix());
            }
        }
        if (prefix != null) {
            Component existing = mob.getCustomName();
            if (existing != null && keepsName(existing)) {
                return;
            }
            MutableComponent name = existing != null
                    ? existing.copy().append(" (").append(prefix).append(")")
                    : prefix.copy().append(" ").append(mob.getType().getDescription());
            mob.setCustomName(name);
        }
    }

    /**
     * Whether a custom name must not change. Vanilla draws a mob named exactly "Dinnerbone" or "Grumm" upside down,
     * and WDA's Shiraz Palace uses that for its invisible levitating wither skeletons; renaming them breaks the effect.
     */
    public static boolean keepsName(Component name) {
        String plain = name.getString();
        return UPSIDE_DOWN_NAMES.contains(plain);
    }

    private static void enchant(RegistryAccess access, Mob mob, EquipmentSlot slot, ResourceKey<Enchantment> key, int level) {
        ItemStack stack = mob.getItemBySlot(slot);
        if (stack.isEmpty()) {
            return;
        }
        access.lookupOrThrow(Registries.ENCHANTMENT).get(key).ifPresent(holder -> {
            stack.enchant(holder, level);
            mob.setDropChance(slot, 0.0F);
        });
    }

    /** The affix registry. It's server-only, so it's missing on a client level. */
    private static Optional<Registry<DungeonAffix>> affixRegistry(Entity entity) {
        return entity.level().registryAccess().lookup(RegistryKeysPMX.DUNGEON_AFFIXES);
    }

    /** The resolved affixes of a dungeon mob that are still in the registry; empty for anything else. */
    public static List<DungeonAffix> affixesOf(Entity entity) {
        Optional<DungeonMob> mark = ServicesPMX.CAPABILITIES.dungeonMob(entity).filter(DungeonMob::isResolved);
        if (mark.isEmpty() || mark.get().affixes().isEmpty()) {
            return List.of();
        }
        Optional<Registry<DungeonAffix>> registry = affixRegistry(entity);
        if (registry.isEmpty()) {
            return List.of();
        }
        return mark.get().affixes().stream().flatMap(id -> registry.get().getOptional(id).stream()).toList();
    }

    /** The spell of a dungeon mob's first spell affix. */
    public static Optional<AffixSpell> spellOf(Entity entity) {
        return affixesOf(entity).stream().flatMap(affix -> affix.spell().stream()).findFirst();
    }

    /** Adds the casting goal to a mob with a spell affix, once. */
    public static void ensureSpellGoal(Mob mob) {
        spellOf(mob).ifPresent(spell -> {
            boolean present = mob.goalSelector.getAvailableGoals().stream().anyMatch(wrapped -> wrapped.getGoal() instanceof CastDungeonSpellGoal);
            if (!present) {
                mob.goalSelector.addGoal(CastDungeonSpellGoal.PRIORITY, new CastDungeonSpellGoal(mob, spell));
            }
        });
    }
}
