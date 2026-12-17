package com.claviger.primalmagickextended.common.events;

import com.claviger.primalmagickextended.ConstantsPMX;
import com.claviger.primalmagickextended.common.dungeons.DungeonDamage;
import com.claviger.primalmagickextended.common.dungeons.DungeonMobs;
import com.claviger.primalmagickextended.common.dungeons.DungeonWorld;
import com.claviger.primalmagickextended.common.dungeons.ExplorationRewards;
import com.claviger.primalmagickextended.common.dungeons.WdaStructures;
import com.claviger.primalmagickextended.platform.ServicesPMX;
import com.verdantartifice.primalmagick.common.tags.DamageTypeTagsPM;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * NeoForge listeners for the When Dungeons Arise integration. Each one hands plain values to common code.
 */
@EventBusSubscriber(modid = ConstantsPMX.MOD_ID)
public class DungeonEventListeners {
    /** Whether When Dungeons Arise is installed. The mod list is fixed once loading finishes, so it's read once. */
    private static Boolean wdaLoaded;

    private static boolean isWdaLoaded() {
        if (wdaLoaded == null) {
            wdaLoaded = ModList.get().isLoaded(WdaStructures.MOD_ID);
        }
        return wdaLoaded;
    }

    /** Fires before any level is created, so worldgen can find the server during the first chunk generation. */
    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        DungeonWorld.setServer(event.getServer());
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        DungeonWorld.setServer(null);
        DungeonMobs.clearPending();
    }

    /**
     * Spawners, trial spawners and structure templates. During worldgen this only touches the entity, so it's safe.
     * Without WDA no mob can be in a dungeon, so vanilla spawner and structure mobs aren't marked at all.
     */
    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (!isWdaLoaded()) {
            return;
        }
        DungeonMobs.onFinalizeSpawn(event.getEntity(), event.getSpawnType());
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide()) {
            DungeonMobs.onJoin(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        DungeonMobs.resolvePending();
    }

    /**
     * Dungeon spell damage. Vanilla's difficulty scaling and Primal Magick's half damage against players have both
     * run by now; setting the amount replaces them, and {@link DungeonDamage} re-applies the difficulty scaling.
     */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        // Cheap early exit: only Primal Magick sorcery damage can be a dungeon spell
        if (!event.getSource().is(DamageTypeTagsPM.IS_SORCERY)) {
            return;
        }
        LivingEntity target = event.getEntity();
        DungeonDamage.Result result = DungeonDamage.evaluate(event.getSource(), target, event.getAmount(), target.level().getDifficulty(),
                ServicesPMX.CONFIG.dungeonsSpellDamageScale());
        switch (result.outcome()) {
            case CANCEL -> event.setCanceled(true);
            case PLAYER -> {
                event.setAmount(result.amount());
                if (result.pierceArmor()) {
                    event.addReductionModifier(DamageContainer.Reduction.ARMOR, (container, reduction) -> 0F);
                }
            }
            case UNCHANGED -> {}
        }
    }

    /** On-hit affix effects, for hits that landed (see {@link DungeonDamage#hitLanded}). */
    @SubscribeEvent
    public static void onDamageDealt(LivingDamageEvent.Post event) {
        if (!event.getEntity().level().isClientSide() && DungeonDamage.hitLanded(event.getBlockedDamage(), event.getInflictedDamage())) {
            DungeonDamage.onDamageDealt(event.getSource(), event.getEntity());
        }
    }

    /** Knowledge rewards for WDA's {@code find_<structure>} advancements. Fires once, when an advancement is completed. */
    @SubscribeEvent
    public static void onAdvancementEarned(AdvancementEvent.AdvancementEarnEvent event) {
        ExplorationRewards.onAdvancementEarned(event.getEntity(), event.getAdvancement().id());
    }
}
