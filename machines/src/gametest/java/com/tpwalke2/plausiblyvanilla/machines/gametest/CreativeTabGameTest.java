package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.content.breaker.SpawnerHeart;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.testsupport.CreativeTabs;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Server game tests: where Machines' items sit in the vanilla creative tabs (#67). */
public class CreativeTabGameTest {
    private static final List<String> MACHINES =
            Stream.of("ore_grinder", "item_press", "block_breaker", "block_placer", "mob_farm").map(CreativeTabGameTest::id).toList();
    /** By machine, then tier in vanilla menu order: iron before gold, unlike {@code GrindingTier}. */
    private static final List<String> TOOLS = Stream.of("grinding_gear", "printing_platen", "breaker_head", "placer_arm")
            .flatMap(tool -> Stream.of("wood", "stone", "iron", "gold", "diamond", "netherite").map(tier -> id(tool + "_" + tier)))
            .toList();
    /** The shipped order of {@code #plausiblyvanilla_machines:spawner_heart_mobs}. */
    private static final List<String> HEART_MOBS = Stream.of("zombie", "skeleton", "spider", "cave_spider", "silverfish",
            "blaze", "magma_cube").map(mob -> "minecraft:" + mob).toList();

    @GameTest
    public void everyItemIsInATabAndInSearch(GameTestHelper helper) {
        helper.assertValueEqual(CreativeTabs.unlisted(helper.getLevel(), ModInfo.MOD_ID), List.of(), "items missing from creative");
        helper.succeed();
    }

    @GameTest
    public void theMachinesFollowTheBlastFurnaceInFunctionalBlocks(GameTestHelper helper) {
        assertFollows(helper, "functional_blocks", Items.BLAST_FURNACE, MACHINES);
    }

    @GameTest
    public void theMachinesFollowTheFurnaceInRedstoneBlocks(GameTestHelper helper) {
        assertFollows(helper, "redstone_blocks", Items.FURNACE, MACHINES);
    }

    @GameTest
    public void theToolItemsFollowTheNetheriteHoeByMachineThenTier(GameTestHelper helper) {
        assertFollows(helper, "tools_and_utilities", Items.NETHERITE_HOE, TOOLS);
    }

    @GameTest
    public void theBlazePowerCoreFollowsTheHeavyCore(GameTestHelper helper) {
        assertFollows(helper, "ingredients", Items.HEAVY_CORE, List.of(id("blaze_power_core")));
    }

    @GameTest
    public void oneHeartPerAllowedMobFollowsTheCreakingHeartInTagOrder(GameTestHelper helper) {
        List<ItemStack> hearts = CreativeTabs.following(helper.getLevel(), CreativeTabs.vanillaTab("spawn_eggs"),
                Items.CREAKING_HEART, HEART_MOBS.size());
        helper.assertValueEqual(hearts.stream().map(SpawnerHeart::mobId).toList(),
                HEART_MOBS.stream().map(Optional::of).toList(), "mobs of the Hearts after the Creaking Heart");
        for (ItemStack heart : hearts) {
            helper.assertTrue(SpawnerHeart.isHeart(heart), "is a Heart");
            helper.assertTrue(heart.get(DataComponents.CUSTOM_DATA).copyTag().contains(SpawnerHeart.SPAWN_DATA_KEY), "carries SpawnData");
            helper.assertValueEqual(heart.get(DataComponents.CUSTOM_MODEL_DATA).strings(),
                    List.of(SpawnerHeart.mobId(heart).orElseThrow()), "icon stamp");
        }
        // Search holds those Heart stacks and no other, so no plain one anywhere.
        List<ItemStack> searched = CreativeModeTabs.searchTab().getDisplayItems().stream().filter(SpawnerHeart::isHeart).toList();
        helper.assertValueEqual(searched.size(), HEART_MOBS.size(), "Hearts in search");
        helper.assertTrue(searched.stream().allMatch(heart -> SpawnerHeart.mobId(heart).isPresent()), "no plain Heart in search");
        helper.succeed();
    }

    private static void assertFollows(GameTestHelper helper, String tab, Item anchor, List<String> expected) {
        helper.assertValueEqual(
                CreativeTabs.idsFollowing(helper.getLevel(), CreativeTabs.vanillaTab(tab), anchor, expected.size()),
                expected, "items after " + anchor + " in " + tab);
        helper.succeed();
    }

    private static String id(String path) {
        return ModInfo.MOD_ID + ":" + path;
    }
}
