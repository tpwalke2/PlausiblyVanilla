package com.tpwalke2.plausiblyvanilla.testsupport;

import com.google.gson.JsonElement;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

/** Locates a mod's processed resources on the test classpath. */
public final class ModResources {
    public static final String MOD_JSON = "fabric.mod.json";

    private ModResources() {}

    /** Folder holding the {@code fabric.mod.json} with this id. Fabric API jars carry their own, so the id decides. */
    public static Path root(String modId) {
        for (Path folder : modJsonFolders()) {
            JsonElement id = JsonFiles.read(folder.resolve(MOD_JSON)).getAsJsonObject().get("id");
            if (id != null && id.getAsString().equals(modId)) {
                return folder;
            }
        }
        throw new IllegalStateException("No processed " + MOD_JSON + " with id " + modId + " on the classpath");
    }

    /** Only folders: a mod under test is built from source, a dependency comes as a jar. */
    private static List<Path> modJsonFolders() {
        try {
            return Collections.list(ModResources.class.getClassLoader().getResources(MOD_JSON)).stream()
                    .filter(url -> url.getProtocol().equals("file"))
                    .map(URL::toString)
                    .map(url -> Path.of(URI.create(url)).getParent())
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
