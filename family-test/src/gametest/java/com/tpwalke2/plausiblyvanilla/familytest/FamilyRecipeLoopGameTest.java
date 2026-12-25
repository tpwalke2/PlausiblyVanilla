package com.tpwalke2.plausiblyvanilla.familytest;

import com.tpwalke2.plausiblyvanilla.machines.core.grinding.NoLoop;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Server game tests: no chain of recipes our mods ship leads back to its own input, across mods too. Vanilla
 * recipes and brewing are left out; loops through those are reviewed by hand.
 */
public class FamilyRecipeLoopGameTest {
    /** Recipe ids on a loop we want and know to be harmless, each with its reason. None today. */
    private static final Set<String> HARMLESS = Set.of();

    @GameTest
    public void noShippedRecipeLeadsBackToItsOwnInput(GameTestHelper helper) {
        List<NoLoop.Edge> recipes = ShippedRecipes.edges(helper.getLevel(), Family.mods());
        for (String known : List.of(Family.MACHINES + ":blaze_power_core", Family.MACHINES + ":grinding/ore_iron",
                Family.BLOCKS + ":quartz_door", Family.BLOCKS + ":quartz_trapdoor", Family.BLOCKS + ":chiseled_glass")) {
            helper.assertTrue(recipes.stream().anyMatch(recipe -> recipe.id().equals(known)), known + " is checked");
        }
        Set<String> looping = new TreeSet<>(NoLoop.rejected(recipes));
        looping.removeAll(HARMLESS);
        helper.assertValueEqual(looping, Set.of(), "recipes on a loop");
        helper.succeed();
    }

    /** The test mod crafts blaze powder back into a blaze rod, which Machines grinds into powder. */
    @GameTest
    public void aLoopAcrossTwoModsAndTwoStationsIsReported(GameTestHelper helper) {
        List<String> mods = new ArrayList<>(Family.mods());
        mods.add(Family.TEST_MOD_ID);
        Set<String> looping = NoLoop.rejected(ShippedRecipes.edges(helper.getLevel(), mods));
        helper.assertTrue(looping.containsAll(Set.of(
                Family.TEST_MOD_ID + ":blaze_rod_from_powder",
                Family.MACHINES + ":grinding/blaze_rod_stone",
                Family.MACHINES + ":grinding/blaze_rod_iron",
                Family.MACHINES + ":grinding/blaze_rod_diamond",
                Family.MACHINES + ":grinding/blaze_rod_netherite")), "the blaze loop is reported: " + looping);
        helper.succeed();
    }
}
