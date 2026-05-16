package org.chatterjay.applied_forbidden.integration.kubejs.events;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import org.chatterjay.applied_forbidden.api.ForgeEvents;
import org.jetbrains.annotations.Nullable;

public class RitualCompleteKubeEvent implements KubeEvent {
    private final ForgeEvents.RitualCompletedEvent event;

    public RitualCompleteKubeEvent(ForgeEvents.RitualCompletedEvent event) {
        this.event = event;
    }

    public BlockPos getPos() {
        return event.getPos();
    }

    public int getForgeTier() {
        return event.getForgeLevel();
    }

    @Nullable
    public ItemStack getResult() {
        return event.getResult();
    }

    public int[] getConsumedEssences() {
        return event.getConsumedEssences();
    }

    @Override
    public String toString() {
        return "RitualCompleteKubeEvent{pos=" + event.getPos() + ", tier=" + event.getForgeLevel() + "}";
    }
}
