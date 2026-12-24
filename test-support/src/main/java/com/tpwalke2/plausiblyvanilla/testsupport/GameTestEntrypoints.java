package com.tpwalke2.plausiblyvanilla.testsupport;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Finds game-test classes the test mod does not list as entrypoints. The game-test runner never runs those. */
public final class GameTestEntrypoints {
    /** By name, so a mod's unit tests do not need the game-test API on their classpath. */
    private static final String GAME_TEST_ANNOTATION = "net.fabricmc.fabric.api.gametest.v1.GameTest";
    private static final String ENTRYPOINT = "fabric-gametest";

    private GameTestEntrypoints() {}

    /**
     * Names of unlisted classes, sorted.
     *
     * @param modJson the test mod's {@code fabric.mod.json}
     * @param rootPackage package holding every game-test class
     */
    public static List<String> missing(Path modJson, String rootPackage) {
        List<String> gameTests = new ClassFileImporter().importPackages(rootPackage).stream()
                .filter(GameTestEntrypoints::isGameTest)
                .map(JavaClass::getName)
                .sorted()
                .toList();
        if (gameTests.isEmpty()) {
            throw new IllegalStateException("No game test found under " + rootPackage + "; is the package right?");
        }
        Set<String> listed = listed(modJson);
        return gameTests.stream().filter(name -> !listed.contains(name)).toList();
    }

    /** The runner scans inherited methods too, but needs an instance, so an abstract class does not count. */
    private static boolean isGameTest(JavaClass type) {
        return !type.getModifiers().contains(JavaModifier.ABSTRACT)
                && type.getAllMethods().stream().anyMatch(method -> method.isAnnotatedWith(GAME_TEST_ANNOTATION));
    }

    private static Set<String> listed(Path modJson) {
        JsonObject entrypoints = JsonFiles.read(modJson).getAsJsonObject().getAsJsonObject("entrypoints");
        Set<String> names = new HashSet<>();
        for (JsonElement entry : entrypoints.getAsJsonArray(ENTRYPOINT)) {
            // Loader also accepts {"adapter": ..., "value": <class>}.
            names.add(entry.isJsonObject() ? entry.getAsJsonObject().get("value").getAsString() : entry.getAsString());
        }
        return names;
    }
}
