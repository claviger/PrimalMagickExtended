package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.ExplorationRewards;
import com.claviger.primalmagickextended.common.dungeons.WdaStructures;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.verdantartifice.primalmagick.common.research.KnowledgeType;
import com.verdantartifice.primalmagick.common.research.ResearchEntries;
import com.verdantartifice.primalmagick.common.research.ResearchManager;
import com.verdantartifice.primalmagick.platform.Services;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.player.Player;

import java.io.IOException;
import java.io.Reader;
import java.util.List;

/**
 * Tests knowledge rewards for finding dungeons, and the shipped WDA advancement fixes.
 */
public class ExplorationRewardTests extends AbstractBaseTest {
    private static final List<String> OVERRIDES = List.of("find_fishing_hut", "find_thornborn_towers", "find_mechanical_nest",
            "find_greenwood_pub", "find_illager_corsair_or_illager_galley", "find_infested_temple_map", "find_keep_kayra");

    public static void exploration_rewards_need_first_steps(GameTestHelper helper) {
        Player novice = makeMockServerPlayer(helper);
        int before = knowledge(novice, KnowledgeType.THEORY);
        assertFalse(helper, ExplorationRewards.onAdvancementEarned(novice, WdaStructures.id("find_aviary")), "no reward before first steps");
        assertValueEqual(helper, before, knowledge(novice, KnowledgeType.THEORY), "theory unchanged");
        helper.succeed();
    }

    public static void exploration_rewards_scale_with_tier(GameTestHelper helper) {
        Player player = makeMockServerPlayer(helper);
        ResearchManager.forceGrantWithAllParents(player, ResearchEntries.FIRST_STEPS);
        int observations = knowledge(player, KnowledgeType.OBSERVATION);
        int theories = knowledge(player, KnowledgeType.THEORY);

        assertTrue(helper, ExplorationRewards.onAdvancementEarned(player, WdaStructures.id("find_keep_kayra")), "tier 4 rewarded");
        assertValueEqual(helper, observations + 2, knowledge(player, KnowledgeType.OBSERVATION), "two observations for tier 4");
        assertTrue(helper, ExplorationRewards.onAdvancementEarned(player, WdaStructures.id("find_aviary")), "tier 5 rewarded");
        assertValueEqual(helper, theories + 1, knowledge(player, KnowledgeType.THEORY), "one theory for tier 5");
        assertFalse(helper, ExplorationRewards.onAdvancementEarned(player, WdaStructures.id("find_fishing_hut")), "tier 1 not rewarded");
        assertFalse(helper, ExplorationRewards.onAdvancementEarned(player, Identifier.withDefaultNamespace("story/mine_stone")), "vanilla not rewarded");
        helper.succeed();
    }

    public static void wda_advancement_fixes_ship_with_mod_loaded_only(GameTestHelper helper) {
        var resources = helper.getLevel().getServer().getResourceManager();
        for (String name : OVERRIDES) {
            Identifier id = WdaStructures.id("advancement/" + name + ".json");
            Resource resource = resources.getResource(id).orElse(null);
            assertTrue(helper, resource != null, name + " is shipped");
            try (Reader reader = resource.openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                var conditions = json.getAsJsonArray("neoforge:conditions");
                assertValueEqual(helper, 1, conditions.size(), name + " has one condition");
                assertValueEqual(helper, "neoforge:mod_loaded", conditions.get(0).getAsJsonObject().get("type").getAsString(), name + " condition type");
                assertTrue(helper, json.getAsJsonObject("display").getAsJsonObject("icon").has("id"), name + " uses the 26.1 icon format");
            } catch (IOException e) {
                helper.fail(name + ": " + e.getMessage());
            }
        }
        helper.succeed();
    }

    private static int knowledge(Player player, KnowledgeType type) {
        return Services.CAPABILITIES.knowledge(player).orElseThrow().getKnowledge(type);
    }
}
