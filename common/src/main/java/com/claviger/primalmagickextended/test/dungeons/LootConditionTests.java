package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.DungeonMob;
import com.claviger.primalmagickextended.common.loot.conditions.DungeonMobCondition;
import com.claviger.primalmagickextended.common.loot.conditions.PlayerKnowsCondition;
import com.claviger.primalmagickextended.platform.ServicesPMX;
import com.verdantartifice.primalmagick.common.research.ResearchEntries;
import com.verdantartifice.primalmagick.common.research.ResearchManager;
import com.verdantartifice.primalmagick.common.research.keys.ResearchEntryKey;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Tests the research-aware and dungeon-mob loot conditions.
 */
public class LootConditionTests extends AbstractBaseTest {
    public static void player_knows_checks_the_chest_opener(GameTestHelper helper) {
        var condition = new PlayerKnowsCondition(ResearchEntries.HEXIUM, true);
        var ignorant = makeMockServerPlayer(helper);
        var expert = makeMockServerPlayer(helper);
        ResearchManager.forceGrantWithAllParents(expert, ResearchEntries.HEXIUM);

        assertFalse(helper, condition.test(chest(helper, ignorant)), "ignorant opener");
        assertTrue(helper, condition.test(chest(helper, expert)), "expert opener");
        assertFalse(helper, condition.test(chest(helper, null)), "no opener (hopper)");
        helper.succeed();
    }

    public static void player_knows_started_accepts_partial_research(GameTestHelper helper) {
        var started = new PlayerKnowsCondition(ResearchEntries.DISCOVER_FORBIDDEN, false);
        var player = makeMockServerPlayer(helper);
        assertFalse(helper, started.test(chest(helper, player)), "before discovery");
        ResearchManager.forceGrantWithAllParents(player, ResearchEntries.DISCOVER_FORBIDDEN);
        assertTrue(helper, started.test(chest(helper, player)), "after discovery");

        // Hexium has two stages. Granting its parents and progressing it once leaves it started but not complete,
        // which is the case that separates started() from knows().
        var startedHexium = PlayerKnowsCondition.started(ResearchEntries.HEXIUM).build();
        var knowsHexium = PlayerKnowsCondition.knows(ResearchEntries.HEXIUM).build();
        ResearchManager.forceGrantParentsOnly(player, new ResearchEntryKey(ResearchEntries.HEXIUM));
        assertFalse(helper, startedHexium.test(chest(helper, player)), "hexium not started yet");
        assertTrue(helper, ResearchManager.progressResearch(player, ResearchEntries.HEXIUM), "hexium progressed");
        assertTrue(helper, ResearchManager.isResearchStarted(player, ResearchEntries.HEXIUM), "hexium started");
        assertFalse(helper, ResearchManager.isResearchComplete(player, ResearchEntries.HEXIUM), "hexium not complete");
        assertTrue(helper, startedHexium.test(chest(helper, player)), "started() accepts hexium in progress");
        assertFalse(helper, knowsHexium.test(chest(helper, player)), "knows() rejects hexium in progress");
        helper.succeed();
    }

    public static void player_knows_uses_the_killer_for_mob_loot(GameTestHelper helper) {
        var condition = new PlayerKnowsCondition(ResearchEntries.HEXIUM, true);
        var expert = makeMockServerPlayer(helper);
        ResearchManager.forceGrantWithAllParents(expert, ResearchEntries.HEXIUM);
        var zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 1));
        assertTrue(helper, condition.test(mobKill(helper, zombie, expert)), "killed by an expert");
        assertFalse(helper, condition.test(mobKill(helper, zombie, null)), "not killed by a player");
        helper.succeed();
    }

    public static void dungeon_mob_condition_checks_tier(GameTestHelper helper) {
        var zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 1));
        var tier4 = new DungeonMobCondition(4, 4);
        assertFalse(helper, tier4.test(mobKill(helper, zombie, null)), "unmarked");
        ServicesPMX.CAPABILITIES.setDungeonMob(zombie, DungeonMob.PENDING);
        assertFalse(helper, tier4.test(mobKill(helper, zombie, null)), "pending");
        ServicesPMX.CAPABILITIES.setDungeonMob(zombie, new DungeonMob(4, false, List.of()));
        assertTrue(helper, tier4.test(mobKill(helper, zombie, null)), "tier 4");
        assertFalse(helper, new DungeonMobCondition(5, 5).test(mobKill(helper, zombie, null)), "not tier 5");
        assertTrue(helper, new DungeonMobCondition(3, 5).test(mobKill(helper, zombie, null)), "in 3-5");
        helper.succeed();
    }

    static LootContext chest(GameTestHelper helper, @Nullable Player opener) {
        LootParams params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .withOptionalParameter(LootContextParams.THIS_ENTITY, opener)
                .create(LootContextParamSets.CHEST);
        return new LootContext.Builder(params).create(Optional.empty());
    }

    static LootContext mobKill(GameTestHelper helper, Entity killed, @Nullable Player killer) {
        LootParams params = new LootParams.Builder(helper.getLevel())
                .withParameter(LootContextParams.THIS_ENTITY, killed)
                .withParameter(LootContextParams.ORIGIN, killed.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, helper.getLevel().damageSources().generic())
                .withOptionalParameter(LootContextParams.LAST_DAMAGE_PLAYER, killer)
                .create(LootContextParamSets.ENTITY);
        return new LootContext.Builder(params).create(Optional.empty());
    }
}
