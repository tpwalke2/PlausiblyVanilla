package com.tpwalke2.plausiblyvanilla.machines.core.grinding;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LootOutputsTest {
    private static final Map<String, String> TABLES = Map.of(
            "mod:nested", """
                {"pools":[{"entries":[{"type":"minecraft:item","name":"minecraft:gold_nugget"}]}]}""",
            "mod:cyclic_a", """
                {"pools":[{"entries":[{"type":"minecraft:loot_table","value":"mod:cyclic_b"},
                                      {"type":"minecraft:item","name":"minecraft:stick"}]}]}""",
            "mod:cyclic_b", """
                {"pools":[{"entries":[{"type":"minecraft:loot_table","value":"mod:cyclic_a"}]}]}""");

    private static final Map<String, Set<String>> TAGS = Map.of("minecraft:logs", Set.of("minecraft:oak_log", "minecraft:birch_log"));

    private static Optional<JsonElement> table(String id) {
        return Optional.ofNullable(TABLES.get(id)).map(JsonParser::parseString);
    }

    private static Set<String> itemsOf(String json) {
        return LootOutputs.items(JsonParser.parseString(json), LootOutputsTest::table, tag -> TAGS.getOrDefault(tag, Set.of()));
    }

    @Test
    void collectsItemEntries() {
        assertEquals(Set.of("minecraft:raw_iron"), itemsOf("""
                {"type":"minecraft:block","pools":[{"rolls":1,"entries":[{"type":"minecraft:item","name":"minecraft:raw_iron"}]}]}"""));
    }

    @Test
    void collectsItemsInsideAlternativesAndOtherGroups() {
        assertEquals(Set.of("minecraft:a", "minecraft:b", "minecraft:c"), itemsOf("""
                {"pools":[{"entries":[
                  {"type":"minecraft:alternatives","children":[
                    {"type":"minecraft:item","name":"minecraft:a"},
                    {"type":"minecraft:group","children":[
                      {"type":"minecraft:item","name":"minecraft:b"},
                      {"type":"minecraft:item","name":"minecraft:c"}]}]}]}]}"""));
    }

    @Test
    void ignoresFunctionsAndConditionsThatMerelyMentionNames() {
        assertEquals(Set.of("minecraft:raw_iron"), itemsOf("""
                {"pools":[{"entries":[{"type":"minecraft:item","name":"minecraft:raw_iron",
                  "modifier":[{"type":"minecraft:apply_bonus","enchantment":"minecraft:fortune"}],
                  "condition":{"type":"minecraft:match_tool","name":"minecraft:diamond"}}]}]}"""));
    }

    @Test
    void expandsTagEntries() {
        assertEquals(Set.of("minecraft:oak_log", "minecraft:birch_log"), itemsOf("""
                {"pools":[{"entries":[{"type":"minecraft:tag","name":"minecraft:logs","expand":true}]}]}"""));
    }

    @Test
    void followsNestedTableReferencesAndInlineTables() {
        assertEquals(Set.of("minecraft:gold_nugget", "minecraft:dirt"), itemsOf("""
                {"pools":[{"entries":[
                  {"type":"minecraft:loot_table","value":"mod:nested"},
                  {"type":"minecraft:loot_table","value":{"pools":[{"entries":[{"type":"minecraft:item","name":"minecraft:dirt"}]}]}}]}]}"""));
    }

    @Test
    void tablesThatReferenceEachOtherTerminate() {
        assertEquals(Set.of("minecraft:stick"), itemsOf("""
                {"pools":[{"entries":[{"type":"minecraft:loot_table","value":"mod:cyclic_a"}]}]}"""));
    }

    @Test
    void anUnknownNestedTableContributesNothing() {
        assertEquals(Set.of(), itemsOf("""
                {"pools":[{"entries":[{"type":"minecraft:loot_table","value":"mod:missing"}]}]}"""));
    }
}
