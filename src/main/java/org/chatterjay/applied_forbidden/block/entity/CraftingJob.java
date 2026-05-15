package org.chatterjay.applied_forbidden.block.entity;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.KeyCounter;

/**
 * A crafting job submitted to the Automated Forge via AE2 pattern push.
 *
 * @param pattern    the AE2 pattern being crafted
 * @param inputKeys  per-slot input key counters (indexed by pattern input index)
 */
public record CraftingJob(IPatternDetails pattern, KeyCounter[] inputKeys) {
}
