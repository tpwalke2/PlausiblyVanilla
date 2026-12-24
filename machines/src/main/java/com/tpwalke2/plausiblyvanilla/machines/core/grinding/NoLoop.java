package com.tpwalke2.plausiblyvanilla.machines.core.grinding;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * The no-loop rule: no grinding recipe may produce its own input, directly or through a chain of
 * recipes, because a hopper could then run it forever for free ore. A recipe is rejected when any of
 * its outputs can reach any of its inputs by following recipes (zero steps included).
 */
public final class NoLoop {
    private NoLoop() {}

    /** One recipe as a graph edge: item ids it accepts and every item id it can produce. */
    public record Edge(String id, Set<String> inputs, Set<String> outputs) {}

    /** Ids of the recipes that sit on a loop. Recipes that only feed into a loop are not rejected. */
    public static Set<String> rejected(Collection<Edge> recipes) {
        Map<String, Set<String>> next = new HashMap<>();
        for (Edge recipe : recipes) {
            for (String input : recipe.inputs()) {
                next.computeIfAbsent(input, k -> new HashSet<>()).addAll(recipe.outputs());
            }
        }
        Set<String> rejected = new LinkedHashSet<>();
        for (Edge recipe : recipes) {
            if (reachesAny(recipe.outputs(), recipe.inputs(), next)) {
                rejected.add(recipe.id());
            }
        }
        return rejected;
    }

    private static boolean reachesAny(Set<String> from, Set<String> targets, Map<String, Set<String>> next) {
        Set<String> seen = new HashSet<>(from);
        Deque<String> queue = new ArrayDeque<>(from);
        while (!queue.isEmpty()) {
            String item = queue.poll();
            if (targets.contains(item)) {
                return true;
            }
            for (String following : next.getOrDefault(item, Set.of())) {
                if (seen.add(following)) {
                    queue.add(following);
                }
            }
        }
        return false;
    }
}
