package com.claviger.primalmagickextended.common.tags;

import com.claviger.primalmagickextended.common.util.ResourceUtilsPMX;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Enchantment tags defined by the mod.
 */
public class EnchantmentTagsPMX {
    /** Primal Magick enchantments dungeon loot can put on weapons. */
    public static final TagKey<Enchantment> DUNGEON_WEAPON_ENCHANTMENTS = tag("dungeon_weapon_enchantments");
    /** Primal Magick enchantments dungeon loot can put on armor. */
    public static final TagKey<Enchantment> DUNGEON_ARMOR_ENCHANTMENTS = tag("dungeon_armor_enchantments");

    private static TagKey<Enchantment> tag(String name) {
        return TagKey.create(Registries.ENCHANTMENT, ResourceUtilsPMX.loc(name));
    }
}
