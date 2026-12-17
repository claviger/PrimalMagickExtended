package com.claviger.primalmagickextended.platform.registries;

import com.claviger.primalmagickextended.ConstantsPMX;
import com.claviger.primalmagickextended.platform.services.registries.IItemRegistryServicePMX;
import com.verdantartifice.primalmagick.common.registries.IRegistryItem;
import com.verdantartifice.primalmagick.common.registries.RegistryItemNeoforge;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * NeoForge implementation of the item registry service. Items are registered through NeoForge's item register,
 * which gives their properties the item's registry key before the item is constructed, as Primal Magick does.
 */
public class ItemRegistryServicePMXNeoforge extends AbstractRegistryServicePMXNeoforge<Item> implements IItemRegistryServicePMX {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ConstantsPMX.MOD_ID);

    @Override
    protected Supplier<DeferredRegister<Item>> getDeferredRegisterSupplier() {
        return () -> ITEMS;
    }

    @Override
    protected Registry<Item> getRegistry() {
        return BuiltInRegistries.ITEM;
    }

    @Override
    public <I extends Item> IRegistryItem<Item, I> registerItem(String name, Function<Item.Properties, ? extends I> itemFactory, Supplier<Item.Properties> propertiesSupplier) {
        return new RegistryItemNeoforge<>(ITEMS.registerItem(name, itemFactory, propertiesSupplier));
    }
}
