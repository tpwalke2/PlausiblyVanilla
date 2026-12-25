package com.tpwalke2.plausiblyvanilla.machines.content.breaker;

import com.tpwalke2.plausiblyvanilla.machines.content.ToolEnchantments;
import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.content.efficiency.FuelEfficiency;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.FuelCost;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.MachineSlots;
import com.tpwalke2.plausiblyvanilla.machines.core.breaker.BlockBreakerTuning;
import com.tpwalke2.plausiblyvanilla.machines.core.breaker.BreakCost;
import com.tpwalke2.plausiblyvanilla.machines.core.breaker.BreakTiming;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.ToolSpeed;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * The Block Breaker: a fuel slot and one Breaker Head slot, no inputs and no outputs. Each Operation
 * breaks the block at the machine's face, harvesting like a vanilla tool of the head's tier: the block
 * must be in {@code #plausiblyvanilla_machines:breaker_mineable} and within the tier's harvest ladder, and a block
 * the head cannot harvest is refused, never destroyed without drops. The real head is the loot context's
 * tool, so Fortune and Silk Touch shape the drops. Drops spawn as item entities where the block was;
 * hoppers collect them, the machine buffers nothing. No experience is paid. One head durability per
 * break (Unbreaking applies); the head stops working with one point left and is never lost. A redstone
 * signal pauses the machine. It runs on its own cycle, so the no-loop rule does not apply.
 */
public class BlockBreakerBlockEntity extends MachineBlockEntity {
    public static final MachineSlots SLOTS = new MachineSlots(0, 0, 1);
    public static final int FUEL = SLOTS.fuelSlot();
    public static final int HEAD = SLOTS.firstTool();

    private static final int HEAD_WEAR_PER_OPERATION = 1;

    public BlockBreakerBlockEntity(BlockPos pos, BlockState state) {
        super(BlockBreaker.blockEntityType(), pos, state, SLOTS);
    }

    /** The position of the block this machine breaks: the one its front faces. */
    public BlockPos target() {
        return getBlockPos().relative(getBlockState().getValue(MachineBlock.FACING));
    }

    @Override
    protected boolean isPaused(ServerLevel level, BlockPos pos) {
        // Power from the block being broken does not count, or a redstone block in front could never be broken.
        return isPoweredExceptFront(level, pos);
    }

    @Override
    protected @Nullable Operation plan(ServerLevel level) {
        ItemStack head = getItem(HEAD);
        Optional<GrindingTier> tier = BreakerHead.tierOf(head);
        if (tier.isEmpty() || !BreakerHead.hasDurability(head)) {
            return null;
        }
        BlockPos target = target();
        if (!level.hasChunkAt(target)) {
            return null; // never load a chunk from a tick
        }
        BlockState state = level.getBlockState(target);
        if (!BreakerHead.canBreak(level, target, state, tier.get()) || (BreakerHead.isSpawner(state) && !SpawnerHeartLoot.canDrop(level, level.getBlockEntity(target)))) {
            return null;
        }
        int efficiency = ToolEnchantments.level(level, head, Enchantments.EFFICIENCY);
        int fortune = ToolEnchantments.level(level, head, Enchantments.FORTUNE);
        boolean silkTouch = ToolEnchantments.level(level, head, Enchantments.SILK_TOUCH) > 0;
        var tuning = Tunings.current();
        int surcharge = BreakCost.surcharge(BreakCost.surchargeLevels(efficiency, fortune, silkTouch),
                tuning.getInt(BlockBreakerTuning.FUEL_SURCHARGE_PER_LEVEL, BlockBreakerTuning.DEFAULT_FUEL_SURCHARGE_PER_LEVEL));
        int cost = BreakerHead.isSpawner(state)
                ? Math.max(1, tuning.getInt(BlockBreakerTuning.SPAWNER_FUEL_COST, BlockBreakerTuning.DEFAULT_SPAWNER_FUEL_COST))
                : FuelCost.total(tuning.getInt(BlockBreakerTuning.FUEL_COST, BlockBreakerTuning.DEFAULT_FUEL_COST),
                surcharge, FuelEfficiency.surchargeFactor(level, head));
        int duration = BreakTiming.ticks(state.getDestroySpeed(level, target), ToolSpeed.of(tier.get(), efficiency),
                tuning.getDouble(BlockBreakerTuning.TIME_MULTIPLIER, BlockBreakerTuning.DEFAULT_TIME_MULTIPLIER));
        return new Operation(cost, duration);
    }

    @Override
    protected void complete(ServerLevel level, Operation operation) {
        ItemStack head = getItem(HEAD);
        Optional<GrindingTier> tier = BreakerHead.tierOf(head);
        BlockPos target = target();
        BlockState state = level.getBlockState(target);
        // Re-checked: the block may have been swapped for another of the same hardness while it ran.
        if (tier.isEmpty() || !BreakerHead.canBreak(level, target, state, tier.get())) {
            return;
        }
        // The block entity must be read before the block goes; the drops are rolled with the real head.
        BlockEntity targetEntity = level.getBlockEntity(target);
        List<ItemStack> drops;
        if (BreakerHead.isSpawner(state)) {
            Optional<List<ItemStack>> hearts = SpawnerHeartLoot.roll(level, target, state, targetEntity, head);
            if (hearts.isEmpty()) {
                return; // table missing: leave the spawner alone rather than destroy it for nothing
            }
            drops = hearts.get();
        } else {
            drops = Block.getDrops(state, level, target, targetEntity, null, head);
        }
        level.destroyBlock(target, false);
        head.hurtAndBreak(HEAD_WEAR_PER_OPERATION, level, null, broken -> {});
        drops.forEach(drop -> Block.popResource(level, target, drop));
    }

    @Override
    protected boolean isValidTool(int slot, ItemStack stack) {
        return BreakerHead.isHead(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(BlockBreaker.CONTAINER_TRANSLATION_KEY);
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new BlockBreakerMenu(containerId, inventory, this, dataAccess);
    }
}
