package com.claviger.primalmagickextended.test.dungeons;

import com.claviger.primalmagickextended.common.dungeons.DungeonMob;
import com.claviger.primalmagickextended.common.util.ResourceUtilsPMX;
import com.claviger.primalmagickextended.platform.ServicesPMX;
import com.mojang.serialization.JsonOps;
import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.zombie.Zombie;

import java.util.List;

/**
 * Tests the dungeon mob marker attachment.
 */
public class DungeonMobAttachmentTests extends AbstractBaseTest {
    public static void dungeon_mob_attachment_round_trips(GameTestHelper helper) {
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 1));
        var caps = ServicesPMX.CAPABILITIES;
        assertTrue(helper, caps.dungeonMob(zombie).isEmpty(), "unmarked by default");

        DungeonMob mark = new DungeonMob(4, false, List.of(ResourceUtilsPMX.loc("rending_t4")));
        caps.setDungeonMob(zombie, mark);
        assertValueEqual(helper, mark, caps.dungeonMob(zombie).orElseThrow(), "stored mark");

        var json = DungeonMob.MAP_CODEC.codec().encodeStart(JsonOps.INSTANCE, mark).getOrThrow();
        assertValueEqual(helper, mark, DungeonMob.MAP_CODEC.codec().parse(JsonOps.INSTANCE, json).getOrThrow(), "codec round trip");

        caps.clearDungeonMob(zombie);
        assertTrue(helper, caps.dungeonMob(zombie).isEmpty(), "cleared");
        helper.succeed();
    }
}
