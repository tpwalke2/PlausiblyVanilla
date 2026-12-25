package com.tpwalke2.plausiblyvanilla.familytest;

import com.tpwalke2.plausiblyvanilla.testsupport.LoadCheck;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** Server game test: every shipped mod loads next to its siblings, with all its data. */
public class FamilyLoadGameTest {
    @GameTest
    public void everyModLoadsWithAllItsData(GameTestHelper helper) {
        helper.assertTrue(Family.mods().containsAll(List.of(Family.MACHINES, Family.BREWING, Family.BLOCKS)), "every mod is loaded: " + Family.mods());
        for (String mod : Family.mods()) {
            helper.assertValueEqual(LoadCheck.missing(helper.getLevel().getServer(), mod), List.of(), mod + " data missing from the server");
        }
        helper.succeed();
    }
}
