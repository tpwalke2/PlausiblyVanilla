package com.tpwalke2.plausiblyvanilla.testsupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.tpwalke2.plausiblyvanilla.testsupport.fixture.InheritingGameTest;
import com.tpwalke2.plausiblyvanilla.testsupport.fixture.ListedGameTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameTestEntrypointsTest {
    private static final String FIXTURES = ListedGameTest.class.getPackageName();

    @TempDir
    Path folder;

    @Test
    void everyClassListedMeansNothingIsMissing() throws IOException {
        assertEquals(List.of(), GameTestEntrypoints.missing(
                modJson("\"" + ListedGameTest.class.getName() + "\", \"" + InheritingGameTest.class.getName() + "\""), FIXTURES));
    }

    @Test
    void anUnlistedClassIsReportedEvenWhenItsTestsAreInherited() throws IOException {
        assertEquals(List.of("com.tpwalke2.plausiblyvanilla.testsupport.fixture.InheritingGameTest"),
                GameTestEntrypoints.missing(modJson("\"" + ListedGameTest.class.getName() + "\""), FIXTURES));
    }

    /** Otherwise a renamed package or annotation would turn the check off silently. */
    @Test
    void findingNoGameTestAtAllIsAnError() throws IOException {
        Path modJson = modJson("");
        assertThrows(IllegalStateException.class, () -> GameTestEntrypoints.missing(modJson, "com.example.nothing"));
    }

    private Path modJson(String entrypoints) throws IOException {
        return Files.writeString(folder.resolve("fabric.mod.json"), "{\"entrypoints\": {\"fabric-gametest\": [" + entrypoints + "]}}");
    }
}
