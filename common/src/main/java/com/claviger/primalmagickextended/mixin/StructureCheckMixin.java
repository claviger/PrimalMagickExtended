package com.claviger.primalmagickextended.mixin;

import com.claviger.primalmagickextended.common.dungeons.StructurePlacementFilter;
import com.claviger.primalmagickextended.common.features.FeaturePMX;
import com.claviger.primalmagickextended.platform.ServicesPMX;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheck;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps /locate and explorer maps from pointing at chunks the safe zone will refuse. Locate asks this method before a
 * chunk generates; without the filter it would load the chunk only to find nothing there.
 */
@Mixin(StructureCheck.class)
public abstract class StructureCheckMixin {
    @Shadow
    @Final
    private RegistryAccess registryAccess;

    @Shadow
    @Final
    private ResourceKey<Level> dimension;

    @Inject(method = "canCreateStructure", at = @At("HEAD"), cancellable = true)
    private void primalmagickextended$filterDungeonCheck(ChunkPos pos, Structure structure, CallbackInfoReturnable<Boolean> cir) {
        // Skip the holder lookup entirely when the feature is off
        if (!ServicesPMX.CONFIG.isFeatureEnabled(FeaturePMX.DUNGEONS)) {
            return;
        }
        Holder<Structure> holder = this.registryAccess.lookupOrThrow(Registries.STRUCTURE).wrapAsHolder(structure);
        if (!StructurePlacementFilter.isAllowed(holder, this.dimension, pos)) {
            cir.setReturnValue(false);
        }
    }
}
