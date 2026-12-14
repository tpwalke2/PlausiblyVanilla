package io.github.tpwalke2.plausiblyvanilla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import io.github.tpwalke2.plausiblyvanilla.core.ModInfo;
import java.io.IOException;
import java.io.Reader;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** CI JSON-load check: every JSON file the mod ships must parse. Fails the build on any that does not. */
class ShippedJsonTest {
    private static Path resourceRoot() throws URISyntaxException {
        var url = ShippedJsonTest.class.getClassLoader().getResource("fabric.mod.json");
        assertTrue(url != null, "fabric.mod.json missing from processed resources");
        return Paths.get(url.toURI()).getParent();
    }

    private static List<Path> shippedJson() throws IOException, URISyntaxException {
        Path root = resourceRoot();
        try (Stream<Path> files = Files.walk(root)) {
            return files.filter(Files::isRegularFile)
                    .filter(p -> p.toString().endsWith(".json") || p.toString().endsWith(".mcmeta"))
                    .toList();
        }
    }

    @Test
    void everyShippedJsonParses() throws Exception {
        List<String> failures = new ArrayList<>();
        List<Path> files = shippedJson();
        assertFalse(files.isEmpty(), "no shipped JSON found; is the resource root wrong?");
        for (Path file : files) {
            try (Reader reader = Files.newBufferedReader(file)) {
                JsonReader strict = new JsonReader(reader);
                strict.setStrictness(Strictness.STRICT);
                JsonElement parsed = JsonParser.parseReader(strict);
                if (parsed.isJsonNull()) {
                    failures.add(file + ": empty");
                }
            } catch (RuntimeException e) {
                failures.add(file + ": " + e.getMessage());
            }
        }
        assertTrue(failures.isEmpty(), "Unparseable JSON:\n" + String.join("\n", failures));
    }

    @Test
    void modJsonIsFullyExpanded() throws Exception {
        try (Reader reader = Files.newBufferedReader(resourceRoot().resolve("fabric.mod.json"))) {
            JsonObject mod = JsonParser.parseReader(reader).getAsJsonObject();
            assertEquals(ModInfo.MOD_ID, mod.get("id").getAsString());
            assertFalse(mod.toString().contains("${"), "unexpanded placeholder in fabric.mod.json");
        }
    }
}
