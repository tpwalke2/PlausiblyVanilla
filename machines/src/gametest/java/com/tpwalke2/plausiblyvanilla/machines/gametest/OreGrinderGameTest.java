package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.content.grinder.GrindingLoot;
import com.tpwalke2.plausiblyvanilla.machines.content.grinder.GrindingRecipe;
import com.tpwalke2.plausiblyvanilla.machines.content.grinder.GrindingRecipes;
import com.tpwalke2.plausiblyvanilla.machines.content.efficiency.FuelEfficiency;
import com.tpwalke2.plausiblyvanilla.machines.content.grinder.OreGrinder;
import com.tpwalke2.plausiblyvanilla.machines.content.grinder.OreGrinderBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import com.tpwalke2.plausiblyvanilla.machines.core.grinding.OreGrinderTuning;
import com.tpwalke2.plausiblyvanilla.testsupport.LogCapture;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Server game tests for the Ore Grinder (ticket 07): one happy path per shipped ore, the tier gate,
 * Fortune, Reserve spend, hoppers, the no-loop rule and loud failure on a missing loot table.
 * Netherite gear stands in wherever a test is not about the tier: it meets every gate and is fast.
 */
public class OreGrinderGameTest {
    private static final BlockPos MACHINE = new BlockPos(2, 2, 2);
    private static final int INPUT = OreGrinderBlockEntity.INPUT;
    private static final int FUEL = OreGrinderBlockEntity.FUEL;
    private static final int OUTPUT = OreGrinderBlockEntity.OUTPUT;
    private static final int GEAR = OreGrinderBlockEntity.GEAR;
    private static final int FORTUNE_SAMPLES = 2000;

    // ---- happy path per ore -------------------------------------------------------------------------

    @GameTest(maxTicks = 150)
    public void grindsCoalOre(GameTestHelper helper) {
        grinds(helper, Items.COAL_ORE, Items.COAL, 1);
    }

    @GameTest(maxTicks = 150)
    public void grindsCopperOre(GameTestHelper helper) {
        grinds(helper, Items.COPPER_ORE, Items.RAW_COPPER, 2); // 2-5 before Fortune
    }

    @GameTest(maxTicks = 150)
    public void grindsIronOre(GameTestHelper helper) {
        grinds(helper, Items.IRON_ORE, Items.RAW_IRON, 1);
    }

    @GameTest(maxTicks = 150)
    public void grindsDeepslateIronOre(GameTestHelper helper) {
        grinds(helper, Items.DEEPSLATE_IRON_ORE, Items.RAW_IRON, 1);
    }

    @GameTest(maxTicks = 150)
    public void grindsGoldOre(GameTestHelper helper) {
        grinds(helper, Items.GOLD_ORE, Items.RAW_GOLD, 1);
    }

    @GameTest(maxTicks = 150)
    public void grindsRedstoneOre(GameTestHelper helper) {
        grinds(helper, Items.REDSTONE_ORE, Items.REDSTONE, 4);
    }

    @GameTest(maxTicks = 150)
    public void grindsLapisOre(GameTestHelper helper) {
        grinds(helper, Items.LAPIS_ORE, Items.LAPIS_LAZULI, 4);
    }

    @GameTest(maxTicks = 150)
    public void grindsDiamondOre(GameTestHelper helper) {
        grinds(helper, Items.DIAMOND_ORE, Items.DIAMOND, 1);
    }

    @GameTest(maxTicks = 150)
    public void grindsEmeraldOre(GameTestHelper helper) {
        grinds(helper, Items.EMERALD_ORE, Items.EMERALD, 1);
    }

    @GameTest(maxTicks = 150)
    public void grindsNetherGoldOre(GameTestHelper helper) {
        grinds(helper, Items.NETHER_GOLD_ORE, Items.GOLD_NUGGET, 2);
    }

    @GameTest(maxTicks = 150)
    public void grindsNetherQuartzOre(GameTestHelper helper) {
        grinds(helper, Items.NETHER_QUARTZ_ORE, Items.QUARTZ, 1);
    }

    private static void grinds(GameTestHelper helper, Item ore, Item expected, int minimumCount) {
        OreGrinderBlockEntity machine = placeMachine(helper);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(INPUT, new ItemStack(ore));
        machine.setItem(GEAR, gear(GrindingTier.NETHERITE));
        helper.succeedWhen(() -> {
            ItemStack output = machine.getItem(OUTPUT);
            helper.assertTrue(output.is(expected), "output is " + expected + ", found " + output);
            helper.assertTrue(output.getCount() >= minimumCount, "at least " + minimumCount + ", found " + output.getCount());
            helper.assertTrue(machine.getItem(INPUT).isEmpty(), "ore consumed");
            helper.assertValueEqual(machine.reserveUnits(), 19, "Reserve spent one unit (20 - 1)");
            helper.assertValueEqual(machine.getItem(GEAR).getDamageValue(), 1, "gear wore by one");
        });
    }

    // ---- tier gate ----------------------------------------------------------------------------------

    @GameTest(maxTicks = 80)
    public void gearBelowTheRecipeTierDoesNotRunAndSpendsNothing(GameTestHelper helper) {
        OreGrinderBlockEntity machine = placeMachine(helper);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(INPUT, new ItemStack(Items.DIAMOND_ORE)); // needs iron gear
        machine.setItem(GEAR, gear(GrindingTier.STONE));
        helper.runAfterDelay(60, () -> {
            helper.assertFalse(machine.isWorking(), "stone gear cannot grind diamond ore");
            helper.assertValueEqual(machine.getItem(INPUT).getCount(), 1, "ore kept");
            helper.assertTrue(machine.getItem(OUTPUT).isEmpty(), "no output");
            helper.assertValueEqual(machine.reserveUnits(), 20, "no Reserve spent");
            helper.assertValueEqual(machine.getItem(GEAR).getDamageValue(), 0, "gear unworn");
            helper.succeed();
        });
    }

    @GameTest
    public void recipeTiersGateByTheVanillaLadder(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack diamondOre = new ItemStack(Items.DIAMOND_ORE);
        ItemStack ironOre = new ItemStack(Items.IRON_ORE);
        helper.assertTrue(GrindingRecipes.find(level, diamondOre, gear(GrindingTier.IRON)).isPresent(), "iron gear grinds diamond ore");
        helper.assertTrue(GrindingRecipes.find(level, diamondOre, gear(GrindingTier.GOLD)).isEmpty(), "gold gear is below iron");
        helper.assertTrue(GrindingRecipes.find(level, ironOre, gear(GrindingTier.STONE)).isPresent(), "stone gear grinds iron ore");
        helper.assertTrue(GrindingRecipes.find(level, ironOre, gear(GrindingTier.WOOD)).isEmpty(), "wood gear is below stone");
        helper.succeed();
    }

    @GameTest
    public void netheriteGearIsAHardGateForTopRecipes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack netheriteOnly = new ItemStack(Items.AMETHYST_BLOCK); // test datapack: min_tier netherite
        helper.assertTrue(GrindingRecipes.find(level, netheriteOnly, gear(GrindingTier.DIAMOND)).isEmpty(), "diamond gear is not enough");
        helper.assertTrue(GrindingRecipes.find(level, netheriteOnly, gear(GrindingTier.NETHERITE)).isPresent(), "netherite gear is");
        // Shipped example: blaze rods pay out more powder on better gear; the best recipe the gear meets wins.
        ItemStack rod = new ItemStack(Items.BLAZE_ROD);
        helper.assertTrue(GrindingRecipes.find(level, rod, gear(GrindingTier.WOOD)).isEmpty(), "wood gear cannot grind blaze rods");
        helper.assertValueEqual(tierOf(level, rod, GrindingTier.STONE), GrindingTier.STONE, "stone gear uses the stone recipe");
        helper.assertValueEqual(tierOf(level, rod, GrindingTier.GOLD), GrindingTier.STONE, "gold gear sits between stone and iron");
        helper.assertValueEqual(tierOf(level, rod, GrindingTier.DIAMOND), GrindingTier.DIAMOND, "diamond gear uses the diamond recipe");
        helper.assertValueEqual(tierOf(level, rod, GrindingTier.NETHERITE), GrindingTier.NETHERITE, "netherite gear uses the top recipe");
        helper.succeed();
    }

    private static GrindingTier tierOf(ServerLevel level, ItemStack input, GrindingTier gear) {
        return GrindingRecipes.find(level, input, gear(gear)).orElseThrow().recipe().minTier();
    }

    @GameTest(maxTicks = 150)
    public void blazeRodsGrindToPowderByTier(GameTestHelper helper) {
        OreGrinderBlockEntity machine = placeMachine(helper);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(INPUT, new ItemStack(Items.BLAZE_ROD));
        machine.setItem(GEAR, gear(GrindingTier.STONE));
        helper.succeedWhen(() -> {
            helper.assertTrue(machine.getItem(OUTPUT).is(Items.BLAZE_POWDER), "powder");
            helper.assertValueEqual(machine.getItem(OUTPUT).getCount(), 2, "stone recipe: 2 powder");
        });
    }

    // ---- Fortune and loot ---------------------------------------------------------------------------

    @GameTest(maxTicks = 100)
    public void fortuneRaisesYield(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack ore = new ItemStack(Items.IRON_ORE);
        ItemStack plain = gear(GrindingTier.NETHERITE);
        ItemStack lucky = enchanted(level, gear(GrindingTier.NETHERITE), Enchantments.FORTUNE, 3);
        GrindingRecipe recipe = GrindingRecipes.find(level, ore, plain).orElseThrow().recipe();
        double meanPlain = meanCount(level, recipe, ore, plain);
        double meanLucky = meanCount(level, recipe, ore, lucky);
        helper.assertTrue(meanPlain == 1.0, "no Fortune yields exactly 1 raw iron, mean " + meanPlain);
        // Vanilla ore_drops at Fortune III averages 2.2 (outcomes 1,1,2,3,4); allow sampling noise.
        helper.assertTrue(meanLucky > 2.0 && meanLucky < 2.4, "Fortune III mean should be near 2.2, was " + meanLucky);
        helper.assertTrue(meanLucky > meanPlain * 2.0, "Fortune III more than doubles the yield");
        helper.succeed();
    }

    @GameTest
    public void silkTouchOnTheGearNeverReachesTheLootTable(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // A recipe that points straight at the vanilla table, which has a Silk Touch branch.
        GrindingRecipe vanillaTable = new GrindingRecipe(Ingredient.of(Items.IRON_ORE), GrindingTier.WOOD,
                ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("blocks/iron_ore")));
        ItemStack gear = enchanted(level, enchanted(level, gear(GrindingTier.NETHERITE), Enchantments.FORTUNE, 3),
                Enchantments.SILK_TOUCH, 1);
        List<ItemStack> drops = GrindingLoot.roll(level, helper.absolutePos(MACHINE), vanillaTable, new ItemStack(Items.IRON_ORE), gear).orElseThrow();
        helper.assertFalse(drops.isEmpty(), "dropped something");
        for (ItemStack drop : drops) {
            helper.assertTrue(drop.is(Items.RAW_IRON), "Silk Touch must not give back the ore block, got " + drop);
        }
        helper.succeed();
    }

    private static double meanCount(ServerLevel level, GrindingRecipe recipe, ItemStack ore, ItemStack gear) {
        long total = 0;
        for (int i = 0; i < FORTUNE_SAMPLES; i++) {
            for (ItemStack drop : GrindingLoot.roll(level, BlockPos.ZERO, recipe, ore, gear).orElseThrow()) {
                total += drop.getCount();
            }
        }
        return (double) total / FORTUNE_SAMPLES;
    }

    @GameTest(maxTicks = 150)
    public void gearFortuneAppliesInTheMachine(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        OreGrinderBlockEntity machine = placeMachine(helper);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(INPUT, new ItemStack(Items.REDSTONE_ORE));
        machine.setItem(GEAR, enchanted(level, gear(GrindingTier.NETHERITE), Enchantments.FORTUNE, 3));
        // Redstone is 4-5 base plus 0-3 from Fortune III: output is a fresh roll, so just bound it.
        helper.succeedWhen(() -> {
            ItemStack output = machine.getItem(OUTPUT);
            helper.assertTrue(output.is(Items.REDSTONE), "redstone");
            helper.assertTrue(output.getCount() >= 4 && output.getCount() <= 8, "4..8 redstone, found " + output.getCount());
        });
    }

    // ---- loop rule, missing tables ------------------------------------------------------------------

    @GameTest
    public void recipesThatFeedBackIntoTheirOwnInputAreRejected(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack gear = gear(GrindingTier.NETHERITE);
        // Test datapack: poppy -> dandelion and dandelion -> poppy (a chain); allium -> allium (direct).
        helper.assertTrue(GrindingRecipes.find(level, new ItemStack(Items.POPPY), gear).isEmpty(), "chained loop, first link");
        helper.assertTrue(GrindingRecipes.find(level, new ItemStack(Items.DANDELION), gear).isEmpty(), "chained loop, second link");
        helper.assertTrue(GrindingRecipes.find(level, new ItemStack(Items.ALLIUM), gear).isEmpty(), "direct loop");
        helper.assertTrue(GrindingRecipes.find(level, new ItemStack(Items.IRON_ORE), gear).isPresent(), "shipped recipes are unaffected");
        helper.succeed();
    }

    @GameTest(maxTicks = 60)
    public void aRejectedRecipeNeverRunsInTheMachine(GameTestHelper helper) {
        OreGrinderBlockEntity machine = placeMachine(helper);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(INPUT, new ItemStack(Items.ALLIUM));
        machine.setItem(GEAR, gear(GrindingTier.NETHERITE));
        helper.runAfterDelay(40, () -> {
            helper.assertFalse(machine.isWorking(), "loop recipe does not run");
            helper.assertValueEqual(machine.getItem(INPUT).getCount(), 1, "input kept");
            helper.assertTrue(machine.getItem(OUTPUT).isEmpty(), "no output");
            helper.succeed();
        });
    }

    @GameTest
    public void aMissingLootTableDisablesTheRecipeLoudly(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // Test datapack: cornflower -> plausiblyvanilla_machines-test:grinding/does_not_exist.
        try (LogCapture log = new LogCapture(ModInfo.MOD_ID + "/" + ModInfo.LOG_GRINDING)) {
            GrindingRecipe missing = new GrindingRecipe(Ingredient.of(Items.CORNFLOWER), GrindingTier.WOOD,
                    ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath("plausiblyvanilla_machines-test", "grinding/does_not_exist")));
            Optional<List<ItemStack>> drops = GrindingLoot.roll(level, helper.absolutePos(MACHINE), missing,
                    new ItemStack(Items.CORNFLOWER), gear(GrindingTier.NETHERITE));
            helper.assertTrue(drops.isEmpty(), "a missing table is a failure, not an empty drop list");
            helper.assertTrue(log.errors().stream().anyMatch(line -> line.contains("does_not_exist")),
                    "the miss was logged as an error naming the table: " + log.errors());
        }
        helper.assertTrue(GrindingRecipes.find(level, new ItemStack(Items.CORNFLOWER), gear(GrindingTier.NETHERITE)).isEmpty(),
                "a recipe whose table is missing is disabled");
        helper.succeed();
    }

    // ---- machine base: hoppers, comparator, slots ---------------------------------------------------

    @GameTest(maxTicks = 200)
    public void hoppersFeedOreAndPowderAndDrainTheResult(GameTestHelper helper) {
        OreGrinderBlockEntity machine = placeMachine(helper);
        machine.setItem(GEAR, gear(GrindingTier.NETHERITE));
        placeHopper(helper, MACHINE.above(), Direction.DOWN);
        placeHopper(helper, MACHINE.east(), Direction.WEST);
        placeHopper(helper, MACHINE.below(), Direction.NORTH);
        helper.getBlockEntity(MACHINE.above(), HopperBlockEntity.class).setItem(0, new ItemStack(Items.IRON_ORE));
        helper.getBlockEntity(MACHINE.east(), HopperBlockEntity.class).setItem(0, new ItemStack(Items.BLAZE_POWDER, 2));
        HopperBlockEntity bottom = helper.getBlockEntity(MACHINE.below(), HopperBlockEntity.class);
        helper.succeedWhen(() -> {
            helper.assertTrue(bottom.countItem(Items.RAW_IRON) >= 1, "raw iron drained by the bottom hopper");
            helper.assertValueEqual(bottom.countItem(Items.BLAZE_POWDER), 0, "bottom never drains fuel");
            helper.assertValueEqual(machine.reserveUnits(), 19, "Reserve spent one unit");
        });
    }

    @GameTest
    public void hoppersAndPlayersOnlyInsertWhatTheMachineCanUse(GameTestHelper helper) {
        OreGrinderBlockEntity machine = placeMachine(helper);
        helper.assertTrue(machine.canPlaceItem(INPUT, new ItemStack(Items.IRON_ORE)), "ore is an input");
        helper.assertFalse(machine.canPlaceItem(INPUT, new ItemStack(Items.STONE)), "stone has no grinding recipe");
        helper.assertTrue(machine.canPlaceItem(GEAR, gear(GrindingTier.WOOD)), "gear slot takes gear");
        helper.assertFalse(machine.canPlaceItem(GEAR, new ItemStack(Items.IRON_PICKAXE)), "a pickaxe is not Grinding gear");
        helper.assertFalse(machine.canPlaceItem(OUTPUT, new ItemStack(Items.RAW_IRON)), "output is take-only");
        for (Direction face : Direction.values()) {
            for (int slot : machine.getSlotsForFace(face)) {
                helper.assertFalse(slot == GEAR, "no hopper face reaches the gear slot (" + face + ")");
            }
        }
        helper.succeed();
    }

    @GameTest(maxTicks = 60)
    public void litWhileGrindingAndComparatorReadsTheContents(GameTestHelper helper) {
        helper.setBlock(MACHINE.east().below(), Blocks.STONE);
        OreGrinderBlockEntity machine = placeMachine(helper);
        BlockPos comparator = MACHINE.east();
        helper.setBlock(comparator, Blocks.COMPARATOR.defaultBlockState().setValue(ComparatorBlock.FACING, Direction.WEST));
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(INPUT, new ItemStack(Items.IRON_ORE, 32));
        machine.setItem(GEAR, gear(GrindingTier.NETHERITE));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertBlockProperty(MACHINE, MachineBlock.LIT, true))
                .thenWaitUntil(() -> helper.assertTrue(
                        helper.getBlockEntity(comparator, ComparatorBlockEntity.class).getOutputSignal() > 0, "comparator reads the machine"))
                .thenSucceed();
    }

    @GameTest
    public void shippedTuningIsRead(GameTestHelper helper) {
        helper.assertValueEqual(Tunings.current().getInt(OreGrinderTuning.BASE_TICKS, -1), 300, "base_ticks");
        helper.assertValueEqual(Tunings.current().getDouble(OreGrinderTuning.TIME_MULTIPLIER, -1), 0.8, "time_multiplier");
        helper.assertValueEqual(Tunings.current().getInt(OreGrinderTuning.FUEL_COST, -1), 1, "fuel_cost");
        helper.assertValueEqual(Tunings.current().getInt(OreGrinderTuning.FUEL_SURCHARGE_PER_EFFICIENCY, -1), 1, "fuel_surcharge_per_efficiency_level");
        helper.succeed();
    }

    @GameTest
    public void grinderBlockAndRecipeAreRegistered(GameTestHelper helper) {
        helper.assertFalse(OreGrinder.block() == Blocks.AIR, "block registered");
        helper.assertTrue(BuiltInRegistries.ITEM.getValue(OreGrinder.id()) != Items.AIR, "item registered");
        helper.assertTrue(helper.getLevel().recipeAccess().getRecipes().stream()
                        .anyMatch(holder -> holder.id().identifier().equals(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "ore_grinder"))),
                "crafting recipe loaded");
        helper.succeed();
    }

    // ---- Efficiency ---------------------------------------------------------------------------------

    @GameTest(maxTicks = 200)
    public void efficiencyGrindsSoonerAndCostsMoreFuel(GameTestHelper helper) {
        // Wooden gear takes 120 ticks plain and 20 with Efficiency III: at tick 60 only the latter is done.
        OreGrinderBlockEntity plain = loaded(helper, new BlockPos(1, 2, 2), gear(GrindingTier.WOOD));
        OreGrinderBlockEntity efficient = loaded(helper, new BlockPos(4, 2, 2),
                enchanted(helper.getLevel(), gear(GrindingTier.WOOD), Enchantments.EFFICIENCY, 3));
        helper.runAfterDelay(60, () -> {
            helper.assertFalse(efficient.getItem(OUTPUT).isEmpty(), "Efficiency gear is done");
            helper.assertTrue(plain.getItem(OUTPUT).isEmpty(), "plain gear is still grinding");
        });
        helper.succeedWhen(() -> {
            helper.assertFalse(plain.getItem(OUTPUT).isEmpty(), "plain gear finished");
            helper.assertValueEqual(plain.reserveUnits(), 19, "plain: the 1-unit baseline");
            helper.assertValueEqual(efficient.reserveUnits(), 16, "Efficiency III: 1 + 3 units");
        });
    }

    @GameTest(maxTicks = 100)
    public void fuelEfficiencyCutsTheEfficiencySurchargeButNotTheBaseline(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack gear = enchanted(level, gear(GrindingTier.NETHERITE), Enchantments.EFFICIENCY, 3);
        OreGrinderBlockEntity machine = loaded(helper, MACHINE, enchanted(level, gear, FuelEfficiency.ENCHANTMENT, 2));
        helper.succeedWhen(() -> {
            helper.assertFalse(machine.getItem(OUTPUT).isEmpty(), "grind finished");
            helper.assertValueEqual(machine.reserveUnits(), 17, "1 + ceil(3 x 0.5) = 3 units");
        });
    }

    private static OreGrinderBlockEntity loaded(GameTestHelper helper, BlockPos pos, ItemStack gear) {
        helper.setBlock(pos, OreGrinder.block());
        OreGrinderBlockEntity machine = helper.getBlockEntity(pos, OreGrinderBlockEntity.class);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(INPUT, new ItemStack(Items.COAL_ORE)); // wooden gear can grind it
        machine.setItem(GEAR, gear);
        return machine;
    }

    // ---- helpers ------------------------------------------------------------------------------------

    private static OreGrinderBlockEntity placeMachine(GameTestHelper helper) {
        helper.setBlock(MACHINE, OreGrinder.block());
        return helper.getBlockEntity(MACHINE, OreGrinderBlockEntity.class);
    }

    private static void placeHopper(GameTestHelper helper, BlockPos pos, Direction facing) {
        helper.setBlock(pos, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, facing));
    }

    private static ItemStack gear(GrindingTier tier) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, tier.itemPath())));
    }

    private static ItemStack enchanted(ServerLevel level, ItemStack stack, ResourceKey<Enchantment> enchantment, int levelValue) {
        Holder<Enchantment> holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment);
        ItemEnchantments.Mutable all = new ItemEnchantments.Mutable(stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        all.set(holder, levelValue);
        stack.set(DataComponents.ENCHANTMENTS, all.toImmutable());
        return stack;
    }
}
