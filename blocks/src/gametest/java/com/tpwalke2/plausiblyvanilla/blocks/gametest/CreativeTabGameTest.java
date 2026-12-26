package com.tpwalke2.plausiblyvanilla.blocks.gametest;

import com.tpwalke2.plausiblyvanilla.blocks.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.testsupport.CreativeTabs;
import java.util.List;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;

/** Server game tests: where Blocks' items sit in the vanilla creative tabs (#67). */
public class CreativeTabGameTest {
    /** The ticket's shape order, as id formats; kept apart from {@code GlassShape}, which has another. */
    private static final List<String> SHAPES =
            List.of("%s_stairs", "%s_slab", "%s_bricks", "%s_brick_stairs", "%s_brick_slab", "chiseled_%s");
    /** Plain first, then vanilla's creative-menu color order. */
    private static final List<String> TYPES = Stream.concat(Stream.of("glass"), Stream.of("white", "light_gray", "gray",
            "black", "brown", "red", "orange", "yellow", "lime", "green", "cyan", "light_blue", "blue", "purple", "magenta",
            "pink").map(color -> color + "_stained_glass")).toList();

    @GameTest
    public void everyItemIsInATabAndInSearch(GameTestHelper helper) {
        helper.assertValueEqual(CreativeTabs.unlisted(helper.getLevel(), ModInfo.MOD_ID), List.of(), "items missing from creative");
        helper.succeed();
    }

    @GameTest
    public void theQuartzDoorAndTrapdoorFollowTheSmoothQuartzSlab(GameTestHelper helper) {
        helper.assertValueEqual(
                CreativeTabs.idsFollowing(helper.getLevel(), CreativeTabs.vanillaTab("building_blocks"), Items.SMOOTH_QUARTZ_SLAB, 2),
                List.of(id("quartz_door"), id("quartz_trapdoor")), "after Smooth Quartz Slab");
        helper.succeed();
    }

    @GameTest
    public void theGlassFamilyFollowsThePinkStainedGlassPaneByShapeThenColor(GameTestHelper helper) {
        List<String> expected = SHAPES.stream()
                .flatMap(shape -> TYPES.stream().map(type -> id(shape.formatted(type))))
                .toList();
        helper.assertValueEqual(expected.size(), 102, "glass blocks");
        helper.assertValueEqual(
                CreativeTabs.idsFollowing(helper.getLevel(), CreativeTabs.vanillaTab("colored_blocks"),
                        Items.STAINED_GLASS_PANE.pick(DyeColor.PINK), expected.size()),
                expected, "after Pink Stained Glass Pane");
        helper.succeed();
    }

    private static String id(String path) {
        return ModInfo.MOD_ID + ":" + path;
    }
}
