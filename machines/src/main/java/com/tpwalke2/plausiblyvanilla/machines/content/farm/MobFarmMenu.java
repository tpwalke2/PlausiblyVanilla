package com.tpwalke2.plausiblyvanilla.machines.content.farm;

import com.tpwalke2.plausiblyvanilla.machines.content.blazepower.BlazePowerFuel;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.SpawnerHeart;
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

/** Mob Farm menu on the furnace layout: Spawner Heart where a furnace takes input, fuel below, no output. */
public class MobFarmMenu extends AbstractContainerMenu {
    public static final int HEART_X = 56;
    public static final int HEART_Y = 17;
    public static final int FUEL_X = 56;
    public static final int FUEL_Y = 53;
    private static final int PLAYER_INVENTORY_X = 8;
    private static final int PLAYER_INVENTORY_Y = 84;
    private static final int MACHINE_SLOTS = MobFarmBlockEntity.SLOTS.size();

    private final Container container;
    private final ContainerData data;

    /** Client side: contents arrive by sync into a plain container. */
    public MobFarmMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(MACHINE_SLOTS), new SimpleContainerData(MachineBlockEntity.DATA_COUNT));
    }

    public MobFarmMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(MobFarm.menuType(), containerId);
        checkContainerSize(container, MACHINE_SLOTS);
        checkContainerDataCount(data, MachineBlockEntity.DATA_COUNT);
        this.container = container;
        this.data = data;
        addSlot(new Slot(container, MobFarmBlockEntity.FUEL, FUEL_X, FUEL_Y, Slot.Section.FUEL) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return BlazePowerFuel.isFuel(stack);
            }
        });
        addSlot(new Slot(container, MobFarmBlockEntity.HEART, HEART_X, HEART_Y, Slot.Section.SECOND_INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return SpawnerHeart.isHeart(stack);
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
        } else if (SpawnerHeart.isHeart(stack)) {
            moved = moveItemStackTo(stack, MobFarmBlockEntity.HEART, MobFarmBlockEntity.HEART + 1, false);
        } else if (BlazePowerFuel.isFuel(stack)) {
            moved = moveItemStackTo(stack, MobFarmBlockEntity.FUEL, MobFarmBlockEntity.FUEL + 1, false);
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
