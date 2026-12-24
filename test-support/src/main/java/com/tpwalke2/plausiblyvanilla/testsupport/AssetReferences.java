package com.tpwalke2.plausiblyvanilla.testsupport;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Finds model, texture and translation references that resolve to nothing. A standalone mod uses its own assets
 * and vanilla ones only, so a reference to any other namespace is unresolved too: a stale id after a rename.
 */
public final class AssetReferences {
    /** Keys whose string value is a model id: blockstates, item definitions, special item models, model parents. */
    private static final Set<String> MODEL_KEYS = Set.of("model", "base", "parent");
    private static final String TEXTURES_KEY = "textures";
    private static final String SPRITE_KEY = "sprite";
    private static final String TRANSLATE_KEY = "translate";
    private static final String VANILLA_NAMESPACE = "minecraft";
    private static final String ASSETS_DIR = "assets";
    private static final String MODELS_DIR = "models";
    private static final String ITEMS_DIR = "items";
    private static final String LANG_FILE = "lang/en_us.json";
    private static final String JSON_SUFFIX = JsonFiles.SUFFIX;

    private final Path root;
    private final String modId;
    private final Path ownAssets;
    private final List<String> unresolved = new ArrayList<>();

    private AssetReferences(Path root, String modId) {
        this.root = root;
        this.modId = modId;
        this.ownAssets = root.resolve(ASSETS_DIR).resolve(modId);
    }

    /**
     * Unresolved references, each as {@code <file>: <what> <reference>}. Vanilla models and textures are not checked.
     *
     * @param translationKeysInCode own keys the mod's classes use, from {@link TranslationKeys}
     */
    public static List<String> unresolved(Path root, String modId, Set<String> translationKeysInCode) {
        AssetReferences check = new AssetReferences(root, modId);
        check.models();
        check.textures();
        check.translations(translationKeysInCode);
        return check.unresolved.stream().distinct().toList();
    }

    private void models() {
        for (String folder : List.of("blockstates", ITEMS_DIR, MODELS_DIR)) {
            for (Path file : JsonFiles.under(ownAssets.resolve(folder), JSON_SUFFIX)) {
                JsonFiles.visit(JsonFiles.read(file), (key, value) -> {
                    if (MODEL_KEYS.contains(key)) {
                        requireAsset(file, "model", value, MODELS_DIR, JSON_SUFFIX);
                    }
                });
            }
        }
    }

    private void textures() {
        for (Path file : JsonFiles.under(ownAssets.resolve(MODELS_DIR), JSON_SUFFIX)) {
            JsonElement textures = JsonFiles.read(file).getAsJsonObject().get(TEXTURES_KEY);
            if (textures == null) {
                continue;
            }
            for (JsonElement texture : textures.getAsJsonObject().asMap().values()) {
                JsonElement sprite = texture.isJsonObject() ? texture.getAsJsonObject().get(SPRITE_KEY) : texture;
                requireAsset(file, "texture", sprite, "textures", ".png");
            }
        }
    }

    /** Checks an asset id. Skips vanilla ids, {@code #slot} texture references and values that are not ids. */
    private void requireAsset(Path file, String what, JsonElement reference, String folder, String suffix) {
        if (!reference.isJsonPrimitive()) {
            return;
        }
        String id = reference.getAsString();
        int colon = id.indexOf(':');
        if (colon < 0 || id.startsWith(VANILLA_NAMESPACE + ":")) {
            return;
        }
        Path target = root.resolve(ASSETS_DIR).resolve(id.substring(0, colon)).resolve(folder).resolve(id.substring(colon + 1) + suffix);
        if (!Files.isRegularFile(target)) {
            report(file, what + " " + id);
        }
    }

    private void translations(Set<String> keysInCode) {
        Set<String> known = new HashSet<>(vanillaTranslationKeys());
        Path lang = ownAssets.resolve(LANG_FILE);
        if (Files.isRegularFile(lang)) {
            known.addAll(JsonFiles.read(lang).getAsJsonObject().keySet());
        } else {
            report(lang, "missing");
        }

        for (Path file : JsonFiles.under(root.resolve("data"), JSON_SUFFIX)) {
            JsonFiles.visit(JsonFiles.read(file), (key, value) -> {
                if (key.equals(TRANSLATE_KEY) && value.isJsonPrimitive() && !known.contains(value.getAsString())) {
                    report(file, "translation " + value.getAsString());
                }
            });
        }

        // An item definition implies an item, and the item's name key follows from its id.
        Path items = ownAssets.resolve(ITEMS_DIR);
        for (Path file : JsonFiles.under(items, JSON_SUFFIX)) {
            String relative = JsonFiles.relative(items, file);
            String name = modId + "." + relative.substring(0, relative.length() - JSON_SUFFIX.length()).replace('/', '.');
            if (!known.contains("item." + name) && !known.contains("block." + name)) {
                report(file, "translation item." + name + " or block." + name);
            }
        }

        keysInCode.stream().filter(key -> !known.contains(key)).sorted().forEach(key -> unresolved.add("code: translation " + key));
    }

    private static Set<String> vanillaTranslationKeys() {
        String path = "/" + ASSETS_DIR + "/" + VANILLA_NAMESPACE + "/" + LANG_FILE;
        try (var stream = AssetReferences.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException(path + " is not on the classpath");
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject().keySet();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void report(Path file, String problem) {
        unresolved.add(JsonFiles.relative(root, file) + ": " + problem);
    }
}
