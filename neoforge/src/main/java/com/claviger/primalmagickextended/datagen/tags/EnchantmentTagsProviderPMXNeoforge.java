package com.claviger.primalmagickextended.datagen.tags;

import com.claviger.primalmagickextended.ConstantsPMX;
import com.claviger.primalmagickextended.common.tags.EnchantmentTagsPMX;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.KeyTagProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

/**
 * Generates the mod's enchantment tags. Primal Magick's enchantments are data-driven and absent from the datagen
 * registry lookup, so entries are optional to get past the missing-reference check.
 */
public class EnchantmentTagsProviderPMXNeoforge extends KeyTagProvider<Enchantment> {
    public EnchantmentTagsProviderPMXNeoforge(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.ENCHANTMENT, lookupProvider, ConstantsPMX.MOD_ID);
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider registries) {
        this.tag(EnchantmentTagsPMX.DUNGEON_WEAPON_ENCHANTMENTS).addOptional(pm("rending")).addOptional(pm("lifesteal")).addOptional(pm("judgment"));
        this.tag(EnchantmentTagsPMX.DUNGEON_ARMOR_ENCHANTMENTS).addOptional(pm("aegis"));
    }

    private static ResourceKey<Enchantment> pm(String path) {
        return ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath("primalmagick", path));
    }
}
