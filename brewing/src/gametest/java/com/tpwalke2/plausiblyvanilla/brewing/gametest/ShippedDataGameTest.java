package com.tpwalke2.plausiblyvanilla.brewing.gametest;

import com.tpwalke2.plausiblyvanilla.brewing.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.testsupport.LoadCheck;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** Server game test: every recipe, loot table and advancement the mod ships is present in the running server. */
public class ShippedDataGameTest {
    @GameTest
    public void everyShippedDataFileIsLoaded(GameTestHelper helper) {
        helper.assertValueEqual(LoadCheck.missing(helper.getLevel().getServer(), ModInfo.MOD_ID), List.of(), "shipped data missing from the server");
        helper.succeed();
    }
}
