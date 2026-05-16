package org.chatterjay.applied_forbidden.block.entity;

import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.chatterjay.applied_forbidden.Config;
import org.chatterjay.applied_forbidden.api.IResourceCache;

/**
 * Stores returned essences from rituals. Used by Tier 5 forges for ritual return.
 * Serializable to NBT for persistence.
 */
public class ResourceCache implements IResourceCache {

    private static final String TAG_AUREAL = "cache_aureal";
    private static final String TAG_SOULS = "cache_souls";
    private static final String TAG_BLOOD = "cache_blood";
    private static final String TAG_EXPERIENCE = "cache_experience";
    private static final String TAG_RITUAL_RETURN = "ritual_return_total";

    private final int[] cache = new int[4];
    private long ritualReturnTotal = 0;
    private int maxPerResource = Config.maxCachePerResource;

    public int get(EssenceType type) {
        return cache[type.ordinal()];
    }

    public int getMaxPerResource() {
        return maxPerResource;
    }

    public void setMaxPerResource(int max) {
        this.maxPerResource = Math.max(1, max);
    }

    public long getRitualReturnTotal() {
        return ritualReturnTotal;
    }

    /**
     * Adds amount to the specified essence cache. Returns how much was actually stored
     * (may be less than amount if the cache is near its cap).
     */
    public int add(EssenceType type, int amount) {
        if (amount <= 0) return 0;
        int idx = type.ordinal();
        int before = cache[idx];
        int after = Math.min(before + amount, maxPerResource);
        int stored = after - before;
        cache[idx] = after;
        return stored;
    }

    /**
     * Tries to take up to {@code amount} from the cache. Returns the extracted amount.
     */
    public int take(EssenceType type, int amount) {
        if (amount <= 0) return 0;
        int idx = type.ordinal();
        int extracted = Math.min(cache[idx], amount);
        cache[idx] -= extracted;
        return extracted;
    }

    /**
     * Adds a ritual return for all four essence types. Uses actualReducedCost to
     * calculate 10% (or configured rate) return, minimum 1 per type consumed.
     *
     * @param consumed Aureal, Souls, Blood, Experience amounts actually consumed
     * @return total units stored across all types
     */
    public int addRitualReturn(int[] consumed) {
        if (!Config.regenerationEnabled) return 0;
        int totalStored = 0;
        double rate = Config.ritualReturnRate;
        EssenceType[] types = EssenceType.values();
        for (int i = 0; i < 4 && i < consumed.length; i++) {
            if (consumed[i] <= 0) continue;
            int returned = Math.max(1, (int) Math.floor(consumed[i] * rate));
            int stored = add(types[i], returned);
            totalStored += stored;
            ritualReturnTotal += stored;
        }
        return totalStored;
    }

    /**
     * Syncs maxPerResource from config and clamps all values to it.
     */
    public void syncConfig() {
        this.maxPerResource = Math.max(1, Config.maxCachePerResource);
        for (int i = 0; i < cache.length; i++) {
            cache[i] = Math.min(cache[i], maxPerResource);
        }
    }

    /**
     * Serializes this cache to NBT.
     */
    public CompoundTag serialize(HolderLookup.Provider lookup) {
        CompoundTag tag = new CompoundTag();
        tag.putInt(TAG_AUREAL, cache[EssenceType.AUREAL.ordinal()]);
        tag.putInt(TAG_SOULS, cache[EssenceType.SOULS.ordinal()]);
        tag.putInt(TAG_BLOOD, cache[EssenceType.BLOOD.ordinal()]);
        tag.putInt(TAG_EXPERIENCE, cache[EssenceType.EXPERIENCE.ordinal()]);
        tag.putLong(TAG_RITUAL_RETURN, ritualReturnTotal);
        return tag;
    }

    /**
     * Deserializes this cache from NBT.
     */
    public void deserialize(CompoundTag tag, HolderLookup.Provider lookup) {
        if (tag.contains(TAG_AUREAL, Tag.TAG_INT))
            cache[EssenceType.AUREAL.ordinal()] = Math.min(tag.getInt(TAG_AUREAL), maxPerResource);
        if (tag.contains(TAG_SOULS, Tag.TAG_INT))
            cache[EssenceType.SOULS.ordinal()] = Math.min(tag.getInt(TAG_SOULS), maxPerResource);
        if (tag.contains(TAG_BLOOD, Tag.TAG_INT))
            cache[EssenceType.BLOOD.ordinal()] = Math.min(tag.getInt(TAG_BLOOD), maxPerResource);
        if (tag.contains(TAG_EXPERIENCE, Tag.TAG_INT))
            cache[EssenceType.EXPERIENCE.ordinal()] = Math.min(tag.getInt(TAG_EXPERIENCE), maxPerResource);
        if (tag.contains(TAG_RITUAL_RETURN, Tag.TAG_LONG))
            ritualReturnTotal = tag.getLong(TAG_RITUAL_RETURN);
    }
}
