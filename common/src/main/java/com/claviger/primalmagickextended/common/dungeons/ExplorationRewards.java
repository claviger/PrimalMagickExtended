package com.claviger.primalmagickextended.common.dungeons;

import com.claviger.primalmagickextended.common.features.FeaturePMX;
import com.claviger.primalmagickextended.platform.ServicesPMX;
import com.verdantartifice.primalmagick.common.research.KnowledgeType;
import com.verdantartifice.primalmagick.common.research.ResearchManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

/**
 * Grants Primal Magick knowledge the first time a player finds a tier 3-5 When Dungeons Arise dungeon, through WDA's
 * own {@code find_<structure>} advancements (each is earned once).
 */
public final class ExplorationRewards {
    public static final String MESSAGE_KEY = "message.primalmagickextended.dungeons.discovered";

    public record Reward(KnowledgeType type, int levels) {}

    private ExplorationRewards() {}

    public static Optional<Reward> rewardFor(int tier) {
        return switch (tier) {
            case 3 -> Optional.of(new Reward(KnowledgeType.OBSERVATION, 1));
            case 4 -> Optional.of(new Reward(KnowledgeType.OBSERVATION, 2));
            case 5 -> Optional.of(new Reward(KnowledgeType.THEORY, 1));
            default -> Optional.empty();
        };
    }

    /** Grants the reward for an earned advancement, if any. Returns whether knowledge was granted. */
    public static boolean onAdvancementEarned(Player player, Identifier advancement) {
        if (!ServicesPMX.CONFIG.isFeatureEnabled(FeaturePMX.DUNGEONS) || !ServicesPMX.CONFIG.dungeonsExplorationRewards()) {
            return false;
        }
        Optional<Reward> reward = rewardFor(WdaStructures.tierOfAdvancement(advancement));
        // Primal Magick's own knowledge items require first steps; skip silently otherwise
        if (reward.isEmpty() || !ResearchManager.hasStartedProgression(player)) {
            return false;
        }
        KnowledgeType type = reward.get().type();
        // Schedules the client sync itself
        if (!ResearchManager.addKnowledge(player, type, type.getProgression() * reward.get().levels())) {
            return false;
        }
        player.sendOverlayMessage(Component.translatable(MESSAGE_KEY).withStyle(ChatFormatting.GREEN));
        return true;
    }
}
