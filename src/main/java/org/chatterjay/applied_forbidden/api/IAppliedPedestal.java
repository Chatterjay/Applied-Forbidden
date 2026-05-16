package org.chatterjay.applied_forbidden.api;

import net.minecraft.world.item.ItemStack;

/** Public API for interacting with an Automated Pedestal. */
public interface IAppliedPedestal {
    /** The item currently on the pedestal, or empty. */
    ItemStack getStoredItem();
    /** Whether the pedestal has an item. */
    boolean hasItem();
    /** Current AE2 power stored. */
    double getAEPower();
}
