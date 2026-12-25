package com.tpwalke2.plausiblyvanilla.blocks.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;

/** Crafts on a crafting grid with the server's recipes. */
final class Crafting {
    private Crafting() {}

    static void assertCrafts(GameTestHelper helper, CraftingInput grid, ItemLike result, int count) {
        var match = helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel());
        helper.assertTrue(match.isPresent(), grid.width() + "x" + grid.height() + " grid of " + grid.items() + " matches a recipe");
        ItemStack crafted = match.get().value().assemble(grid);
        helper.assertTrue(crafted.is(result.asItem()) && crafted.getCount() == count, "crafts " + count + " " + result + ", got " + crafted);
    }
}
