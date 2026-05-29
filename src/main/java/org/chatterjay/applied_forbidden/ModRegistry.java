package org.chatterjay.applied_forbidden;

import org.chatterjay.applied_forbidden.block.AutomatedForgeBlock;
import org.chatterjay.applied_forbidden.block.AutomatedPedestalBlock;
import org.chatterjay.applied_forbidden.block.DebugFillBlock;
import org.chatterjay.applied_forbidden.block.ForgeControllerBlock;
import org.chatterjay.applied_forbidden.block.entity.AutomatedForgeBlockEntity;
import org.chatterjay.applied_forbidden.item.ForgeInfoItem;
import org.chatterjay.applied_forbidden.block.entity.AutomatedPedestalBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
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
    // Automated Forge — 5 tiers
    // ------------------------------------------------------------------------

    private static final BlockBehaviour.Properties FORGE_PROPS = BlockBehaviour.Properties.of()
            .strength(5.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion();

    public static final DeferredBlock<AutomatedForgeBlock> AUTOMATED_FORGE = BLOCKS.register(
            "automated_forge",
            () -> new AutomatedForgeBlock(HephaestusForgeLevel.ONE, FORGE_PROPS)
    );

    public static final DeferredBlock<AutomatedForgeBlock> AUTOMATED_FORGE_TIER_2 = BLOCKS.register(
            "automated_forge_tier_2",
            () -> new AutomatedForgeBlock(HephaestusForgeLevel.TWO, FORGE_PROPS)
    );

    public static final DeferredBlock<AutomatedForgeBlock> AUTOMATED_FORGE_TIER_3 = BLOCKS.register(
            "automated_forge_tier_3",
            () -> new AutomatedForgeBlock(HephaestusForgeLevel.THREE, FORGE_PROPS)
    );

    public static final DeferredBlock<AutomatedForgeBlock> AUTOMATED_FORGE_TIER_4 = BLOCKS.register(
            "automated_forge_tier_4",
            () -> new AutomatedForgeBlock(HephaestusForgeLevel.FOUR, FORGE_PROPS)
    );

    public static final DeferredBlock<AutomatedForgeBlock> AUTOMATED_FORGE_TIER_5 = BLOCKS.register(
            "automated_forge_tier_5",
            () -> new AutomatedForgeBlock(HephaestusForgeLevel.FIVE, FORGE_PROPS)
    );

    // Block items
    public static final Supplier<BlockItem> AUTOMATED_FORGE_ITEM = ITEMS.registerSimpleBlockItem("automated_forge", AUTOMATED_FORGE);
    public static final Supplier<BlockItem> AUTOMATED_FORGE_ITEM_TIER_2 = ITEMS.registerSimpleBlockItem("automated_forge_tier_2", AUTOMATED_FORGE_TIER_2);
    public static final Supplier<BlockItem> AUTOMATED_FORGE_ITEM_TIER_3 = ITEMS.registerSimpleBlockItem("automated_forge_tier_3", AUTOMATED_FORGE_TIER_3);
    public static final Supplier<BlockItem> AUTOMATED_FORGE_ITEM_TIER_4 = ITEMS.registerSimpleBlockItem("automated_forge_tier_4", AUTOMATED_FORGE_TIER_4);
    public static final Supplier<BlockItem> AUTOMATED_FORGE_ITEM_TIER_5 = ITEMS.registerSimpleBlockItem("automated_forge_tier_5", AUTOMATED_FORGE_TIER_5);

    // Shared block entity for all forge tiers
    public static final Supplier<BlockEntityType<AutomatedForgeBlockEntity>> AUTOMATED_FORGE_BE = BLOCK_ENTITIES.register(
            "automated_forge",
            () -> BlockEntityType.Builder.of(
                    AutomatedForgeBlockEntity::new,
                    AUTOMATED_FORGE.get(),
                    AUTOMATED_FORGE_TIER_2.get(),
                    AUTOMATED_FORGE_TIER_3.get(),
                    AUTOMATED_FORGE_TIER_4.get(),
                    AUTOMATED_FORGE_TIER_5.get()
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
    // Forge Catalyst Placeholder (non-functional, marks catalyst slot as occupied)
    // ------------------------------------------------------------------------

    public static final Supplier<Item> FORGE_CATALYST_PLACEHOLDER = ITEMS.register(
            "forge_catalyst_placeholder",
            () -> new Item(new Item.Properties().stacksTo(16))
    );

    // ------------------------------------------------------------------------
    // Forge Info Item (displays forge stats on right-click)
    // ------------------------------------------------------------------------

    public static final Supplier<Item> FORGE_INFO_ITEM = ITEMS.register(
            "forge_info",
            () -> new ForgeInfoItem(new Item.Properties().stacksTo(1))
    );

    // ------------------------------------------------------------------------
    // Ritual Placer Stick (triggers structure auto-building)
    // ------------------------------------------------------------------------

    public static final Supplier<Item> RITUAL_PLACER = ITEMS.register(
            "ritual_placer",
            () -> new Item(new Item.Properties().stacksTo(1))
    );

    // ------------------------------------------------------------------------
    // Creative tab
    // ------------------------------------------------------------------------

    // ------------------------------------------------------------------------
    // Menu types
    // ------------------------------------------------------------------------

    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(
            Registries.MENU, Applied_forbidden.MODID);

    public static final Supplier<MenuType<org.chatterjay.applied_forbidden.inventory.AutomatedForgeMenu>> AUTOMATED_FORGE_MENU = MENUS.register(
            "automated_forge",
            () -> IMenuTypeExtension.create(org.chatterjay.applied_forbidden.inventory.AutomatedForgeMenu::new));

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
                        output.accept(AUTOMATED_FORGE_ITEM_TIER_2.get());
                        output.accept(AUTOMATED_FORGE_ITEM_TIER_3.get());
                        output.accept(AUTOMATED_FORGE_ITEM_TIER_4.get());
                        output.accept(AUTOMATED_FORGE_ITEM_TIER_5.get());
                        output.accept(FORGE_CONTROLLER_ITEM.get());
                        // Normal items
                        output.accept(RITUAL_PLACER.get());
                        // Dev-only items (only visible in creative mode with cheats)
                        if (params.hasPermissions()) {
                            output.accept(DEBUG_FILL_ITEM.get());
                            output.accept(FORGE_CATALYST_PLACEHOLDER.get());
                            output.accept(FORGE_INFO_ITEM.get());
                        }
                    })
                    .build()
    );

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        MENUS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
