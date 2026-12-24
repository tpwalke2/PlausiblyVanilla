package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;

/** Server game test: the mod boots in a real server and registries are populated. */
public class SmokeGameTest {
    @GameTest
    public void modLoadsAndRegistriesArePopulated(GameTestHelper helper) {
        if (!FabricLoader.getInstance().isModLoaded(ModInfo.MOD_ID)) {
            helper.fail("Mod '" + ModInfo.MOD_ID + "' is not loaded");
            return;
        }
        if (!BuiltInRegistries.ITEM.containsKey(Items.DIAMOND.builtInRegistryHolder().key().identifier()) || BuiltInRegistries.BLOCK.size() == 0) {
            helper.fail("Registries are not populated");
            return;
        }
        helper.succeed();
    }
}
