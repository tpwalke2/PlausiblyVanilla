package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.content.efficiency.FuelEfficiency;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.content.press.GhostGrid;
import com.tpwalke2.plausiblyvanilla.machines.content.press.ItemPress;
import com.tpwalke2.plausiblyvanilla.machines.content.press.ItemPressBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.content.press.ItemPressMenu;
import com.tpwalke2.plausiblyvanilla.machines.content.press.PressCraft;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import com.tpwalke2.plausiblyvanilla.machines.core.press.ItemPressTuning;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.resources.ResourceKey;

/**
 * Server game tests for the Item Press (ticket 09): the happy path, hopper feeding, the platen tier
 * gate, exact-item matching, fuel cost (surcharge and Fuel Efficiency), remainders, special recipes,
 * and the ghost grid's storage. A stone platen stands in wherever a test is not about the tier: it is
 * the lowest tier that presses a 3x3 recipe.
 */
public class ItemPressGameTest {
    private static final BlockPos MACHINE = new BlockPos(2, 2, 2);
    private static final int FUEL = ItemPressBlockEntity.FUEL;
    private static final int FIRST_OUTPUT = ItemPressBlockEntity.FIRST_OUTPUT;
    private static final int PLATEN = ItemPressBlockEntity.PLATEN;

    private static final List<Integer> CRAFTING_TABLE_CELLS = List.of(0, 1, 3, 4); // 2x2 square of planks
    private static final List<Integer> ALL_BUT_CENTRE = List.of(0, 1, 2, 3, 5, 6, 7, 8); // furnace ring

    // ---- happy path ---------------------------------------------------------------------------------

    @GameTest(maxTicks = 150)
    public void pressCraftsTheGhostRecipeAndSpendsReserve(GameTestHelper helper) {
        ItemPressBlockEntity press = place(helper);
        ghost(press, Items.OAK_PLANKS, CRAFTING_TABLE_CELLS);
        press.setItem(0, new ItemStack(Items.OAK_PLANKS, 4));
        press.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        press.setItem(PLATEN, platen(GrindingTier.STONE));
        helper.succeedWhen(() -> {
            helper.assertTrue(press.getItem(FIRST_OUTPUT).is(Items.CRAFTING_TABLE), "crafting table pressed, found " + press.getItem(FIRST_OUTPUT));
            helper.assertTrue(press.getItem(0).isEmpty(), "four planks consumed");
            helper.assertValueEqual(press.reserveUnits(), 18, "Reserve spent 1 + 4 ingredients / 3 = 2 units");
            helper.assertValueEqual(press.getItem(PLATEN).getDamageValue(), 1, "platen wore by one");
            helper.assertValueEqual(ghostCount(press), 4, "the ghost grid is a pattern: never consumed");
        });
    }

    @GameTest(maxTicks = 300)
    public void pressRepeatsWhileInputsLast(GameTestHelper helper) {
        ItemPressBlockEntity press = place(helper);
        ghost(press, Items.OAK_PLANKS, CRAFTING_TABLE_CELLS);
        press.setItem(0, new ItemStack(Items.OAK_PLANKS, 8));
        press.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        press.setItem(PLATEN, platen(GrindingTier.NETHERITE));
        helper.succeedWhen(() -> {
            helper.assertValueEqual(press.getItem(FIRST_OUTPUT).getCount(), 2, "two crafts from eight planks");
            helper.assertTrue(press.getItem(0).isEmpty(), "all planks used");
        });
    }

    @GameTest(maxTicks = 150)
    public void hoppersFeedTheIngredientsAndDrainTheResult(GameTestHelper helper) {
        ItemPressBlockEntity press = place(helper);
        ghost(press, Items.OAK_PLANKS, CRAFTING_TABLE_CELLS);
        press.setItem(PLATEN, platen(GrindingTier.NETHERITE));
        placeHopper(helper, MACHINE.above(), Direction.DOWN);
        placeHopper(helper, MACHINE.east(), Direction.WEST);
        placeHopper(helper, MACHINE.below(), Direction.NORTH);
        helper.getBlockEntity(MACHINE.above(), HopperBlockEntity.class).setItem(0, new ItemStack(Items.OAK_PLANKS, 4));
        helper.getBlockEntity(MACHINE.east(), HopperBlockEntity.class).setItem(0, new ItemStack(Items.BLAZE_POWDER));
        HopperBlockEntity bottom = helper.getBlockEntity(MACHINE.below(), HopperBlockEntity.class);
        helper.succeedWhen(() -> {
            helper.assertTrue(bottom.countItem(Items.CRAFTING_TABLE) >= 1, "crafting table drained by the bottom hopper");
            helper.assertValueEqual(press.reserveUnits(), 18, "Reserve spent");
        });
    }

    @GameTest
    public void hoppersAndPlayersOnlyInsertWhatTheGhostGridAllows(GameTestHelper helper) {
        ItemPressBlockEntity press = place(helper);
        helper.assertFalse(press.canPlaceItem(0, new ItemStack(Items.OAK_PLANKS)), "an empty grid accepts no ingredient");
        ghost(press, Items.OAK_PLANKS, CRAFTING_TABLE_CELLS);
        helper.assertTrue(press.canPlaceItem(0, new ItemStack(Items.OAK_PLANKS)), "planks are in the pattern");
        helper.assertFalse(press.canPlaceItem(0, new ItemStack(Items.SPRUCE_PLANKS)), "spruce planks are not the pattern's planks");
        helper.assertTrue(press.canPlaceItem(PLATEN, platen(GrindingTier.WOOD)), "platen slot takes platens");
        helper.assertFalse(press.canPlaceItem(PLATEN, new ItemStack(Items.IRON_PICKAXE)), "a pickaxe is not a Printing Platen");
        helper.assertFalse(press.canPlaceItem(FIRST_OUTPUT, new ItemStack(Items.OAK_PLANKS)), "outputs are take-only");
        for (Direction face : Direction.values()) {
            for (int slot : press.getSlotsForFace(face)) {
                helper.assertFalse(slot == PLATEN, "no hopper face reaches the platen slot (" + face + ")");
            }
        }
        helper.succeed();
    }

    // ---- platen tier gate ---------------------------------------------------------------------------

    @GameTest(maxTicks = 100)
    public void aPlatenBelowTheRecipeTierDoesNotRunAndSpendsNothing(GameTestHelper helper) {
        ItemPressBlockEntity press = place(helper);
        ghost(press, Items.COBBLESTONE, ALL_BUT_CENTRE); // furnace: a 3x3 recipe needs stone
        press.setItem(0, new ItemStack(Items.COBBLESTONE, 8));
        press.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        press.setItem(PLATEN, platen(GrindingTier.WOOD));
        helper.runAfterDelay(70, () -> {
            helper.assertFalse(press.isWorking(), "a wooden platen cannot press a 3x3 recipe");
            helper.assertValueEqual(press.getItem(0).getCount(), 8, "ingredients kept");
            helper.assertTrue(press.getItem(FIRST_OUTPUT).isEmpty(), "no output");
            helper.assertValueEqual(press.reserveUnits(), 20, "no Reserve spent");
            helper.assertValueEqual(press.getItem(PLATEN).getDamageValue(), 0, "platen unworn");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 150)
    public void aStonePlatenPressesA3x3RecipeAndTheSurchargeCountsIngredients(GameTestHelper helper) {
        ItemPressBlockEntity press = place(helper);
        ghost(press, Items.COBBLESTONE, ALL_BUT_CENTRE);
        press.setItem(0, new ItemStack(Items.COBBLESTONE, 8));
        press.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        press.setItem(PLATEN, platen(GrindingTier.STONE));
        helper.succeedWhen(() -> {
            helper.assertTrue(press.getItem(FIRST_OUTPUT).is(Items.FURNACE), "furnace");
            helper.assertValueEqual(press.reserveUnits(), 17, "1 + 8 ingredients / 3 = 3 units");
        });
    }

    @GameTest
    public void ingredientTagsRaiseTheRequiredTier(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.assertValueEqual(requiredTier(level, Items.OAK_PLANKS, CRAFTING_TABLE_CELLS), GrindingTier.WOOD, "planks 2x2: default wood");
        helper.assertValueEqual(requiredTier(level, Items.COBBLESTONE, ALL_BUT_CENTRE), GrindingTier.STONE, "furnace: 3x3 needs stone");
        helper.assertValueEqual(requiredTier(level, Items.IRON_INGOT, List.of(0, 1, 2, 3, 4, 5, 6, 7, 8)), GrindingTier.IRON, "iron block: iron ingots");
        helper.assertValueEqual(requiredTier(level, Items.DIAMOND, List.of(0, 1, 2, 3, 4, 5, 6, 7, 8)), GrindingTier.DIAMOND, "diamond block: diamonds");
        helper.assertValueEqual(requiredTier(level, Items.NETHERITE_INGOT, List.of(0, 1, 2, 3, 4, 5, 6, 7, 8)), GrindingTier.NETHERITE, "netherite block: ingots");
        helper.succeed();
    }

    private static GrindingTier requiredTier(ServerLevel level, Item item, List<Integer> cells) {
        GhostGrid grid = new GhostGrid(null);
        cells.forEach(cell -> grid.setItem(cell, new ItemStack(item)));
        return PressCraft.resolve(RecipeManager.createCheck(RecipeType.CRAFTING), level, grid).orElseThrow().requiredTier();
    }

    // ---- exact matching -----------------------------------------------------------------------------

    @GameTest(maxTicks = 100)
    public void aNearMissInputNeverCrafts(GameTestHelper helper) {
        ItemPressBlockEntity press = place(helper);
        ghost(press, Items.OAK_PLANKS, CRAFTING_TABLE_CELLS);
        ItemStack renamed = new ItemStack(Items.OAK_PLANKS, 4);
        renamed.set(DataComponents.CUSTOM_NAME, Component.literal("Fancy"));
        press.setItem(0, renamed); // setItem bypasses the hopper and slot checks, as a stale stack would
        press.setItem(1, new ItemStack(Items.SPRUCE_PLANKS, 4));
        press.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        press.setItem(PLATEN, platen(GrindingTier.NETHERITE));
        helper.runAfterDelay(60, () -> {
            helper.assertFalse(press.isWorking(), "a renamed or different item is not the ghost item");
            helper.assertValueEqual(press.getItem(0).getCount(), 4, "renamed planks kept");
            helper.assertValueEqual(press.getItem(1).getCount(), 4, "spruce planks kept");
            helper.assertTrue(press.getItem(FIRST_OUTPUT).isEmpty(), "no output");
            helper.assertValueEqual(press.reserveUnits(), 20, "no Reserve spent");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 150)
    public void aGhostItemWithAComponentMatchesOnlyTheSameComponent(GameTestHelper helper) {
        ItemPressBlockEntity press = place(helper);
        for (int cell : CRAFTING_TABLE_CELLS) {
            ItemStack named = new ItemStack(Items.OAK_PLANKS);
            named.set(DataComponents.CUSTOM_NAME, Component.literal("Fancy"));
            press.ghosts().setItem(cell, named);
        }
        helper.assertFalse(press.canPlaceItem(0, new ItemStack(Items.OAK_PLANKS)), "plain planks are not the named ghost");
        ItemStack namedStack = new ItemStack(Items.OAK_PLANKS, 4);
        namedStack.set(DataComponents.CUSTOM_NAME, Component.literal("Fancy"));
        helper.assertTrue(press.canPlaceItem(0, namedStack), "the same name matches");
        press.setItem(0, namedStack);
        press.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        press.setItem(PLATEN, platen(GrindingTier.NETHERITE));
        helper.succeedWhen(() -> helper.assertTrue(press.getItem(FIRST_OUTPUT).is(Items.CRAFTING_TABLE), "crafted from the named planks"));
    }

    @GameTest
    public void specialRecipesArePressedOnlyWhenADatapackAllowsThem(GameTestHelper helper) {
        GhostGrid grid = new GhostGrid(null);
        grid.setItem(0, new ItemStack(Items.PAPER));
        grid.setItem(1, new ItemStack(Items.GUNPOWDER)); // firework rocket: result depends on the ingredients
        helper.assertTrue(PressCraft.resolve(RecipeManager.createCheck(RecipeType.CRAFTING), helper.getLevel(), grid).isEmpty(),
                "special recipes are excluded by default");
        // Test datapack lists shield in #plausiblyvanilla_machines:item_press/allow_special.
        GhostGrid decorated = new GhostGrid(null);
        decorated.setItem(0, new ItemStack(Items.SHIELD)); // shield decoration: a special recipe
        decorated.setItem(1, new ItemStack(Items.BANNER.asList().get(0)));
        helper.assertTrue(PressCraft.resolve(RecipeManager.createCheck(RecipeType.CRAFTING), helper.getLevel(), decorated).isPresent(),
                "a special recipe whose result the datapack allows is pressed");
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void aGridThatMatchesNoRecipeIdlesAndSpendsNothing(GameTestHelper helper) {
        ItemPressBlockEntity press = place(helper);
        press.ghosts().setItem(0, new ItemStack(Items.DIAMOND));
        press.ghosts().setItem(8, new ItemStack(Items.DIRT));
        press.setItem(0, new ItemStack(Items.DIAMOND, 4));
        press.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        press.setItem(PLATEN, platen(GrindingTier.NETHERITE));
        helper.runAfterDelay(50, () -> {
            helper.assertFalse(press.isWorking(), "no recipe, no work");
            helper.assertValueEqual(press.reserveUnits(), 20, "no Reserve spent");
            helper.succeed();
        });
    }

    // ---- fuel efficiency, remainders ----------------------------------------------------------------

    @GameTest
    public void platensTakeFuelEfficiency(GameTestHelper helper) {
        TagKey<Item> tag = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "enchantable/fuel_efficiency"));
        for (GrindingTier tier : GrindingTier.values()) {
            helper.assertTrue(platen(tier).is(tag), tier.id() + " platen is in the Fuel Efficiency tag");
        }
        helper.succeed();
    }

    @GameTest(maxTicks = 150)
    public void fuelEfficiencyCutsTheSurchargeOnly(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemPressBlockEntity press = place(helper);
        ghost(press, Items.COBBLESTONE, ALL_BUT_CENTRE); // surcharge 8 / 3 = 2
        press.setItem(0, new ItemStack(Items.COBBLESTONE, 8));
        press.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        ItemStack efficient = platen(GrindingTier.STONE);
        Holder<Enchantment> holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "fuel_efficiency")));
        ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        enchantments.set(holder, 3); // x0.25: surcharge 2 -> 1
        efficient.set(DataComponents.ENCHANTMENTS, enchantments.toImmutable());
        press.setItem(PLATEN, efficient);
        helper.succeedWhen(() -> {
            helper.assertTrue(press.getItem(FIRST_OUTPUT).is(Items.FURNACE), "furnace");
            helper.assertValueEqual(press.reserveUnits(), 18, "baseline 1 + reduced surcharge 1");
        });
    }

    @GameTest(maxTicks = 150)
    public void remaindersGoToTheOutputs(GameTestHelper helper) {
        ItemPressBlockEntity press = place(helper);
        // Cake: 3 milk buckets, 2 sugar + egg, 3 wheat. Each milk bucket leaves an empty bucket behind.
        List<Item> grid = List.of(Items.MILK_BUCKET, Items.MILK_BUCKET, Items.MILK_BUCKET, Items.SUGAR, Items.EGG, Items.SUGAR,
                Items.WHEAT, Items.WHEAT, Items.WHEAT);
        for (int cell = 0; cell < grid.size(); cell++) {
            press.ghosts().setItem(cell, new ItemStack(grid.get(cell)));
        }
        press.setItem(0, new ItemStack(Items.MILK_BUCKET));
        press.setItem(1, new ItemStack(Items.MILK_BUCKET));
        press.setItem(2, new ItemStack(Items.MILK_BUCKET));
        press.setItem(3, new ItemStack(Items.SUGAR, 2));
        press.setItem(4, new ItemStack(Items.EGG));
        press.setItem(5, new ItemStack(Items.WHEAT, 3));
        press.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        press.setItem(PLATEN, platen(GrindingTier.STONE));
        helper.succeedWhen(() -> {
            int cakes = 0;
            int buckets = 0;
            for (int slot = FIRST_OUTPUT; slot < PLATEN; slot++) {
                ItemStack stack = press.getItem(slot);
                cakes += stack.is(Items.CAKE) ? stack.getCount() : 0;
                buckets += stack.is(Items.BUCKET) ? stack.getCount() : 0;
            }
            helper.assertValueEqual(cakes, 1, "a cake");
            helper.assertValueEqual(buckets, 3, "three empty buckets");
            helper.assertValueEqual(press.reserveUnits(), 16, "1 + 9 ingredients / 3 = 4 units");
        });
    }

    // ---- ghost grid ---------------------------------------------------------------------------------

    @GameTest
    public void theGhostGridSurvivesASaveAndReload(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemPressBlockEntity press = place(helper);
        ItemStack named = new ItemStack(Items.OAK_PLANKS);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Fancy"));
        press.ghosts().setItem(4, named);
        press.ghosts().setItem(8, new ItemStack(Items.STICK));
        BlockPos pos = helper.absolutePos(MACHINE);
        BlockEntity restored = BlockEntity.loadStatic(pos, press.getBlockState(), press.saveWithFullMetadata(level.registryAccess()),
                level.registryAccess());
        ItemPressBlockEntity reloaded = (ItemPressBlockEntity) restored;
        helper.assertTrue(ItemStack.isSameItemSameComponents(reloaded.ghosts().getItem(4), named), "named cell restored in place");
        helper.assertTrue(reloaded.ghosts().getItem(8).is(Items.STICK), "last cell restored in place");
        helper.assertTrue(reloaded.ghosts().getItem(0).isEmpty(), "empty cells stay empty");
        helper.succeed();
    }

    @GameTest
    public void breakingThePressDropsNoGhostItems(GameTestHelper helper) {
        ItemPressBlockEntity press = place(helper);
        ghost(press, Items.OAK_PLANKS, CRAFTING_TABLE_CELLS);
        press.setItem(0, new ItemStack(Items.COBBLESTONE));
        helper.destroyBlock(MACHINE);
        helper.assertItemEntityCountIs(Items.COBBLESTONE, MACHINE, 2.0, 1);
        helper.assertItemEntityCountIs(Items.OAK_PLANKS, MACHINE, 2.0, 0);
        helper.succeed();
    }

    @GameTest
    public void clickingAGhostCellWithAnItemSetsAPatternAndKeepsTheItem(GameTestHelper helper) {
        ItemPressBlockEntity press = place(helper);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemPressMenu menu = new ItemPressMenu(1, player.getInventory(), press, press.ghosts(), new SimpleContainerData(MachineBlockEntity.DATA_COUNT));
        int cell = 4;
        menu.setCarried(new ItemStack(Items.OAK_PLANKS, 5));
        menu.clicked(ItemPressMenu.GHOST_FIRST + cell, 0, ContainerInput.PICKUP, player);
        helper.assertTrue(press.ghosts().getItem(cell).is(Items.OAK_PLANKS), "cell set");
        helper.assertValueEqual(press.ghosts().getItem(cell).getCount(), 1, "one item per cell");
        helper.assertValueEqual(menu.getCarried().getCount(), 5, "the carried stack is untouched");
        menu.setCarried(ItemStack.EMPTY);
        menu.clicked(ItemPressMenu.GHOST_FIRST + cell, 0, ContainerInput.PICKUP, player);
        helper.assertTrue(press.ghosts().getItem(cell).isEmpty(), "an empty hand clears the cell");
        helper.assertTrue(menu.getCarried().isEmpty(), "nothing is ever picked up");
        helper.succeed();
    }

    // ---- registration, tuning -----------------------------------------------------------------------

    @GameTest
    public void shippedTuningIsRead(GameTestHelper helper) {
        helper.assertValueEqual(Tunings.current().getInt(ItemPressTuning.BASE_TICKS, -1), 200, "base_ticks");
        helper.assertValueEqual(Tunings.current().getDouble(ItemPressTuning.TIME_MULTIPLIER, -1), 0.8, "time_multiplier");
        helper.assertValueEqual(Tunings.current().getInt(ItemPressTuning.FUEL_COST, -1), 1, "fuel_cost");
        helper.assertValueEqual(Tunings.current().getInt(ItemPressTuning.FUEL_SURCHARGE_PER_EFFICIENCY, -1), 1, "fuel_surcharge_per_efficiency_level");
        helper.assertValueEqual(Tunings.current().getInt(ItemPressTuning.INGREDIENTS_PER_SURCHARGE_UNIT, -1), 3, "ingredients_per_surcharge_unit");
        helper.succeed();
    }

    @GameTest
    public void pressBlockPlatensAndRecipeAreRegistered(GameTestHelper helper) {
        helper.assertFalse(ItemPress.block() == Blocks.AIR, "block registered");
        helper.assertTrue(BuiltInRegistries.ITEM.getValue(ItemPress.id()) != Items.AIR, "item registered");
        for (GrindingTier tier : GrindingTier.values()) {
            helper.assertTrue(platen(tier).getItem() != Items.AIR, tier.id() + " platen registered");
        }
        for (String recipe : List.of("item_press", "printing_platen_wood", "printing_platen_stone", "printing_platen_gold",
                "printing_platen_iron", "printing_platen_diamond", "printing_platen_netherite")) {
            helper.assertTrue(helper.getLevel().recipeAccess().getRecipes().stream()
                            .anyMatch(holder -> holder.id().identifier().equals(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, recipe))),
                    recipe + " recipe loaded");
        }
        helper.succeed();
    }

    // ---- Efficiency ---------------------------------------------------------------------------------

    @GameTest(maxTicks = 100)
    public void efficiencyPressesSoonerAndCostsMoreFuel(GameTestHelper helper) {
        // A stone platen takes 40 ticks plain and 11 with Efficiency III: at tick 25 only the latter is done.
        ItemPressBlockEntity plain = loaded(helper, new BlockPos(1, 2, 2), platen(GrindingTier.STONE));
        ItemPressBlockEntity efficient = loaded(helper, new BlockPos(4, 2, 2),
                enchanted(helper.getLevel(), platen(GrindingTier.STONE), Enchantments.EFFICIENCY, 3));
        helper.runAfterDelay(25, () -> {
            helper.assertFalse(efficient.getItem(FIRST_OUTPUT).isEmpty(), "Efficiency platen is done");
            helper.assertTrue(plain.getItem(FIRST_OUTPUT).isEmpty(), "plain platen is still pressing");
        });
        helper.succeedWhen(() -> {
            helper.assertFalse(plain.getItem(FIRST_OUTPUT).isEmpty(), "plain platen finished");
            helper.assertValueEqual(plain.reserveUnits(), 18, "plain: 1 + 4 ingredients / 3 = 2 units");
            helper.assertValueEqual(efficient.reserveUnits(), 15, "Efficiency III: 3 more units");
        });
    }

    @GameTest(maxTicks = 100)
    public void fuelEfficiencyCutsTheEfficiencySurchargeButNotTheBaseline(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack platen = enchanted(level, platen(GrindingTier.STONE), Enchantments.EFFICIENCY, 3);
        ItemPressBlockEntity press = loaded(helper, MACHINE, enchanted(level, platen, FuelEfficiency.ENCHANTMENT, 2));
        helper.succeedWhen(() -> {
            helper.assertFalse(press.getItem(FIRST_OUTPUT).isEmpty(), "craft finished");
            helper.assertValueEqual(press.reserveUnits(), 17, "1 + ceil((1 + 3) x 0.5) = 3 units");
        });
    }

    private static ItemPressBlockEntity loaded(GameTestHelper helper, BlockPos pos, ItemStack platen) {
        helper.setBlock(pos, ItemPress.block());
        ItemPressBlockEntity press = helper.getBlockEntity(pos, ItemPressBlockEntity.class);
        ghost(press, Items.OAK_PLANKS, CRAFTING_TABLE_CELLS);
        press.setItem(0, new ItemStack(Items.OAK_PLANKS, 4));
        press.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        press.setItem(PLATEN, platen);
        return press;
    }

    private static ItemStack enchanted(ServerLevel level, ItemStack stack, ResourceKey<Enchantment> enchantment, int levelValue) {
        Holder<Enchantment> holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment);
        ItemEnchantments.Mutable all = new ItemEnchantments.Mutable(stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        all.set(holder, levelValue);
        stack.set(DataComponents.ENCHANTMENTS, all.toImmutable());
        return stack;
    }

    // ---- helpers ------------------------------------------------------------------------------------

    private static ItemPressBlockEntity place(GameTestHelper helper) {
        helper.setBlock(MACHINE, ItemPress.block());
        return helper.getBlockEntity(MACHINE, ItemPressBlockEntity.class);
    }

    private static void ghost(ItemPressBlockEntity press, Item item, List<Integer> cells) {
        cells.forEach(cell -> press.ghosts().setItem(cell, new ItemStack(item)));
    }

    private static int ghostCount(ItemPressBlockEntity press) {
        int count = 0;
        for (int cell = 0; cell < GhostGrid.SIZE; cell++) {
            count += press.ghosts().getItem(cell).isEmpty() ? 0 : 1;
        }
        return count;
    }

    private static void placeHopper(GameTestHelper helper, BlockPos pos, Direction facing) {
        helper.setBlock(pos, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, facing));
    }

    private static ItemStack platen(GrindingTier tier) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, tier.platenPath())));
    }
}
