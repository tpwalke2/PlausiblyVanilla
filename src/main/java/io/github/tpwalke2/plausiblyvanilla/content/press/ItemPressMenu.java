package io.github.tpwalke2.plausiblyvanilla.content.press;

import io.github.tpwalke2.plausiblyvanilla.content.blazepower.BlazePowerFuel;
import io.github.tpwalke2.plausiblyvanilla.content.machine.MachineBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Item Press menu on the vanilla four-row container layout: ghost grid left, input grid centre, output
 * grid right, platen and fuel below. Ghost cells are not item slots: clicking one with an item sets the
 * cell to one of it, clicking with an empty hand clears it, and nothing is ever taken or given.
 */
public class ItemPressMenu extends AbstractContainerMenu {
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

    /** Client side: contents arrive by sync into plain containers. */
    public ItemPressMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(MACHINE_SLOTS), new GhostGrid(null),
                new SimpleContainerData(MachineBlockEntity.DATA_COUNT));
    }

    public ItemPressMenu(int containerId, Inventory inventory, Container container, GhostGrid ghosts, ContainerData data) {
        super(ItemPress.menuType(), containerId);
        checkContainerSize(container, MACHINE_SLOTS);
        checkContainerDataCount(data, MachineBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;
        this.ghosts = ghosts;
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
        for (int cell = 0; cell < GhostGrid.SIZE; cell++) {
            addSlot(new Slot(container, ItemPressBlockEntity.FIRST_OUTPUT + cell, cellX(OUTPUT_X, cell), cellY(cell), Slot.Section.RESULT) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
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
            addSlot(new GhostSlot(ghosts, cell, cellX(GHOST_X, cell), cellY(cell)));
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
