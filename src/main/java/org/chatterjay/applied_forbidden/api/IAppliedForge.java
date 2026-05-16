package org.chatterjay.applied_forbidden.api;

import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import net.minecraft.core.BlockPos;

/**
 * Public API for interacting with an Automated Forge.
 * Other mods can cast {@code BlockEntity} to this interface.
 */
public interface IAppliedForge {
    /** Current forge tier 1-5. */
    int getForgeTier();
    /** Get current essence amount for a type. */
    int getEssence(EssenceType type);
    /** Set essence amount for a type. */
    void setEssence(EssenceType type, int amount);
    /** Ritual progress ticks, or -1 if no ritual is running. */
    int getRitualProgress();
    /** Whether a ritual is currently active. */
    boolean isRitualActive();
    /** Speed multiplier (lower = faster). */
    double getTimeMultiplier();
    /** Essence cost multiplier (lower = cheaper). */
    double getConsumptionMultiplier();
    /** Whether the forge has AE2 power/channel. */
    boolean hasAEPower();
    /** Block position in the world. */
    BlockPos getBlockPos();
    /** The ritual return resource cache. */
    IResourceCache getResourceCache();
}
