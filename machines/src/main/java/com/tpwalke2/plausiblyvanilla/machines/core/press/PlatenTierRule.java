package com.tpwalke2.plausiblyvanilla.machines.core.press;

import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import java.util.Collection;

/**
 * The lowest Printing Platen tier that may press a recipe: the highest tier among its ingredients (each
 * item defaults to wood; datapack tags raise it), and at least stone for any recipe that needs more
 * than a 2x2 grid.
 */
public final class PlatenTierRule {
    /** Largest recipe footprint a wooden platen presses. */
    public static final int SMALL_GRID = 2;

    private PlatenTierRule() {}

    /**
     * @param ingredientTiers the tier each ingredient item asks for
     * @param width           recipe footprint width in the grid, empty margins trimmed
     * @param height          recipe footprint height in the grid, empty margins trimmed
     */
    public static GrindingTier required(Collection<GrindingTier> ingredientTiers, int width, int height) {
        GrindingTier required = ingredientTiers.stream().max(Enum::compareTo).orElse(GrindingTier.WOOD);
        boolean needsLargeGrid = width > SMALL_GRID || height > SMALL_GRID;
        return needsLargeGrid && required.compareTo(GrindingTier.STONE) < 0 ? GrindingTier.STONE : required;
    }
}
