package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.DungeonTiers;
import com.claviger.primalmagickextended.platform.ServicesPMX;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Tests that the dungeon options exist in the server config and report their defaults.
 */
public class DungeonConfigTests extends AbstractBaseTest {
    public static void config_service_reports_dungeon_defaults(GameTestHelper helper) {
        var config = ServicesPMX.CONFIG;
        for (int tier = DungeonTiers.MIN; tier <= DungeonTiers.MAX; tier++) {
            assertValueEqual(helper, DungeonTiers.defaultRadius(tier), config.dungeonsRadius(tier), "radiusTier" + tier + " default");
        }
        assertValueEqual(helper, 0, config.dungeonsRadius(1), "tier 1 may generate at spawn");
        assertValueEqual(helper, 3000, config.dungeonsRadius(5), "tier 5 radius");
        assertTrue(helper, config.dungeonsCenterOnWorldSpawn(), "centerOnWorldSpawn default");
        assertTrue(helper, config.dungeonsMobMagic(), "mobMagic default");
        assertValueEqual(helper, 1.0D, config.dungeonsSpellDamageScale(), "spellDamageScale default");
        assertTrue(helper, config.dungeonsExplorationRewards(), "explorationRewards default");
        helper.succeed();
    }
}
