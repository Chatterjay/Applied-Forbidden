package org.chatterjay.applied_forbidden.integration.kubejs.events;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import org.chatterjay.applied_forbidden.api.ForgeEvents;

public class ForgeUpgradeKubeEvent implements KubeEvent {
    private final ForgeEvents.ForgeUpgradeEvent event;

    public ForgeUpgradeKubeEvent(ForgeEvents.ForgeUpgradeEvent event) {
        this.event = event;
    }

    public BlockPos getPos() {
        return event.getPos();
    }

    public int getCurrentTier() {
        return event.getCurrentTier();
    }

    public Object getCost() {
        return event.getCost();
    }

    public ItemStack getUpgradeItem() {
        return event.getUpgradeItem();
    }

    @Override
    public String toString() {
        return "ForgeUpgradeKubeEvent{pos=" + event.getPos() + ", tier=" + event.getCurrentTier() + "}";
    }
}
