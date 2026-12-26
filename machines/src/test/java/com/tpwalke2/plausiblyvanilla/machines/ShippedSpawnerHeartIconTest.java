package com.tpwalke2.plausiblyvanilla.machines;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.testsupport.ModResources;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Every mob a Spawner Heart can carry has its own icon: the tinted heart with an untinted mark on top. */
class ShippedSpawnerHeartIconTest {
    private static final String HEART_TEXTURE = ModInfo.MOD_ID + ":item/spawner_heart";

    private static Path assetsRoot() {
        return ModResources.root(ModInfo.MOD_ID).resolve("assets").resolve(ModInfo.MOD_ID);
    }

    private static JsonObject read(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
    }

    private static JsonObject itemModel() throws IOException {
        return read(assetsRoot().resolve("items/spawner_heart.json")).getAsJsonObject("model");
    }

    private static List<String> allowedMobs() throws IOException {
        Path tag = ModResources.root(ModInfo.MOD_ID)
                .resolve("data/" + ModInfo.MOD_ID + "/tags/entity_type/spawner_heart_mobs.json");
        return read(tag).getAsJsonArray("values").asList().stream().map(JsonElement::getAsString).toList();
    }

    @Test
    void everyAllowedMobHasATintedHeartWithItsOwnMark() throws Exception {
        Map<String, JsonObject> cases = new HashMap<>();
        for (JsonElement entry : itemModel().getAsJsonArray("cases")) {
            JsonObject json = entry.getAsJsonObject();
            cases.put(json.get("when").getAsString(), json.getAsJsonObject("model"));
        }

        List<String> mobs = allowedMobs();
        assertFalse(mobs.isEmpty(), "no allowed mobs shipped");
        for (String mob : mobs) {
            assertTrue(cases.containsKey(mob), mob + " has no case in the item model");
            String name = "spawner_heart_" + mob.substring(mob.indexOf(':') + 1);
            JsonObject selected = cases.get(mob);
            assertEquals(ModInfo.MOD_ID + ":item/" + name, selected.get("model").getAsString(), mob + " model");
            // Tints apply by layer index, so a single tint leaves the mark's layer1 untinted.
            assertEquals(1, selected.getAsJsonArray("tints").size(), mob + " tints");

            JsonObject model = read(assetsRoot().resolve("models/item/" + name + ".json"));
            assertEquals("minecraft:item/generated", model.get("parent").getAsString(), mob + " parent");
            JsonObject textures = model.getAsJsonObject("textures");
            assertEquals(HEART_TEXTURE, textures.get("layer0").getAsString(), mob + " layer0");
            assertEquals(ModInfo.MOD_ID + ":item/" + name, textures.get("layer1").getAsString(), mob + " layer1");
            assertTrue(Files.isRegularFile(assetsRoot().resolve("textures/item/" + name + ".png")), mob + " texture");
        }
    }

    @Test
    void anyOtherMobGetsThePlainHeart() throws Exception {
        JsonObject fallback = itemModel().getAsJsonObject("fallback");
        assertEquals(HEART_TEXTURE, fallback.get("model").getAsString());
        assertFalse(fallback.has("tints"), "the plain heart is not tinted");
    }
}
