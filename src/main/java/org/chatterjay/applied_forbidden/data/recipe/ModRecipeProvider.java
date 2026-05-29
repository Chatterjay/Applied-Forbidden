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

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModRegistry.AUTOMATED_PEDESTAL_ITEM.get())
                .requires(darkstonePedestal)
                .requires(meInterface)
                .requires(Items.QUARTZ)
                .unlockedBy("has_darkstone_pedestal", has(darkstonePedestal))
                .save(output, ResourceLocation.fromNamespaceAndPath(
                        Applied_forbidden.MODID, "automated_pedestal_shapeless"));

        // --------------------------------------------------------------------
        // Automated Forge (base — FA tier 1 → Automated tier 1)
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

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModRegistry.AUTOMATED_FORGE_ITEM.get())
                .requires(hephaestusForgeT1)
                .requires(ModRegistry.AUTOMATED_PEDESTAL_ITEM.get())
                .requires(meController)
                .unlockedBy("has_forge", has(hephaestusForgeT1))
                .save(output, ResourceLocation.fromNamespaceAndPath(
                        Applied_forbidden.MODID, "automated_forge_shapeless"));

        // NOTE: Tier upgrades (T1→T2→T3→T4→T5) are not crafting-table recipes.
        // They are performed in-world via a ritual at the automated forge.
        // See AutomatedForgeBlockEntity.handleUpgradeRitual().

        // --------------------------------------------------------------------
        // Crafting table recipes for forge tiers 2-5
        // Each requires the previous tier forge + FA items + AE2 components
        // --------------------------------------------------------------------
        var darkMatter = item("forbidden_arcanus:dark_matter");
        var enchantedSoul = item("forbidden_arcanus:enchanted_soul");
        var aquaticDragonScale = item("forbidden_arcanus:aquatic_dragon_scale");

        var meImportBus = item("ae2:import_bus");
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModRegistry.AUTOMATED_FORGE_TIER_2.get())
                .pattern("DDD")
                .pattern("DFD")
                .pattern("DID")
                .define('D', darkMatter)
                .define('F', ModRegistry.AUTOMATED_FORGE.get())
                .define('I', meImportBus)
                .unlockedBy("has_forge_t1", has(ModRegistry.AUTOMATED_FORGE.get()))
                .unlockedBy("has_dark_matter", has(darkMatter))
                .save(output);

        var meAssembler = item("ae2:molecular_assembler");
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModRegistry.AUTOMATED_FORGE_TIER_3.get())
                .pattern("ESE")
                .pattern("SFS")
                .pattern("SMS")
                .define('E', enchantedSoul)
                .define('S', darkstonePedestal)
                .define('F', ModRegistry.AUTOMATED_FORGE_TIER_2.get())
                .define('M', meAssembler)
                .unlockedBy("has_forge_t2", has(ModRegistry.AUTOMATED_FORGE_TIER_2.get()))
                .unlockedBy("has_enchanted_soul", has(enchantedSoul))
                .save(output);

        var mePatternProvider = item("ae2:pattern_provider");
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModRegistry.AUTOMATED_FORGE_TIER_4.get())
                .pattern("ADA")
                .pattern("DFD")
                .pattern("DCD")
                .define('A', aquaticDragonScale)
                .define('D', darkMatter)
                .define('F', ModRegistry.AUTOMATED_FORGE_TIER_3.get())
                .define('C', mePatternProvider)
                .unlockedBy("has_forge_t3", has(ModRegistry.AUTOMATED_FORGE_TIER_3.get()))
                .unlockedBy("has_dragon_scale", has(aquaticDragonScale))
                .save(output);

        var arcaneCrystal = item("forbidden_arcanus:arcane_crystal");
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModRegistry.AUTOMATED_FORGE_TIER_5.get())
                .pattern("SAS")
                .pattern("EFE")
                .pattern("SCS")
                .define('S', enchantedSoul)
                .define('A', arcaneCrystal)
                .define('E', darkstonePedestal)
                .define('F', ModRegistry.AUTOMATED_FORGE_TIER_4.get())
                .define('C', meController)
                .unlockedBy("has_forge_t4", has(ModRegistry.AUTOMATED_FORGE_TIER_4.get()))
                .unlockedBy("has_arcane_crystal", has(arcaneCrystal))
                .save(output);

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
        // Ritual Placer (Blueprint Construction Stick)
        // --------------------------------------------------------------------
        var certusQuartz = item("ae2:certus_quartz_crystal");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModRegistry.RITUAL_PLACER.get())
                .pattern("Q")
                .pattern("S")
                .pattern("P")
                .define('Q', certusQuartz)
                .define('S', Items.STICK)
                .define('P', Items.PAPER)
                .unlockedBy("has_quartz", has(certusQuartz))
                .unlockedBy("has_paper", has(Items.PAPER))
                .save(output);
    }
}
