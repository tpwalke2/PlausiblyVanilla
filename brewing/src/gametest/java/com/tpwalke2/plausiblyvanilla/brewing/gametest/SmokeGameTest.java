package com.tpwalke2.plausiblyvanilla.brewing.gametest;

import com.tpwalke2.plausiblyvanilla.brewing.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.testsupport.Siblings;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.gametest.framework.GameTestHelper;

/** Server game test: the mod boots in a real server on its own. */
public class SmokeGameTest {
    @GameTest
    public void modLoadsWithoutItsSiblings(GameTestHelper helper) {
        helper.assertTrue(FabricLoader.getInstance().isModLoaded(ModInfo.MOD_ID), ModInfo.MOD_ID + " is loaded");
        helper.assertValueEqual(Siblings.loaded(ModInfo.MOD_ID), List.of(), "sibling mods on this mod's own server");
        helper.succeed();
    }
}
