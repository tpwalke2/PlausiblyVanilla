package com.tpwalke2.plausiblyvanilla.machines.content.press;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.recipebook.PlaceRecipeHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;

/**
 * Recipe-book fill for the Item Press: copies a crafting recipe's pattern into the ghost grid, laid out
 * exactly as the vanilla crafting table lays it out. Nothing moves out of the player's inventory: ghosts
 * are copies, so a fill never consumes anything. Like vanilla's own fill it asks that the player holds
 * the ingredients, and it picks, for each ingredient, an item the player actually holds.
 * Special (dynamic) recipes never fill: their result depends on the ingredients, not on a pattern, and
 * vanilla keeps them out of the recipe book anyway.
 */
public final class RecipeFill {
    /** How a fill request ended. */
    public enum Outcome {
        /** The ghost grid now holds the recipe's pattern. */
        FILLED,
        /** The recipe is usable but the player lacks ingredients; the grid is untouched. */
        MISSING_ITEMS,
        /** Not a crafting-table recipe the press can run; the grid is untouched. */
        REJECTED
    }

    private RecipeFill() {}

    /** Fills {@code ghosts} with {@code recipe}'s pattern from items {@code inventory} holds; see {@link Outcome}. */
    public static Outcome fill(Recipe<?> recipe, Inventory inventory, GhostGrid ghosts) {
        if (!fillable(recipe)) {
            return Outcome.REJECTED;
        }
        StackedItemContents held = new StackedItemContents();
        inventory.fillStackedContents(held);
        List<Holder<Item>> chosen = new ArrayList<>();
        if (!held.canCraft(recipe, 1, chosen::add)) {
            return Outcome.MISSING_ITEMS;
        }
        List<ItemStack> cells = layout(recipe, chosen);
        for (int cell = 0; cell < GhostGrid.SIZE; cell++) {
            ghosts.setItem(cell, cells.get(cell));
        }
        return Outcome.FILLED;
    }

    /** A crafting-table recipe with a fixed pattern. */
    static boolean fillable(Recipe<?> recipe) {
        return recipe instanceof CraftingRecipe && !recipe.isSpecial() && !recipe.placementInfo().isImpossibleToPlace();
    }

    /** The nine ghost cells, row by row, for {@code chosen} (one item per ingredient, in ingredient order). */
    static List<ItemStack> layout(Recipe<?> recipe, List<Holder<Item>> chosen) {
        ItemStack[] cells = new ItemStack[GhostGrid.SIZE];
        Arrays.fill(cells, ItemStack.EMPTY);
        PlaceRecipeHelper.placeRecipe(GhostGrid.WIDTH, GhostGrid.HEIGHT, recipe, recipe.placementInfo().slotsToIngredientIndex(),
                (ingredientIndex, cell, x, y) -> {
                    if (ingredientIndex != PlacementInfo.EMPTY_SLOT) {
                        cells[cell] = new ItemStack(chosen.get(ingredientIndex));
                    }
                });
        return List.of(cells);
    }
}
