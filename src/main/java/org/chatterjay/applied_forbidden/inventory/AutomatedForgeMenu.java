package org.chatterjay.applied_forbidden.inventory;

import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeLevel;
import com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.inventory.HephaestusForgeMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.chatterjay.applied_forbidden.ModRegistry;
import net.valhelsia.valhelsia_core.api.common.block.entity.MenuCreationContext;

/**
 * Server-side menu for AutomatedForgeBlock.
 * Overrides stillValid to accept AutomatedForgeBlock instead of FA's HephaestusForgeBlock.
 * Includes resource cache data sync (6 ints).
 */
public class AutomatedForgeMenu extends HephaestusForgeMenu {

    private static final int CACHE_DATA_SIZE = 6;

    private final ContainerLevelAccess access;
    private final ContainerData cacheData;

    // Network constructor — used by IMenuTypeExtension on the client
    public AutomatedForgeMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        super(id, inv, buf);
        this.access = ContainerLevelAccess.NULL;
        this.cacheData = new SimpleContainerData(CACHE_DATA_SIZE);
        addDataSlots(this.cacheData);
    }

    // Server constructor
    public AutomatedForgeMenu(int id, ItemStackHandler handler, ContainerData data,
                              MenuCreationContext<HephaestusForgeBlockEntity, IItemHandler> context,
                              HephaestusForgeLevel level,
                              ContainerData cacheData) {
        super(id, handler, data, context, level);
        this.access = context.levelAccess();
        this.cacheData = cacheData;
        addDataSlots(this.cacheData);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.access.evaluate(
                (l, p) -> {
                    BlockState state = l.getBlockState(p);
                    return (state.is(ModRegistry.AUTOMATED_FORGE.get())
                            || state.is(ModRegistry.AUTOMATED_FORGE_TIER_2.get())
                            || state.is(ModRegistry.AUTOMATED_FORGE_TIER_3.get())
                            || state.is(ModRegistry.AUTOMATED_FORGE_TIER_4.get())
                            || state.is(ModRegistry.AUTOMATED_FORGE_TIER_5.get()))
                            && player.canInteractWithBlock(p, 4.0);
                },
                true
        );
    }

    // ----- Cache data accessors (called by screen) -----

    public int getRegenCache(EssenceType type) {
        return cacheData.get(type.ordinal());
    }

    public int getRegenMaxCache() {
        return cacheData.get(4);
    }

    public int getRitualReturnTotal() {
        return cacheData.get(5);
    }
}
