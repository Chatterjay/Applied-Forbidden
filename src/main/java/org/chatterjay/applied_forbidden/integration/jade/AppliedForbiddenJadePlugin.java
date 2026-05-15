package org.chatterjay.applied_forbidden.integration.jade;

import org.chatterjay.applied_forbidden.Applied_forbidden;
import org.chatterjay.applied_forbidden.block.AutomatedPedestalBlock;
import org.chatterjay.applied_forbidden.block.entity.AutomatedPedestalBlockEntity;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin(Applied_forbidden.MODID)
public class AppliedForbiddenJadePlugin implements IWailaPlugin {

    public static final ResourceLocation UID = ResourceLocation.parse("applied_forbidden:automated_pedestal_info");

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(
                AutomatedPedestalPowerProvider.INSTANCE,
                AutomatedPedestalBlockEntity.class
        );
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(
                AutomatedPedestalComponentProvider.INSTANCE,
                AutomatedPedestalBlock.class
        );
    }
}
