package com.claviger.primalmagickextended.common.dungeons;

import com.claviger.primalmagickextended.common.util.ResourceUtilsPMX;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.ArrayList;
import java.util.List;

/**
 * Keys of every loot table the dungeons feature ships in its own namespace.
 */
public final class DungeonLootKeys {
    // Parts: "one of these" lists shared by the tier tables
    public static final ResourceKey<LootTable> TERRESTRIAL_DUST = key("wda/parts/terrestrial_dust");
    public static final ResourceKey<LootTable> TERRESTRIAL_SHARD = key("wda/parts/terrestrial_shard");
    public static final ResourceKey<LootTable> TERRESTRIAL_CRYSTAL = key("wda/parts/terrestrial_crystal");
    public static final ResourceKey<LootTable> TERRESTRIAL_CLUSTER = key("wda/parts/terrestrial_cluster");
    public static final ResourceKey<LootTable> TERRESTRIAL_SOURCE_RUNES = key("wda/parts/terrestrial_source_runes");
    public static final ResourceKey<LootTable> BASIC_RUNES = key("wda/parts/basic_runes");
    public static final ResourceKey<LootTable> EXPERT_RUNES = key("wda/parts/expert_runes");
    public static final ResourceKey<LootTable> FORBIDDEN_DUST_KNOWN = key("wda/parts/forbidden_dust_known");
    public static final ResourceKey<LootTable> FORBIDDEN_SHARD_KNOWN = key("wda/parts/forbidden_shard_known");
    public static final ResourceKey<LootTable> FORBIDDEN_RUNES_KNOWN = key("wda/parts/forbidden_runes_known");
    public static final ResourceKey<LootTable> CRYSTALS_KNOWN = key("wda/parts/crystals_known");
    public static final ResourceKey<LootTable> HEXIUM_FIND = key("wda/parts/hexium_find");
    public static final ResourceKey<LootTable> THEORY_AND_SHARDS = key("wda/parts/theory_and_shards");
    public static final ResourceKey<LootTable> FORBIDDEN_BOOK = key("wda/parts/forbidden_book");
    public static final ResourceKey<LootTable> HALLOWED_BOOK = key("wda/parts/hallowed_book");
    public static final ResourceKey<LootTable> HALLOWED_KNOWN = key("wda/parts/hallowed_known");
    public static final ResourceKey<LootTable> HALLOWED_HINT_ANY = key("wda/parts/hallowed_hint_any");

    public static final ResourceKey<LootTable> HALLOWED_HINTS = key("wda/hallowed_hints");

    // Themed extras injected into specific WDA tables
    public static final ResourceKey<LootTable> THEMED_FORBIDDEN_BOOKS = key("wda/themed/forbidden_books");
    public static final ResourceKey<LootTable> THEMED_BLOOD_NOTES = key("wda/themed/blood_notes");
    public static final ResourceKey<LootTable> THEMED_INFERNAL_NOTES = key("wda/themed/infernal_notes");
    public static final ResourceKey<LootTable> THEMED_VOID_NOTES = key("wda/themed/void_notes");

    private DungeonLootKeys() {}

    public static ResourceKey<LootTable> tier(int tier) {
        return key("wda/tier_" + tier);
    }

    public static ResourceKey<LootTable> treasure(int tier) {
        return key("wda/tier_" + tier + "_treasure");
    }

    /** Extra drops for dungeon mobs of tier 3-5. */
    public static ResourceKey<LootTable> mobDrops(int tier) {
        return key("wda/mob_drops/tier_" + tier);
    }

    public static List<ResourceKey<LootTable>> all() {
        List<ResourceKey<LootTable>> keys = new ArrayList<>(List.of(TERRESTRIAL_DUST, TERRESTRIAL_SHARD, TERRESTRIAL_CRYSTAL, TERRESTRIAL_CLUSTER,
                TERRESTRIAL_SOURCE_RUNES, BASIC_RUNES, EXPERT_RUNES, FORBIDDEN_DUST_KNOWN, FORBIDDEN_SHARD_KNOWN, FORBIDDEN_RUNES_KNOWN,
                CRYSTALS_KNOWN, HEXIUM_FIND, THEORY_AND_SHARDS, FORBIDDEN_BOOK, HALLOWED_BOOK, HALLOWED_KNOWN, HALLOWED_HINT_ANY, HALLOWED_HINTS,
                THEMED_FORBIDDEN_BOOKS, THEMED_BLOOD_NOTES, THEMED_INFERNAL_NOTES, THEMED_VOID_NOTES));
        for (int tier = DungeonTiers.MIN; tier <= DungeonTiers.MAX; tier++) {
            keys.add(tier(tier));
            keys.add(treasure(tier));
        }
        for (int tier = 3; tier <= DungeonTiers.MAX; tier++) {
            keys.add(mobDrops(tier));
        }
        return keys;
    }

    private static ResourceKey<LootTable> key(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceUtilsPMX.loc(path));
    }
}
