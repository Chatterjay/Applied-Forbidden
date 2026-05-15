package org.chatterjay.applied_forbidden.integration.jade;

import org.chatterjay.applied_forbidden.block.entity.AutomatedPedestalBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.BlockAccessor;

public class AutomatedPedestalPowerProvider implements IServerDataProvider<BlockAccessor> {

    static final AutomatedPedestalPowerProvider INSTANCE = new AutomatedPedestalPowerProvider();

    @Override
    public ResourceLocation getUid() {
        return AppliedForbiddenJadePlugin.UID;
    }

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof AutomatedPedestalBlockEntity be) {
            tag.putDouble("power", be.getAECurrentPower());
        }
    }
}
