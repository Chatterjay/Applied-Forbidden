package org.chatterjay.applied_forbidden.integration.kubejs.events;

import dev.latvian.mods.kubejs.event.KubeEvent;
import net.minecraft.core.BlockPos;
import org.chatterjay.applied_forbidden.api.ForgeEvents;

public class RitualStartKubeEvent implements KubeEvent {
    private final ForgeEvents.RitualStartingEvent event;

    public RitualStartKubeEvent(ForgeEvents.RitualStartingEvent event) {
        this.event = event;
    }

    public BlockPos getPos() {
        return event.getPos();
    }

    public int getForgeTier() {
        return event.getForgeLevel();
    }

    public Object getRitual() {
        return event.getRitual();
    }

    @Override
    public String toString() {
        return "RitualStartKubeEvent{pos=" + event.getPos() + ", tier=" + event.getForgeLevel() + "}";
    }
}
