package com.claviger.primalmagickextended.test.dungeons;

import com.verdantartifice.primalmagick.test.AbstractBaseTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.StructureCheck;

import java.util.Arrays;

/**
 * Canary for the structure placement mixins: both handlers must be merged into their targets.
 */
public class PlacementMixinTests extends AbstractBaseTest {
    public static void placement_mixins_are_applied(GameTestHelper helper) {
        assertTrue(helper, hasHandler(ChunkGenerator.class, "primalmagickextended$filterDungeonStart"), "ChunkGenerator handler merged");
        assertTrue(helper, hasHandler(StructureCheck.class, "primalmagickextended$filterDungeonCheck"), "StructureCheck handler merged");
        helper.succeed();
    }

    private static boolean hasHandler(Class<?> target, String name) {
        return Arrays.stream(target.getDeclaredMethods()).anyMatch(method -> method.getName().contains(name));
    }
}
