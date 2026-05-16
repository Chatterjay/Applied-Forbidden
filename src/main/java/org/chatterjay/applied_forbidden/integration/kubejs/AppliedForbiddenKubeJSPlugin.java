package org.chatterjay.applied_forbidden.integration.kubejs;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import net.neoforged.neoforge.common.NeoForge;
import org.chatterjay.applied_forbidden.api.ForgeEvents;
import org.chatterjay.applied_forbidden.integration.kubejs.events.*;

/**
 * KubeJS plugin for Applied Forbidden.
 * Registers event groups and bindings, and wires NeoForge events to KubeJS events.
 */
public class AppliedForbiddenKubeJSPlugin implements KubeJSPlugin {

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(KubeJSEvents.GROUP);
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        bindings.add("AppliedForbiddenAPI", AppliedForbiddenBindings.INSTANCE);
    }

    @Override
    public void init() {
        // Wire NeoForge forge events to KubeJS events
        NeoForge.EVENT_BUS.addListener((ForgeEvents.RitualStartingEvent event) -> {
            var result = KubeJSEvents.RITUAL_START.post(new RitualStartKubeEvent(event));
            result.applyCancel(event);
        });

        NeoForge.EVENT_BUS.addListener((ForgeEvents.RitualCompletedEvent event) -> {
            KubeJSEvents.RITUAL_COMPLETE.post(new RitualCompleteKubeEvent(event));
        });

        NeoForge.EVENT_BUS.addListener((ForgeEvents.ForgeUpgradeEvent event) -> {
            var result = KubeJSEvents.FORGE_UPGRADE.post(new ForgeUpgradeKubeEvent(event));
            result.applyCancel(event);
        });

        NeoForge.EVENT_BUS.addListener((ForgeEvents.PedestalItemChangedEvent event) -> {
            KubeJSEvents.PEDESTAL_ITEM_CHANGED.post(new PedestalItemChangedKubeEvent(event));
        });
    }
}
