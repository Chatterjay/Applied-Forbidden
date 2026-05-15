package org.chatterjay.applied_forbidden.data.loot;

import org.chatterjay.applied_forbidden.ModRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Set;

public class ModBlockLootProvider extends BlockLootSubProvider {

    public ModBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.VANILLA_SET, registries);
    }

    @Override
    protected void generate() {
        dropSelf(ModRegistry.AUTOMATED_PEDESTAL.get());
        dropSelf(ModRegistry.AUTOMATED_FORGE.get());
        dropSelf(ModRegistry.FORGE_CONTROLLER.get());
        dropSelf(ModRegistry.DEBUG_FILL.get());
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return List.of(
                ModRegistry.AUTOMATED_PEDESTAL.get(),
                ModRegistry.AUTOMATED_FORGE.get(),
                ModRegistry.FORGE_CONTROLLER.get(),
                ModRegistry.DEBUG_FILL.get()
        );
    }
}
