package org.chatterjay.applied_forbidden.integration.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import com.stal111.forbidden_arcanus.common.integration.ForbiddenArcanusJEIPlugin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.chatterjay.applied_forbidden.Applied_forbidden;
import org.chatterjay.applied_forbidden.ModRegistry;

@JeiPlugin
public class AppliedForbiddenJEIPlugin implements IModPlugin {

    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(
            Applied_forbidden.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(
                new ItemStack(ModRegistry.AUTOMATED_FORGE.get()),
                ForbiddenArcanusJEIPlugin.HEPHAESTUS_SMITHING,
                ForbiddenArcanusJEIPlugin.HEPHAESTUS_FORGE_UPGRADING
        );
    }
}
