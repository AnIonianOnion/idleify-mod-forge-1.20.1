package com.anionianonion.idleify.datagen;

import com.anionianonion.idleify.block.ModBlocks;
import com.anionianonion.idleify.item.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;

import java.util.function.Consumer;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {

    public ModRecipeProvider(PackOutput pOutput) {
        super(pOutput);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> pWriter) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.REPLICATION_DEVICE.get())
                .pattern("CCC")
                .pattern("bSS")
                .pattern("BCC")
                .define('C', Items.BLACKSTONE)
                .define('b', Items.STONE_BUTTON)
                .define('B', Items.BLAST_FURNACE)
                .define('S', Items.CHEST)

                .unlockedBy(getHasName(Items.CHEST), has(Items.CHEST))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.REPLICATION_WRENCH.get())
                .pattern("p")
                .pattern("R")
                .define('R', Items.END_ROD)
                .define('p', Items.ENDER_PEARL)

                .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                .save(pWriter);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.EXTRAPOLATOR_MODULE.get())
                .pattern("  E")
                .pattern(" C ")
                .pattern("A  ")
                .define('A', Items.ARROW)
                .define('C', Items.CLOCK)
                .define('E', Items.ENDER_PEARL)

                .unlockedBy(getHasName(Items.ARROW), has(Items.ARROW))
                .save(pWriter);
    }
}
