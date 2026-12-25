package com.tpwalke2.plausiblyvanilla.machines.content.grinder;

import com.tpwalke2.plausiblyvanilla.machines.content.ToolEnchantments;
import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.content.efficiency.FuelEfficiency;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.FuelCost;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.MachineSlots;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import com.tpwalke2.plausiblyvanilla.machines.core.grinding.GrindingTiming;
import com.tpwalke2.plausiblyvanilla.machines.core.grinding.OreGrinderTuning;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * The Ore Grinder: one input, one fuel, one output and one Grinding gear slot. Each Operation grinds a
 * single input item with the best recipe the gear's tier allows ({@link GrindingRecipes#find}); the
 * result is rolled from the recipe's loot table with the gear's Fortune when the Operation completes.
 * One gear durability per Operation. Hoppers reach input, fuel and output but never the gear slot.
 */
public class OreGrinderBlockEntity extends MachineBlockEntity {
    public static final MachineSlots SLOTS = new MachineSlots(1, 1, 1);
    public static final int INPUT = 0;
    public static final int FUEL = SLOTS.fuelSlot();
    public static final int OUTPUT = SLOTS.firstOutput();
    public static final int GEAR = SLOTS.firstTool();

    private static final int GEAR_WEAR_PER_OPERATION = 1;

    public OreGrinderBlockEntity(BlockPos pos, BlockState state) {
        super(OreGrinder.blockEntityType(), pos, state, SLOTS);
    }

    @Override
    protected @Nullable Operation plan(ServerLevel level) {
        ItemStack gear = getItem(GEAR);
        Optional<GrindingRecipes.Entry> recipe = GrindingRecipes.find(level, getItem(INPUT), gear);
        Optional<GrindingTier> tier = GrindingGear.tierOf(gear);
        if (recipe.isEmpty() || tier.isEmpty() || !hasRoomFor(recipe.get())) {
            return null;
        }
        var tuning = Tunings.current();
        int efficiency = ToolEnchantments.level(level, gear, Enchantments.EFFICIENCY);
        int surcharge = FuelCost.perLevel(GrindingLoot.fortuneLevel(level, gear),
                tuning.getInt(OreGrinderTuning.FUEL_SURCHARGE_PER_FORTUNE, OreGrinderTuning.DEFAULT_FUEL_SURCHARGE_PER_FORTUNE))
                + FuelCost.perLevel(efficiency,
                tuning.getInt(OreGrinderTuning.FUEL_SURCHARGE_PER_EFFICIENCY, OreGrinderTuning.DEFAULT_FUEL_SURCHARGE_PER_EFFICIENCY));
        int cost = FuelCost.total(tuning.getInt(OreGrinderTuning.FUEL_COST, OreGrinderTuning.DEFAULT_FUEL_COST),
                surcharge, FuelEfficiency.surchargeFactor(level, gear));
        int duration = GrindingTiming.ticks(tier.get(), efficiency,
                tuning.getInt(OreGrinderTuning.BASE_TICKS, OreGrinderTuning.DEFAULT_BASE_TICKS),
                tuning.getDouble(OreGrinderTuning.TIME_MULTIPLIER, OreGrinderTuning.DEFAULT_TIME_MULTIPLIER));
        return new Operation(cost, duration);
    }

    /**
     * The output slot is free or holds something this recipe can drop, with a stack left to grow. How much
     * a roll drops is random, so a near-full stack may overflow; the overflow spills on top of the machine.
     */
    private boolean hasRoomFor(GrindingRecipes.Entry recipe) {
        ItemStack output = getItem(OUTPUT);
        if (output.isEmpty()) {
            return true;
        }
        String id = BuiltInRegistries.ITEM.getKey(output.getItem()).toString();
        return recipe.outputs().contains(id) && output.getCount() < output.getMaxStackSize();
    }

    @Override
    protected void complete(ServerLevel level, Operation operation) {
        ItemStack input = getItem(INPUT);
        ItemStack gear = getItem(GEAR);
        // Re-resolved: the input may have been swapped for another of the same price while it ran.
        Optional<GrindingRecipes.Entry> recipe = GrindingRecipes.find(level, input, gear);
        if (recipe.isEmpty()) {
            return;
        }
        Optional<List<ItemStack>> drops = GrindingLoot.roll(level, getBlockPos(), recipe.get().recipe(), input, gear);
        if (drops.isEmpty()) {
            GrindingRecipes.invalidate(); // already logged; rebuild so the broken recipe is disabled, not retried forever
            return; // keep the input rather than eat it for nothing
        }
        input.shrink(1);
        gear.hurtAndBreak(GEAR_WEAR_PER_OPERATION, level, null, broken -> {});
        drops.get().forEach(drop -> store(level, drop));
    }

    private void store(ServerLevel level, ItemStack drop) {
        ItemStack output = getItem(OUTPUT);
        if (output.isEmpty()) {
            setItem(OUTPUT, drop);
            return;
        }
        if (ItemStack.isSameItemSameComponents(output, drop)) {
            int moved = Math.min(drop.getCount(), output.getMaxStackSize() - output.getCount());
            output.grow(moved);
            drop.shrink(moved);
        }
        if (!drop.isEmpty()) {
            BlockPos pos = getBlockPos();
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, drop);
        }
    }

    @Override
    protected boolean isValidInput(int slot, ItemStack stack) {
        // Server side only: hoppers and players are checked on the server. Clients have no recipe list.
        return !(level instanceof ServerLevel serverLevel) || GrindingRecipes.isIngredient(serverLevel, stack);
    }

    @Override
    protected boolean isValidTool(int slot, ItemStack stack) {
        return GrindingGear.isGear(stack);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(OreGrinder.CONTAINER_TRANSLATION_KEY);
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new OreGrinderMenu(containerId, inventory, this, dataAccess);
    }
}
