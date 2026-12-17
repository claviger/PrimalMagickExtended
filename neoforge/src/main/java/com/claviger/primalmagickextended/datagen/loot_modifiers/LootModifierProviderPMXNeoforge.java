package com.claviger.primalmagickextended.datagen.loot_modifiers;

import com.claviger.primalmagickextended.ConstantsPMX;
import com.claviger.primalmagickextended.common.conditions.FeatureEnabledCondition;
import com.claviger.primalmagickextended.common.dungeons.DungeonLootKeys;
import com.claviger.primalmagickextended.common.dungeons.WdaLootTables;
import com.claviger.primalmagickextended.common.dungeons.WdaStructures;
import com.claviger.primalmagickextended.common.features.FeaturePMX;
import com.claviger.primalmagickextended.common.loot.conditions.DungeonMobCondition;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.AddTableLootModifier;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Generates the global loot modifiers that add the dungeon tables to When Dungeons Arise loot and dungeon mob drops.
 * Every modifier needs WDA installed and the dungeons feature on.
 */
public class LootModifierProviderPMXNeoforge extends GlobalLootModifierProvider {
    private static final List<ICondition> CONDITIONS = List.of(new ModLoadedCondition(WdaStructures.MOD_ID),
            new FeatureEnabledCondition(FeaturePMX.DUNGEONS));

    public LootModifierProviderPMXNeoforge(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, ConstantsPMX.MOD_ID);
    }

    @Override
    protected void start() {
        for (int tier = 1; tier <= 5; tier++) {
            this.addTable("wda/tier_" + tier, WdaLootTables.chests(tier), DungeonLootKeys.tier(tier));
            this.addTable("wda/tier_" + tier + "_treasure", WdaLootTables.treasure(tier), DungeonLootKeys.treasure(tier));
        }
        this.addTable("wda/themed/forbidden_books", WdaLootTables.FORBIDDEN_BOOK_TABLES, DungeonLootKeys.THEMED_FORBIDDEN_BOOKS);
        this.addTable("wda/themed/blood_notes", WdaLootTables.BLOOD_NOTES_TABLES, DungeonLootKeys.THEMED_BLOOD_NOTES);
        this.addTable("wda/themed/infernal_notes", WdaLootTables.INFERNAL_NOTES_TABLES, DungeonLootKeys.THEMED_INFERNAL_NOTES);
        this.addTable("wda/themed/void_notes", WdaLootTables.VOID_NOTES_TABLES, DungeonLootKeys.THEMED_VOID_NOTES);
        for (int tier = 3; tier <= 5; tier++) {
            this.add("wda/mob_drops/tier_" + tier, new AddTableLootModifier(new LootItemCondition[]{
                    DungeonMobCondition.between(tier, tier).build(),
                    LootItemKilledByPlayerCondition.killedByPlayer().build()
            }, IGlobalLootModifier.DEFAULT_PRIORITY, DungeonLootKeys.mobDrops(tier)), CONDITIONS);
        }
    }

    private void addTable(String name, List<Identifier> targets, ResourceKey<LootTable> table) {
        LootItemCondition anyTarget = AnyOfCondition.anyOf(targets.stream().map(LootTableIdCondition::builder)
                .toArray(LootItemCondition.Builder[]::new)).build();
        this.add(name, new AddTableLootModifier(new LootItemCondition[]{anyTarget}, IGlobalLootModifier.DEFAULT_PRIORITY, table), CONDITIONS);
    }
}
