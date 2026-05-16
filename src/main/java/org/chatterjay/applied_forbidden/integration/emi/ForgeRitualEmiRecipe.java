package org.chatterjay.applied_forbidden.integration.emi;

import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.Ritual;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.RitualInput;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.UpgradeTierResult;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ForgeRitualEmiRecipe extends BasicEmiRecipe {

    private final Ritual ritual;
    private final int tier;
    private final EmiStack forgeIcon;
    private final boolean isUpgrade;

    public ForgeRitualEmiRecipe(EmiRecipeCategory category, ResourceLocation id,
                                Ritual ritual, EmiStack forgeIcon) {
        super(category, id, 136, computeHeight(ritual));
        this.ritual = ritual;
        this.tier = ritual.requirements().tier().tier();
        this.forgeIcon = forgeIcon;
        this.isUpgrade = ritual.result() instanceof UpgradeTierResult;

        // Build inputs: main ingredient FIRST (slot 0), then pedestal items.
        // Using specific items (not tags) so AE2's EmiStackHelper can convert
        // them to GenericStack for pattern encoding.
        List<EmiIngredient> inputs = new ArrayList<>();
        ItemStack[] mainItems = ritual.mainIngredient().getItems();
        if (mainItems.length > 0) {
            inputs.add(EmiStack.of(mainItems[0].copyWithCount(1)));
        }
        for (RitualInput input : ritual.inputs()) {
            ItemStack[] items = input.ingredient().getItems();
            if (items.length > 0) {
                inputs.add(EmiStack.of(items[0].copyWithCount(input.amount())));
            }
        }
        this.inputs = List.copyOf(inputs);

        // Build outputs — upgrade recipes have no output item
        if (!isUpgrade) {
            ItemStack resultStack = ritual.result().getResultItem(ItemStack.EMPTY);
            this.outputs = resultStack.isEmpty() ? List.of() : List.of(EmiStack.of(resultStack));
        }
    }

    private static int computeHeight(Ritual ritual) {
        int slotCount = ritual.inputs().size();
        int gridRows = Math.min((slotCount + 3) / 4, 2);
        // Room for: main row (18px) + gap (4px) + pedestal grid + padding
        return Math.max(60, 22 + gridRows * 18 + 4);
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int slotCount = ritual.inputs().size();
        int gridRows = Math.min((slotCount + 3) / 4, 2);

        // Main ingredient — row 0, first position
        widgets.addSlot(EmiIngredient.of(ritual.mainIngredient()), 1, 1);

        // Arrow on the main row
        widgets.addTexture(EmiTexture.EMPTY_ARROW, 19, 4);

        // Output — upgrade recipes don't show an output slot
        if (!isUpgrade) {
            ItemStack result = ritual.result().getResultItem(ItemStack.EMPTY);
            if (!result.isEmpty()) {
                widgets.addSlot(EmiStack.of(result), 41, 2)
                        .large(true)
                        .recipeContext(this);
            }
        }

        // Pedestal inputs — row 1 (and row 2 if needed)
        int pedestalY = 25;
        for (int i = 0; i < slotCount && i < 8; i++) {
            RitualInput ri = ritual.inputs().get(i);
            widgets.addSlot(
                    EmiIngredient.of(ri.ingredient(), ri.amount()),
                    1 + (i % 4) * 18, pedestalY + (i / 4) * 18);
        }

        // Forge tier workstation slot
        widgets.addSlot(forgeIcon, 116, 1)
                .drawBack(false)
                .catalyst(true);
    }
}
