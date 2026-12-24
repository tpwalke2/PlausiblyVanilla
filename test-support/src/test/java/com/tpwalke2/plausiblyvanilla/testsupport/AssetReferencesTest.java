package com.tpwalke2.plausiblyvanilla.testsupport;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AssetReferencesTest {
    @TempDir
    Path root;

    /** One block with every kind of reference, all of which resolve. Each test then breaks one of them. */
    @BeforeEach
    void shipOneCompleteBlock() throws IOException {
        ship("assets/mymod/blockstates/kiln.json", """
                {"variants": {"lit=false": {"model": "mymod:block/kiln"}, "lit=true": [{"model": "mymod:block/kiln", "y": 90}]}}""");
        ship("assets/mymod/items/kiln.json", """
                {"model": {"type": "minecraft:select", "cases": [{"when": "a", "model": {"type": "minecraft:model", "model": "mymod:block/kiln"}}],
                 "fallback": {"type": "minecraft:model", "model": "minecraft:item/stick"}}}""");
        ship("assets/mymod/models/block/kiln.json", """
                {"parent": "minecraft:block/orientable", "textures": {"front": "mymod:block/kiln_front", "side": "#front", "top": "minecraft:block/furnace_top"}}""");
        ship("assets/mymod/textures/block/kiln_front.png", "");
        ship("assets/mymod/lang/en_us.json", """
                {"block.mymod.kiln": "Kiln", "container.mymod.kiln": "Kiln", "advancement.mymod.kiln.title": "Hot"}""");
        ship("data/mymod/advancement/kiln.json", """
                {"display": {"title": {"translate": "advancement.mymod.kiln.title"}, "description": {"translate": "gui.done"}}}""");
    }

    @Test
    void completeAssetsHaveNoUnresolvedReference() {
        assertEquals(List.of(), unresolved());
    }

    @Test
    void aBlockstateNamingAMissingModelIsReported() throws IOException {
        ship("assets/mymod/blockstates/kiln.json", """
                {"variants": {"": {"model": "mymod:block/gone"}}}""");
        assertEquals(List.of("assets/mymod/blockstates/kiln.json: model mymod:block/gone"), unresolved());
    }

    @Test
    void anItemDefinitionNamingAMissingModelInANestedCaseIsReported() throws IOException {
        ship("assets/mymod/items/kiln.json", """
                {"model": {"type": "minecraft:select", "cases": [{"when": "a", "model": {"type": "minecraft:model", "model": "mymod:item/gone"}}]}}""");
        assertEquals(List.of("assets/mymod/items/kiln.json: model mymod:item/gone"), unresolved());
    }

    @Test
    void aModelNamingAMissingParentIsReported() throws IOException {
        ship("assets/mymod/models/block/kiln.json", """
                {"parent": "mymod:block/gone"}""");
        assertEquals(List.of("assets/mymod/models/block/kiln.json: model mymod:block/gone"), unresolved());
    }

    @Test
    void aModelNamingAMissingTextureIsReported() throws IOException {
        Files.delete(root.resolve("assets/mymod/textures/block/kiln_front.png"));
        assertEquals(List.of("assets/mymod/models/block/kiln.json: texture mymod:block/kiln_front"), unresolved());
    }

    /** Vanilla also accepts a texture as an object, to force translucency (stained glass does). */
    @Test
    void aTextureGivenAsAnObjectIsChecked() throws IOException {
        ship("assets/mymod/models/block/kiln.json", """
                {"textures": {"all": {"sprite": "mymod:block/gone", "force_translucent": true}}}""");
        assertEquals(List.of("assets/mymod/models/block/kiln.json: texture mymod:block/gone"), unresolved());
    }

    @Test
    void dataTranslatingAMissingKeyIsReported() throws IOException {
        ship("data/mymod/enchantment/heat.json", """
                {"description": {"translate": "enchantment.mymod.heat"}}""");
        assertEquals(List.of("data/mymod/enchantment/heat.json: translation enchantment.mymod.heat"), unresolved());
    }

    @Test
    void anItemWithoutANameIsReported() throws IOException {
        ship("assets/mymod/items/spoon.json", """
                {"model": {"type": "minecraft:model", "model": "minecraft:item/stick"}}""");
        assertEquals(List.of("assets/mymod/items/spoon.json: translation item.mymod.spoon or block.mymod.spoon"), unresolved());
    }

    @Test
    void codeTranslatingAMissingKeyIsReported() {
        assertEquals(List.of("code: translation container.mymod.gone"), unresolved("container.mymod.kiln", "container.mymod.gone"));
    }

    /** A standalone mod can only use its own assets and vanilla ones, so a stale id after a rename must fail. */
    @Test
    void aReferenceToAnyOtherNamespaceIsReported() throws IOException {
        ship("assets/mymod/models/block/kiln.json", """
                {"parent": "oldmod:block/kiln", "textures": {"front": "oldmod:block/kiln_front"}}""");
        ship("data/mymod/advancement/kiln.json", """
                {"display": {"title": {"translate": "advancement.oldmod.kiln.title"}}}""");
        assertEquals(List.of(
                "assets/mymod/models/block/kiln.json: model oldmod:block/kiln",
                "assets/mymod/models/block/kiln.json: texture oldmod:block/kiln_front",
                "data/mymod/advancement/kiln.json: translation advancement.oldmod.kiln.title"), unresolved());
    }

    @Test
    void shippingNoLanguageFileIsReported() throws IOException {
        Files.delete(root.resolve("assets/mymod/lang/en_us.json"));
        assertEquals("assets/mymod/lang/en_us.json: missing", unresolved().getFirst());
    }

    private List<String> unresolved(String... translationKeysInCode) {
        return AssetReferences.unresolved(root, "mymod", Set.of(translationKeysInCode));
    }

    private void ship(String path, String content) throws IOException {
        Path file = root.resolve(path);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }
}
