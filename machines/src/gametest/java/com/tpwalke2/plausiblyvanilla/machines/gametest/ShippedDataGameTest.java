package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.gametest.fixture.FixtureMachine;
import com.tpwalke2.plausiblyvanilla.testsupport.LoadCheck;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** Server game tests: every recipe, loot table and advancement the mod ships is present in the running server. */
public class ShippedDataGameTest {
    @GameTest
    public void everyShippedDataFileIsLoaded(GameTestHelper helper) {
        helper.assertValueEqual(LoadCheck.missing(helper.getLevel().getServer(), ModInfo.MOD_ID), List.of(), "shipped data missing from the server");
        helper.succeed();
    }

    /** The test mod ships two recipes vanilla skips without failing the load: a pre-1.21 folder name, and an upper-case file name. */
    @GameTest
    public void filesTheServerSkipsAreReported(GameTestHelper helper) {
        helper.assertValueEqual(LoadCheck.missing(helper.getLevel().getServer(), FixtureMachine.TEST_MOD_ID),
                List.of("data/plausiblyvanilla_machines-test/recipe/Wrong_Case.json", "data/plausiblyvanilla_machines-test/recipes/wrong_folder.json"), "test mod data missing from the server");
        helper.succeed();
    }
}
