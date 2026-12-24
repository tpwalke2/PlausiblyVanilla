package com.tpwalke2.plausiblyvanilla.machines.content.press;

import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import com.tpwalke2.plausiblyvanilla.machines.core.press.PlatenTierRule;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

/**
 * What the ghost grid crafts: the crafting-table recipe it matches, its fixed result and remainders, and
 * the Printing Platen tier it asks for. Special (dynamic) recipes are excluded by default: firework, map,
 * dye, shield and repair results depend on the actual ingredients, not on a pattern. A datapack opts a
 * special recipe back in by listing its result item in {@code #plausiblyvanilla_machines:item_press/allow_special}.
 */
public record PressCraft(RecipeHolder<CraftingRecipe> recipe, CraftingInput input, ItemStack result, List<ItemStack> remainders,
                         GrindingTier requiredTier) {
    public static final TagKey<Item> ALLOW_SPECIAL = TagKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "item_press/allow_special"));

    /** The craft {@code ghosts} spell out, or empty when the grid is empty or matches no usable recipe. */
    public static Optional<PressCraft> resolve(RecipeManager.CachedCheck<CraftingInput, CraftingRecipe> check, ServerLevel level, GhostGrid ghosts) {
        CraftingInput input = CraftingInput.ofPositioned(GhostGrid.WIDTH, GhostGrid.WIDTH, ghosts.getItems()).input();
        if (input.isEmpty()) {
            return Optional.empty();
        }
        return check.getRecipeFor(input, level).flatMap(holder -> {
            ItemStack result = holder.value().assemble(input);
            boolean usable = !result.isEmpty() && (!holder.value().isSpecial() || result.is(ALLOW_SPECIAL));
            return usable ? Optional.of(of(holder, input, result)) : Optional.empty();
        });
    }

    private static PressCraft of(RecipeHolder<CraftingRecipe> holder, CraftingInput input, ItemStack result) {
        List<GrindingTier> ingredientTiers = input.items().stream()
                .filter(stack -> !stack.isEmpty())
                .map(PrintingPlaten::ingredientTier)
                .toList();
        List<ItemStack> remainders = new ArrayList<>();
        for (ItemStack remainder : holder.value().getRemainingItems(input)) {
            if (!remainder.isEmpty()) {
                remainders.add(remainder);
            }
        }
        return new PressCraft(holder, input, result, remainders, PlatenTierRule.required(ingredientTiers, input.width(), input.height()));
    }

    /** Result then remainders: everything one craft puts in the output slots. Fresh copies each call. */
    public List<ItemStack> products() {
        List<ItemStack> products = new ArrayList<>();
        products.add(result.copy());
        remainders.forEach(remainder -> products.add(remainder.copy()));
        return products;
    }
}
