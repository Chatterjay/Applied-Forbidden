package org.chatterjay.applied_forbidden.integration;

import appeng.items.tools.powered.WirelessTerminalItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosCapability;

/**
 * Optional integration with Curios (accessory slots). Only loaded when Curios is present.
 */
public class CuriosHelper {

    /**
     * Searches all curios/accessory slots for a wireless terminal.
     */
    public static ItemStack findWirelessTerminal(Player player) {
        var curios = player.getCapability(CuriosCapability.INVENTORY);
        if (curios == null) return ItemStack.EMPTY;

        var equipped = curios.getEquippedCurios();
        for (int i = 0; i < equipped.getSlots(); i++) {
            ItemStack stack = equipped.getStackInSlot(i);
            if (stack.getItem() instanceof WirelessTerminalItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
