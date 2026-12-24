package com.tpwalke2.plausiblyvanilla.testsupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ShippedJsonTest {
    @TempDir
    Path root;

    @Test
    void onlyBrokenFilesAreReported() throws IOException {
        Files.writeString(root.resolve("good.json"), "{\"a\": 1}");
        Files.writeString(root.resolve("trailing_comma.json"), "{\"a\": 1,}");
        Files.writeString(root.resolve("texture.png.mcmeta"), "{");
        List<String> broken = ShippedJson.unparseable(root);
        assertEquals(2, broken.size(), broken.toString());
        assertTrue(broken.get(0).startsWith("texture.png.mcmeta: "), broken.toString());
        assertTrue(broken.get(1).startsWith("trailing_comma.json: "), broken.toString());
    }
}
