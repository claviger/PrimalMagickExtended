package com.claviger.primalmagickextended.platform.services.registries;

import com.verdantartifice.primalmagick.platform.services.registries.IRegistryService;
import com.verdantartifice.primalmagick.common.registries.IRegistryItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Registry service for this mod's blocks.
 */
public interface IBlockRegistryServicePMX extends IRegistryService<Block> {
    /**
     * Registers a block built from fresh properties that already carry the block's registry key, as block
     * properties must before the block is constructed.
     */
    <T extends Block> IRegistryItem<Block, T> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends T> blockFactory, Supplier<BlockBehaviour.Properties> propertiesSupplier);
}
