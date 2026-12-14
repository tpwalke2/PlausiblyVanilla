package io.github.tpwalke2.plausiblyvanilla.core.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import org.slf4j.Logger;

/**
 * Loads the versioned config file. Never throws: a missing, partial, unreadable or unmigratable
 * file yields defaults (per field where possible) and a log line. Migration writes a backup first.
 * The adapter supplies only the directory.
 */
public final class ConfigLoader {
    public static final String FILE_NAME = "plausiblyvanilla.json";
    private static final String VERSION_KEY = "schemaVersion";

    /** Upgrades a config object by exactly one schema version. */
    @FunctionalInterface
    public interface Migration {
        JsonObject migrate(JsonObject old);
    }

    private final Path file;
    private final Path dir;
    private final Logger log;
    private final int currentVersion;
    private final List<Migration> migrations;

    public ConfigLoader(Path dir, Logger log) {
        this(dir, log, ModConfig.CURRENT_VERSION, List.of());
    }

    /** {@code migrations.get(i)} upgrades version {@code i + 1} to {@code i + 2}. */
    public ConfigLoader(Path dir, Logger log, int currentVersion, List<Migration> migrations) {
        this.dir = dir;
        this.file = dir.resolve(FILE_NAME);
        this.log = log;
        this.currentVersion = currentVersion;
        this.migrations = List.copyOf(migrations);
    }

    public ModConfig load() {
        if (!Files.exists(file)) {
            ModConfig defaults = ModConfig.defaults();
            write(toJson(defaults));
            return defaults;
        }
        JsonObject root;
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(file));
            if (!parsed.isJsonObject()) {
                log.warn("Config {} is not a JSON object; using defaults", file);
                return ModConfig.defaults();
            }
            root = parsed.getAsJsonObject();
        } catch (IOException | RuntimeException e) {
            log.warn("Config {} could not be read; using defaults: {}", file, e.toString());
            return ModConfig.defaults();
        }

        int version = readVersion(root);
        if (version > currentVersion) {
            log.warn("Config {} is schema v{}, newer than v{}; reading what is understood, not rewriting", file, version, currentVersion);
            return parse(root);
        }
        if (version < currentVersion) {
            return migrate(root, version);
        }
        return parse(root);
    }

    private ModConfig migrate(JsonObject root, int version) {
        try {
            Path backup = dir.resolve(FILE_NAME + ".bak-v" + version);
            Files.copy(file, backup, StandardCopyOption.REPLACE_EXISTING);
            JsonObject current = root;
            for (int v = version; v < currentVersion; v++) {
                current = migrations.get(v - 1).migrate(current);
            }
            current.addProperty(VERSION_KEY, currentVersion);
            ModConfig config = parse(current);
            write(toJson(config));
            log.info("Migrated config from schema v{} to v{}; backup at {}", version, currentVersion, backup);
            return config;
        } catch (IOException | RuntimeException e) {
            log.warn("Config migration from v{} failed; using defaults and leaving {} untouched: {}", version, file, e.toString());
            return ModConfig.defaults();
        }
    }

    private int readVersion(JsonObject root) {
        JsonElement v = root.get(VERSION_KEY);
        if (v != null && v.isJsonPrimitive() && v.getAsJsonPrimitive().isNumber()) {
            return Math.max(1, v.getAsInt());
        }
        if (v != null) {
            log.warn("Config {} has an invalid {}; assuming v{}", file, VERSION_KEY, currentVersion);
        }
        return currentVersion;
    }

    private ModConfig parse(JsonObject root) {
        ModConfig defaults = ModConfig.defaults();
        return new ModConfig(bool(root, "verboseLogging", defaults.verboseLogging()));
    }

    private boolean bool(JsonObject root, String key, boolean fallback) {
        JsonElement v = root.get(key);
        if (v == null) {
            return fallback;
        }
        if (v.isJsonPrimitive() && v.getAsJsonPrimitive().isBoolean()) {
            return v.getAsBoolean();
        }
        log.warn("Config key '{}' is not a boolean; using default {}", key, fallback);
        return fallback;
    }

    private JsonObject toJson(ModConfig config) {
        JsonObject out = new JsonObject();
        out.addProperty(VERSION_KEY, currentVersion);
        out.addProperty("verboseLogging", config.verboseLogging());
        return out;
    }

    private void write(JsonObject json) {
        try {
            Files.createDirectories(dir);
            Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(json) + "\n");
        } catch (IOException e) {
            log.warn("Could not write config {}: {}", file, e.toString());
        }
    }
}
