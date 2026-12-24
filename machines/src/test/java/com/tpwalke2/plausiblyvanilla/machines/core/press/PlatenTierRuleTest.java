package com.tpwalke2.plausiblyvanilla.machines.core.press;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import java.util.List;
import org.junit.jupiter.api.Test;

class PlatenTierRuleTest {
    @Test
    void theHighestIngredientTierWins() {
        List<GrindingTier> tiers = List.of(GrindingTier.WOOD, GrindingTier.DIAMOND, GrindingTier.IRON);
        assertEquals(GrindingTier.DIAMOND, PlatenTierRule.required(tiers, 2, 2));
    }

    @Test
    void ingredientsDefaultToWoodAndSmallGridsNeedNothingMore() {
        assertEquals(GrindingTier.WOOD, PlatenTierRule.required(List.of(GrindingTier.WOOD), 2, 2));
        assertEquals(GrindingTier.WOOD, PlatenTierRule.required(List.of(), 1, 1));
    }

    @Test
    void aLargeGridNeedsAtLeastStone() {
        assertEquals(GrindingTier.STONE, PlatenTierRule.required(List.of(GrindingTier.WOOD), 3, 3));
        assertEquals(GrindingTier.STONE, PlatenTierRule.required(List.of(GrindingTier.WOOD), 1, 3));
        assertEquals(GrindingTier.STONE, PlatenTierRule.required(List.of(GrindingTier.WOOD), 3, 1));
    }

    @Test
    void aLargeGridNeverLowersAHigherIngredientTier() {
        assertEquals(GrindingTier.NETHERITE, PlatenTierRule.required(List.of(GrindingTier.NETHERITE), 3, 3));
        assertEquals(GrindingTier.GOLD, PlatenTierRule.required(List.of(GrindingTier.GOLD), 3, 3));
    }
}
