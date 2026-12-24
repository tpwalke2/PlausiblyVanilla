package com.tpwalke2.plausiblyvanilla.machines.content.machine;

import com.tpwalke2.plausiblyvanilla.machines.content.blazepower.BlazePowerFuel;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.MachineSlots;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.Reserve;
import com.tpwalke2.plausiblyvanilla.machines.core.safety.Guard;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Shared base of every Machine: a vanilla {@link WorldlyContainer} laid out by {@link MachineSlots}
 * (furnace-style hopper sides), a Blaze Power {@link Reserve} fed from the fuel slot like a brewing
 * stand, and one operation cycle: fuel is spent whole at start, inputs are consumed on completion, and
 * an operation that can no longer run is aborted without refund.
 *
 * <p>The Reserve is not an item: breaking the block drops the slot contents (vanilla), never the
 * Reserve. Subclasses say what an operation is ({@link #plan}) and what finishing it does ({@link #complete}).
 */
public abstract class MachineBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    /** {@link ContainerData} indices for a Machine menu: Reserve gauge and progress arrow. */
    public static final int DATA_RESERVE = 0;
    public static final int DATA_RESERVE_CAP = 1;
    public static final int DATA_PROGRESS = 2;
    public static final int DATA_DURATION = 3;
    public static final int DATA_COUNT = 4;

    private static final Logger LOG = ModInfo.logger(ModInfo.LOG_MACHINE);
    /** Saved-data keys. Frozen from the first beta: renaming one loses saved machine state. */
    private static final String TAG_RESERVE = "reserve";
    private static final String TAG_COST = "cost";
    private static final String TAG_DURATION = "duration";
    private static final String TAG_PROGRESS = "progress";

    private final MachineSlots slots;
    private final Map<MachineSlots.Face, int[]> faceSlots = new EnumMap<>(MachineSlots.Face.class);
    private final Reserve reserve = new Reserve();
    private NonNullList<ItemStack> items;
    private @Nullable Operation running;
    private int progress;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int dataId) {
            return switch (dataId) {
                case DATA_RESERVE -> reserve.units();
                case DATA_RESERVE_CAP -> BlazePowerFuel.reserveCap();
                case DATA_PROGRESS -> progress;
                case DATA_DURATION -> running == null ? 0 : running.duration();
                default -> 0;
            };
        }

        @Override
        public void set(int dataId, int value) {
            // Server-authoritative; menus only read. Client-side copies use SimpleContainerData.
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    /**
     * One unit of work: Reserve units spent at start and ticks until completion (at least 1). Equal
     * operations are the same work: a running operation whose plan changes is aborted.
     */
    public record Operation(int cost, int duration) {
        public Operation {
            cost = Math.max(Reserve.MIN_COST, cost); // every operation costs at least 1 unit
            duration = Math.max(1, duration);
        }
    }

    protected MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineSlots slots) {
        super(type, pos, state);
        this.slots = slots;
        this.items = NonNullList.withSize(slots.size(), ItemStack.EMPTY);
        for (MachineSlots.Face face : MachineSlots.Face.values()) {
            faceSlots.put(face, slots.forFace(face));
        }
    }

    /**
     * The operation the Machine could run right now, or null when it cannot (missing input, full
     * output, no tool). Called each tick of a running operation too: null or a different plan aborts it.
     */
    protected abstract @Nullable Operation plan(ServerLevel level);

    /** Finishes {@code operation}: consume inputs, produce outputs. Fuel was already spent. */
    protected abstract void complete(ServerLevel level, Operation operation);

    /**
     * Whether the Machine holds still this tick: no progress and no new Operation, but nothing is aborted
     * or refunded (hopper-lock style). The Reserve still refills from the fuel slot. Default: never.
     */
    protected boolean isPaused(ServerLevel level, BlockPos pos) {
        return false;
    }

    /**
     * Whether a redstone signal reaches the Machine from any side but its front. Power from the block at
     * the front does not count, or a redstone block placed or standing there would pause the Machine forever.
     */
    protected final boolean isPoweredExceptFront(ServerLevel level, BlockPos pos) {
        Direction front = getBlockState().getValue(MachineBlock.FACING);
        for (Direction side : Direction.values()) {
            if (side != front && level.getSignal(pos.relative(side), side) > 0) {
                return true;
            }
        }
        return false;
    }

    /** Whether {@code stack} may go into input slot {@code slot}. Default: anything. */
    protected boolean isValidInput(int slot, ItemStack stack) {
        return true;
    }

    /** Whether {@code stack} may go into tool slot {@code slot}. Default: nothing. */
    protected boolean isValidTool(int slot, ItemStack stack) {
        return false;
    }

    public final MachineSlots slots() {
        return slots;
    }

    /** Fuel units held. Not an item: lost when the block is broken. */
    public final int reserveUnits() {
        return reserve.units();
    }

    public final boolean isWorking() {
        return running != null;
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, MachineBlockEntity machine) {
        Guard.run(LOG, "Machine tick", () -> machine.tick(level, pos, state));
    }

    private void tick(ServerLevel level, BlockPos pos, BlockState state) {
        int cap = BlazePowerFuel.reserveCap();
        ItemStack fuel = items.get(slots.fuelSlot());
        int unitsPerFuel = BlazePowerFuel.unitsFor(fuel);
        // Brewing stand: an empty Reserve takes one fuel item at once, working or not.
        boolean changed = reserve.refillIfEmpty(unitsPerFuel, cap) && consumeFuel(level, pos, 1);

        boolean paused = isPaused(level, pos);
        if (isWorking() && !paused) {
            Operation current = plan(level);
            if (!running.equals(current)) {
                stop(); // aborted (input gone or swapped): the units spent at start are lost
            } else if (++progress >= running.duration()) {
                complete(level, current);
                stop();
            }
            changed = true;
        }
        if (!isWorking() && !paused) {
            Operation next = plan(level);
            if (next != null) {
                // Whole cost at start, spanning fuel items if needed; unaffordable means wait, spend nothing.
                int used = reserve.pay(next.cost(), fuel.getCount(), unitsPerFuel, cap);
                if (used >= 0) {
                    consumeFuel(level, pos, used);
                    progress = 0;
                    running = next;
                    changed = true;
                }
            }
        }

        boolean active = isWorking() && !paused;
        if (state.getValue(MachineBlock.LIT) != active) {
            state = state.setValue(MachineBlock.LIT, active);
            level.setBlock(pos, state, Block.UPDATE_ALL);
        }
        if (changed) {
            setChanged(level, pos, state);
        }
    }

    private void stop() {
        progress = 0;
        running = null;
    }

    /** Removes {@code count} fuel items; each crafting remainder (e.g. a bucket) drops on top. True when any were used. */
    private boolean consumeFuel(ServerLevel level, BlockPos pos, int count) {
        ItemStack fuel = items.get(slots.fuelSlot());
        ItemStackTemplate remainder = fuel.getItem().getCraftingRemainder();
        fuel.shrink(count);
        for (int i = 0; remainder != null && i < count; i++) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, remainder.create());
        }
        return count > 0;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
        reserve.load(input.getIntOr(TAG_RESERVE, 0));
        int duration = input.getIntOr(TAG_DURATION, 0);
        running = duration > 0 ? new Operation(input.getIntOr(TAG_COST, Reserve.MIN_COST), duration) : null;
        progress = running == null ? 0 : Math.max(0, input.getIntOr(TAG_PROGRESS, 0));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, items);
        output.putInt(TAG_RESERVE, reserve.units());
        if (running != null) {
            output.putInt(TAG_COST, running.cost());
            output.putInt(TAG_DURATION, running.duration());
            output.putInt(TAG_PROGRESS, progress);
        }
    }

    @Override
    public int getContainerSize() {
        return slots.size();
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slots.kindOf(slot)) {
            case INPUT -> isValidInput(slot, stack);
            case FUEL -> BlazePowerFuel.isFuel(stack);
            case OUTPUT -> false;
            case TOOL -> isValidTool(slot, stack);
        };
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        MachineSlots.Face face = switch (direction) {
            case UP -> MachineSlots.Face.TOP;
            case DOWN -> MachineSlots.Face.BOTTOM;
            default -> MachineSlots.Face.SIDE;
        };
        return faceSlots.get(face);
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
        // Bottom only drains: it reaches the fuel slot to pull stale items, never to insert.
        return direction != Direction.DOWN && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return switch (slots.kindOf(slot)) {
            case OUTPUT -> true;
            case FUEL -> direction == Direction.DOWN && !BlazePowerFuel.isFuel(stack); // stale fuel only, like furnace buckets
            default -> false;
        };
    }
}
