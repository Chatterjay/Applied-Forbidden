package org.chatterjay.applied_forbidden;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(Applied_forbidden.MODID)
public class Applied_forbidden {
    public static final String MODID = "applied_forbidden";
    private static final Logger LOGGER = LogUtils.getLogger();

    public Applied_forbidden(IEventBus modEventBus, ModContainer modContainer) {
        ModRegistry.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("{} initialized", MODID);
    }
}
