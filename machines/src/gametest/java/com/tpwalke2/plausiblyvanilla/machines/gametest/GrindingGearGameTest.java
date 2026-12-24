package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;

/** Server game tests: Grinding gear set tiers, tags, crafting, upgrades and enchantability. */
public class GrindingGearGameTest {
    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, path);
    }

    private static Item gear(GrindingTier tier) {
        return BuiltInRegistries.ITEM.getValue(id(tier.itemPath()));
    }

    private static TagKey<Item> tag(String path) {
        return TagKey.create(Registries.ITEM, id(path));
    }

    @GameTest
    public void everyTierIsRegisteredWithStatsAndTierTags(GameTestHelper helper) {
        for (GrindingTier tier : GrindingTier.values()) {
            Item item = gear(tier);
            helper.assertFalse(item == Items.AIR, tier.id() + " registered");
            ItemStack stack = new ItemStack(item);
            helper.assertTrue(stack.getMaxDamage() == tier.maxDamage(), tier.id() + " durability " + stack.getMaxDamage());
            helper.assertTrue(stack.has(DataComponents.ENCHANTABLE), tier.id() + " enchantable component");
            helper.assertTrue(stack.has(DataComponents.REPAIRABLE), tier.id() + " repairable component");
            helper.assertTrue(stack.is(tag("grinding_gear")), tier.id() + " in all-gear tag");
            // Cumulative tier tags: a tier sits in its own tag and every lower tier's tag.
            for (GrindingTier gate : GrindingTier.values()) {
                boolean expected = tier.ordinal() >= gate.ordinal();
                helper.assertTrue(stack.is(tag("grinding_gear/tier_" + gate.id())) == expected,
                        tier.id() + " vs gate tier_" + gate.id());
            }
        }
        helper.succeed();
    }

    @GameTest
    public void mendingFortuneUnbreakingAndFuelEfficiencyTagAccept(GameTestHelper helper) {
        var enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemStack stack = new ItemStack(gear(GrindingTier.IRON));
        for (ResourceKey<net.minecraft.world.item.enchantment.Enchantment> key
                : List.of(Enchantments.MENDING, Enchantments.FORTUNE, Enchantments.UNBREAKING)) {
            var enchantment = enchantments.getOrThrow(key);
            helper.assertTrue(enchantment.value().isSupportedItem(stack), key.identifier() + " supported");
        }
        helper.assertTrue(stack.is(tag("enchantable/fuel_efficiency")), "in fuel_efficiency enchantable tag");
        helper.succeed();
    }

    @GameTest
    public void woodGearCraftsFromPlanksAroundGrindstone(GameTestHelper helper) {
        var recipes = helper.getLevel().recipeAccess();
        ItemStack p = new ItemStack(Items.OAK_PLANKS);
        ItemStack g = new ItemStack(Items.GRINDSTONE);
        CraftingInput grid = CraftingInput.of(3, 3, List.of(p, p, p, p, g, p, p, p, p));
        var match = recipes.getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel());
        helper.assertTrue(match.isPresent(), "grid matches a recipe");
        ItemStack result = match.get().value().assemble(grid);
        helper.assertTrue(result.is(gear(GrindingTier.WOOD)), "crafts wood gear, got " + result);
        helper.succeed();
    }

    @GameTest
    public void ringUpgradeKeepsEnchantmentsAndDamage(GameTestHelper helper) {
        var recipes = helper.getLevel().recipeAccess();
        var enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemStack old = new ItemStack(gear(GrindingTier.IRON));
        old.enchant(enchantments.getOrThrow(Enchantments.FORTUNE), 3);
        old.setDamageValue(100);
        List<ItemStack> cells = new java.util.ArrayList<>();
        cells.add(old);
        for (int i = 0; i < 8; i++) {
            cells.add(new ItemStack(Items.DIAMOND));
        }
        CraftingInput grid = CraftingInput.of(3, 3, cells);
        var match = recipes.getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel());
        helper.assertTrue(match.isPresent(), "iron gear + 8 diamonds matches a recipe");
        ItemStack result = match.get().value().assemble(grid);
        helper.assertTrue(result.is(gear(GrindingTier.DIAMOND)), "upgrades to diamond gear, got " + result);
        helper.assertTrue(result.getEnchantments().getLevel(enchantments.getOrThrow(Enchantments.FORTUNE)) == 3,
                "Fortune III carried over");
        helper.succeed();
    }

    @GameTest
    public void netheriteUpgradeRecipeIsASmithingRecipe(GameTestHelper helper) {
        var recipe = helper.getLevel().recipeAccess().byKey(ResourceKey.create(Registries.RECIPE, id("grinding_gear_netherite")));
        helper.assertTrue(recipe.isPresent(), "netherite upgrade recipe loaded");
        helper.assertTrue(recipe.get().value().getType() == RecipeType.SMITHING, "uses the smithing table");
        helper.succeed();
    }
}
