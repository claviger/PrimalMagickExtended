package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.DungeonTiers;
import com.claviger.primalmagickextended.common.dungeons.WdaStructures;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests the When Dungeons Arise structure tier lists and the advancement-to-tier mapping.
 */
public class WdaStructureTests extends AbstractBaseTest {
    public static void wda_tier_lists_are_disjoint_and_complete(GameTestHelper helper) {
        Set<String> seen = new HashSet<>();
        int total = 0;
        for (int tier = DungeonTiers.MIN; tier <= DungeonTiers.MAX; tier++) {
            for (String path : WdaStructures.ofTier(tier)) {
                assertTrue(helper, seen.add(path), path + " is in more than one tier");
                assertValueEqual(helper, tier, WdaStructures.tierOf(path), path + " tier");
                total++;
            }
        }
        assertValueEqual(helper, 37, total, "tiered structure count");
        assertValueEqual(helper, DungeonTiers.DISABLED, WdaStructures.tierOf("small_blimp"), "blimp is disabled");
        assertValueEqual(helper, DungeonTiers.UNTIERED, WdaStructures.tierOf("giant_mushroom"), "unplaced structure is untiered");
        helper.succeed();
    }

    public static void wda_find_advancements_map_to_tiers(GameTestHelper helper) {
        assertValueEqual(helper, 5, WdaStructures.tierOfAdvancement(WdaStructures.id("find_aviary")), "aviary");
        assertValueEqual(helper, 4, WdaStructures.tierOfAdvancement(WdaStructures.id("find_keep_kayra")), "keep kayra");
        assertValueEqual(helper, 3, WdaStructures.tierOfAdvancement(WdaStructures.id("find_thornborn_towers")), "thornborn towers");
        assertValueEqual(helper, DungeonTiers.UNTIERED, WdaStructures.tierOfAdvancement(WdaStructures.id("find_illager_corsair_or_illager_galley")), "combined advancement");
        assertValueEqual(helper, DungeonTiers.UNTIERED, WdaStructures.tierOfAdvancement(WdaStructures.id("wda_root")), "root");
        assertValueEqual(helper, DungeonTiers.UNTIERED, WdaStructures.tierOfAdvancement(Identifier.withDefaultNamespace("find_aviary")), "wrong namespace");
        helper.succeed();
    }
}
