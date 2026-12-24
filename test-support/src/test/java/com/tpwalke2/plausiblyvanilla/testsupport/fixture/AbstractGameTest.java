package com.tpwalke2.plausiblyvanilla.testsupport.fixture;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** Cannot be an entrypoint itself; its test runs through each subclass. */
public abstract class AbstractGameTest {
    @GameTest
    public void passes(GameTestHelper helper) {
        helper.succeed();
    }
}
