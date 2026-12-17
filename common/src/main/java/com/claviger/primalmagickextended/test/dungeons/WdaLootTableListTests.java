package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.DungeonTiers;
import com.claviger.primalmagickextended.common.dungeons.WdaLootTables;
import com.claviger.primalmagickextended.common.dungeons.WdaStructures;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tests the lists of WDA loot tables the dungeon loot is injected into.
 */
public class WdaLootTableListTests extends AbstractBaseTest {
    /** WDA tables that ship empty and that PMX overrides with a table already rolling a tier table. */
    private static final List<String> OVERRIDDEN_TABLES = List.of("chests/desert_city_small", "chests/desert_city_medium",
            "chests/desert_city_big", "chests/illager_fortress_small", "chests/mushroom_house/mushroom_house_barrel",
            "chests/mushroom_village/mushroom_village_weaponry");

    public static void wda_loot_lists_are_disjoint_and_skip_containers(GameTestHelper helper) {
        Set<Identifier> seen = new HashSet<>();
        int total = 0;
        for (int tier = DungeonTiers.MIN; tier <= DungeonTiers.MAX; tier++) {
            for (Identifier id : WdaLootTables.chests(tier)) {
                assertTrue(helper, seen.add(id), id + " listed twice");
                total++;
            }
            for (Identifier id : WdaLootTables.treasure(tier)) {
                assertTrue(helper, seen.add(id), id + " listed twice");
                total++;
            }
        }
        assertValueEqual(helper, 97, total, "injected table count");
        for (Identifier id : seen) {
            assertValueEqual(helper, "dungeons_arise", id.getNamespace(), id + " namespace");
            assertFalse(helper, id.getPath().contains("barrel") || id.getPath().contains("storage"), id + " is a container table");
            assertTrue(helper, id.getPath().startsWith("chests/"), id + " is not a chest table");
            assertFalse(helper, id.getPath().contains("blimp"), id + " belongs to a disabled structure");
        }
        for (String path : OVERRIDDEN_TABLES) {
            assertFalse(helper, seen.contains(WdaStructures.id(path)), path + " already rolls a tier table through its override");
        }
        assertTrue(helper, seen.containsAll(WdaLootTables.FORBIDDEN_BOOK_TABLES), "themed tables are injected tables");
        helper.succeed();
    }
}
