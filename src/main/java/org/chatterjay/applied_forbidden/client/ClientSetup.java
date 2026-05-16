package org.chatterjay.applied_forbidden.client;

import org.chatterjay.applied_forbidden.ModRegistry;
import org.chatterjay.applied_forbidden.block.AutomatedForgeBlock;
import org.chatterjay.applied_forbidden.block.AutomatedPedestalBlock;
import org.chatterjay.applied_forbidden.block.entity.AutomatedForgeBlockEntity;
import org.chatterjay.applied_forbidden.client.renderer.AutomatedPedestalRenderer;
import org.chatterjay.applied_forbidden.client.screen.AutomatedForgeScreen;
import com.stal111.forbidden_arcanus.client.renderer.block.HephaestusForgeRenderer;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = "applied_forbidden", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {

    private static final int PEDESTAL_COLOR_OFF = 0x8B5CF6; // vibrant purple (unpowered)
    private static final int PEDESTAL_COLOR_ON = 0x3B82F6; // bright blue (powered/AE)


    private static int getForgeColor(HephaestusForgeLevel level) {
        return switch (level) {
            case ONE   -> 0x3a6ea5; // base blue
            case TWO   -> 0x2e5a8c; // deep blue
            case THREE -> 0x1f4a7a; // deeper blue
            case FOUR  -> 0x0f3a6a; // near-black blue
            case FIVE  -> 0x00aaff; // bright cyan-blue
        };
    }

    @SubscribeEvent
    public static void onBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(
                (state, level, pos, tintIndex) -> {
                    if (state.getValue(AutomatedPedestalBlock.POWERED)) {
                        return PEDESTAL_COLOR_ON;
                    }
                    return PEDESTAL_COLOR_OFF;
                },
                ModRegistry.AUTOMATED_PEDESTAL.get()
        );

        event.register(
                (state, level, pos, tintIndex) -> {
                    if (level != null && pos != null
                            && level.getBlockEntity(pos) instanceof AutomatedForgeBlockEntity forgeBE) {
                        return getForgeColor(forgeBE.getForgeLevel());
                    }
                    return getForgeColor(HephaestusForgeLevel.ONE);
                },
                ModRegistry.AUTOMATED_FORGE.get(),
                ModRegistry.AUTOMATED_FORGE_TIER_2.get(),
                ModRegistry.AUTOMATED_FORGE_TIER_3.get(),
                ModRegistry.AUTOMATED_FORGE_TIER_4.get(),
                ModRegistry.AUTOMATED_FORGE_TIER_5.get()
        );
    }

    @SubscribeEvent
    public static void onItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(
                (stack, tintIndex) -> PEDESTAL_COLOR_ON,
                ModRegistry.AUTOMATED_PEDESTAL_ITEM.get()
        );

        event.register(
                (stack, tintIndex) -> getForgeColor(HephaestusForgeLevel.ONE),
                ModRegistry.AUTOMATED_FORGE_ITEM.get()
        );
        event.register(
                (stack, tintIndex) -> getForgeColor(HephaestusForgeLevel.TWO),
                ModRegistry.AUTOMATED_FORGE_ITEM_TIER_2.get()
        );
        event.register(
                (stack, tintIndex) -> getForgeColor(HephaestusForgeLevel.THREE),
                ModRegistry.AUTOMATED_FORGE_ITEM_TIER_3.get()
        );
        event.register(
                (stack, tintIndex) -> getForgeColor(HephaestusForgeLevel.FOUR),
                ModRegistry.AUTOMATED_FORGE_ITEM_TIER_4.get()
        );
        event.register(
                (stack, tintIndex) -> getForgeColor(HephaestusForgeLevel.FIVE),
                ModRegistry.AUTOMATED_FORGE_ITEM_TIER_5.get()
        );
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                ModRegistry.AUTOMATED_PEDESTAL_BE.get(),
                AutomatedPedestalRenderer::new
        );
        event.registerBlockEntityRenderer(
                ModRegistry.AUTOMATED_FORGE_BE.get(),
                HephaestusForgeRenderer::new
        );
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModRegistry.AUTOMATED_FORGE_MENU.get(), AutomatedForgeScreen::new);
    }
}
