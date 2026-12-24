package com.tpwalke2.plausiblyvanilla.machines.content.grinder;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.grinding.LootOutputs;
import com.tpwalke2.plausiblyvanilla.machines.core.grinding.NoLoop;
import java.io.BufferedReader;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import org.slf4j.Logger;

/**
 * The grinding recipes the Ore Grinder may run. Built once per data reload from every
 * {@link GrindingRecipe} the server knows, then filtered: a recipe whose loot table is missing is
 * dropped with an error, and so is any recipe on a loop (its output can feed back into its own input,
 * directly or through other recipes; see {@link NoLoop}). Nothing here throws on bad datapack content.
 */
public final class GrindingRecipes {
    private static final Logger LOG = ModInfo.logger(ModInfo.LOG_GRINDING);
    private static final String LOOT_DIR = "loot_table/";
    private static final String JSON = ".json";

    /** A usable recipe, the item ids its loot table can produce, and its id for logs. */
    public record Entry(String id, GrindingRecipe recipe, Set<String> outputs) {}

    private record Book(WeakReference<Object> recipeManager, WeakReference<Object> lootRegistries, List<Entry> entries) {}

    private static volatile Book cached;

    private GrindingRecipes() {}

    /**
     * The recipe to run for {@code input} with {@code gear}: of those whose ingredient matches and whose
     * minimum tier the gear meets, the one asking for the highest tier. Empty when none applies.
     */
    public static Optional<Entry> find(ServerLevel level, ItemStack input, ItemStack gear) {
        if (input.isEmpty() || gear.isEmpty()) {
            return Optional.empty();
        }
        SingleRecipeInput recipeInput = new SingleRecipeInput(input);
        Entry best = null;
        for (Entry entry : book(level).entries()) {
            boolean better = best == null || entry.recipe().minTier().ordinal() > best.recipe().minTier().ordinal();
            if (better && entry.recipe().matches(recipeInput, level) && GrindingGear.meets(gear, entry.recipe().minTier())) {
                best = entry;
            }
        }
        return Optional.ofNullable(best);
    }

    /** Whether any usable recipe takes {@code stack}, whatever gear it needs. For hopper and slot checks. */
    public static boolean isIngredient(ServerLevel level, ItemStack stack) {
        SingleRecipeInput recipeInput = new SingleRecipeInput(stack);
        return book(level).entries().stream().anyMatch(entry -> entry.recipe().matches(recipeInput, level));
    }

    /** Forces the next lookup to rebuild from current data; used when a roll finds data the index trusted gone. */
    public static void invalidate() {
        cached = null;
    }

    private static Book book(ServerLevel level) {
        MinecraftServer server = level.getServer();
        RecipeManager recipes = level.recipeAccess();
        Object lootRegistries = server.reloadableRegistries();
        Book book = cached;
        if (book == null || book.recipeManager().get() != recipes || book.lootRegistries().get() != lootRegistries) {
            book = new Book(new WeakReference<>(recipes), new WeakReference<>(lootRegistries), build(level, recipes));
            cached = book;
        }
        return book;
    }

    private static List<Entry> build(ServerLevel level, RecipeManager recipes) {
        MinecraftServer server = level.getServer();
        List<Entry> candidates = new ArrayList<>();
        List<NoLoop.Edge> edges = new ArrayList<>();
        for (RecipeHolder<?> holder : recipes.getRecipes()) {
            if (!(holder.value() instanceof GrindingRecipe recipe)) {
                continue;
            }
            String id = holder.id().identifier().toString();
            boolean tableExists = server.reloadableRegistries().lookup().lookup(Registries.LOOT_TABLE)
                    .flatMap(loot -> loot.get(recipe.lootTable())).isPresent();
            if (!tableExists) {
                LOG.error("Grinding recipe {} is disabled: loot table {} does not exist", id, recipe.lootTable().identifier());
                continue;
            }
            Optional<Set<String>> outputs = outputsOf(level, recipe.lootTable());
            if (outputs.isEmpty()) {
                // Unverifiable output means the no-loop rule cannot be enforced, so the recipe does not run.
                LOG.error("Grinding recipe {} is disabled: cannot read the JSON of loot table {} to check it for loops",
                        id, recipe.lootTable().identifier());
                continue;
            }
            candidates.add(new Entry(id, recipe, outputs.get()));
            edges.add(new NoLoop.Edge(id, inputsOf(recipe), outputs.get()));
        }
        Set<String> looping = NoLoop.rejected(edges);
        for (String id : looping) {
            LOG.error("Grinding recipe {} is disabled: its output can feed back into its own input (no-loop rule)", id);
        }
        List<Entry> usable = candidates.stream()
                .filter(entry -> !looping.contains(entry.id()))
                .sorted(Comparator.comparing(Entry::id)) // deterministic tie-breaks
                .toList();
        LOG.info("Grinding recipes: {} active, {} disabled", usable.size(), recipes.getRecipes().stream()
                .filter(holder -> holder.value() instanceof GrindingRecipe).count() - usable.size());
        return usable;
    }

    private static Set<String> inputsOf(GrindingRecipe recipe) {
        Set<String> ids = new HashSet<>();
        recipe.ingredient().items().forEach(item -> ids.add(BuiltInRegistries.ITEM.getKey(item.value()).toString()));
        return ids;
    }

    /** Item ids the table can drop, read from its authored JSON; empty when that JSON cannot be read. */
    private static Optional<Set<String>> outputsOf(ServerLevel level, ResourceKey<?> table) {
        ResourceManager resources = level.getServer().getResourceManager();
        return readTable(resources, table.identifier().toString())
                .map(json -> LootOutputs.items(json, id -> readTable(resources, id), tag -> tagMembers(level, tag)));
    }

    private static Optional<JsonElement> readTable(ResourceManager resources, String tableId) {
        Identifier id = Identifier.tryParse(tableId);
        if (id == null) {
            return Optional.empty();
        }
        Identifier file = Identifier.fromNamespaceAndPath(id.getNamespace(), LOOT_DIR + id.getPath() + JSON);
        return resources.getResource(file).flatMap(resource -> {
            try (BufferedReader reader = resource.openAsReader()) {
                return Optional.of(JsonParser.parseReader(reader));
            } catch (IOException | RuntimeException e) {
                LOG.warn("Could not read loot table {}: {}", file, e.toString());
                return Optional.empty();
            }
        });
    }

    private static Set<String> tagMembers(ServerLevel level, String tag) {
        Identifier id = Identifier.tryParse(tag);
        if (id == null) {
            return Set.of();
        }
        Set<String> members = new HashSet<>();
        level.registryAccess().lookupOrThrow(Registries.ITEM).get(TagKey.<Item>create(Registries.ITEM, id))
                .map(set -> (HolderSet<Item>) set)
                .ifPresent(set -> set.forEach(item -> members.add(BuiltInRegistries.ITEM.getKey(item.value()).toString())));
        return members;
    }
}
