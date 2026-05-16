package org.chatterjay.applied_forbidden.integration.kubejs.events;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import org.chatterjay.applied_forbidden.api.ForgeEvents;

public class PedestalItemChangedKubeEvent implements KubeEvent {
    private final ForgeEvents.PedestalItemChangedEvent event;

    public PedestalItemChangedKubeEvent(ForgeEvents.PedestalItemChangedEvent event) {
        this.event = event;
    }

    public BlockPos getPos() {
        return event.getPos();
    }

    public ItemStack getOldItem() {
        return event.getOldItem();
    }

    public ItemStack getNewItem() {
        return event.getNewItem();
    }

    public String getSource() {
        return event.getSource().name();
    }

    @Override
    public String toString() {
        return "PedestalItemChangedKubeEvent{pos=" + event.getPos() + "}";
    }
}
