package com.tpwalke2.plausiblyvanilla.machines.content.grinder;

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
import net.minecraft.world.item.ItemStack;

/** Ore Grinder menu: furnace layout (input, fuel, output) plus one Grinding gear slot to the left. */
public class OreGrinderMenu extends AbstractContainerMenu {
    public static final int INPUT_X = 56;
    public static final int INPUT_Y = 17;
    public static final int FUEL_X = 56;
    public static final int FUEL_Y = 53;
    public static final int OUTPUT_X = 116;
    public static final int OUTPUT_Y = 35;
    public static final int GEAR_X = 26;
    public static final int GEAR_Y = 35;
    private static final int PLAYER_INVENTORY_X = 8;
    private static final int PLAYER_INVENTORY_Y = 84;
    private static final int MACHINE_SLOTS = OreGrinderBlockEntity.SLOTS.size();

    private final Container container;
    private final ContainerData data;

    /** Client side: contents arrive by sync into a plain container. */
    public OreGrinderMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(MACHINE_SLOTS), new SimpleContainerData(MachineBlockEntity.DATA_COUNT));
    }

    public OreGrinderMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(OreGrinder.menuType(), containerId);
        checkContainerSize(container, MACHINE_SLOTS);
        checkContainerDataCount(data, MachineBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;
        addSlot(new Slot(container, OreGrinderBlockEntity.INPUT, INPUT_X, INPUT_Y, Slot.Section.INPUT));
        addSlot(new Slot(container, OreGrinderBlockEntity.FUEL, FUEL_X, FUEL_Y, Slot.Section.FUEL) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return BlazePowerFuel.isFuel(stack);
            }
        });
        addSlot(new Slot(container, OreGrinderBlockEntity.OUTPUT, OUTPUT_X, OUTPUT_Y, Slot.Section.RESULT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        addSlot(new Slot(container, OreGrinderBlockEntity.GEAR, GEAR_X, GEAR_Y, Slot.Section.SECOND_INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return GrindingGear.isGear(stack);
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

    public boolean isWorking() {
        return data.get(MachineBlockEntity.DATA_DURATION) > 0;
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
        } else if (GrindingGear.isGear(stack)) {
            moved = moveItemStackTo(stack, OreGrinderBlockEntity.GEAR, OreGrinderBlockEntity.GEAR + 1, false);
        } else if (BlazePowerFuel.isFuel(stack)) {
            moved = moveItemStackTo(stack, OreGrinderBlockEntity.FUEL, OreGrinderBlockEntity.FUEL + 1, false);
        } else {
            moved = moveItemStackTo(stack, OreGrinderBlockEntity.INPUT, OreGrinderBlockEntity.INPUT + 1, false);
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
