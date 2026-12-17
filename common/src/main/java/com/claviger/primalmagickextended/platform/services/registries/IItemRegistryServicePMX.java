package com.claviger.primalmagickextended.platform.services.registries;

import com.verdantartifice.primalmagick.platform.services.registries.IRegistryService;
import com.verdantartifice.primalmagick.common.registries.IRegistryItem;
import net.minecraft.world.item.Item;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Registry service for this mod's items.
 */
public interface IItemRegistryServicePMX extends IRegistryService<Item> {
    /**
     * Registers an item built from fresh properties that already carry the item's registry key, as item
     * properties must before the item is constructed.
     */
    <I extends Item> IRegistryItem<Item, I> registerItem(String name, Function<Item.Properties, ? extends I> itemFactory, Supplier<Item.Properties> propertiesSupplier);
}
