package com.tpwalke2.plausiblyvanilla.testsupport;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Finds JSON files a mod ships that do not parse. */
public final class ShippedJson {
    private static final String ANIMATION_SUFFIX = ".mcmeta";

    private ShippedJson() {}

    /** Broken files, each as {@code <file>: <reason>}. */
    public static List<String> unparseable(Path root) {
        List<Path> files = JsonFiles.under(root, JsonFiles.SUFFIX, ANIMATION_SUFFIX);
        if (files.isEmpty()) {
            throw new IllegalStateException("No shipped JSON under " + root + "; is the resource root wrong?");
        }
        List<String> broken = new ArrayList<>();
        for (Path file : files) {
            try {
                if (JsonFiles.read(file).isJsonNull()) {
                    broken.add(JsonFiles.relative(root, file) + ": empty");
                }
            } catch (RuntimeException e) {
                broken.add(JsonFiles.relative(root, file) + ": " + e.getMessage());
            }
        }
        return broken;
    }
}
