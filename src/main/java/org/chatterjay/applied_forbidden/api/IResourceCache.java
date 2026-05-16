package org.chatterjay.applied_forbidden.api;

import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;

/** Read-only view of the Tier 5 ritual return cache. */
public interface IResourceCache {
    int get(EssenceType type);
    int getMaxPerResource();
    long getRitualReturnTotal();
}
