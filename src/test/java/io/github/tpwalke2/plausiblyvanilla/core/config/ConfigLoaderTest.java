package io.github.tpwalke2.plausiblyvanilla.core.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.helpers.NOPLogger;

class ConfigLoaderTest {
    @TempDir Path dir;

    private ConfigLoader loader() {
        return new ConfigLoader(dir, NOPLogger.NOP_LOGGER);
    }

    private Path file() {
        return dir.resolve(ConfigLoader.FILE_NAME);
    }

    @Test
    void missingFileYieldsDefaultsAndWritesThem() throws IOException {
        ModConfig config = loader().load();
        assertEquals(ModConfig.defaults(), config);
        JsonObject written = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
        assertEquals(ModConfig.CURRENT_VERSION, written.get("schemaVersion").getAsInt());
    }

    @Test
    void validFileIsRead() throws IOException {
        Files.writeString(file(), "{\"schemaVersion\": 1, \"verboseLogging\": true}");
        assertTrue(loader().load().verboseLogging());
    }

    @Test
    void partialFileDefaultsPerField() throws IOException {
        Files.writeString(file(), "{\"schemaVersion\": 1}");
        assertEquals(ModConfig.defaults(), loader().load());
    }

    @Test
    void wrongTypedFieldDefaultsThatFieldOnly() throws IOException {
        Files.writeString(file(), "{\"schemaVersion\": 1, \"verboseLogging\": \"yes\"}");
        assertFalse(loader().load().verboseLogging());
    }

    @Test
    void garbageFileFallsBackToDefaultsAndIsLeftAlone() throws IOException {
        Files.writeString(file(), "{ this is not json");
        assertEquals(ModConfig.defaults(), loader().load());
        assertEquals("{ this is not json", Files.readString(file()));
    }

    @Test
    void nonObjectFileFallsBackToDefaults() throws IOException {
        Files.writeString(file(), "[1, 2]");
        assertEquals(ModConfig.defaults(), loader().load());
    }

    @Test
    void unreadableFileFallsBackToDefaults() throws IOException {
        Files.createDirectory(file()); // reading a directory as a file throws IOException
        assertEquals(ModConfig.defaults(), loader().load());
    }

    @Test
    void olderVersionBacksUpThenMigratesAndRewrites() throws IOException {
        ConfigLoader.Migration v1to2 = old -> {
            JsonObject next = old.deepCopy();
            next.addProperty("verboseLogging", next.remove("chatty").getAsBoolean());
            return next;
        };
        String original = "{\"schemaVersion\": 1, \"chatty\": true}";
        Files.writeString(file(), original);

        ModConfig config = new ConfigLoader(dir, NOPLogger.NOP_LOGGER, 2, List.of(v1to2)).load();

        assertTrue(config.verboseLogging());
        Path backup = dir.resolve(ConfigLoader.FILE_NAME + ".bak-v1");
        assertEquals(original, Files.readString(backup));
        JsonObject rewritten = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
        assertEquals(2, rewritten.get("schemaVersion").getAsInt());
        assertTrue(rewritten.get("verboseLogging").getAsBoolean());
    }

    @Test
    void failingMigrationFallsBackToDefaultsAndKeepsOriginal() throws IOException {
        ConfigLoader.Migration broken = old -> { throw new IllegalStateException("nope"); };
        String original = "{\"schemaVersion\": 1, \"verboseLogging\": true}";
        Files.writeString(file(), original);

        ModConfig config = new ConfigLoader(dir, NOPLogger.NOP_LOGGER, 2, List.of(broken)).load();

        assertEquals(ModConfig.defaults(), config);
        assertEquals(original, Files.readString(file()));
    }

    @Test
    void newerVersionIsReadBestEffortWithoutRewriting() throws IOException {
        String original = "{\"schemaVersion\": 99, \"verboseLogging\": true, \"future\": 1}";
        Files.writeString(file(), original);
        assertTrue(loader().load().verboseLogging());
        assertEquals(original, Files.readString(file()));
    }

    @Test
    void missingVersionIsTreatedAsCurrent() throws IOException {
        Files.writeString(file(), "{\"verboseLogging\": true}");
        assertTrue(loader().load().verboseLogging());
    }
}
