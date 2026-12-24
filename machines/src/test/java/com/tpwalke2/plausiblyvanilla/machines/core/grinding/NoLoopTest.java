package com.tpwalke2.plausiblyvanilla.machines.core.grinding;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class NoLoopTest {
    private static NoLoop.Edge edge(String id, Set<String> inputs, Set<String> outputs) {
        return new NoLoop.Edge(id, inputs, outputs);
    }

    @Test
    void independentRecipesAreAccepted() {
        assertEquals(Set.of(), NoLoop.rejected(List.of(
                edge("iron", Set.of("iron_ore"), Set.of("raw_iron")),
                edge("gold", Set.of("gold_ore"), Set.of("raw_gold")))));
    }

    @Test
    void aRecipeOutputtingItsOwnInputIsRejected() {
        assertEquals(Set.of("self"), NoLoop.rejected(List.of(
                edge("self", Set.of("raw_iron"), Set.of("raw_iron")),
                edge("fine", Set.of("iron_ore"), Set.of("raw_iron")))));
    }

    @Test
    void aChainBackToTheInputRejectsEveryRecipeOnTheLoop() {
        assertEquals(Set.of("a", "b", "c"), NoLoop.rejected(List.of(
                edge("a", Set.of("x"), Set.of("y")),
                edge("b", Set.of("y"), Set.of("z")),
                edge("c", Set.of("z"), Set.of("x")),
                edge("bystander", Set.of("x"), Set.of("w")))));
    }

    @Test
    void aRecipeFeedingALoopWithoutBeingOnItIsAccepted() {
        assertEquals(Set.of("a", "b"), NoLoop.rejected(List.of(
                edge("a", Set.of("x"), Set.of("y")),
                edge("b", Set.of("y"), Set.of("x")),
                edge("entry", Set.of("w"), Set.of("x")))));
    }

    @Test
    void anyMatchingInputOrOutputCountsForMultiItemRecipes() {
        assertEquals(Set.of("ores"), NoLoop.rejected(List.of(
                edge("ores", Set.of("iron_ore", "deepslate_iron_ore"), Set.of("raw_iron", "deepslate_iron_ore")))));
    }
}
