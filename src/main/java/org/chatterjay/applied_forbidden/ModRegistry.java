package org.chatterjay.applied_forbidden;

import org.chatterjay.applied_forbidden.block.AutomatedForgeBlock;
import org.chatterjay.applied_forbidden.block.AutomatedPedestalBlock;
import org.chatterjay.applied_forbidden.block.DebugFillBlock;
import org.chatterjay.applied_forbidden.block.ForgeControllerBlock;
import org.chatterjay.applied_forbidden.block.entity.AutomatedForgeBlockEntity;
import org.chatterjay.applied_forbidden.block.entity.AutomatedPedestalBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModRegistry {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Applied_forbidden.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Applied_forbidden.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Applied_forbidden.MODID);

    public static final DeferredBlock<AutomatedPedestalBlock> AUTOMATED_PEDESTAL = BLOCKS.register(
            "automated_pedestal",
            () -> new AutomatedPedestalBlock(BlockBehaviour.Properties.of()
                    .strength(3.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion())
    );

    public static final Supplier<BlockItem> AUTOMATED_PEDESTAL_ITEM = ITEMS.registerSimpleBlockItem(
            "automated_pedestal",
            AUTOMATED_PEDESTAL
    );

    public static final Supplier<BlockEntityType<AutomatedPedestalBlockEntity>> AUTOMATED_PEDESTAL_BE = BLOCK_ENTITIES.register(
            "automated_pedestal",
            () -> BlockEntityType.Builder.of(
                    AutomatedPedestalBlockEntity::new,
                    AUTOMATED_PEDESTAL.get()
            ).build(null)
    );

    // ------------------------------------------------------------------------
    // Automated Forge
    // ------------------------------------------------------------------------

    public static final DeferredBlock<AutomatedForgeBlock> AUTOMATED_FORGE = BLOCKS.register(
            "automated_forge",
            () -> new AutomatedForgeBlock(HephaestusForgeLevel.ONE, BlockBehaviour.Properties.of()
                    .strength(5.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion())
    );

    public static final Supplier<BlockItem> AUTOMATED_FORGE_ITEM = ITEMS.registerSimpleBlockItem(
            "automated_forge",
            AUTOMATED_FORGE
    );

    public static final Supplier<BlockEntityType<AutomatedForgeBlockEntity>> AUTOMATED_FORGE_BE = BLOCK_ENTITIES.register(
            "automated_forge",
            () -> BlockEntityType.Builder.of(
                    AutomatedForgeBlockEntity::new,
                    AUTOMATED_FORGE.get()
            ).build(null)
    );

    // ------------------------------------------------------------------------
    // Forge Controller (attachment block — no custom BE needed)
    // ------------------------------------------------------------------------

    public static final DeferredBlock<ForgeControllerBlock> FORGE_CONTROLLER = BLOCKS.register(
            "forge_controller",
            () -> new ForgeControllerBlock(BlockBehaviour.Properties.of()
                    .strength(3.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion())
    );

    public static final Supplier<BlockItem> FORGE_CONTROLLER_ITEM = ITEMS.registerSimpleBlockItem(
            "forge_controller",
            FORGE_CONTROLLER
    );

    // ------------------------------------------------------------------------
    // Debug Fill Block (dev only — gated by Config.devBlockEnabled)
    // ------------------------------------------------------------------------

    public static final DeferredBlock<DebugFillBlock> DEBUG_FILL = BLOCKS.register(
            "debug_fill",
            () -> new DebugFillBlock(BlockBehaviour.Properties.of()
                    .strength(3.0F)
                    .noOcclusion())
    );

    public static final Supplier<BlockItem> DEBUG_FILL_ITEM = ITEMS.registerSimpleBlockItem(
            "debug_fill",
            DEBUG_FILL
    );

    // ------------------------------------------------------------------------
    // Creative tab
    // ------------------------------------------------------------------------

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(
            Registries.CREATIVE_MODE_TAB, Applied_forbidden.MODID);

    public static final Supplier<CreativeModeTab> APPLIED_FORBIDDEN_TAB = CREATIVE_MODE_TABS.register(
            Applied_forbidden.MODID,
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + Applied_forbidden.MODID))
                    .icon(() -> new ItemStack(AUTOMATED_PEDESTAL_ITEM.get()))
                    .displayItems((params, output) -> {
                        output.accept(AUTOMATED_PEDESTAL_ITEM.get());
                        output.accept(AUTOMATED_FORGE_ITEM.get());
                        output.accept(FORGE_CONTROLLER_ITEM.get());
                        output.accept(DEBUG_FILL_ITEM.get());
                    })
                    .build()
    );

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
