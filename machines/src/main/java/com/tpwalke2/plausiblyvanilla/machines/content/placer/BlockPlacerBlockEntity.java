package com.tpwalke2.plausiblyvanilla.machines.content.placer;

import com.tpwalke2.plausiblyvanilla.machines.content.ToolEnchantments;
import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.content.efficiency.FuelEfficiency;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.FuelCost;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.MachineSlots;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import com.tpwalke2.plausiblyvanilla.machines.core.placer.BlockPlacerTuning;
import com.tpwalke2.plausiblyvanilla.machines.core.placer.PlaceTiming;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * The Block Placer: nine hopper-fed block slots (top face), a fuel slot and one Placer Arm slot, no
 * outputs. Each Operation places one block from the first block slot that holds one into the space at the
 * machine's face, exactly as a dispenser places a block. When the face is occupied, or the block cannot
 * go there, the machine waits and spends nothing. The arm's tier and Efficiency set the cycle length only and never
 * gates what is placed. Efficiency also adds a fuel surcharge. One arm durability per placement (Unbreaking applies); the arm stops working with
 * one point left and is never lost. A redstone signal pauses the machine. It runs on its own cycle, so the
 * no-loop rule does not apply, and it buffers no output.
 */
public class BlockPlacerBlockEntity extends MachineBlockEntity {
    public static final int BLOCK_SLOTS = 9;
    public static final MachineSlots SLOTS = new MachineSlots(BLOCK_SLOTS, 0, 1);
    public static final int FIRST_BLOCK = 0;
    public static final int FUEL = SLOTS.fuelSlot();
    public static final int ARM = SLOTS.firstTool();

    private static final int ARM_WEAR_PER_OPERATION = 1;

    public BlockPlacerBlockEntity(BlockPos pos, BlockState state) {
        super(BlockPlacer.blockEntityType(), pos, state, SLOTS);
    }

    /** The position this machine places into: the one its front faces. */
    public BlockPos target() {
        return getBlockPos().relative(getBlockState().getValue(MachineBlock.FACING));
    }

    @Override
    protected boolean isPaused(ServerLevel level, BlockPos pos) {
        return isPoweredExceptFront(level, pos);
    }

    @Override
    protected @Nullable Operation plan(ServerLevel level) {
        ItemStack arm = getItem(ARM);
        Optional<GrindingTier> tier = PlacerArm.tierOf(arm);
        if (tier.isEmpty() || !PlacerArm.hasDurability(arm)) {
            return null;
        }
        BlockPos target = target();
        if (!level.hasChunkAt(target)) {
            return null; // never load a chunk from a tick
        }
        int slot = nextBlockSlot();
        if (slot < 0 || !canPlace(level, target, getItem(slot))) {
            return null;
        }
        var tuning = Tunings.current();
        int efficiency = ToolEnchantments.level(level, arm, Enchantments.EFFICIENCY);
        int surcharge = FuelCost.perLevel(efficiency,
                tuning.getInt(BlockPlacerTuning.FUEL_SURCHARGE_PER_EFFICIENCY, BlockPlacerTuning.DEFAULT_FUEL_SURCHARGE_PER_EFFICIENCY));
        int cost = FuelCost.total(tuning.getInt(BlockPlacerTuning.FUEL_COST, BlockPlacerTuning.DEFAULT_FUEL_COST),
                surcharge, FuelEfficiency.surchargeFactor(level, arm));
        int duration = PlaceTiming.ticks(tier.get(), efficiency,
                tuning.getInt(BlockPlacerTuning.TICKS_AT_SPEED_ONE, BlockPlacerTuning.DEFAULT_TICKS_AT_SPEED_ONE),
                tuning.getDouble(BlockPlacerTuning.TIME_MULTIPLIER, BlockPlacerTuning.DEFAULT_TIME_MULTIPLIER));
        return new Operation(cost, duration);
    }

    @Override
    protected void complete(ServerLevel level, Operation operation) {
        int slot = nextBlockSlot();
        BlockPos target = target();
        // Re-checked: the face may have been filled, or the stack emptied, while it ran.
        if (slot < 0 || !canPlace(level, target, getItem(slot))) {
            return;
        }
        ItemStack stack = getItem(slot);
        if (place(level, target, stack).consumesAction()) {
            getItem(ARM).hurtAndBreak(ARM_WEAR_PER_OPERATION, level, null, broken -> {});
        }
    }

    /** First slot holding a block item, or -1. */
    private int nextBlockSlot() {
        for (int slot = FIRST_BLOCK; slot < FIRST_BLOCK + BLOCK_SLOTS; slot++) {
            if (getItem(slot).getItem() instanceof BlockItem) {
                return slot;
            }
        }
        return -1;
    }

    private InteractionResult place(ServerLevel level, BlockPos target, ItemStack stack) {
        return ((BlockItem) stack.getItem()).place(placeContext(level, target, stack));
    }

    /** Whether {@code stack} would go into the space at {@code target}: free to replace and a state that survives there. */
    private boolean canPlace(ServerLevel level, BlockPos target, ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item)) {
            return false;
        }
        DirectionalPlaceContext context = placeContext(level, target, stack);
        if (!context.canPlace()) {
            return false;
        }
        BlockState state = item.getBlock().getStateForPlacement(context);
        return state != null && state.canSurvive(level, target);
    }

    /** The dispenser's placement context: the block is set at {@code target}, as if clicked from above. */
    private DirectionalPlaceContext placeContext(ServerLevel level, BlockPos target, ItemStack stack) {
        Direction front = getBlockState().getValue(MachineBlock.FACING);
        Direction clickedFace = level.isEmptyBlock(target.below()) ? front : Direction.UP;
        return new DirectionalPlaceContext(level, target, front, stack, clickedFace);
    }

    @Override
    protected boolean isValidInput(int slot, ItemStack stack) {
        return stack.getItem() instanceof BlockItem;
    }

    @Override
    protected boolean isValidTool(int slot, ItemStack stack) {
        return PlacerArm.isArm(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(BlockPlacer.CONTAINER_TRANSLATION_KEY);
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new BlockPlacerMenu(containerId, inventory, this, dataAccess);
    }
}
