package org.chatterjay.applied_forbidden.inventory;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.chatterjay.applied_forbidden.ModRegistry;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeLevel;
import com.stal111.forbidden_arcanus.common.inventory.HephaestusForgeMenu;
import net.valhelsia.valhelsia_core.api.common.block.entity.MenuCreationContext;

/**
 * Server-side menu for AutomatedForgeBlock.
 * Overrides stillValid to accept AutomatedForgeBlock instead of FA's HephaestusForgeBlock.
 */
public class AutomatedForgeMenu extends HephaestusForgeMenu {

    private final ContainerLevelAccess access;

    public AutomatedForgeMenu(int id, ItemStackHandler handler, ContainerData data,
                              MenuCreationContext<HephaestusForgeBlockEntity, IItemHandler> context,
                              HephaestusForgeLevel level) {
        super(id, handler, data, context, level);
        this.access = context.levelAccess();
    }

    @Override
    public boolean stillValid(Player player) {
        return this.access.evaluate(
                (l, p) -> {
                    BlockState state = l.getBlockState(p);
                    return state.is(ModRegistry.AUTOMATED_FORGE.get())
                            && player.canInteractWithBlock(p, 4.0);
                },
                true
        );
    }
}
