package com.tpwalke2.plausiblyvanilla.familytest;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.tpwalke2.plausiblyvanilla.machines.content.grinder.GrindingRecipe;
import com.tpwalke2.plausiblyvanilla.machines.core.grinding.LootOutputs;
import com.tpwalke2.plausiblyvanilla.machines.core.grinding.NoLoop;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

/**
 * The recipes mods ship, as edges for the no-loop check. Brewing recipes are left out: every potion shares the
 * item id {@code minecraft:potion}, so each would look like a loop.
 */
final class ShippedRecipes {
    private ShippedRecipes() {}

    /** One edge per recipe in the given namespaces, brewing aside. Fails on a recipe whose items it cannot read. */
    static List<NoLoop.Edge> edges(ServerLevel level, Collection<String> namespaces) {
        ContextMap context = SlotDisplayContext.fromLevel(level);
        List<NoLoop.Edge> edges = new ArrayList<>();
        for (RecipeHolder<?> holder : level.recipeAccess().getRecipes()) {
            Identifier id = holder.id().identifier();
            Recipe<?> recipe = holder.value();
            if (!namespaces.contains(id.getNamespace()) || recipe.getType() == RecipeType.BREWING) {
                continue;
            }
            NoLoop.Edge edge = recipe instanceof GrindingRecipe grinding
                    ? new NoLoop.Edge(id.toString(), ids(grinding.ingredient()), lootOutputs(level, grinding.lootTable().identifier().toString()))
                    : new NoLoop.Edge(id.toString(), ingredients(recipe), results(recipe, context));
            if (edge.inputs().isEmpty() || edge.outputs().isEmpty()) {
                throw new IllegalStateException("Cannot read the items of recipe " + id + "; teach this check its type");
            }
            edges.add(edge);
        }
        return edges;
    }

    private static Set<String> ingredients(Recipe<?> recipe) {
        return recipe.placementInfo().ingredients().stream().flatMap(ingredient -> ids(ingredient).stream()).collect(Collectors.toSet());
    }

    private static Set<String> results(Recipe<?> recipe, ContextMap context) {
        return recipe.display().stream()
                .flatMap(display -> display.result().resolveForStacks(context).stream())
                .map(stack -> id(stack.typeHolder()))
                .collect(Collectors.toSet());
    }

    private static Set<String> ids(Ingredient ingredient) {
        return ingredient.items().map(ShippedRecipes::id).collect(Collectors.toSet());
    }

    private static String id(Holder<Item> item) {
        return BuiltInRegistries.ITEM.getKey(item.value()).toString();
    }

    private static Set<String> lootOutputs(ServerLevel level, String table) {
        return LootOutputs.items(lootTable(level, table).orElseThrow(), id -> lootTable(level, id), tag -> tagMembers(level, tag));
    }

    private static Optional<JsonElement> lootTable(ServerLevel level, String table) {
        Identifier file = Identifier.parse(table).withPath(path -> "loot_table/" + path + ".json");
        return level.getServer().getResourceManager().getResource(file).map(resource -> {
            try (BufferedReader reader = resource.openAsReader()) {
                return JsonParser.parseReader(reader);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    private static Set<String> tagMembers(ServerLevel level, String tag) {
        Set<String> members = new HashSet<>();
        level.registryAccess().lookupOrThrow(Registries.ITEM)
                .getOrThrow(TagKey.<Item>create(Registries.ITEM, Identifier.parse(tag)))
                .forEach(item -> members.add(id(item)));
        return members;
    }
}
