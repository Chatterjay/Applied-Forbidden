package org.chatterjay.applied_forbidden.data.recipe;

import org.chatterjay.applied_forbidden.Applied_forbidden;
import org.chatterjay.applied_forbidden.ModRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    private static Item item(String id) {
        var item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        return item == null ? Items.AIR : item;
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        // --------------------------------------------------------------------
        // Automated Pedestal
        // --------------------------------------------------------------------
        var darkstonePedestal = item("forbidden_arcanus:darkstone_pedestal");
        var meInterface = item("ae2:interface");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModRegistry.AUTOMATED_PEDESTAL_ITEM.get())
                .pattern("Q")
                .pattern("I")
                .pattern("P")
                .define('Q', Items.QUARTZ)
                .define('I', meInterface)
                .define('P', darkstonePedestal)
                .unlockedBy("has_darkstone_pedestal", has(darkstonePedestal))
                .unlockedBy("has_interface", has(meInterface))
                .save(output);

        // Shapeless variant — simpler but more expensive
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModRegistry.AUTOMATED_PEDESTAL_ITEM.get())
                .requires(darkstonePedestal)
                .requires(meInterface)
                .requires(Items.QUARTZ)
                .unlockedBy("has_darkstone_pedestal", has(darkstonePedestal))
                .save(output, ResourceLocation.fromNamespaceAndPath(
                        Applied_forbidden.MODID, "automated_pedestal_shapeless"));

        // --------------------------------------------------------------------
        // Automated Forge (upgrade recipe)
        // --------------------------------------------------------------------
        var hephaestusForgeT1 = item("forbidden_arcanus:hephaestus_forge_tier_1");
        var meController = item("ae2:controller");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModRegistry.AUTOMATED_FORGE_ITEM.get())
                .pattern("C")
                .pattern("P")
                .pattern("F")
                .define('C', meController)
                .define('P', ModRegistry.AUTOMATED_PEDESTAL_ITEM.get())
                .define('F', hephaestusForgeT1)
                .unlockedBy("has_forge", has(hephaestusForgeT1))
                .unlockedBy("has_automated_pedestal", has(ModRegistry.AUTOMATED_PEDESTAL_ITEM.get()))
                .save(output);

        // Shapeless variant
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModRegistry.AUTOMATED_FORGE_ITEM.get())
                .requires(hephaestusForgeT1)
                .requires(ModRegistry.AUTOMATED_PEDESTAL_ITEM.get())
                .requires(meController)
                .unlockedBy("has_forge", has(hephaestusForgeT1))
                .save(output, ResourceLocation.fromNamespaceAndPath(
                        Applied_forbidden.MODID, "automated_forge_shapeless"));

        // --------------------------------------------------------------------
        // Forge Controller (attachment recipe)
        // --------------------------------------------------------------------
        var fluixGlassCable = item("ae2:fluix_glass_cable");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModRegistry.FORGE_CONTROLLER_ITEM.get())
                .pattern("I")
                .pattern("G")
                .pattern("E")
                .define('I', meInterface)
                .define('G', fluixGlassCable)
                .define('E', Items.ENDER_PEARL)
                .unlockedBy("has_interface", has(meInterface))
                .unlockedBy("has_cable", has(fluixGlassCable))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModRegistry.FORGE_CONTROLLER_ITEM.get())
                .requires(meInterface)
                .requires(fluixGlassCable)
                .requires(Items.ENDER_PEARL)
                .unlockedBy("has_interface", has(meInterface))
                .save(output, ResourceLocation.fromNamespaceAndPath(
                        Applied_forbidden.MODID, "forge_controller_shapeless"));

        // --------------------------------------------------------------------
        // TODO: Hephaestus Forge ritual recipes
        // Integrate with FA's ritual system to allow crafting these items
        // inside the Automated Forge as an alternative to the workbench recipes.
        // --------------------------------------------------------------------
    }
}
