package com.claviger.primalmagickextended.datagen.tags;

import com.claviger.primalmagickextended.ConstantsPMX;
import com.claviger.primalmagickextended.common.dungeons.DungeonTiers;
import com.claviger.primalmagickextended.common.dungeons.WdaStructures;
import com.claviger.primalmagickextended.common.tags.StructureTagsPMX;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.KeyTagProvider;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Generates the When Dungeons Arise tier tags. Entries are optional because WDA may not be installed.
 */
public class StructureTagsProviderPMXNeoforge extends KeyTagProvider<Structure> {
    public StructureTagsProviderPMXNeoforge(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.STRUCTURE, lookupProvider, ConstantsPMX.MOD_ID);
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider registries) {
        for (int tier = DungeonTiers.MIN; tier <= DungeonTiers.MAX; tier++) {
            this.addOptional(StructureTagsPMX.wdaTier(tier), WdaStructures.ofTier(tier));
        }
        this.addOptional(StructureTagsPMX.WDA_DISABLED, WdaStructures.DISABLED);
        this.addOptional(StructureTagsPMX.WDA_NETHER_THEMED, WdaStructures.NETHER_THEMED);
    }

    private void addOptional(TagKey<Structure> tag, List<String> paths) {
        TagAppender<ResourceKey<Structure>, Structure> appender = this.tag(tag);
        paths.forEach(path -> appender.addOptional(ResourceKey.create(Registries.STRUCTURE, WdaStructures.id(path))));
    }
}
