package com.tpwalke2.plausiblyvanilla.machines.content.farm;

import com.tpwalke2.plausiblyvanilla.machines.content.Tuning;
import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.BreakerHead;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.SpawnerHeart;
import com.tpwalke2.plausiblyvanilla.machines.content.efficiency.FuelEfficiency;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.FuelCost;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.MachineSlots;
import com.tpwalke2.plausiblyvanilla.machines.core.farm.MobFarmCycle;
import com.tpwalke2.plausiblyvanilla.machines.core.farm.MobFarmTuning;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * The Mob Farm: a fuel slot and one Spawner Heart slot, no inputs and no outputs. Each Operation is one
 * spawner cycle: it waits a delay rolled like a vanilla spawner's, then spawns one vanilla spawn wave of the
 * Heart's mobs (see {@link FarmSpawner}). Mobs are real and non-persistent, so they despawn normally.
 *
 * <p>The farm holds still (pauses, spending nothing) while no player is within the tuned range (128), while
 * its mob cap is full, or while the spawner gamerule is off. Heart Efficiency shortens the cycle and adds a
 * fuel surcharge per level, which Fuel Efficiency reduces. The Heart has no durability and never wears.
 */
public class MobFarmBlockEntity extends MachineBlockEntity {
    public static final MachineSlots SLOTS = new MachineSlots(0, 0, 1);
    public static final int FUEL = SLOTS.fuelSlot();
    public static final int HEART = SLOTS.firstTool();

    /** Saved-data key. Frozen from the first beta: renaming it re-rolls a running cycle's delay. */
    private static final String TAG_CYCLE_DELAY = "cycle_delay";
    private static final int NOT_ROLLED = 0;

    /** This cycle's delay before Efficiency, rolled when a cycle is first planned; kept until it completes. */
    private int cycleDelay = NOT_ROLLED;
    /** The Heart data {@link #mobs} last read, and what it read, so a tick does not re-parse unchanged NBT. */
    private @Nullable CustomData readFrom;
    private Optional<FarmSpawner.FarmMobs> readMobs = Optional.empty();

    public MobFarmBlockEntity(BlockPos pos, BlockState state) {
        super(MobFarm.blockEntityType(), pos, state, SLOTS);
    }

    @Override
    protected boolean isPaused(ServerLevel level, BlockPos pos) {
        Optional<FarmSpawner.FarmMobs> mobs = mobs();
        if (mobs.isEmpty()) {
            return false; // nothing to run: plan refuses, so there is nothing to pause
        }
        Tuning tuning = Tunings.current();
        return !level.isSpawnerBlockEnabled()
                || !FarmSpawner.playerNear(level, pos, tuning)
                || FarmSpawner.nearby(level, pos, mobs.get(), tuning)
                >= tuning.getInt(MobFarmTuning.MAX_NEARBY_ENTITIES, MobFarmTuning.DEFAULT_MAX_NEARBY_ENTITIES);
    }

    @Override
    protected @Nullable Operation plan(ServerLevel level) {
        if (mobs().isEmpty()) {
            return null;
        }
        ItemStack heart = getItem(HEART);
        Tuning tuning = Tunings.current();
        if (cycleDelay <= NOT_ROLLED) {
            cycleDelay = MobFarmCycle.delay(
                    tuning.getInt(MobFarmTuning.MIN_SPAWN_DELAY, MobFarmTuning.DEFAULT_MIN_SPAWN_DELAY),
                    tuning.getInt(MobFarmTuning.MAX_SPAWN_DELAY, MobFarmTuning.DEFAULT_MAX_SPAWN_DELAY),
                    level.getRandom()::nextInt);
        }
        int efficiency = BreakerHead.enchantmentLevel(level, heart, Enchantments.EFFICIENCY);
        int surcharge = MobFarmCycle.surcharge(efficiency, tuning.getInt(MobFarmTuning.FUEL_SURCHARGE_PER_EFFICIENCY_LEVEL,
                MobFarmTuning.DEFAULT_FUEL_SURCHARGE_PER_EFFICIENCY_LEVEL));
        int cost = FuelCost.total(tuning.getInt(MobFarmTuning.FUEL_COST, MobFarmTuning.DEFAULT_FUEL_COST),
                surcharge, FuelEfficiency.surchargeFactor(level, heart));
        int duration = MobFarmCycle.ticks(cycleDelay, efficiency, tuning.getDouble(MobFarmTuning.EFFICIENCY_SPEEDUP_PER_LEVEL,
                MobFarmTuning.DEFAULT_EFFICIENCY_SPEEDUP_PER_LEVEL));
        return new Operation(cost, duration);
    }

    @Override
    protected void complete(ServerLevel level, Operation operation) {
        cycleDelay = NOT_ROLLED;
        mobs().ifPresent(mobs -> FarmSpawner.spawnWave(level, getBlockPos(), mobs, Tunings.current()));
    }

    /** The mobs the Heart in the slot spawns; empty with no Heart or one the farm refuses. */
    private Optional<FarmSpawner.FarmMobs> mobs() {
        ItemStack heart = getItem(HEART);
        CustomData data = SpawnerHeart.isHeart(heart) ? heart.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY) : null;
        if (data == null) {
            readFrom = null;
            readMobs = Optional.empty();
        } else if (!data.equals(readFrom)) {
            readFrom = data;
            readMobs = FarmSpawner.read(heart);
        }
        return readMobs;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        cycleDelay = Math.max(NOT_ROLLED, input.getIntOr(TAG_CYCLE_DELAY, NOT_ROLLED));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (cycleDelay > NOT_ROLLED) {
            output.putInt(TAG_CYCLE_DELAY, cycleDelay);
        }
    }

    @Override
    protected boolean isValidTool(int slot, ItemStack stack) {
        return SpawnerHeart.isHeart(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(MobFarm.CONTAINER_TRANSLATION_KEY);
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new MobFarmMenu(containerId, inventory, this, dataAccess);
    }
}
