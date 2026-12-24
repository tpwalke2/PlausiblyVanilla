package com.tpwalke2.plausiblyvanilla.machines.core.grinding;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Every item id a loot table (as authored JSON) can produce, for the no-loop check. Walks pools,
 * entries and entry groups only; functions and conditions never add items. Tags expand to their
 * members and nested tables are followed, each at most once so tables that reference each other
 * terminate. A nested table that cannot be found contributes nothing.
 */
public final class LootOutputs {
    private static final String ENTRY_ITEM = "minecraft:item";
    private static final String ENTRY_TAG = "minecraft:tag";
    private static final String ENTRY_TABLE = "minecraft:loot_table";

    private static final String KEY_POOLS = "pools";
    private static final String KEY_ENTRIES = "entries";
    private static final String KEY_CHILDREN = "children";
    private static final String KEY_TYPE = "type";
    private static final String KEY_NAME = "name";
    private static final String KEY_VALUE = "value";
    private static final String ABSENT = "";

    private LootOutputs() {}

    /**
     * @param table      the table JSON
     * @param tableById  loads another table's JSON by id (for {@code minecraft:loot_table} entries)
     * @param tagMembers item ids in an item tag, by tag id without the leading {@code #}
     */
    public static Set<String> items(JsonElement table, Function<String, Optional<JsonElement>> tableById,
                                    Function<String, Set<String>> tagMembers) {
        Set<String> found = new HashSet<>();
        walkTable(table, tableById, tagMembers, found, new HashSet<>());
        return found;
    }

    private static void walkTable(JsonElement table, Function<String, Optional<JsonElement>> tableById,
                                  Function<String, Set<String>> tagMembers, Set<String> found, Set<String> visited) {
        if (!table.isJsonObject()) {
            return;
        }
        for (JsonElement pool : array(table.getAsJsonObject(), KEY_POOLS)) {
            if (pool.isJsonObject()) {
                walkEntries(array(pool.getAsJsonObject(), KEY_ENTRIES), tableById, tagMembers, found, visited);
            }
        }
    }

    private static void walkEntries(JsonArray entries, Function<String, Optional<JsonElement>> tableById,
                                    Function<String, Set<String>> tagMembers, Set<String> found, Set<String> visited) {
        for (JsonElement element : entries) {
            if (!element.isJsonObject()) {
                continue;
            }
            JsonObject entry = element.getAsJsonObject();
            switch (string(entry, KEY_TYPE)) {
                case ENTRY_ITEM -> add(found, string(entry, KEY_NAME));
                case ENTRY_TAG -> found.addAll(tagMembers.apply(string(entry, KEY_NAME)));
                case ENTRY_TABLE -> walkNested(entry.get(KEY_VALUE), tableById, tagMembers, found, visited);
                default -> walkEntries(array(entry, KEY_CHILDREN), tableById, tagMembers, found, visited); // alternatives, group, sequence
            }
        }
    }

    private static void walkNested(JsonElement value, Function<String, Optional<JsonElement>> tableById,
                                   Function<String, Set<String>> tagMembers, Set<String> found, Set<String> visited) {
        if (value == null) {
            return;
        }
        if (value.isJsonObject()) {
            walkTable(value, tableById, tagMembers, found, visited);
        } else if (value.isJsonPrimitive() && visited.add(value.getAsString())) {
            tableById.apply(value.getAsString()).ifPresent(nested -> walkTable(nested, tableById, tagMembers, found, visited));
        }
    }

    private static void add(Set<String> found, String id) {
        if (!id.isEmpty()) {
            found.add(id);
        }
    }

    private static JsonArray array(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonArray() ? value.getAsJsonArray() : new JsonArray();
    }

    private static String string(JsonObject object, String key) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : ABSENT;
    }
}
