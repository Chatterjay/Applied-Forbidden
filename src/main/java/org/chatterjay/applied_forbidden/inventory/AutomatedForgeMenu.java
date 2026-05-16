package org.chatterjay.applied_forbidden.inventory;

import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeLevel;
import com.stal111.forbidden_arcanus.common.inventory.HephaestusForgeMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.chatterjay.applied_forbidden.ModRegistry;
import net.valhelsia.valhelsia_core.api.common.block.entity.MenuCreationContext;

/**
 * Server-side menu for AutomatedForgeBlock.
 * Overrides stillValid to accept AutomatedForgeBlock instead of FA's HephaestusForgeBlock.
 */
public class AutomatedForgeMenu extends HephaestusForgeMenu {

    private final ContainerLevelAccess access;
    private final BlockPos pos;

    // Network constructor — used by IMenuTypeExtension on the client
    public AutomatedForgeMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        super(id, inv, buf);
        // FA's network constructor doesn't read the buffer, so read the block pos here
        this.pos = buf.readBlockPos();
        this.access = ContainerLevelAccess.NULL;
    }

    // Server constructor
    public AutomatedForgeMenu(int id, ItemStackHandler handler, ContainerData data,
                              MenuCreationContext<HephaestusForgeBlockEntity, IItemHandler> context,
                              HephaestusForgeLevel level) {
        super(id, handler, data, context, level);
        this.access = context.levelAccess();
        this.pos = context.levelAccess().evaluate((l, p) -> p).orElse(BlockPos.ZERO);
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

    public BlockPos getBlockPos() {
        return pos;
    }
}
