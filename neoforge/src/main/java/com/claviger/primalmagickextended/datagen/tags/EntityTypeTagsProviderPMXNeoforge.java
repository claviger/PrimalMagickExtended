package com.claviger.primalmagickextended.datagen.tags;

import com.claviger.primalmagickextended.ConstantsPMX;
import com.claviger.primalmagickextended.common.tags.EntityTypeTagsPMX;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

/**
 * Data provider for the mod's entity type tags.
 */
public class EntityTypeTagsProviderPMXNeoforge extends EntityTypeTagsProvider {
    public EntityTypeTagsProviderPMXNeoforge(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider, ConstantsPMX.MOD_ID);
    }

    @Override
    @NotNull
    public String getName() {
        return ConstantsPMX.MOD_NAME + " Entity Type Tags";
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider lookupProvider) {
        this.tag(EntityTypeTagsPMX.FAMILIAR_CANDIDATES).add(EntityType.WOLF, EntityType.CAT, EntityType.PARROT, EntityType.HORSE, EntityType.DONKEY,
                EntityType.MULE, EntityType.LLAMA, EntityType.TRADER_LLAMA, EntityType.NAUTILUS, EntityType.ZOMBIE_NAUTILUS, EntityType.FOX);
        this.tag(EntityTypeTagsPMX.DUNGEON_MELEE).add(EntityType.ZOMBIE, EntityType.HUSK, EntityType.DROWNED, EntityType.VINDICATOR,
                EntityType.PIGLIN, EntityType.PIGLIN_BRUTE, EntityType.ZOMBIFIED_PIGLIN, EntityType.WITHER_SKELETON);
        this.tag(EntityTypeTagsPMX.DUNGEON_CASTERS).add(EntityType.SKELETON, EntityType.STRAY, EntityType.WITHER_SKELETON, EntityType.ZOMBIE,
                EntityType.HUSK, EntityType.PILLAGER, EntityType.EVOKER, EntityType.ILLUSIONER, EntityType.WITCH, EntityType.BLAZE);
        this.tag(EntityTypeTagsPMX.DUNGEON_ARMORED).add(EntityType.SKELETON, EntityType.STRAY, EntityType.WITHER_SKELETON, EntityType.ZOMBIE,
                EntityType.HUSK, EntityType.DROWNED, EntityType.PIGLIN, EntityType.PIGLIN_BRUTE, EntityType.ZOMBIFIED_PIGLIN,
                EntityType.VINDICATOR, EntityType.PILLAGER);
        this.tag(EntityTypeTagsPMX.DUNGEON_AFFIXABLE).addTag(EntityTypeTagsPMX.DUNGEON_MELEE).addTag(EntityTypeTagsPMX.DUNGEON_CASTERS)
                .addTag(EntityTypeTagsPMX.DUNGEON_ARMORED).add(EntityType.SPIDER, EntityType.CAVE_SPIDER);
    }
}
