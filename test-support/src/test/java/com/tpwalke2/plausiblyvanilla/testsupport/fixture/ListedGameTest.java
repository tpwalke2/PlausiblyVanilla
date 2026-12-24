package com.tpwalke2.plausiblyvanilla.testsupport.fixture;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class ListedGameTest {
    @GameTest
    public void passes(GameTestHelper helper) {
        helper.succeed();
    }
}
