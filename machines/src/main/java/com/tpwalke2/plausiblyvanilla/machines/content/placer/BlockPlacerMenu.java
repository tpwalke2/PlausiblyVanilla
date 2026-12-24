package com.tpwalke2.plausiblyvanilla.machines.content.placer;

import com.tpwalke2.plausiblyvanilla.machines.content.blazepower.BlazePowerFuel;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

/**
 * Block Placer menu on the vanilla four-row container layout: the 3x3 block grid in the centre, the
 * Placer Arm and fuel slots on the right with the Reserve flame between them, the progress arrow left.
 */
public class BlockPlacerMenu extends AbstractContainerMenu {
    public static final int ROWS = 4;
    public static final int GRID_X = 62;
    public static final int GRID_Y = 18;
    public static final int GRID_SIZE = 3;
    public static final int ARM_X = 134;
    public static final int ARM_Y = 18;
    public static final int FUEL_X = 134;
    public static final int FUEL_Y = 56;
    private static final int SLOT_SIZE = 18;
    private static final int PLAYER_INVENTORY_X = 8;
    private static final int PLAYER_INVENTORY_Y = 103;
    private static final int MACHINE_SLOTS = BlockPlacerBlockEntity.SLOTS.size();

    private final Container container;
    private final ContainerData data;

    /** Client side: contents arrive by sync into a plain container. */
    public BlockPlacerMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(MACHINE_SLOTS), new SimpleContainerData(MachineBlockEntity.DATA_COUNT));
    }

    public BlockPlacerMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(BlockPlacer.menuType(), containerId);
        checkContainerSize(container, MACHINE_SLOTS);
        checkContainerDataCount(data, MachineBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;
        for (int cell = 0; cell < BlockPlacerBlockEntity.BLOCK_SLOTS; cell++) {
            addSlot(new Slot(container, BlockPlacerBlockEntity.FIRST_BLOCK + cell,
                    GRID_X + cell % GRID_SIZE * SLOT_SIZE, GRID_Y + cell / GRID_SIZE * SLOT_SIZE, Slot.Section.INPUT) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.getItem() instanceof BlockItem;
                }
            });
        }
        addSlot(new Slot(container, BlockPlacerBlockEntity.FUEL, FUEL_X, FUEL_Y, Slot.Section.FUEL) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return BlazePowerFuel.isFuel(stack);
            }
        });
        addSlot(new Slot(container, BlockPlacerBlockEntity.ARM, ARM_X, ARM_Y, Slot.Section.SECOND_INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return PlacerArm.isArm(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        addStandardInventorySlots(inventory, PLAYER_INVENTORY_X, PLAYER_INVENTORY_Y);
        addDataSlots(data);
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
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved;
        if (index < MACHINE_SLOTS) {
            moved = moveItemStackTo(stack, MACHINE_SLOTS, slots.size(), true);
        } else if (PlacerArm.isArm(stack)) {
            moved = moveItemStackTo(stack, BlockPlacerBlockEntity.ARM, BlockPlacerBlockEntity.ARM + 1, false);
        } else if (BlazePowerFuel.isFuel(stack)) {
            moved = moveItemStackTo(stack, BlockPlacerBlockEntity.FUEL, BlockPlacerBlockEntity.FUEL + 1, false);
        } else if (stack.getItem() instanceof BlockItem) {
            moved = moveItemStackTo(stack, BlockPlacerBlockEntity.FIRST_BLOCK,
                    BlockPlacerBlockEntity.FIRST_BLOCK + BlockPlacerBlockEntity.BLOCK_SLOTS, false);
        } else {
            moved = false;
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
