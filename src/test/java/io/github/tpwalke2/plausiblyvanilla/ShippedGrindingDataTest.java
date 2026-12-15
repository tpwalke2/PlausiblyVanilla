package io.github.tpwalke2.plausiblyvanilla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.tpwalke2.plausiblyvanilla.core.ModInfo;
import io.github.tpwalke2.plausiblyvanilla.core.gear.GrindingTier;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The shipped grinding recipes and loot tables agree with each other. A recipe naming a missing table or
 * unknown tier is only disabled at runtime; a table with the wrong type fails server start (Fortune needs
 * the {@code TOOL} parameter, which {@code minecraft:block} allows).
 */
class ShippedGrindingDataTest {
    private static Path dataRoot() throws URISyntaxException {
        var url = ShippedGrindingDataTest.class.getClassLoader().getResource("fabric.mod.json");
        assertTrue(url != null, "fabric.mod.json missing from processed resources");
        return Paths.get(url.toURI()).getParent().resolve("data").resolve(ModInfo.MOD_ID);
    }

    private static List<Path> jsonIn(Path dir) throws IOException {
        try (Stream<Path> files = Files.walk(dir)) {
            return files.filter(p -> p.toString().endsWith(".json")).toList();
        }
    }

    private static JsonObject read(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
    }

    @Test
    void everyGrindingTableDeclaresTheBlockType() throws Exception {
        List<Path> tables = jsonIn(dataRoot().resolve("loot_table").resolve("grinding"));
        assertFalse(tables.isEmpty(), "no grinding tables shipped");
        for (Path table : tables) {
            assertEquals("minecraft:block", read(table).get("type").getAsString(), table.getFileName() + " type");
        }
    }

    @Test
    void everyGrindingRecipeNamesAShippedTableAndAKnownTier() throws Exception {
        Path root = dataRoot();
        List<Path> recipes = jsonIn(root.resolve("recipe").resolve("grinding"));
        assertFalse(recipes.isEmpty(), "no grinding recipes shipped");
        for (Path recipe : recipes) {
            JsonObject json = read(recipe);
            String name = recipe.getFileName().toString();
            assertEquals(ModInfo.MOD_ID + ":grinding", json.get("type").getAsString(), name + " type");
            assertTrue(GrindingTier.byId(json.get("min_tier").getAsString()).isPresent(), name + " tier");
            String table = json.get("loot_table").getAsString();
            String prefix = ModInfo.MOD_ID + ":";
            assertTrue(table.startsWith(prefix), name + " uses a mod-owned table, not a vanilla one");
            assertTrue(Files.exists(root.resolve("loot_table").resolve(table.substring(prefix.length()) + ".json")),
                    name + " loot table " + table + " is shipped");
        }
    }
}
