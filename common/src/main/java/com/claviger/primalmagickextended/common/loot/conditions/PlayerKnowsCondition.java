package com.claviger.primalmagickextended.common.loot.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.verdantartifice.primalmagick.common.registries.RegistryKeysPM;
import com.verdantartifice.primalmagick.common.research.ResearchEntry;
import com.verdantartifice.primalmagick.common.research.ResearchManager;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jetbrains.annotations.Nullable;

/**
 * True if the player behind this loot roll knows a Primal Magick research entry. The player is the chest opener or
 * vault user when that's a player, otherwise the player who last hurt the killed mob. With no player (a hopper
 * emptying a chest, a mob that died on its own) it's false, so gated loot falls back to the ungated item.
 *
 * @param research the research entry
 * @param complete true to require the entry complete; false to accept it started, which is how Primal Magick checks
 *                 its discovery flags
 */
public record PlayerKnowsCondition(ResourceKey<ResearchEntry> research, boolean complete) implements LootItemCondition {
    public static final MapCodec<PlayerKnowsCondition> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceKey.codec(RegistryKeysPM.RESEARCH_ENTRIES).fieldOf("research").forGetter(PlayerKnowsCondition::research),
            Codec.BOOL.optionalFieldOf("complete", true).forGetter(PlayerKnowsCondition::complete)
    ).apply(instance, PlayerKnowsCondition::new));

    @Override
    public MapCodec<PlayerKnowsCondition> codec() {
        return MAP_CODEC;
    }

    @Override
    public boolean test(LootContext context) {
        Player player = player(context);
        if (player == null) {
            return false;
        }
        // A key Primal Magick no longer ships must not throw; treat it as unknown
        if (!context.getLevel().registryAccess().lookupOrThrow(RegistryKeysPM.RESEARCH_ENTRIES).containsKey(this.research)) {
            return false;
        }
        return this.complete ? ResearchManager.isResearchComplete(player, this.research) : ResearchManager.isResearchStarted(player, this.research);
    }

    static @Nullable Player player(LootContext context) {
        Entity entity = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
        if (entity instanceof Player player) {
            return player;
        }
        return context.getOptionalParameter(LootContextParams.LAST_DAMAGE_PLAYER);
    }

    /** For datagen: the player has completed the entry. */
    public static LootItemCondition.Builder knows(ResourceKey<ResearchEntry> research) {
        return () -> new PlayerKnowsCondition(research, true);
    }

    /** For datagen: the player has at least started the entry (use for discover_* flags). */
    public static LootItemCondition.Builder started(ResourceKey<ResearchEntry> research) {
        return () -> new PlayerKnowsCondition(research, false);
    }
}
