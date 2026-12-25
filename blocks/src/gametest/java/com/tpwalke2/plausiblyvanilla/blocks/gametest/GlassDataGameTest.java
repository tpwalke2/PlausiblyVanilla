package com.tpwalke2.plausiblyvanilla.blocks.gametest;

import static com.tpwalke2.plausiblyvanilla.blocks.gametest.GlassBlocks.VANILLA;

import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassTable;
import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassVariant;
import com.tpwalke2.plausiblyvanilla.blocks.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.testsupport.GameTestPlayers;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Server game tests over every glass block: ids, recipes, recipe unlocks, drops and tags. */
public class GlassDataGameTest {
    private static final BlockPos POS = new BlockPos(2, 2, 2);

    @GameTest
    public void theTableHoldsEverySpecifiedBlock(GameTestHelper helper) {
        Set<Block> specified = VANILLA.keySet().stream().flatMap(glass -> GlassBlocks.shapes(glass).stream()).collect(Collectors.toSet());
        Set<Block> inTable = GlassTable.VARIANTS.stream().map(GlassVariant::block).collect(Collectors.toSet());
        helper.assertValueEqual(inTable, specified, "blocks in the glass table");
        helper.succeed();
    }

    // ---- recipes -------------------------------------------------------------------------------------

    @GameTest
    public void everyShapeIsCraftedAtItsVanillaRatio(GameTestHelper helper) {
        VANILLA.forEach((glass, vanilla) -> {
            assertCrafts(helper, vanilla, List.of("###"), GlassBlocks.slab(glass), 6);
            assertCrafts(helper, vanilla, List.of("#  ", "## ", "###"), GlassBlocks.stairs(glass), 4);
            assertCrafts(helper, vanilla, List.of("##", "##"), GlassBlocks.bricks(glass), 4);
            assertCrafts(helper, GlassBlocks.bricks(glass), List.of("###"), GlassBlocks.brickSlab(glass), 6);
            assertCrafts(helper, GlassBlocks.bricks(glass), List.of("#  ", "## ", "###"), GlassBlocks.brickStairs(glass), 4);
            assertCrafts(helper, GlassBlocks.slab(glass), List.of("#", "#"), GlassBlocks.chiseled(glass), 1);
        });
        helper.succeed();
    }

    private static void assertCrafts(GameTestHelper helper, Block ingredient, List<String> pattern, Block result, int count) {
        List<ItemStack> grid = new ArrayList<>();
        for (String row : pattern) {
            row.chars().forEach(cell -> grid.add(cell == '#' ? new ItemStack(ingredient) : ItemStack.EMPTY));
        }
        CraftingInput input = CraftingInput.of(pattern.getFirst().length(), pattern.size(), grid);
        Crafting.assertCrafts(helper, input, result, count);
    }

    @GameTest
    public void glassIsMadeAtTheCraftingTableOnly(GameTestHelper helper) {
        Collection<RecipeHolder<?>> recipes = helper.getLevel().recipeAccess().getRecipes();
        List<String> elsewhere = recipes.stream()
                .filter(recipe -> recipe.id().identifier().getNamespace().equals(ModInfo.MOD_ID))
                .filter(recipe -> recipe.value().getType() != RecipeType.CRAFTING)
                .map(recipe -> recipe.id().identifier().toString())
                .toList();
        helper.assertValueEqual(elsewhere, List.of(), "recipes for another station");
        helper.succeed();
    }

    /** That none of these shows a toast is checked for the whole mod in {@link QuartzDoorDataGameTest}. */
    @GameTest
    public void eachRecipeUnlocksOnItsDirectIngredient(GameTestHelper helper) {
        VANILLA.forEach((glass, vanilla) -> {
            assertUnlocks(helper, glass, vanilla, List.of(GlassBlocks.slab(glass), GlassBlocks.stairs(glass), GlassBlocks.bricks(glass)));
            assertUnlocks(helper, glass, GlassBlocks.bricks(glass), List.of(GlassBlocks.brickSlab(glass), GlassBlocks.brickStairs(glass)));
            assertUnlocks(helper, glass, GlassBlocks.slab(glass), List.of(GlassBlocks.chiseled(glass)));
        });
        helper.succeed();
    }

    /** A new player who obtains {@code ingredient} knows the recipes for {@code unlocked} and for no other shape. */
    private static void assertUnlocks(GameTestHelper helper, String glass, Block ingredient, List<Block> unlocked) {
        ServerPlayer player = GameTestPlayers.joined(helper);
        GameTestPlayers.obtain(player, new ItemStack(ingredient));
        Set<Block> known = VANILLA.keySet().stream()
                .flatMap(any -> GlassBlocks.shapes(any).stream())
                .filter(shape -> player.getRecipeBook().contains(ResourceKey.create(Registries.RECIPE, BuiltInRegistries.BLOCK.getKey(shape))))
                .collect(Collectors.toSet());
        helper.assertValueEqual(known, Set.copyOf(unlocked), "recipes unlocked by " + ingredient);
    }

    // ---- drops ---------------------------------------------------------------------------------------

    @GameTest
    public void everyShapeDropsItselfWithSilkTouchOnly(GameTestHelper helper) {
        ItemStack bare = new ItemStack(Items.DIAMOND_PICKAXE);
        ItemStack silkTouch = bare.copy();
        silkTouch.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
        VANILLA.forEach((glass, vanilla) -> {
            assertDrops(helper, vanilla.defaultBlockState(), bare, 0);
            assertDrops(helper, vanilla.defaultBlockState(), silkTouch, 1);
            for (Block shape : GlassBlocks.shapes(glass)) {
                for (BlockState state : shape.getStateDefinition().getPossibleStates()) {
                    boolean twoSlabs = state.hasProperty(SlabBlock.TYPE) && state.getValue(SlabBlock.TYPE) == SlabType.DOUBLE;
                    assertDrops(helper, state, bare, 0);
                    assertDrops(helper, state, silkTouch, twoSlabs ? 2 : 1);
                }
            }
        });
        helper.succeed();
    }

    private static void assertDrops(GameTestHelper helper, BlockState state, ItemStack tool, int count) {
        List<ItemStack> drops = Block.getDrops(state, helper.getLevel(), helper.absolutePos(POS), null, null, tool);
        helper.assertTrue(drops.stream().allMatch(drop -> drop.is(state.getBlock().asItem())), state + " drops only itself, got " + drops);
        helper.assertValueEqual(drops.stream().mapToInt(ItemStack::getCount).sum(), count, "drops of " + state + " mined with " + tool);
    }

    // ---- tags ----------------------------------------------------------------------------------------

    @GameTest
    public void everyShapeIsTaggedAsItsVanillaCounterpart(GameTestHelper helper) {
        for (String glass : VANILLA.keySet()) {
            for (Block shape : GlassBlocks.shapes(glass)) {
                BlockState state = shape.defaultBlockState();
                ItemStack item = new ItemStack(shape);
                boolean slab = GlassBlocks.slabs(glass).contains(shape);
                boolean stairs = GlassBlocks.stairBlocks(glass).contains(shape);
                helper.assertValueEqual(state.is(BlockTags.SLABS), slab, shape + " in block tag #slabs");
                helper.assertValueEqual(item.is(BlockItemTags.SLABS.item()), slab, shape + " in item tag #slabs");
                helper.assertValueEqual(state.is(BlockTags.STAIRS), stairs, shape + " in block tag #stairs");
                helper.assertValueEqual(item.is(BlockItemTags.STAIRS.item()), stairs, shape + " in item tag #stairs");
                helper.assertTrue(state.is(BlockTags.IMPERMEABLE), shape + " is in #impermeable");
                helper.assertTrue(state.is(BlockTags.BLOCKS_MOTION_NO_LEAVES), shape + " is in #blocks_motion_no_leaves");
            }
        }
        helper.succeed();
    }
}
