package com.tpwalke2.plausiblyvanilla.blocks.datagen;

import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassShape;
import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassTable;
import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassType;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;

/** Crafting recipes from vanilla's own builders, so each shape keeps its vanilla ratio. Each unlocks on its ingredient. */
final class GlassRecipes extends FabricRecipeProvider {
    GlassRecipes(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        return new RecipeProvider(recipes, advancements) {
            @Override
            public void buildRecipes() {
                GlassTable.TYPES.forEach(this::shapes);
            }

            private void shapes(GlassType type) {
                Block glass = type.vanilla();
                Block bricks = type.block(GlassShape.BRICKS);
                Block slab = type.block(GlassShape.SLAB);
                slab(RecipeCategory.BUILDING_BLOCKS, slab, glass);
                slab(RecipeCategory.BUILDING_BLOCKS, type.block(GlassShape.BRICK_SLAB), bricks);
                save(stairBuilder(type.block(GlassShape.STAIRS), Ingredient.of(glass)), glass);
                save(stairBuilder(type.block(GlassShape.BRICK_STAIRS), Ingredient.of(bricks)), bricks);
                save(bricksBuilder(RecipeCategory.BUILDING_BLOCKS, bricks, Ingredient.of(glass)), glass);
                save(chiseledBuilder(RecipeCategory.BUILDING_BLOCKS, type.block(GlassShape.CHISELED), Ingredient.of(slab)), slab);
            }

            private void save(RecipeBuilder recipe, Block ingredient) {
                recipe.unlockedBy(getHasName(ingredient), has(ingredient)).save(output);
            }
        };
    }
}
