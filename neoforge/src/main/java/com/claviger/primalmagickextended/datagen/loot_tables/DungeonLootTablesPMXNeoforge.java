package com.claviger.primalmagickextended.datagen.loot_tables;

import com.claviger.primalmagickextended.common.conditions.FeatureEnabledCondition;
import com.claviger.primalmagickextended.common.dungeons.DungeonLootKeys;
import com.claviger.primalmagickextended.common.dungeons.DungeonSpells;
import com.claviger.primalmagickextended.common.dungeons.WdaStructures;
import com.claviger.primalmagickextended.common.features.FeaturePMX;
import com.claviger.primalmagickextended.common.loot.conditions.PlayerKnowsCondition;
import com.claviger.primalmagickextended.common.tags.EnchantmentTagsPMX;
import com.verdantartifice.primalmagick.common.books.BookDefinition;
import com.verdantartifice.primalmagick.common.books.BookLanguage;
import com.verdantartifice.primalmagick.common.books.BookLanguagesPM;
import com.verdantartifice.primalmagick.common.books.BooksPM;
import com.verdantartifice.primalmagick.common.components.DataComponentsPM;
import com.verdantartifice.primalmagick.common.loot.functions.SetStaticBookContentsFunction;
import com.verdantartifice.primalmagick.common.loot.functions.SetStaticBookLanguageFunction;
import com.verdantartifice.primalmagick.common.research.ResearchEntries;
import com.verdantartifice.primalmagick.common.research.ResearchEntry;
import com.verdantartifice.primalmagick.common.sources.Sources;
import com.verdantartifice.primalmagick.common.spells.SpellPackage;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

/**
 * Generates the dungeon loot tables: research-aware tier tables, their parts, themed extras, dungeon mob drops,
 * and real tables for the WDA chests that generate empty. Percentages match the spec's loot table; the ones the spec
 * left open are listed in the implementation plan.
 */
public class DungeonLootTablesPMXNeoforge implements LootTableSubProvider {
    private static final List<String> TERRESTRIAL = List.of("earth", "sea", "sky", "sun", "moon");

    /** A Forbidden source and the discovery flag that reveals it. */
    private record Forbidden(String source, ResourceKey<ResearchEntry> discovery) {}

    private static final List<Forbidden> FORBIDDEN = List.of(
            new Forbidden("blood", ResearchEntries.DISCOVER_BLOOD),
            new Forbidden("infernal", ResearchEntries.DISCOVER_INFERNAL),
            new Forbidden("void", ResearchEntries.DISCOVER_VOID));

    /**
     * A rune item and the research entry that makes it usable. Primal Magick gates every rune on its own entry, a
     * separate research step after the runeworking tier.
     */
    private record Rune(String name, ResourceKey<ResearchEntry> research) {}

    private static final List<Rune> TERRESTRIAL_RUNES = List.of(
            new Rune("earth", ResearchEntries.RUNE_EARTH), new Rune("sea", ResearchEntries.RUNE_SEA), new Rune("sky", ResearchEntries.RUNE_SKY),
            new Rune("sun", ResearchEntries.RUNE_SUN), new Rune("moon", ResearchEntries.RUNE_MOON));
    private static final List<Rune> BASIC_OTHER_RUNES = List.of(
            new Rune("project", ResearchEntries.RUNE_PROJECT), new Rune("item", ResearchEntries.RUNE_ITEM));
    private static final List<Rune> EXPERT_RUNES = List.of(
            new Rune("absorb", ResearchEntries.RUNE_ABSORB), new Rune("dispel", ResearchEntries.RUNE_DISPEL), new Rune("summon", ResearchEntries.RUNE_SUMMON),
            new Rune("area", ResearchEntries.RUNE_AREA), new Rune("creature", ResearchEntries.RUNE_CREATURE));
    private static final List<Rune> FORBIDDEN_RUNES = List.of(
            new Rune("blood", ResearchEntries.RUNE_BLOOD), new Rune("infernal", ResearchEntries.RUNE_INFERNAL), new Rune("void", ResearchEntries.RUNE_VOID));
    private static final List<Rune> BASIC_RUNES = Stream.concat(TERRESTRIAL_RUNES.stream(), BASIC_OTHER_RUNES.stream()).toList();

    /** The empty-chest fixes only load with WDA installed and the feature on. */
    private static final List<ICondition> WDA_FIX_CONDITIONS = List.of(new ModLoadedCondition(WdaStructures.MOD_ID),
            new FeatureEnabledCondition(FeaturePMX.DUNGEONS));

    private final HolderLookup.Provider registries;
    private final boolean mobDrops;

    private DungeonLootTablesPMXNeoforge(HolderLookup.Provider registries, boolean mobDrops) {
        this.registries = registries;
        this.mobDrops = mobDrops;
    }

    public static LootTableProvider.SubProviderEntry chestEntry() {
        return new LootTableProvider.SubProviderEntry(registries -> new DungeonLootTablesPMXNeoforge(registries, false), LootContextParamSets.CHEST);
    }

    public static LootTableProvider.SubProviderEntry mobDropEntry() {
        return new LootTableProvider.SubProviderEntry(registries -> new DungeonLootTablesPMXNeoforge(registries, true), LootContextParamSets.ENTITY);
    }

    @Override
    public void generate(@NotNull BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        if (this.mobDrops) {
            output.accept(DungeonLootKeys.mobDrops(3), this.mobDropsTier3());
            output.accept(DungeonLootKeys.mobDrops(4), this.mobDropsTier4());
            output.accept(DungeonLootKeys.mobDrops(5), this.mobDropsTier5());
            return;
        }
        this.parts(output);
        output.accept(DungeonLootKeys.tier(1), this.tier1());
        output.accept(DungeonLootKeys.tier(2), this.tier2());
        output.accept(DungeonLootKeys.tier(3), this.tier3());
        output.accept(DungeonLootKeys.tier(4), this.tier4());
        output.accept(DungeonLootKeys.tier(5), this.tier5());
        for (int tier = 1; tier <= 5; tier++) {
            output.accept(DungeonLootKeys.treasure(tier), LootTable.lootTable().withPool(
                    LootPool.lootPool().setRolls(ConstantValue.exactly(2)).add(table(DungeonLootKeys.tier(tier)))));
        }
        output.accept(DungeonLootKeys.HALLOWED_HINTS, this.hallowedHints());
        output.accept(DungeonLootKeys.THEMED_FORBIDDEN_BOOKS, LootTable.lootTable().withPool(chance(0.17F, table(DungeonLootKeys.FORBIDDEN_BOOK))));
        output.accept(DungeonLootKeys.THEMED_BLOOD_NOTES, LootTable.lootTable().withPool(chance(0.15F, item("blood_notes"))));
        output.accept(DungeonLootKeys.THEMED_INFERNAL_NOTES, LootTable.lootTable().withPool(chance(0.15F, item("infernal_notes"))));
        output.accept(DungeonLootKeys.THEMED_VOID_NOTES, LootTable.lootTable().withPool(chance(0.15F, item("void_notes"))));
        this.wdaEmptyChestFixes(output);
    }

    private void parts(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(DungeonLootKeys.TERRESTRIAL_DUST, oneOf(TERRESTRIAL.stream().map(s -> item("essence_dust_" + s))));
        output.accept(DungeonLootKeys.TERRESTRIAL_SHARD, oneOf(TERRESTRIAL.stream().map(s -> item("essence_shard_" + s))));
        output.accept(DungeonLootKeys.TERRESTRIAL_CRYSTAL, oneOf(TERRESTRIAL.stream().map(s -> item("essence_crystal_" + s))));
        output.accept(DungeonLootKeys.TERRESTRIAL_CLUSTER, oneOf(TERRESTRIAL.stream().map(s -> item("essence_cluster_" + s))));
        // Rune parts: each rune needs its own research entry. Callers pick a part only if knowsAnyRune() holds for it,
        // so at least one entry can roll.
        output.accept(DungeonLootKeys.TERRESTRIAL_SOURCE_RUNES, oneOf(TERRESTRIAL_RUNES.stream().map(DungeonLootTablesPMXNeoforge::rune)));
        // Runes whose research needs only basic runeworking
        output.accept(DungeonLootKeys.BASIC_RUNES, oneOf(Stream.concat(
                TERRESTRIAL_RUNES.stream().map(r -> rune(r).setWeight(2)),
                BASIC_OTHER_RUNES.stream().map(DungeonLootTablesPMXNeoforge::rune))));
        output.accept(DungeonLootKeys.EXPERT_RUNES, oneOf(EXPERT_RUNES.stream().map(DungeonLootTablesPMXNeoforge::rune)));
        // "Known" parts list only the Forbidden sources the player has discovered
        output.accept(DungeonLootKeys.FORBIDDEN_DUST_KNOWN, oneOf(FORBIDDEN.stream().map(f -> item("essence_dust_" + f.source()).when(PlayerKnowsCondition.started(f.discovery())))));
        output.accept(DungeonLootKeys.FORBIDDEN_SHARD_KNOWN, oneOf(FORBIDDEN.stream().map(f -> item("essence_shard_" + f.source()).when(PlayerKnowsCondition.started(f.discovery())))));
        output.accept(DungeonLootKeys.FORBIDDEN_RUNES_KNOWN, oneOf(FORBIDDEN_RUNES.stream().map(DungeonLootTablesPMXNeoforge::rune)));
        output.accept(DungeonLootKeys.CRYSTALS_KNOWN, oneOf(Stream.concat(
                TERRESTRIAL.stream().map(s -> item("essence_crystal_" + s)),
                FORBIDDEN.stream().map(f -> item("essence_crystal_" + f.source()).when(PlayerKnowsCondition.started(f.discovery()))))));
        output.accept(DungeonLootKeys.HEXIUM_FIND, oneOf(Stream.of(count(item("hexium_nugget"), 2, 6).setWeight(2), item("hexium_ingot").setWeight(1))));
        output.accept(DungeonLootKeys.THEORY_AND_SHARDS, LootTable.lootTable()
                .withPool(always(item("theory_notes")))
                .withPool(always(table(DungeonLootKeys.TERRESTRIAL_SHARD, 4, 4))));
        output.accept(DungeonLootKeys.FORBIDDEN_BOOK, oneOf(Stream.of(
                book("static_book_uncommon", BooksPM.FIVE_CULTURES_FORBIDDEN_MAGICK, BookLanguagesPM.FORBIDDEN),
                book("static_book_uncommon", BooksPM.FIVE_CULTURES_FORBIDDEN_INNOVATIONS, BookLanguagesPM.FORBIDDEN))));
        output.accept(DungeonLootKeys.HALLOWED_BOOK, oneOf(Stream.of(
                book("static_book_rare", BooksPM.FIVE_CULTURES_HEAVENLY_MAGICK, BookLanguagesPM.HALLOWED),
                book("static_book_rare", BooksPM.FIVE_CULTURES_HEAVENLY_INNOVATIONS, BookLanguagesPM.HALLOWED))));
        // Hallowed finds for a player who has discovered Hallowed. Never an orb or a sapling. The ingot and the rune also
        // need the research that makes them usable; the shards are unconditional so the pool never rolls empty.
        output.accept(DungeonLootKeys.HALLOWED_KNOWN, oneOf(Stream.of(
                count(item("essence_shard_hallowed"), 1, 2).setWeight(10),
                item("essence_crystal_hallowed").setWeight(4),
                item("hallowsteel_ingot").setWeight(4).when(PlayerKnowsCondition.knows(ResearchEntries.HALLOWSTEEL)),
                item("rune_grace").setWeight(1).when(PlayerKnowsCondition.knows(ResearchEntries.RUNE_GRACE)))));
        // Hallowed hints: usable, and scanning them never discovers Hallowed
        output.accept(DungeonLootKeys.HALLOWED_HINT_ANY, oneOf(Stream.of(
                item("hallowsteel_sword"), item("hallowsteel_head"), item("hallowsteel_chest"), item("hallowsteel_legs"), item("hallowsteel_feet"),
                item("saintswool_head"), item("saintswool_chest"), item("saintswool_legs"), item("saintswool_feet"),
                count(item("hallowood_log"), 1, 4).setWeight(3),
                count(item("essence_dust_hallowed"), 1, 3).setWeight(3),
                table(DungeonLootKeys.HALLOWED_BOOK).setWeight(2))));
    }

    private LootTable.Builder tier1() {
        return LootTable.lootTable()
                .withPool(chance(0.40F, table(DungeonLootKeys.TERRESTRIAL_DUST, 1, 4)))
                .withPool(chance(0.10F, item("mystical_relic_fragment")));
    }

    private LootTable.Builder tier2() {
        return LootTable.lootTable()
                .withPool(chance(0.50F, table(DungeonLootKeys.TERRESTRIAL_DUST, 2, 6)))
                .withPool(chance(0.15F, item("observation_notes")))
                .withPool(chance(0.20F, count(item("mystical_relic_fragment"), 1, 2)))
                .withPool(chance(0.05F, scrolls(1)))
                .withPool(chance(0.05F, item("iron_wand_cap_item"), item("gold_wand_cap_item")))
                .withPool(chance(0.15F, gated(PlayerKnowsCondition.knows(ResearchEntries.BASIC_RUNEWORKING),
                        count(item("rune_unattuned"), 1, 2), table(DungeonLootKeys.TERRESTRIAL_DUST, 4, 4))));
    }

    private LootTable.Builder tier3() {
        return LootTable.lootTable()
                .withPool(chance(0.40F, table(DungeonLootKeys.TERRESTRIAL_SHARD, 1, 3)))
                .withPool(chance(0.25F, item("observation_notes")))
                .withPool(chance(0.08F, item("theory_notes")))
                .withPool(chance(0.08F, item("humming_artifact_unattuned")))
                .withPool(chance(0.08F, cores("heartwood", "obsidian", "coral", "bamboo", "sunwood", "moonwood")))
                .withPool(chance(0.04F, item("apprentice_wand_gem_item")))
                .withPool(chance(0.10F, scrolls(2)))
                .withPool(chance(0.10F, table(DungeonLootKeys.FORBIDDEN_BOOK)))
                .withPool(chance(0.20F, gated(anyForbiddenDiscovered(),
                        table(DungeonLootKeys.FORBIDDEN_DUST_KNOWN, 2, 4), table(DungeonLootKeys.TERRESTRIAL_DUST, 4, 4))))
                .withPool(chance(0.15F, AlternativesEntry.alternatives(
                        table(DungeonLootKeys.BASIC_RUNES).when(knowsAnyRune(BASIC_RUNES)),
                        count(item("rune_unattuned"), 2, 2).when(PlayerKnowsCondition.knows(ResearchEntries.BASIC_RUNEWORKING)),
                        table(DungeonLootKeys.TERRESTRIAL_SHARD, 2, 2))))
                .withPool(chance(0.12F, gated(PlayerKnowsCondition.knows(ResearchEntries.PRIMALITE),
                        count(item("primalite_ingot"), 1, 2), table(DungeonLootKeys.TERRESTRIAL_SHARD, 2, 2))));
    }

    private LootTable.Builder tier4() {
        return LootTable.lootTable()
                .withPool(chance(0.50F, table(DungeonLootKeys.TERRESTRIAL_SHARD, 2, 5)))
                .withPool(chance(0.25F, item("theory_notes")))
                .withPool(chance(0.08F, item("mystical_relic")))
                .withPool(chance(0.08F, cores("bone", "blaze_rod", "purpur", "primal")))
                .withPool(chance(0.06F, item("primalite_wand_cap_item"), item("hexium_wand_cap_item")))
                .withPool(chance(0.05F, item("adept_wand_gem_item")))
                .withPool(chance(0.06F, this.gear("primalite")))
                .withPool(chance(0.10F, scrolls(3)))
                .withPool(chance(0.20F, gated(anyForbiddenDiscovered(),
                        table(DungeonLootKeys.FORBIDDEN_SHARD_KNOWN, 1, 3), table(DungeonLootKeys.TERRESTRIAL_SHARD, 3, 3))))
                .withPool(chance(0.10F, gated(PlayerKnowsCondition.knows(ResearchEntries.CRYSTAL_SYNTHESIS),
                        table(DungeonLootKeys.TERRESTRIAL_CRYSTAL), item("theory_notes"))))
                .withPool(chance(0.12F, AlternativesEntry.alternatives(
                        table(DungeonLootKeys.HEXIUM_FIND).when(PlayerKnowsCondition.knows(ResearchEntries.HEXIUM)),
                        count(item("primalite_ingot"), 2, 2).when(PlayerKnowsCondition.knows(ResearchEntries.PRIMALITE)),
                        table(DungeonLootKeys.TERRESTRIAL_SHARD, 3, 3))))
                .withPool(chance(0.15F, AlternativesEntry.alternatives(
                        table(DungeonLootKeys.EXPERT_RUNES).when(knowsAnyRune(EXPERT_RUNES)),
                        table(DungeonLootKeys.TERRESTRIAL_SOURCE_RUNES).when(knowsAnyRune(TERRESTRIAL_RUNES)),
                        item("rune_unattuned").when(PlayerKnowsCondition.knows(ResearchEntries.BASIC_RUNEWORKING)),
                        table(DungeonLootKeys.TERRESTRIAL_SHARD, 2, 2))));
    }

    private LootTable.Builder tier5() {
        return LootTable.lootTable()
                .withPool(chance(0.40F, item("theory_notes")))
                .withPool(chance(0.20F, item("mystical_relic")))
                // 6% for a gem: wizard 5 in 6, archmage 1 in 6
                .withPool(chance(0.06F, item("wizard_wand_gem_item").setWeight(5), item("archmage_wand_gem_item").setWeight(1)))
                .withPool(chance(0.03F, item("dark_primal_wand_core_item")))
                .withPool(chance(0.06F, this.gear("hexium")))
                .withPool(chance(0.12F, scrolls(4)))
                .withPool(chance(0.30F, gated(PlayerKnowsCondition.knows(ResearchEntries.CRYSTAL_SYNTHESIS),
                        table(DungeonLootKeys.CRYSTALS_KNOWN, 1, 3), table(DungeonLootKeys.THEORY_AND_SHARDS))))
                .withPool(chance(0.05F, AlternativesEntry.alternatives(
                        table(DungeonLootKeys.TERRESTRIAL_CLUSTER).when(PlayerKnowsCondition.knows(ResearchEntries.CLUSTER_SYNTHESIS)),
                        table(DungeonLootKeys.TERRESTRIAL_CRYSTAL, 2, 2).when(PlayerKnowsCondition.knows(ResearchEntries.CRYSTAL_SYNTHESIS)),
                        count(item("theory_notes"), 2, 2))))
                .withPool(chance(0.12F, gated(PlayerKnowsCondition.knows(ResearchEntries.HEXIUM),
                        count(item("hexium_ingot"), 1, 3), item("hexium_wand_cap_item"))))
                .withPool(chance(0.03F, AlternativesEntry.alternatives(
                        item("rune_power").when(PlayerKnowsCondition.knows(ResearchEntries.RUNE_POWER)),
                        table(DungeonLootKeys.FORBIDDEN_RUNES_KNOWN).when(knowsAnyRune(FORBIDDEN_RUNES)),
                        count(item("rune_unattuned"), 3, 3).when(PlayerKnowsCondition.knows(ResearchEntries.BASIC_RUNEWORKING)),
                        table(DungeonLootKeys.TERRESTRIAL_SHARD, 3, 3))))
                .withPool(always(table(DungeonLootKeys.HALLOWED_HINTS)));
    }

    private LootTable.Builder hallowedHints() {
        return LootTable.lootTable()
                .withPool(chance(0.03F, item("hallowsteel_sword"), item("hallowsteel_head"), item("hallowsteel_chest"), item("hallowsteel_legs"), item("hallowsteel_feet")))
                .withPool(chance(0.03F, item("saintswool_head"), item("saintswool_chest"), item("saintswool_legs"), item("saintswool_feet")))
                .withPool(chance(0.10F, count(item("hallowood_log"), 1, 4)))
                .withPool(chance(0.06F, count(item("essence_dust_hallowed"), 1, 3)))
                .withPool(chance(0.08F, table(DungeonLootKeys.HALLOWED_BOOK)))
                .withPool(chance(0.01F, item("sacred_shield")))
                .withPool(chance(0.10F, gated(PlayerKnowsCondition.started(ResearchEntries.DISCOVER_HALLOWED),
                        table(DungeonLootKeys.HALLOWED_KNOWN), table(DungeonLootKeys.HALLOWED_HINT_ANY))));
    }

    private LootTable.Builder mobDropsTier3() {
        return LootTable.lootTable()
                .withPool(chance(0.25F, item("mystical_relic_fragment")))
                .withPool(chance(0.50F, table(DungeonLootKeys.TERRESTRIAL_DUST, 1, 2)));
    }

    private LootTable.Builder mobDropsTier4() {
        return LootTable.lootTable()
                .withPool(chance(0.35F, count(item("mystical_relic_fragment"), 1, 2)))
                .withPool(chance(0.40F, table(DungeonLootKeys.TERRESTRIAL_SHARD)))
                .withPool(chance(0.10F, gated(anyForbiddenDiscovered(),
                        table(DungeonLootKeys.FORBIDDEN_SHARD_KNOWN), table(DungeonLootKeys.TERRESTRIAL_SHARD))));
    }

    private LootTable.Builder mobDropsTier5() {
        return LootTable.lootTable()
                .withPool(chance(0.50F, count(item("mystical_relic_fragment"), 2, 3)))
                .withPool(chance(0.50F, table(DungeonLootKeys.TERRESTRIAL_SHARD, 1, 3)))
                .withPool(chance(0.15F, gated(PlayerKnowsCondition.knows(ResearchEntries.CRYSTAL_SYNTHESIS),
                        table(DungeonLootKeys.CRYSTALS_KNOWN), table(DungeonLootKeys.TERRESTRIAL_SHARD, 2, 2))));
    }

    /** WDA templates that name loot tables WDA doesn't ship. Each gets themed vanilla filler plus our tier table. */
    private void wdaEmptyChestFixes(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        LootPool.Builder desert = filler(
                count(vanilla(Items.BREAD), 1, 3).setWeight(10), count(vanilla(Items.GOLD_NUGGET), 2, 6).setWeight(8),
                count(vanilla(Items.ARROW), 4, 12).setWeight(8), count(vanilla(Items.STRING), 1, 3).setWeight(6),
                count(vanilla(Items.IRON_INGOT), 1, 2).setWeight(3));
        output.accept(wda("chests/desert_city_small"), wdaFix(desert, 3));
        output.accept(wda("chests/desert_city_medium"), wdaFix(desert, 3));
        output.accept(wda("chests/desert_city_big"), wdaFix(desert, 3));
        output.accept(wda("chests/illager_fortress_small"), wdaFix(filler(
                count(vanilla(Items.ARROW), 4, 12).setWeight(10), count(vanilla(Items.BREAD), 1, 3).setWeight(8),
                count(vanilla(Items.EMERALD), 1, 3).setWeight(5), count(vanilla(Items.IRON_INGOT), 1, 3).setWeight(4),
                vanilla(Items.CROSSBOW).setWeight(2)), 3));
        output.accept(wda("chests/mushroom_house/mushroom_house_barrel"), wdaFix(filler(
                count(vanilla(Items.BROWN_MUSHROOM), 1, 4).setWeight(10), count(vanilla(Items.RED_MUSHROOM), 1, 4).setWeight(10),
                count(vanilla(Items.BOWL), 1, 2).setWeight(5), vanilla(Items.MUSHROOM_STEW).setWeight(3)), 2));
        output.accept(wda("chests/mushroom_village/mushroom_village_weaponry"), wdaFix(filler(
                count(vanilla(Items.ARROW), 4, 12).setWeight(10), vanilla(Items.STONE_AXE).setWeight(4),
                count(vanilla(Items.IRON_INGOT), 1, 2).setWeight(4), vanilla(Items.IRON_SWORD).setWeight(3),
                vanilla(Items.SHIELD).setWeight(2)), 2));
    }

    private static LootTable.Builder wdaFix(LootPool.Builder filler, int tier) {
        return LootTable.lootTable().withPool(filler).withPool(always(table(DungeonLootKeys.tier(tier)))).withConditions(WDA_FIX_CONDITIONS);
    }

    private static LootPool.Builder filler(LootPoolEntryContainer.Builder<?>... entries) {
        LootPool.Builder pool = LootPool.lootPool().setRolls(UniformGenerator.between(2, 5));
        for (LootPoolEntryContainer.Builder<?> entry : entries) {
            pool.add(entry);
        }
        return pool;
    }

    private LootPoolEntryContainer.Builder<?>[] gear(String metal) {
        return new LootPoolEntryContainer.Builder<?>[]{
                this.enchanted(metal + "_sword", EnchantmentTagsPMX.DUNGEON_WEAPON_ENCHANTMENTS),
                this.enchanted(metal + "_axe", EnchantmentTagsPMX.DUNGEON_WEAPON_ENCHANTMENTS),
                this.enchanted(metal + "_head", EnchantmentTagsPMX.DUNGEON_ARMOR_ENCHANTMENTS),
                this.enchanted(metal + "_chest", EnchantmentTagsPMX.DUNGEON_ARMOR_ENCHANTMENTS),
                this.enchanted(metal + "_legs", EnchantmentTagsPMX.DUNGEON_ARMOR_ENCHANTMENTS),
                this.enchanted(metal + "_feet", EnchantmentTagsPMX.DUNGEON_ARMOR_ENCHANTMENTS)};
    }

    private LootPoolSingletonContainer.Builder<?> enchanted(String path, TagKey<Enchantment> options) {
        return item(path).apply(EnchantRandomlyFunction.randomEnchantment().withOneOf(this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(options)));
    }

    /** A filled spell scroll of each terrestrial source at the given power. */
    private static LootPoolEntryContainer.Builder<?>[] scrolls(int power) {
        return TERRESTRIAL.stream().map(source -> {
            var src = Sources.get(Identifier.fromNamespaceAndPath("primalmagick", source));
            SpellPackage spell = DungeonSpells.damageSpell(DungeonSpells.nameFor(src, false), src, false, power);
            return item("spell_scroll_filled")
                    .apply(SetComponentsFunction.setComponent(DataComponentsPM.SPELL_PACKAGE.get(), spell))
                    .apply(SetComponentsFunction.setComponent(DataComponents.RARITY, spell.getRarity()));
        }).toArray(LootPoolEntryContainer.Builder<?>[]::new);
    }

    private static LootPoolEntryContainer.Builder<?>[] cores(String... cores) {
        return Stream.of(cores).map(core -> item(core + "_wand_core_item")).toArray(LootPoolEntryContainer.Builder<?>[]::new);
    }

    private static LootPoolSingletonContainer.Builder<?> book(String bookItem, ResourceKey<BookDefinition> contents, ResourceKey<BookLanguage> language) {
        return item(bookItem).apply(SetStaticBookContentsFunction.setContents(contents)).apply(SetStaticBookLanguageFunction.setLanguage(language));
    }

    /**
     * Holds if the player has discovered at least one Forbidden source. Checks the per-source flags rather than
     * {@code discover_forbidden}, so a "known" part never rolls with all its entries conditioned out.
     */
    private static LootItemCondition.Builder anyForbiddenDiscovered() {
        return AnyOfCondition.anyOf(FORBIDDEN.stream().map(f -> PlayerKnowsCondition.started(f.discovery())).toArray(LootItemCondition.Builder[]::new));
    }

    /** A rune item that only rolls for a player who knows the rune's own research entry. */
    private static LootPoolSingletonContainer.Builder<?> rune(Rune rune) {
        return item("rune_" + rune.name()).when(PlayerKnowsCondition.knows(rune.research()));
    }

    /** Holds if the player knows at least one of the runes, so a part made of them can roll. */
    private static LootItemCondition.Builder knowsAnyRune(List<Rune> runes) {
        return AnyOfCondition.anyOf(runes.stream().map(r -> PlayerKnowsCondition.knows(r.research())).toArray(LootItemCondition.Builder[]::new));
    }

    /** The known item if the condition holds, otherwise the fallback. */
    private static LootPoolEntryContainer.Builder<?> gated(LootItemCondition.Builder knows, LootPoolEntryContainer.Builder<?> known, LootPoolEntryContainer.Builder<?> fallback) {
        return AlternativesEntry.alternatives(known.when(knows), fallback);
    }

    private static LootPool.Builder chance(float probability, LootPoolEntryContainer.Builder<?>... entries) {
        return always(entries).when(LootItemRandomChanceCondition.randomChance(probability));
    }

    private static LootPool.Builder always(LootPoolEntryContainer.Builder<?>... entries) {
        LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
        for (LootPoolEntryContainer.Builder<?> entry : entries) {
            pool.add(entry);
        }
        return pool;
    }

    private static LootTable.Builder oneOf(Stream<? extends LootPoolEntryContainer.Builder<?>> entries) {
        return LootTable.lootTable().withPool(always(entries.toArray(LootPoolEntryContainer.Builder<?>[]::new)));
    }

    private static LootPoolSingletonContainer.Builder<?> table(ResourceKey<LootTable> key) {
        return NestedLootTable.lootTableReference(key);
    }

    private static LootPoolSingletonContainer.Builder<?> table(ResourceKey<LootTable> key, int min, int max) {
        return count(table(key), min, max);
    }

    private static LootPoolSingletonContainer.Builder<?> count(LootPoolSingletonContainer.Builder<?> entry, int min, int max) {
        return entry.apply(SetItemCountFunction.setCount(min == max ? ConstantValue.exactly(min) : UniformGenerator.between(min, max)));
    }

    private static LootPoolSingletonContainer.Builder<?> item(String primalMagickPath) {
        return LootItem.lootTableItem(pm(primalMagickPath));
    }

    private static LootPoolSingletonContainer.Builder<?> vanilla(Item item) {
        return LootItem.lootTableItem(item);
    }

    private static Item pm(String path) {
        Identifier id = Identifier.fromNamespaceAndPath("primalmagick", path);
        return BuiltInRegistries.ITEM.get(id).orElseThrow(() -> new IllegalStateException("Unknown Primal Magick item " + id)).value();
    }

    private static ResourceKey<LootTable> wda(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, WdaStructures.id(path));
    }
}
