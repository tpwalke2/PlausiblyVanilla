package com.tpwalke2.plausiblyvanilla.brewing.gametest;

import com.tpwalke2.plausiblyvanilla.brewing.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.testsupport.CreativeTabs;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;

/** Server game tests: where Brewing's items sit in the vanilla creative tabs (#67). */
public class CreativeTabGameTest {
    /** The shared check itself, on a namespace with an item no tab holds: vanilla's air. */
    @GameTest
    public void theSharedCheckReportsAnItemInNoTab(GameTestHelper helper) {
        List<String> unlisted = CreativeTabs.unlisted(helper.getLevel(), "minecraft");
        helper.assertTrue(unlisted.contains("minecraft:air is in no tab"), "air reported: " + unlisted);
        helper.assertFalse(unlisted.contains("minecraft:stone is in no tab"), "stone is listed");
        helper.succeed();
    }

    @GameTest
    public void everyItemIsInATabAndInSearch(GameTestHelper helper) {
        helper.assertValueEqual(CreativeTabs.unlisted(helper.getLevel(), ModInfo.MOD_ID), List.of(), "items missing from creative");
        helper.succeed();
    }

    @GameTest
    public void theScaleFollowsPhantomMembrane(GameTestHelper helper) {
        helper.assertValueEqual(
                CreativeTabs.idsFollowing(helper.getLevel(), CreativeTabs.vanillaTab("ingredients"), Items.PHANTOM_MEMBRANE, 1),
                List.of("plausiblyvanilla_brewing:silverfish_scale"), "after Phantom Membrane");
        helper.succeed();
    }
}
