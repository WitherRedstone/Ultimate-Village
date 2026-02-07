package com.chinaex123.ultimate_village.dataGen;

import com.chinaex123.ultimate_village.register.ModItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModRecipesProvider extends RecipeProvider implements IConditionBuilder {
    public ModRecipesProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }
    protected void buildRecipes(@NotNull RecipeOutput recipeOutput) {

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItem.TRAIL_SEEKING.get())
                .pattern("BEB")
                .pattern("CAD")
                .pattern("BFB")
                .define('A', Items.HEART_OF_THE_SEA)
                .define('B', Tags.Items.INGOTS_NETHERITE)
                .define('C', Tags.Items.GEMS_QUARTZ)
                .define('D', Tags.Items.GEMS_AMETHYST)
                .define('E', Items.HONEYCOMB)
                .define('F', Items.ECHO_SHARD)
                .unlockedBy("has_hear_of_the_sea_trail_seeking", has(Items.HEART_OF_THE_SEA))
                .save(recipeOutput);

    }
}
