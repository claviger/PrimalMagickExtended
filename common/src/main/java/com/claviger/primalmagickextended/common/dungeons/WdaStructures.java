package com.claviger.primalmagickextended.common.dungeons;

import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;

/**
 * The When Dungeons Arise structures this feature knows, by tier. The single source for the tier tags (datagen)
 * and the exploration-reward mapping. Tiers were set by reading every template's spawners, placed entities and
 * trial spawners; moving a structure between tiers means moving one line.
 */
public final class WdaStructures {
    public static final String MOD_ID = "dungeons_arise";

    private static final Map<Integer, List<String>> BY_TIER = Map.of(
            1, List.of("fishing_hut", "wishing_well", "lighthouse", "ceryneian_hind", "typhon", "merchant_campsite", "monastery"),
            2, List.of("abandoned_temple", "jungle_tree_house", "bathhouse", "illager_campsite", "illager_galley", "illager_corsair",
                    "illager_windmill", "mushroom_house", "mushroom_village", "bandit_village"),
            3, List.of("mushroom_mines", "greenwood_pub", "thornborn_towers", "undead_pirate_ship", "bandit_towers", "scorched_mines",
                    "plague_asylum", "mining_complex", "illager_fort", "coliseum"),
            4, List.of("infested_temple", "keep_kayra", "kisegi_sanctuary", "foundry", "shiraz_palace", "heavenly_rider",
                    "heavenly_conqueror", "mechanical_nest"),
            5, List.of("heavenly_challenger", "aviary"));

    /** Structures that never generate. */
    public static final List<String> DISABLED = List.of("small_blimp");

    /** Dungeons built from Nether materials, where the Sunfire affix can appear. */
    public static final List<String> NETHER_THEMED = List.of("scorched_mines", "foundry", "kisegi_sanctuary");

    private static final String FIND_PREFIX = "find_";

    private WdaStructures() {}

    public static List<String> ofTier(int tier) {
        return BY_TIER.getOrDefault(tier, List.of());
    }

    /** The tier of a WDA structure path, {@link DungeonTiers#DISABLED}, or {@link DungeonTiers#UNTIERED}. */
    public static int tierOf(String path) {
        for (Map.Entry<Integer, List<String>> entry : BY_TIER.entrySet()) {
            if (entry.getValue().contains(path)) {
                return entry.getKey();
            }
        }
        return DISABLED.contains(path) ? DungeonTiers.DISABLED : DungeonTiers.UNTIERED;
    }

    /** The tier of the structure a WDA {@code find_<structure>} advancement detects, or {@link DungeonTiers#UNTIERED}. */
    public static int tierOfAdvancement(Identifier advancement) {
        if (!MOD_ID.equals(advancement.getNamespace()) || !advancement.getPath().startsWith(FIND_PREFIX)) {
            return DungeonTiers.UNTIERED;
        }
        int tier = tierOf(advancement.getPath().substring(FIND_PREFIX.length()));
        return DungeonTiers.isTier(tier) ? tier : DungeonTiers.UNTIERED;
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
