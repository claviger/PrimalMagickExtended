package com.claviger.primalmagickextended.common.dungeons;

import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;

/**
 * The When Dungeons Arise loot tables the dungeon loot is injected into, by tier. Built from WDA 2.1.71's templates:
 * every chest and vault table of each tier's structures, minus barrel and storage tables (no injection, to keep barrel
 * spam down) and the archaeology table (brushable blocks keep only one item). shiraz_palace_gardens is also left out,
 * because it's mostly barrels. kisegi_sanctuary_top fills 43 chests, so it gets the chest table rather than the
 * double-rolled treasure table. mechanical_nest_normal is shared with two mining_complex chests and counts as tier 4,
 * where 36 of its 38 chests are.
 */
public final class WdaLootTables {
    private static final Map<Integer, List<String>> CHESTS = Map.of(
            1, List.of("merchant_campsite/merchant_campsite_map", "merchant_campsite/merchant_campsite_tent", "monastery/monastery_bridges",
                    "monastery/monastery_map"),
            2, List.of("abandoned_temple/abandoned_temple_entrance", "abandoned_temple/abandoned_temple_map", "bandit_village/bandit_village_normal",
                    "bandit_village/bandit_village_supply", "bandit_village/bandit_village_tents", "bathhouse/bathhouse_normal",
                    "illager_campsite/illager_campsite_map", "illager_campsite/illager_campsite_tent", "jungle_tree_house/jungle_tree_house_normal",
                    "mushroom_house/mushroom_house_normal"),
            3, List.of("bandit_towers/bandit_towers_gardens", "bandit_towers/bandit_towers_normal", "bandit_towers/bandit_towers_supply",
                    "greenwood_pub/greenwood_pub_normal", "illager_fort/illager_fort_normal", "mines_treasure_big", "mines_treasure_medium",
                    "mining_complex/mining_complex_dripstone_normal", "mining_complex/mining_complex_facility_normal",
                    "mining_complex/mining_complex_lush_normal", "plague_asylum/plague_asylum_cells", "plague_asylum/plague_asylum_normal",
                    "scorched_mines/scorched_mines_housing", "scorched_mines/scorched_mines_hub", "scorched_mines/scorched_mines_normal",
                    "thornborn_towers/thornborn_towers_rooms", "thornborn_towers/thornborn_towers_top_rooms",
                    "undead_pirate_ship/undead_pirate_ship_enchants"),
            4, List.of("foundry/foundry_chains", "foundry/foundry_lava_pit", "foundry/foundry_normal", "foundry/foundry_passage_exterior",
                    "foundry/foundry_passage_normal", "heavenly_conqueror/heavenly_conqueror_normal", "heavenly_rider/heavenly_rider_normal",
                    "infested_temple/infested_temple_room_bookshelf", "infested_temple/infested_temple_room_forge",
                    "infested_temple/infested_temple_room_garden", "infested_temple/infested_temple_room_normal",
                    "infested_temple/infested_temple_room_supply", "infested_temple/infested_temple_room_table",
                    "keep_kayra/keep_kayra_garden_normal", "keep_kayra/keep_kayra_library_normal", "keep_kayra/keep_kayra_normal",
                    "kisegi_sanctuary/kisegi_sanctuary_basement", "kisegi_sanctuary/kisegi_sanctuary_normal", "kisegi_sanctuary/kisegi_sanctuary_top",
                    "mechanical_nest/mechanical_nest_equipment", "mechanical_nest/mechanical_nest_normal", "shiraz_palace/shiraz_palace_elite",
                    // shiraz_palace_gardens is left out: 46 of its 48 containers are barrels
                    "shiraz_palace/shiraz_palace_library", "shiraz_palace/shiraz_palace_normal", "shiraz_palace/shiraz_palace_rooms",
                    "shiraz_palace/shiraz_palace_towers"),
            5, List.of("aviary/aviary_normal", "heavenly_challenger/heavenly_challenger_normal", "heavenly_challenger/heavenly_challenger_supply",
                    "heavenly_challenger/heavenly_challenger_theater"));

    private static final Map<Integer, List<String>> TREASURE = Map.of(
            1, List.of("ceryneian_hind/ceryneian_hind_treasure", "lighthouse/lighthouse_top", "typhon/typhon_treasure"),
            2, List.of("abandoned_temple/abandoned_temple_top", "illager_corsair/illager_corsair_treasure", "illager_galley/illager_galley_treasure",
                    "illager_windmill/illager_windmill_treasure", "jungle_tree_house/jungle_tree_house_treasure",
                    "mushroom_house/mushroom_house_treasure", "mushroom_village/mushroom_village_treasure"),
            3, List.of("bandit_towers/bandit_towers_treasure", "illager_fort/illager_fort_treasure", "mining_complex/mining_complex_treasure",
                    "plague_asylum/plague_asylum_treasure", "scorched_mines/scorched_mines_treasure",
                    "thornborn_towers/thornborn_towers_top_treasure", "undead_pirate_ship/undead_pirate_ship_treasure"),
            4, List.of("foundry/foundry_treasure", "heavenly_conqueror/heavenly_conqueror_treasure", "heavenly_rider/heavenly_rider_treasure",
                    "infested_temple/infested_temple_vault_normal", "infested_temple/infested_temple_vault_ominous",
                    "infested_temple/infested_temple_vault_treasure", "keep_kayra/keep_kayra_garden_treasure",
                    "keep_kayra/keep_kayra_library_treasure", "keep_kayra/keep_kayra_treasure", "kisegi_sanctuary/kisegi_sanctuary_treasure", "kisegi_sanctuary/kisegi_sanctuary_vault_normal",
                    "kisegi_sanctuary/kisegi_sanctuary_vault_normal_treasure", "kisegi_sanctuary/kisegi_sanctuary_vault_ominous",
                    "kisegi_sanctuary/kisegi_sanctuary_vault_ominous_treasure", "mechanical_nest/mechanical_nest_treasure",
                    "shiraz_palace/shiraz_palace_treasure"),
            5, List.of("aviary/aviary_treasure", "heavenly_challenger/heavenly_challenger_treasure"));

    /** Plague Asylum and Scorched Mines tables that get the extra Forbidden culture book chance. */
    public static final List<Identifier> FORBIDDEN_BOOK_TABLES = ids(List.of("plague_asylum/plague_asylum_cells", "plague_asylum/plague_asylum_normal",
            "plague_asylum/plague_asylum_treasure", "scorched_mines/scorched_mines_housing", "scorched_mines/scorched_mines_hub",
            "scorched_mines/scorched_mines_normal", "scorched_mines/scorched_mines_treasure"));
    public static final List<Identifier> BLOOD_NOTES_TABLES = ids(List.of("plague_asylum/plague_asylum_treasure"));
    public static final List<Identifier> INFERNAL_NOTES_TABLES = ids(List.of("scorched_mines/scorched_mines_treasure", "foundry/foundry_treasure"));
    public static final List<Identifier> VOID_NOTES_TABLES = ids(List.of("aviary/aviary_treasure"));

    private WdaLootTables() {}

    public static List<Identifier> chests(int tier) {
        return ids(CHESTS.getOrDefault(tier, List.of()));
    }

    public static List<Identifier> treasure(int tier) {
        return ids(TREASURE.getOrDefault(tier, List.of()));
    }

    private static List<Identifier> ids(List<String> paths) {
        return paths.stream().map(path -> WdaStructures.id("chests/" + path)).toList();
    }
}
