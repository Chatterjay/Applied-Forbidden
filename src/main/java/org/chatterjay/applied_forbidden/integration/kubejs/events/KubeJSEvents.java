package org.chatterjay.applied_forbidden.integration.kubejs.events;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

public interface KubeJSEvents {
    EventGroup GROUP = EventGroup.of("AppliedForbiddenEvents");

    EventHandler RITUAL_START = GROUP.server("ritualStart", () -> RitualStartKubeEvent.class);
    EventHandler RITUAL_COMPLETE = GROUP.server("ritualComplete", () -> RitualCompleteKubeEvent.class);
    EventHandler FORGE_UPGRADE = GROUP.server("forgeUpgrade", () -> ForgeUpgradeKubeEvent.class);
    EventHandler PEDESTAL_ITEM_CHANGED = GROUP.server("pedestalItemChanged", () -> PedestalItemChangedKubeEvent.class);
}
