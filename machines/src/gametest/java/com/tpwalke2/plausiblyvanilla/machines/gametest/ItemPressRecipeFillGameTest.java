package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.content.press.GhostGrid;
import com.tpwalke2.plausiblyvanilla.machines.content.press.ItemPress;
import com.tpwalke2.plausiblyvanilla.machines.content.press.ItemPressBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.content.press.ItemPressMenu;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.RecipeBookMenu.PostPlaceAction;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/**
 * Server game tests for the Item Press recipe-book fill (ticket 10). The client book UI cannot be driven
 * here; these call the menu's server-side placement handler, which is what vanilla's place-recipe packet
 * reaches once it has checked that the recipe is unlocked.
 */
public class ItemPressRecipeFillGameTest {
    private static final BlockPos MACHINE = new BlockPos(2, 2, 2);

    @GameTest
    public void aShapedRecipeFillsTheGridTheWayTheCraftingTableLaysItOut(GameTestHelper helper) {
        Fixture f = Fixture.of(helper);
        f.give(new ItemStack(Items.OAK_PLANKS, 4));
        helper.assertTrue(f.place("crafting_table") == PostPlaceAction.NOTHING, "a filled grid asks for no overlay");
        f.assertGrid(helper, Items.OAK_PLANKS, Items.OAK_PLANKS, null, Items.OAK_PLANKS, Items.OAK_PLANKS, null, null, null, null);
        helper.succeed();
    }

    @GameTest
    public void aOneWideRecipeIsCentredInTheMiddleColumn(GameTestHelper helper) {
        Fixture f = Fixture.of(helper);
        f.give(new ItemStack(Items.OAK_PLANKS, 2));
        f.place("stick");
        f.assertGrid(helper, null, Items.OAK_PLANKS, null, null, Items.OAK_PLANKS, null, null, null, null);
        helper.succeed();
    }

    @GameTest
    public void aLopsidedRecipeKeepsItsOrientation(GameTestHelper helper) {
        Fixture f = Fixture.of(helper);
        f.give(new ItemStack(Items.STICK, 3));
        f.give(new ItemStack(Items.STRING, 3));
        f.place("bow");
        f.assertGrid(helper, null, Items.STICK, Items.STRING, Items.STICK, null, Items.STRING, null, Items.STICK, Items.STRING);
        helper.succeed();
    }

    @GameTest
    public void aShapelessRecipeFillsTheFirstCells(GameTestHelper helper) {
        Fixture f = Fixture.of(helper);
        f.give(new ItemStack(Items.BROWN_MUSHROOM));
        f.give(new ItemStack(Items.RED_MUSHROOM));
        f.give(new ItemStack(Items.BOWL));
        f.place("mushroom_stew");
        for (int cell = 0; cell < 3; cell++) {
            helper.assertFalse(f.ghosts.getItem(cell).isEmpty(), "cell " + cell + " filled");
        }
        for (Item needed : List.of(Items.BROWN_MUSHROOM, Items.RED_MUSHROOM, Items.BOWL)) {
            helper.assertTrue(IntStream.range(0, 3).anyMatch(cell -> f.ghosts.getItem(cell).is(needed)), needed + " in the pattern");
        }
        for (int cell = 3; cell < GhostGrid.SIZE; cell++) {
            helper.assertTrue(f.ghosts.getItem(cell).isEmpty(), "cell " + cell + " empty");
        }
        helper.succeed();
    }

    @GameTest
    public void aTagIngredientUsesTheItemThePlayerHolds(GameTestHelper helper) {
        Fixture f = Fixture.of(helper);
        f.give(new ItemStack(Items.SPRUCE_PLANKS, 8));
        f.place("chest");
        f.assertGrid(helper, Items.SPRUCE_PLANKS, Items.SPRUCE_PLANKS, Items.SPRUCE_PLANKS, Items.SPRUCE_PLANKS, null,
                Items.SPRUCE_PLANKS, Items.SPRUCE_PLANKS, Items.SPRUCE_PLANKS, Items.SPRUCE_PLANKS);
        helper.succeed();
    }

    @GameTest
    public void aFillConsumesNothingFromThePlayer(GameTestHelper helper) {
        Fixture f = Fixture.of(helper);
        f.give(new ItemStack(Items.OAK_PLANKS, 4));
        f.give(new ItemStack(Items.STICK, 7));
        f.place("crafting_table");
        helper.assertValueEqual(f.inventory.countItem(Items.OAK_PLANKS), 4, "planks kept");
        helper.assertValueEqual(f.inventory.countItem(Items.STICK), 7, "sticks kept");
        helper.assertTrue(f.menu.getCarried().isEmpty(), "nothing is put on the cursor");
        helper.succeed();
    }

    @GameTest
    public void aFillReplacesWhatTheGridHeld(GameTestHelper helper) {
        Fixture f = Fixture.of(helper);
        f.ghosts.setItem(8, new ItemStack(Items.DIAMOND));
        f.ghosts.setItem(4, new ItemStack(Items.DIRT));
        f.give(new ItemStack(Items.OAK_PLANKS, 4));
        f.place("crafting_table");
        f.assertGrid(helper, Items.OAK_PLANKS, Items.OAK_PLANKS, null, Items.OAK_PLANKS, Items.OAK_PLANKS, null, null, null, null);
        helper.succeed();
    }

    @GameTest
    public void missingIngredientsLeaveTheGridAloneAndAskForTheOverlay(GameTestHelper helper) {
        Fixture f = Fixture.of(helper);
        f.ghosts.setItem(0, new ItemStack(Items.DIAMOND));
        f.give(new ItemStack(Items.OAK_PLANKS, 3));
        helper.assertTrue(f.place("crafting_table") == PostPlaceAction.PLACE_GHOST_RECIPE, "the client shows the recipe as an overlay");
        f.assertGrid(helper, Items.DIAMOND, null, null, null, null, null, null, null, null);
        helper.succeed();
    }

    @GameTest
    public void ingredientsInTheMachineDoNotCountAsHeld(GameTestHelper helper) {
        Fixture f = Fixture.of(helper);
        f.press.setItem(0, new ItemStack(Items.OAK_PLANKS, 64));
        f.place("crafting_table");
        helper.assertTrue(f.ghosts.isEmpty(), "only the player's own items allow a fill");
        helper.succeed();
    }

    @GameTest
    public void aRecipeThatIsNotACraftingTableRecipeIsRejected(GameTestHelper helper) {
        Fixture f = Fixture.of(helper);
        f.give(new ItemStack(Items.IRON_ORE, 4));
        f.give(new ItemStack(Items.COBBLESTONE, 4));
        RecipeHolder<?> smelting = f.holders().stream().filter(holder -> holder.value().getType() == RecipeType.SMELTING).findFirst().orElseThrow();
        f.ghosts.setItem(0, new ItemStack(Items.DIAMOND));
        helper.assertTrue(f.place(smelting) == PostPlaceAction.NOTHING, "no overlay for a furnace recipe");
        f.assertGrid(helper, Items.DIAMOND, null, null, null, null, null, null, null, null);
        helper.succeed();
    }

    @GameTest
    public void aSpecialRecipeIsRejected(GameTestHelper helper) {
        Fixture f = Fixture.of(helper);
        f.give(new ItemStack(Items.PAPER, 4));
        f.give(new ItemStack(Items.GUNPOWDER, 4));
        f.give(new ItemStack(Items.FIREWORK_STAR, 4));
        RecipeHolder<?> special = f.holders().stream()
                .filter(holder -> holder.value() instanceof CraftingRecipe && holder.value().isSpecial()).findFirst().orElseThrow();
        f.place(special);
        helper.assertTrue(f.ghosts.isEmpty(), "special recipes never fill: their result is not a fixed pattern");
        helper.succeed();
    }

    @GameTest
    public void theMenuUsesTheVanillaCraftingRecipeBook(GameTestHelper helper) {
        Fixture f = Fixture.of(helper);
        helper.assertTrue(f.menu.getRecipeBookType() == RecipeBookType.CRAFTING, "vanilla crafting book");
        helper.assertValueEqual(f.menu.getGridWidth(), 3, "3 wide");
        helper.assertValueEqual(f.menu.getGridHeight(), 3, "3 high");
        helper.assertValueEqual(f.menu.getInputGridSlots().size(), GhostGrid.SIZE, "nine ghost cells");
        for (int cell = 0; cell < GhostGrid.SIZE; cell++) {
            helper.assertValueEqual(f.menu.getInputGridSlots().get(cell).index, ItemPressMenu.GHOST_FIRST + cell, "ghost cell " + cell);
        }
        helper.succeed();
    }

    // ---- the real packet path -----------------------------------------------------------------------

    @GameTest
    public void aRecipeTheServerNeverUnlockedDoesNotFillThroughThePacket(GameTestHelper helper) {
        PacketFixture f = PacketFixture.of(helper);
        f.send("crafting_table");
        helper.assertTrue(f.press.ghosts().isEmpty(), "a locked recipe is refused before the press sees it");
        helper.succeed();
    }

    @GameTest
    public void anUnlockedRecipeFillsThroughThePacket(GameTestHelper helper) {
        PacketFixture f = PacketFixture.of(helper);
        f.player.getRecipeBook().add(f.key("crafting_table"));
        f.send("crafting_table");
        int filled = 0;
        for (int cell = 0; cell < GhostGrid.SIZE; cell++) {
            filled += f.press.ghosts().getItem(cell).is(Items.OAK_PLANKS) ? 1 : 0;
        }
        helper.assertValueEqual(filled, 4, "four plank ghosts");
        helper.assertValueEqual(f.player.getInventory().countItem(Items.OAK_PLANKS), 4, "planks kept");
        helper.succeed();
    }

    /** A real server player with the press open, so the recipe packet takes vanilla's own path. */
    private record PacketFixture(ServerPlayer player, ItemPressBlockEntity press, ServerLevel level) {
        static PacketFixture of(GameTestHelper helper) {
            helper.setBlock(MACHINE, ItemPress.block());
            ItemPressBlockEntity press = helper.getBlockEntity(MACHINE, ItemPressBlockEntity.class);
            ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
            Vec3 at = helper.absoluteVec(new Vec3(MACHINE.getX() + 0.5, MACHINE.getY() + 1, MACHINE.getZ() + 0.5));
            player.setPos(at.x, at.y, at.z);
            // The mock player has no connection; vanilla builds this object on join, and it attaches itself to the player.
            new ServerGamePacketListenerImpl(helper.getLevel().getServer(), new Connection(PacketFlow.SERVERBOUND), player,
                    CommonListenerCookie.createInitial(player.getGameProfile(), false));
            player.getInventory().add(new ItemStack(Items.OAK_PLANKS, 4));
            player.openMenu(press);
            return new PacketFixture(player, press, helper.getLevel());
        }

        ResourceKey<Recipe<?>> key(String vanillaRecipePath) {
            return ResourceKey.create(Registries.RECIPE, Identifier.withDefaultNamespace(vanillaRecipePath));
        }

        void send(String vanillaRecipePath) {
            List<RecipeDisplayId> ids = new ArrayList<>();
            level.recipeAccess().listDisplaysForRecipe(key(vanillaRecipePath), entry -> ids.add(entry.id()));
            player.connection.handlePlaceRecipe(new ServerboundPlaceRecipePacket(player.containerMenu.containerId, ids.get(0), false));
        }
    }

    /** A press, its menu, and a mock player who opened it. */
    private record Fixture(GameTestHelper helper, ItemPressBlockEntity press, GhostGrid ghosts, ItemPressMenu menu, Inventory inventory,
                           ServerLevel level) {
        static Fixture of(GameTestHelper helper) {
            helper.setBlock(MACHINE, ItemPress.block());
            ItemPressBlockEntity press = helper.getBlockEntity(MACHINE, ItemPressBlockEntity.class);
            Player player = helper.makeMockPlayer(GameType.SURVIVAL);
            ItemPressMenu menu = new ItemPressMenu(1, player.getInventory(), press, press.ghosts(),
                    new SimpleContainerData(MachineBlockEntity.DATA_COUNT));
            return new Fixture(helper, press, press.ghosts(), menu, player.getInventory(), helper.getLevel());
        }

        void give(ItemStack stack) {
            inventory.add(stack);
        }

        List<RecipeHolder<?>> holders() {
            return level.recipeAccess().getRecipes().stream().<RecipeHolder<?>>map(holder -> holder).toList();
        }

        PostPlaceAction place(String vanillaRecipePath) {
            ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, Identifier.withDefaultNamespace(vanillaRecipePath));
            return place(holders().stream().filter(holder -> holder.id().equals(key)).findFirst().orElseThrow());
        }

        PostPlaceAction place(RecipeHolder<?> recipe) {
            return menu.handlePlacement(false, false, recipe, level, inventory);
        }

        /** Asserts the grid row by row; {@code null} means an empty cell. */
        void assertGrid(GameTestHelper h, Item... expected) {
            for (int cell = 0; cell < GhostGrid.SIZE; cell++) {
                ItemStack actual = ghosts.getItem(cell);
                if (expected[cell] == null) {
                    h.assertTrue(actual.isEmpty(), "cell " + cell + " empty, found " + actual);
                } else {
                    h.assertTrue(actual.is(expected[cell]) && actual.getCount() == 1, "cell " + cell + " is one " + expected[cell] + ", found " + actual);
                }
            }
        }
    }
}
