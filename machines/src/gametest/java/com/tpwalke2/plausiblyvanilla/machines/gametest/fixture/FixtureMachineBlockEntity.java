package com.tpwalke2.plausiblyvanilla.machines.gametest.fixture;

import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.MachineSlots;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Game-test-only Machine: moves one item from its input slot to its output slot per operation
 * (diamonds cost more).
 * Slots: 0 input, 1 fuel, 2 output. Exists so the shared base is tested before any real Machine.
 */
public class FixtureMachineBlockEntity extends MachineBlockEntity {
    public static final MachineSlots SLOTS = new MachineSlots(1, 1, 0);
    public static final int INPUT = 0;
    public static final int FUEL = SLOTS.fuelSlot();
    public static final int OUTPUT = SLOTS.firstOutput();
    public static final int COST = 6;
    /** Diamonds cost more, so a mid-operation swap changes the plan. */
    public static final int DIAMOND_COST = 12;
    public static final int DURATION = 10;

    public FixtureMachineBlockEntity(BlockPos pos, BlockState state) {
        super(FixtureMachine.TYPE, pos, state, SLOTS);
    }

    @Override
    protected @Nullable Operation plan(ServerLevel level) {
        ItemStack input = getItem(INPUT);
        ItemStack output = getItem(OUTPUT);
        boolean room = output.isEmpty()
                || (ItemStack.isSameItemSameComponents(input, output) && output.getCount() < output.getMaxStackSize());
        if (input.isEmpty() || !room) {
            return null;
        }
        return new Operation(input.is(Items.DIAMOND) ? DIAMOND_COST : COST, DURATION);
    }

    @Override
    protected void complete(ServerLevel level, Operation operation) {
        ItemStack moved = getItem(INPUT).split(1);
        ItemStack output = getItem(OUTPUT);
        if (output.isEmpty()) {
            setItem(OUTPUT, moved);
        } else {
            output.grow(1);
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.literal("Fixture Machine");
    }

    @Override
    protected @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return null; // never opened in tests
    }
}
