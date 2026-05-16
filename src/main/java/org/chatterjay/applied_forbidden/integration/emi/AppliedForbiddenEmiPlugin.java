package org.chatterjay.applied_forbidden.integration.emi;

import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.Ritual;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.CreateItemResult;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.TransmuteInputResult;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.UpgradeTierResult;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.chatterjay.applied_forbidden.ModRegistry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

@EmiEntrypoint
public class AppliedForbiddenEmiPlugin implements EmiPlugin {

    private static final Logger LOGGER = LoggerFactory.getLogger("AppliedForbiddenEmiPlugin");

    private static final ResourceLocation SMITHING_ID =
            ResourceLocation.parse("forbidden_arcanus:hephaestus_smithing");
    private static final ResourceLocation UPGRADING_ID =
            ResourceLocation.parse("forbidden_arcanus:hephaestus_forge_upgrading");

    public static final EmiRecipeCategory SMITHING_CATEGORY = new EmiRecipeCategory(
            SMITHING_ID, EmiStack.of(ModRegistry.AUTOMATED_FORGE.get()));
    public static final EmiRecipeCategory UPGRADING_CATEGORY = new EmiRecipeCategory(
            UPGRADING_ID, EmiStack.of(ModRegistry.AUTOMATED_FORGE_TIER_5.get()));

    private static final List<EmiStack> FORGE_WORKSTATIONS = List.of(
            EmiStack.of(ModRegistry.AUTOMATED_FORGE.get()),
            EmiStack.of(ModRegistry.AUTOMATED_FORGE_TIER_2.get()),
            EmiStack.of(ModRegistry.AUTOMATED_FORGE_TIER_3.get()),
            EmiStack.of(ModRegistry.AUTOMATED_FORGE_TIER_4.get()),
            EmiStack.of(ModRegistry.AUTOMATED_FORGE_TIER_5.get()),
            EmiStack.of(ModBlocks.HEPHAESTUS_FORGE_TIER_1.get()),
            EmiStack.of(ModBlocks.HEPHAESTUS_FORGE_TIER_2.get()),
            EmiStack.of(ModBlocks.HEPHAESTUS_FORGE_TIER_3.get()),
            EmiStack.of(ModBlocks.HEPHAESTUS_FORGE_TIER_4.get()),
            EmiStack.of(ModBlocks.HEPHAESTUS_FORGE_TIER_5.get())
    );

    @Override
    public void register(EmiRegistry registry) {
        // Register recipe categories
        registry.addCategory(SMITHING_CATEGORY);
        registry.addCategory(UPGRADING_CATEGORY);

        // Register all forge variants as workstations for both categories
        for (EmiStack forge : FORGE_WORKSTATIONS) {
            registry.addWorkstation(SMITHING_CATEGORY, forge);
            registry.addWorkstation(UPGRADING_CATEGORY, forge);
        }

        // Register EMI stacks for our items
        registry.addEmiStack(EmiStack.of(ModRegistry.AUTOMATED_PEDESTAL.get()));
        registry.addEmiStack(EmiStack.of(ModRegistry.AUTOMATED_FORGE.get()));
        registry.addEmiStack(EmiStack.of(ModRegistry.AUTOMATED_FORGE_TIER_2.get()));
        registry.addEmiStack(EmiStack.of(ModRegistry.AUTOMATED_FORGE_TIER_3.get()));
        registry.addEmiStack(EmiStack.of(ModRegistry.AUTOMATED_FORGE_TIER_4.get()));
        registry.addEmiStack(EmiStack.of(ModRegistry.AUTOMATED_FORGE_TIER_5.get()));
        registry.addEmiStack(EmiStack.of(ModRegistry.FORGE_CONTROLLER.get()));
        registry.addEmiStack(EmiStack.of(ModRegistry.FORGE_INFO_ITEM.get()));

        // Deferred: register FA forge rituals as EMI recipes
        registry.addDeferredRecipes(sink -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return;

            RegistryAccess access = mc.level.registryAccess();
            Registry<Ritual> ritualRegistry = access.registryOrThrow(FARegistries.RITUAL);

            int count = 0;
            for (Map.Entry<ResourceKey<Ritual>, Ritual> entry : ritualRegistry.entrySet()) {
                ResourceLocation ritualId = entry.getKey().location();
                Ritual ritual = entry.getValue();

                EmiRecipeCategory category;
                if (ritual.result() instanceof UpgradeTierResult) {
                    category = UPGRADING_CATEGORY;
                } else if (ritual.result() instanceof CreateItemResult
                        || ritual.result() instanceof TransmuteInputResult) {
                    category = SMITHING_CATEGORY;
                } else {
                    continue;
                }

                int tier = ritual.requirements().tier().tier();
                EmiStack forgeIcon = getForgeIconForTier(tier);
                sink.accept(new ForgeRitualEmiRecipe(category, ritualId, ritual, forgeIcon));
                count++;
            }

            LOGGER.info("Registered {} FA forge rituals in EMI (ritual registry size: {})", count, ritualRegistry.size());
        });
    }

    private static EmiStack getForgeIconForTier(int tier) {
        return switch (tier) {
            case 1 -> EmiStack.of(ModRegistry.AUTOMATED_FORGE.get());
            case 2 -> EmiStack.of(ModRegistry.AUTOMATED_FORGE_TIER_2.get());
            case 3 -> EmiStack.of(ModRegistry.AUTOMATED_FORGE_TIER_3.get());
            case 4 -> EmiStack.of(ModRegistry.AUTOMATED_FORGE_TIER_4.get());
            default -> EmiStack.of(ModRegistry.AUTOMATED_FORGE_TIER_5.get());
        };
    }
}
