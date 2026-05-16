package org.chatterjay.applied_forbidden;

import appeng.api.AECapabilities;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

@Mod(Applied_forbidden.MODID)
public class Applied_forbidden {
    public static final String MODID = "applied_forbidden";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Applied_forbidden(IEventBus modEventBus, ModContainer modContainer) {
        ModRegistry.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCapabilities);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        // Register the auto-builder event handlers
        NeoForge.EVENT_BUS.addListener(RitualAutoPlacer::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(RitualAutoPlacer::onServerTick);

        // Invalidate structure cache on /reload so changes to structures.json take effect
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) ->
                event.addListener((stage, resourceManager, preper, reloader, backgroundExecutor, gameExecutor) -> {
                    StructureConfig.invalidateCache();
                    return stage.wait(null);
                })
        );
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("{} initialized", MODID);
    }

    private void registerCapabilities(final RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                AECapabilities.IN_WORLD_GRID_NODE_HOST,
                ModRegistry.AUTOMATED_PEDESTAL_BE.get(),
                (be, context) -> be
        );
        event.registerBlockEntity(
                AECapabilities.IN_WORLD_GRID_NODE_HOST,
                ModRegistry.AUTOMATED_FORGE_BE.get(),
                (be, context) -> be
        );
    }
}
