package org.chatterjay.applied_forbidden.integration.jade;

import org.chatterjay.applied_forbidden.block.AutomatedPedestalBlock;
import org.chatterjay.applied_forbidden.block.entity.AutomatedPedestalBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public class AutomatedPedestalComponentProvider implements IBlockComponentProvider {

    static final AutomatedPedestalComponentProvider INSTANCE = new AutomatedPedestalComponentProvider();

    @Override
    public ResourceLocation getUid() {
        return AppliedForbiddenJadePlugin.UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof AutomatedPedestalBlockEntity be)) return;

        CompoundTag data = accessor.getServerData();
        double power = data.contains("power") ? data.getDouble("power") : 0;
        double maxPower = be.getAEMaxPower();

        tooltip.add(Component.translatable("applied_forbidden.jade.power",
                String.format("%.0f", power), String.format("%.0f", maxPower)));

        boolean connected = accessor.getBlockState().getValue(AutomatedPedestalBlock.POWERED);
        tooltip.add(Component.translatable("applied_forbidden.jade.connected", connected ? "Yes" : "No"));

        var stack = be.getStack();
        if (!stack.isEmpty()) {
            tooltip.add(Component.translatable("applied_forbidden.jade.item", stack.getHoverName()));
        }
    }
}
