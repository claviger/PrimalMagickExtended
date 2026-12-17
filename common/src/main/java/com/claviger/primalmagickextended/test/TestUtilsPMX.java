package com.claviger.primalmagickextended.test;

import com.claviger.primalmagickextended.common.util.ResourceUtilsPMX;
import com.verdantartifice.primalmagick.common.util.ResourceUtils;
import com.verdantartifice.primalmagick.common.wands.ModularWandDataComponent;
import com.verdantartifice.primalmagick.common.items.ItemsPM;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Shared constants for this mod's game tests. The small templates are reused from Primal Magick's jar.
 */
public class TestUtilsPMX {
    /** 3x3x3 enclosed template from Primal Magick; the default for small tests. */
    public static final Identifier DEFAULT_TEMPLATE = ResourceUtils.loc("test/empty3x3x3");
    /** 5x5x5 floored template from Primal Magick; use for tests that spawn mobs. */
    public static final Identifier FLOOR_TEMPLATE = ResourceUtils.loc("test/floor5x5x5");
    /** 7x10x7 floored template shipped with this mod (official Primal Magick has none this large); room for two portal frames side by side. */
    public static final Identifier LARGE_FLOOR_TEMPLATE = ResourceUtilsPMX.loc("test/floor7x10x7");
    /** 27x6x9 floored template shipped with this mod: two 27-block lanes for long-range spell tests, low enough to build ceilings in. */
    public static final Identifier LANE_TEMPLATE = ResourceUtilsPMX.loc("test/floor27x6x9");

    /** A modular wand with a heartwood core, iron caps and an apprentice gem, built the way Primal Magick's own tests build one. */
    public static ItemStack basicModularWand() {
        return ModularWandDataComponent.BASIC.createTemplate(ItemsPM.MODULAR_WAND.get()).create();
    }
}
