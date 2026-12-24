package com.tpwalke2.plausiblyvanilla.machines.core.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class GrindingTierTest {
    @Test
    void laddersFollowVanillaOrder() {
        assertEquals(List.of("wood", "stone", "gold", "iron", "diamond", "netherite"),
                Arrays.stream(GrindingTier.values()).map(GrindingTier::id).toList());
    }

    @Test
    void durabilityIsPickaxeTimesMultiplier() {
        assertEquals(206, GrindingTier.WOOD.maxDamage()); // 59 * 3.5 = 206.5, floored
        assertEquals(5463, GrindingTier.DIAMOND.maxDamage()); // 1561 * 3.5 = 5463.5
        assertEquals(7108, GrindingTier.NETHERITE.maxDamage()); // 2031 * 3.5 = 7108.5
    }

    @Test
    void everyTierHasPositiveStats() {
        for (GrindingTier tier : GrindingTier.values()) {
            assertTrue(tier.maxDamage() > 0, tier.id() + " durability");
            assertTrue(tier.enchantability() > 0, tier.id() + " enchantability");
        }
    }

    @Test
    void itemPathNamesTheTier() {
        assertEquals("grinding_gear_iron", GrindingTier.IRON.itemPath());
    }

    @Test
    void placerArmPathNamesTheTier() {
        assertEquals("placer_arm_iron", GrindingTier.IRON.placerArmPath());
    }

    @Test
    void breakerHeadPathNamesTheTier() {
        assertEquals("breaker_head_iron", GrindingTier.IRON.breakerHeadPath());
    }
}
