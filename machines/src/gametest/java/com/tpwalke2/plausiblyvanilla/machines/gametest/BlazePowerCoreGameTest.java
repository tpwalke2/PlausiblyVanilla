package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.content.blazepower.BlazePowerItems;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

/** Server game test: the Blaze Power Core is registered and craftable from its default datapack recipe. */
public class BlazePowerCoreGameTest {
    private static final Identifier CORE = Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, BlazePowerItems.BLAZE_POWER_CORE_PATH);

    @GameTest
    public void coreCraftsFromDefaultRecipe(GameTestHelper helper) {
        Item core = BuiltInRegistries.ITEM.getValue(CORE);
        helper.assertFalse(core == Items.AIR, "core item registered");

        var recipes = helper.getLevel().recipeAccess();
        helper.assertTrue(recipes.byKey(ResourceKey.create(Registries.RECIPE, CORE)).isPresent(), "core recipe loaded from datapack");

        // Default: Blaze Rod center, Blaze Powder cardinals, Iron Nuggets corners.
        ItemStack n = new ItemStack(Items.IRON_NUGGET);
        ItemStack p = new ItemStack(Items.BLAZE_POWDER);
        ItemStack r = new ItemStack(Items.BLAZE_ROD);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(n, p, n, p, r, p, n, p, n));
        var match = recipes.getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel());
        helper.assertTrue(match.isPresent(), "grid matches a crafting recipe");
        ItemStack result = match.get().value().assemble(grid);
        helper.assertTrue(result.is(core) && result.getCount() == 1, "grid crafts one Blaze Power Core, got " + result);
        helper.succeed();
    }
}
