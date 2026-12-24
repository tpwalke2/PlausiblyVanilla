package com.tpwalke2.plausiblyvanilla.machines.content.press;

import com.tpwalke2.plausiblyvanilla.machines.content.blazepower.BlazePowerFuel;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.safety.Guard;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.slf4j.Logger;

/**
 * Item Press menu on the vanilla four-row container layout: ghost grid left, input grid centre, output
 * grid right, platen and fuel below. Ghost cells are not item slots: clicking one with an item sets the
 * cell to one of it, clicking with an empty hand clears it, and nothing is ever taken or given.
 * <p>
 * It is a vanilla {@link AbstractCraftingMenu} (recipe book type {@code CRAFTING}), so the vanilla recipe
 * book and its place-recipe packet work with no mixin: {@link #handlePlacement} fills the ghost grid. The
 * unused crafting container and result container of the base class stay empty; the ghost cells stand in
 * for the input grid and the first output slot for the result.
 */
public class ItemPressMenu extends AbstractCraftingMenu {
    private static final Logger LOG = ModInfo.logger(ModInfo.LOG_PRESS);
    public static final int ROWS = 4;
    public static final int GHOST_X = 8;
    public static final int INPUT_X = 62;
    public static final int OUTPUT_X = 116;
    public static final int GRID_Y = 18;
    public static final int PLATEN_X = 8;
    public static final int FUEL_X = 62;
    public static final int TOOL_ROW_Y = 72;
    private static final int SLOT_SIZE = 18;
    private static final int PLAYER_INVENTORY_X = 8;
    private static final int PLAYER_INVENTORY_Y = 103;
    private static final int MACHINE_SLOTS = ItemPressBlockEntity.SLOTS.size();
    /** Menu index of the first ghost cell: right after the machine slots. */
    public static final int GHOST_FIRST = MACHINE_SLOTS;
    private static final int GHOST_END = GHOST_FIRST + GhostGrid.SIZE;

    private final Container container;
    private final ContainerData data;
    private final GhostGrid ghosts;
    private final Player owner;
    private final List<Slot> ghostSlots = new ArrayList<>(GhostGrid.SIZE);
    private final Slot firstOutputSlot;

    /** Client side: contents arrive by sync into plain containers. */
    public ItemPressMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(MACHINE_SLOTS), new GhostGrid(null),
                new SimpleContainerData(MachineBlockEntity.DATA_COUNT));
    }

    public ItemPressMenu(int containerId, Inventory inventory, Container container, GhostGrid ghosts, ContainerData data) {
        super(ItemPress.menuType(), containerId, GhostGrid.WIDTH, GhostGrid.HEIGHT);
        checkContainerSize(container, MACHINE_SLOTS);
        checkContainerDataCount(data, MachineBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;
        this.ghosts = ghosts;
        this.owner = inventory.player;
        for (int cell = 0; cell < GhostGrid.SIZE; cell++) {
            addSlot(new Slot(container, ItemPressBlockEntity.FIRST_INPUT + cell, cellX(INPUT_X, cell), cellY(cell), Slot.Section.INPUT) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return ghosts.accepts(stack);
                }
            });
        }
        addSlot(new Slot(container, ItemPressBlockEntity.FUEL, FUEL_X, TOOL_ROW_Y, Slot.Section.FUEL) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return BlazePowerFuel.isFuel(stack);
            }
        });
        Slot firstOutput = null;
        for (int cell = 0; cell < GhostGrid.SIZE; cell++) {
            Slot output = addSlot(new Slot(container, ItemPressBlockEntity.FIRST_OUTPUT + cell, cellX(OUTPUT_X, cell), cellY(cell), Slot.Section.RESULT) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
            firstOutput = cell == 0 ? output : firstOutput;
        }
        firstOutputSlot = firstOutput;
        addSlot(new Slot(container, ItemPressBlockEntity.PLATEN, PLATEN_X, TOOL_ROW_Y, Slot.Section.SECOND_INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return PrintingPlaten.isPlaten(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        for (int cell = 0; cell < GhostGrid.SIZE; cell++) {
            ghostSlots.add(addSlot(new GhostSlot(ghosts, cell, cellX(GHOST_X, cell), cellY(cell))));
        }
        addStandardInventorySlots(inventory, PLAYER_INVENTORY_X, PLAYER_INVENTORY_Y);
        addDataSlots(data);
    }

    private static int cellX(int originX, int cell) {
        return originX + cell % GhostGrid.WIDTH * SLOT_SIZE;
    }

    private static int cellY(int cell) {
        return GRID_Y + cell / GhostGrid.WIDTH * SLOT_SIZE;
    }

    private static boolean isGhost(int slotIndex) {
        return slotIndex >= GHOST_FIRST && slotIndex < GHOST_END;
    }

    /** A ghost cell: shows the pattern item, never gives or takes one (see {@link #clicked}). */
    private static final class GhostSlot extends Slot {
        GhostSlot(Container ghosts, int cell, int x, int y) {
            super(ghosts, cell, x, y, Slot.Section.INPUT);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    /** Reserve gauge fraction, 0..1. */
    public float reserveFraction() {
        int cap = data.get(MachineBlockEntity.DATA_RESERVE_CAP);
        return cap <= 0 ? 0F : Math.min(1F, (float) data.get(MachineBlockEntity.DATA_RESERVE) / cap);
    }

    /** Progress arrow fraction, 0..1. */
    public float progressFraction() {
        int duration = data.get(MachineBlockEntity.DATA_DURATION);
        return duration <= 0 ? 0F : Math.min(1F, (float) data.get(MachineBlockEntity.DATA_PROGRESS) / duration);
    }

    /**
     * Vanilla calls this when a recipe-book click reaches the server (it has already checked that the
     * recipe is unlocked for the player). Fills the ghost grid from the recipe; never moves an item.
     * When the player lacks the ingredients the grid stays as it is and the client shows the recipe as a
     * ghost overlay, as the vanilla crafting table does.
     */
    @Override
    public PostPlaceAction handlePlacement(boolean useMaxItems, boolean allowDroppingItemsToClear, RecipeHolder<?> recipe,
                                           ServerLevel level, Inventory inventory) {
        return Guard.call(LOG, "Item Press recipe-book fill", () -> {
            RecipeFill.Outcome outcome = RecipeFill.fill(recipe.value(), inventory, ghosts);
            return outcome == RecipeFill.Outcome.MISSING_ITEMS ? PostPlaceAction.PLACE_GHOST_RECIPE : PostPlaceAction.NOTHING;
        }, PostPlaceAction.NOTHING);
    }

    /** Ghost cells are not real items: they never count as ingredients the player holds. */
    @Override
    public void fillCraftSlotsStackedContents(StackedItemContents stackedContents) {
        // Deliberately empty.
    }

    @Override
    public RecipeBookType getRecipeBookType() {
        return RecipeBookType.CRAFTING;
    }

    @Override
    public Slot getResultSlot() {
        return firstOutputSlot;
    }

    @Override
    public List<Slot> getInputGridSlots() {
        return ghostSlots;
    }

    @Override
    protected Player owner() {
        return owner;
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput input, Player player) {
        if (!isGhost(slotId)) {
            super.clicked(slotId, button, input, player);
            return;
        }
        if (input == ContainerInput.PICKUP) {
            ItemStack carried = getCarried();
            ghosts.setItem(slotId - GHOST_FIRST, carried.isEmpty() ? ItemStack.EMPTY : carried.copyWithCount(1));
        }
        // Every other click on a ghost cell (shift, swap, throw, drag) does nothing.
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (isGhost(index)) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved;
        if (index < MACHINE_SLOTS) {
            moved = moveItemStackTo(stack, GHOST_END, slots.size(), true);
        } else if (PrintingPlaten.isPlaten(stack)) {
            moved = moveItemStackTo(stack, ItemPressBlockEntity.PLATEN, ItemPressBlockEntity.PLATEN + 1, false);
        } else if (BlazePowerFuel.isFuel(stack)) {
            moved = moveItemStackTo(stack, ItemPressBlockEntity.FUEL, ItemPressBlockEntity.FUEL + 1, false);
        } else {
            moved = moveItemStackTo(stack, ItemPressBlockEntity.FIRST_INPUT, ItemPressBlockEntity.FUEL, false);
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }
}
