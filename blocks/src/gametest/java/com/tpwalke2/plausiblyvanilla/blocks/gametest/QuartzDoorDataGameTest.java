package com.tpwalke2.plausiblyvanilla.blocks.gametest;

import static com.tpwalke2.plausiblyvanilla.blocks.gametest.QuartzBlocks.door;
import static com.tpwalke2.plausiblyvanilla.blocks.gametest.QuartzBlocks.place;
import static com.tpwalke2.plausiblyvanilla.blocks.gametest.QuartzBlocks.trapdoor;

import com.tpwalke2.plausiblyvanilla.blocks.content.quartz.QuartzDoors;
import com.tpwalke2.plausiblyvanilla.blocks.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.testsupport.GameTestPlayers;
import java.util.Collections;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Server game tests: recipes, recipe unlocks, drops, tags and properties of the quartz door and trapdoor. */
public class QuartzDoorDataGameTest {
    private static final BlockPos PLACED = new BlockPos(2, 2, 2);
    private static final int QUARTZ_PER_RECIPE = 6;

    // ---- recipes -------------------------------------------------------------------------------------

    @GameTest
    public void sixQuartzCraftThreeDoors(GameTestHelper helper) {
        assertCrafts(helper, 2, 3, door().asItem(), 3);
        helper.succeed();
    }

    @GameTest
    public void sixQuartzCraftTwoTrapdoors(GameTestHelper helper) {
        assertCrafts(helper, 3, 2, trapdoor().asItem(), 2);
        helper.succeed();
    }

    private static void assertCrafts(GameTestHelper helper, int width, int height, Item result, int count) {
        CraftingInput grid = CraftingInput.of(width, height, Collections.nCopies(QUARTZ_PER_RECIPE, new ItemStack(Items.QUARTZ)));
        var match = helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, grid, helper.getLevel());
        helper.assertTrue(match.isPresent(), width + "x" + height + " quartz matches a recipe");
        ItemStack crafted = match.get().value().assemble(grid);
        helper.assertTrue(crafted.is(result) && crafted.getCount() == count, "crafts " + count + " " + result + ", got " + crafted);
    }

    @GameTest
    public void obtainingQuartzUnlocksBothRecipesWithoutAToast(GameTestHelper helper) {
        ServerPlayer player = GameTestPlayers.joined(helper);
        helper.assertFalse(knows(player, QuartzDoors.DOOR_PATH), "door recipe starts locked");
        helper.assertFalse(knows(player, QuartzDoors.TRAPDOOR_PATH), "trapdoor recipe starts locked");

        GameTestPlayers.obtain(player, new ItemStack(Items.QUARTZ));
        helper.assertTrue(knows(player, QuartzDoors.DOOR_PATH), "quartz unlocks the door recipe");
        helper.assertTrue(knows(player, QuartzDoors.TRAPDOOR_PATH), "quartz unlocks the trapdoor recipe");

        List<String> visible = helper.getLevel().getServer().getAdvancements().getAllAdvancements().stream()
                .filter(advancement -> advancement.id().getNamespace().equals(ModInfo.MOD_ID))
                .filter(advancement -> advancement.value().display().isPresent())
                .map(advancement -> advancement.id().toString())
                .toList();
        helper.assertValueEqual(visible, List.of(), "advancements a player would see");
        helper.succeed();
    }

    private static boolean knows(ServerPlayer player, String recipePath) {
        return player.getRecipeBook().contains(ResourceKey.create(Registries.RECIPE, QuartzBlocks.id(recipePath)));
    }

    // ---- drops ---------------------------------------------------------------------------------------

    @GameTest
    public void breakingEitherHalfDropsOneDoor(GameTestHelper helper) {
        for (BlockPos half : List.of(PLACED, PLACED.above())) {
            place(helper, door(), PLACED);
            breakWithDrops(helper, half);
            helper.assertBlockPresent(Blocks.AIR, PLACED);
            helper.assertBlockPresent(Blocks.AIR, PLACED.above());
            assertDropped(helper, door().asItem());
        }
        helper.succeed();
    }

    @GameTest
    public void breakingTheTrapdoorDropsIt(GameTestHelper helper) {
        place(helper, trapdoor(), PLACED);
        breakWithDrops(helper, PLACED);
        assertDropped(helper, trapdoor().asItem());
        helper.succeed();
    }

    private static void breakWithDrops(GameTestHelper helper, BlockPos pos) {
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
    }

    /** One of {@code item} lies around, nothing else. Clears it for the next check. */
    private static void assertDropped(GameTestHelper helper, Item item) {
        helper.assertItemEntityCountIs(item, PLACED, 3.0, 1);
        helper.killAllEntities();
    }

    // ---- tags and properties -------------------------------------------------------------------------

    @GameTest
    public void bothAreTaggedAsVanillaCounterpartsButNotAsWooden(GameTestHelper helper) {
        BlockState door = door().defaultBlockState();
        BlockState trapdoor = trapdoor().defaultBlockState();
        ItemStack doorItem = new ItemStack(door());
        ItemStack trapdoorItem = new ItemStack(trapdoor());
        helper.assertTrue(door.is(BlockTags.DOORS) && doorItem.is(BlockItemTags.DOORS.item()), "door is in #doors");
        helper.assertTrue(trapdoor.is(BlockTags.TRAPDOORS) && trapdoorItem.is(BlockItemTags.TRAPDOORS.item()), "trapdoor is in #trapdoors");
        helper.assertTrue(door.is(BlockTags.MOB_INTERACTABLE_DOORS), "door is in #mob_interactable_doors");
        helper.assertFalse(door.is(BlockTags.WOODEN_DOORS) || doorItem.is(BlockItemTags.WOODEN_DOORS.item()), "door is not in #wooden_doors");
        helper.assertFalse(trapdoor.is(BlockTags.WOODEN_TRAPDOORS) || trapdoorItem.is(BlockItemTags.WOODEN_TRAPDOORS.item()),
                "trapdoor is not in #wooden_trapdoors");
        for (BlockState state : List.of(door, trapdoor)) {
            helper.assertTrue(state.is(BlockTags.MINEABLE_WITH_PICKAXE), state + " is mined with a pickaxe");
            helper.assertTrue(state.is(BlockTags.BLOCKS_MOTION), state + " blocks motion, as vanilla doors do");
        }
        helper.succeed();
    }

    @GameTest
    public void bothBreakAndSoundLikeAQuartzBlock(GameTestHelper helper) {
        BlockState quartz = Blocks.QUARTZ_BLOCK.defaultBlockState();
        for (Block block : List.of(door(), trapdoor())) {
            BlockState state = block.defaultBlockState();
            helper.assertValueEqual(state.getDestroySpeed(helper.getLevel(), helper.absolutePos(PLACED)),
                    quartz.getDestroySpeed(helper.getLevel(), helper.absolutePos(PLACED)), block + " hardness");
            helper.assertTrue(state.requiresCorrectToolForDrops(), block + " needs a pickaxe to drop");
            helper.assertValueEqual(state.getSounds(), quartz.getSounds(), block + " sounds");
        }
        helper.succeed();
    }
}
