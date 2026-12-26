package com.tpwalke2.plausiblyvanilla.testsupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Set;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

class CreativeTabsTest {
    private static final String MOD_ID = "somemod";
    private static final Identifier SHOWN = Identifier.fromNamespaceAndPath(MOD_ID, "shown");
    private static final Identifier NOWHERE = Identifier.fromNamespaceAndPath(MOD_ID, "nowhere");
    private static final Identifier TAB_ONLY = Identifier.fromNamespaceAndPath(MOD_ID, "tab_only");
    private static final Identifier SEARCH_ONLY = Identifier.fromNamespaceAndPath(MOD_ID, "search_only");

    @Test
    void anItemInNoTabIsReported() {
        assertEquals(List.of("somemod:nowhere is in no tab", "somemod:nowhere is not in search"),
                CreativeTabs.unlisted(List.of(SHOWN, NOWHERE), Set.of(SHOWN), Set.of(SHOWN)));
    }

    @Test
    void aTabAndSearchAreBothNeeded() {
        assertEquals(List.of("somemod:search_only is in no tab", "somemod:tab_only is not in search"),
                CreativeTabs.unlisted(List.of(TAB_ONLY, SEARCH_ONLY), Set.of(TAB_ONLY), Set.of(SEARCH_ONLY)));
    }

    @Test
    void aModWithNoItemsIsAMistake() {
        assertThrows(IllegalStateException.class, () -> CreativeTabs.unlisted(List.of(), Set.of(), Set.of()));
    }
}
