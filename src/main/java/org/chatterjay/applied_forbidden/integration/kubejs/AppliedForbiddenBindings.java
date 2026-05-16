package org.chatterjay.applied_forbidden.integration.kubejs;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.chatterjay.applied_forbidden.api.IAppliedForge;
import org.chatterjay.applied_forbidden.api.IAppliedPedestal;

import java.util.List;

/**
 * Global KubeJS API bindings for Applied Forbidden.
 * Accessible in scripts as {@code AppliedForbiddenAPI}.
 */
public class AppliedForbiddenBindings {

    public static final AppliedForbiddenBindings INSTANCE = new AppliedForbiddenBindings();

    /**
     * Look up an IAppliedForge at the given position in a level.
     * Usage in KubeJS: {@code AppliedForbiddenAPI.getForgeAt(level, pos)}
     */
    public IAppliedForge getForgeAt(Level level, BlockPos pos) {
        if (level == null || pos == null) return null;
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof IAppliedForge forge) {
            return forge;
        }
        return null;
    }

    /**
     * Look up an IAppliedPedestal at the given position in a level.
     * Usage in KubeJS: {@code AppliedForbiddenAPI.getPedestalAt(level, pos)}
     */
    public IAppliedPedestal getPedestalAt(Level level, BlockPos pos) {
        if (level == null || pos == null) return null;
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof IAppliedPedestal pedestal) {
            return pedestal;
        }
        return null;
    }

    @Override
    public String toString() {
        return "AppliedForbiddenAPI";
    }
}
