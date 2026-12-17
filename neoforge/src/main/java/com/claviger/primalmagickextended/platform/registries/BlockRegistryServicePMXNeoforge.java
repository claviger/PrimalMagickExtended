package com.claviger.primalmagickextended.platform.registries;

import com.claviger.primalmagickextended.ConstantsPMX;
import com.claviger.primalmagickextended.platform.services.registries.IBlockRegistryServicePMX;
import com.verdantartifice.primalmagick.common.registries.IRegistryItem;
import com.verdantartifice.primalmagick.common.registries.RegistryItemNeoforge;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * NeoForge implementation of the block registry service. Blocks are registered through NeoForge's block register,
 * which gives their properties the block's registry key before the block is constructed, as Primal Magick does.
 */
public class BlockRegistryServicePMXNeoforge extends AbstractRegistryServicePMXNeoforge<Block> implements IBlockRegistryServicePMX {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ConstantsPMX.MOD_ID);

    @Override
    protected Supplier<DeferredRegister<Block>> getDeferredRegisterSupplier() {
        return () -> BLOCKS;
    }

    @Override
    protected Registry<Block> getRegistry() {
        return BuiltInRegistries.BLOCK;
    }

    @Override
    public <T extends Block> IRegistryItem<Block, T> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends T> blockFactory, Supplier<BlockBehaviour.Properties> propertiesSupplier) {
        return new RegistryItemNeoforge<>(BLOCKS.registerBlock(name, blockFactory, propertiesSupplier));
    }
}
