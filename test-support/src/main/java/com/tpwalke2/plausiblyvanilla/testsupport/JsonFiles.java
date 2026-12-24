package com.tpwalke2.plausiblyvanilla.testsupport;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

/** Walks and reads the JSON files under a folder. */
final class JsonFiles {
    static final String SUFFIX = ".json";

    private JsonFiles() {}

    /** Files under {@code folder} with one of the suffixes, sorted; empty when the folder does not exist. */
    static List<Path> under(Path folder, String... suffixes) {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.walk(folder)) {
            return files.filter(Files::isRegularFile)
                    .filter(file -> Stream.of(suffixes).anyMatch(file.toString()::endsWith))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static JsonElement read(Path file) {
        try (Reader reader = Files.newBufferedReader(file)) {
            JsonReader strict = new JsonReader(reader);
            strict.setStrictness(Strictness.STRICT);
            return JsonParser.parseReader(strict);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Calls {@code visitor} with every key and value of every object nested anywhere in {@code json}. */
    static void visit(JsonElement json, BiConsumer<String, JsonElement> visitor) {
        if (json.isJsonArray()) {
            json.getAsJsonArray().forEach(element -> visit(element, visitor));
        } else if (json.isJsonObject()) {
            json.getAsJsonObject().entrySet().forEach(entry -> {
                visitor.accept(entry.getKey(), entry.getValue());
                visit(entry.getValue(), visitor);
            });
        }
    }

    /** Path from {@code root} with forward slashes on every platform. */
    static String relative(Path root, Path file) {
        return root.relativize(file).toString().replace('\\', '/');
    }
}
