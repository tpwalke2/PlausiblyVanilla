package com.tpwalke2.plausiblyvanilla.machines.content.press;

import com.tpwalke2.plausiblyvanilla.machines.content.ToolEnchantments;
import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.content.efficiency.FuelEfficiency;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.FuelCost;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.MachineSlots;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import com.tpwalke2.plausiblyvanilla.machines.core.grinding.GrindingTiming;
import com.tpwalke2.plausiblyvanilla.machines.core.press.ExactMatching;
import com.tpwalke2.plausiblyvanilla.machines.core.press.ItemPressTuning;
import com.tpwalke2.plausiblyvanilla.machines.core.press.PressCost;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * The Item Press: nine input slots, a fuel slot, nine output slots and one Printing Platen slot, plus a
 * {@link GhostGrid} that fixes the crafting-table recipe. Each Operation is one craft: it runs when the
 * input slots hold exactly the ghost items (components and names included), the platen meets the
 * recipe's tier and the outputs have room. Inputs are consumed on completion; remainders (buckets) go to
 * the outputs. Fuel is 1 plus one unit per three ingredients and one per Efficiency level, the surcharge reduced by Fuel
 * Efficiency.
 * One platen durability per Operation. Hoppers reach inputs, fuel and outputs but never the platen.
 */
public class ItemPressBlockEntity extends MachineBlockEntity {
    public static final MachineSlots SLOTS = new MachineSlots(GhostGrid.SIZE, GhostGrid.SIZE, 1);
    public static final int FIRST_INPUT = 0;
    public static final int FUEL = SLOTS.fuelSlot();
    public static final int FIRST_OUTPUT = SLOTS.firstOutput();
    public static final int PLATEN = SLOTS.firstTool();

    private static final int PLATEN_WEAR_PER_OPERATION = 1;

    private final GhostGrid ghosts = new GhostGrid(this::setChanged);
    private final RecipeManager.CachedCheck<CraftingInput, CraftingRecipe> recipeCheck = RecipeManager.createCheck(RecipeType.CRAFTING);

    public ItemPressBlockEntity(BlockPos pos, BlockState state) {
        super(ItemPress.blockEntityType(), pos, state, SLOTS);
    }

    /** The ghost grid: the pattern this press crafts. Not an inventory; it never holds real items. */
    public GhostGrid ghosts() {
        return ghosts;
    }

    @Override
    protected @Nullable Operation plan(ServerLevel level) {
        Optional<PressCraft> craft = PressCraft.resolve(recipeCheck, level, ghosts);
        ItemStack platen = getItem(PLATEN);
        Optional<GrindingTier> tier = PrintingPlaten.tierOf(platen);
        if (craft.isEmpty() || tier.isEmpty() || !PrintingPlaten.meets(platen, craft.get().requiredTier())) {
            return null;
        }
        List<ExactItem> pattern = ghosts.pattern();
        if (!ExactMatching.covers(pattern, stock()) || !insertAll(outputsCopy(), craft.get().products()).isEmpty()) {
            return null;
        }
        var tuning = Tunings.current();
        int efficiency = ToolEnchantments.level(level, platen, Enchantments.EFFICIENCY);
        int surcharge = PressCost.surcharge(ExactMatching.ingredientCount(pattern),
                tuning.getInt(ItemPressTuning.INGREDIENTS_PER_SURCHARGE_UNIT, ItemPressTuning.DEFAULT_INGREDIENTS_PER_SURCHARGE_UNIT))
                + FuelCost.perLevel(efficiency,
                tuning.getInt(ItemPressTuning.FUEL_SURCHARGE_PER_EFFICIENCY, ItemPressTuning.DEFAULT_FUEL_SURCHARGE_PER_EFFICIENCY));
        int cost = FuelCost.total(tuning.getInt(ItemPressTuning.FUEL_COST, ItemPressTuning.DEFAULT_FUEL_COST),
                surcharge, FuelEfficiency.surchargeFactor(level, platen));
        int duration = GrindingTiming.ticks(tier.get(), efficiency,
                tuning.getInt(ItemPressTuning.BASE_TICKS, ItemPressTuning.DEFAULT_BASE_TICKS),
                tuning.getDouble(ItemPressTuning.TIME_MULTIPLIER, ItemPressTuning.DEFAULT_TIME_MULTIPLIER));
        return new Operation(cost, duration);
    }

    @Override
    protected void complete(ServerLevel level, Operation operation) {
        // Re-resolved: the grid may have been edited while the Operation ran.
        Optional<PressCraft> craft = PressCraft.resolve(recipeCheck, level, ghosts);
        if (craft.isEmpty() || !ExactMatching.covers(ghosts.pattern(), stock())) {
            return;
        }
        for (ExactItem needed : ghosts.pattern()) {
            if (needed != null) {
                consumeOne(needed);
            }
        }
        getItem(PLATEN).hurtAndBreak(PLATEN_WEAR_PER_OPERATION, level, null, broken -> {});
        List<ItemStack> outputs = outputsCopy();
        List<ItemStack> overflow = insertAll(outputs, craft.get().products());
        for (int i = 0; i < outputs.size(); i++) {
            setItem(FIRST_OUTPUT + i, outputs.get(i));
        }
        BlockPos pos = getBlockPos();
        overflow.forEach(drop -> Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, drop));
    }

    /** What the input slots hold, by exact item. */
    private Map<ExactItem, Integer> stock() {
        Map<ExactItem, Integer> stock = new HashMap<>();
        for (int slot = FIRST_INPUT; slot < FUEL; slot++) {
            ItemStack stack = getItem(slot);
            if (!stack.isEmpty()) {
                stock.merge(ExactItem.of(stack), stack.getCount(), Integer::sum);
            }
        }
        return stock;
    }

    private void consumeOne(ExactItem needed) {
        for (int slot = FIRST_INPUT; slot < FUEL; slot++) {
            ItemStack stack = getItem(slot);
            if (needed.matches(stack)) {
                stack.shrink(1);
                return;
            }
        }
    }

    private List<ItemStack> outputsCopy() {
        List<ItemStack> outputs = new ArrayList<>(GhostGrid.SIZE);
        for (int slot = FIRST_OUTPUT; slot < PLATEN; slot++) {
            outputs.add(getItem(slot).copy());
        }
        return outputs;
    }

    /** Merges {@code products} into {@code outputs} (existing stacks first, then empty slots); returns what did not fit. */
    private static List<ItemStack> insertAll(List<ItemStack> outputs, List<ItemStack> products) {
        List<ItemStack> overflow = new ArrayList<>();
        for (ItemStack product : products) {
            for (ItemStack output : outputs) {
                if (!output.isEmpty() && ItemStack.isSameItemSameComponents(output, product)) {
                    int moved = Math.min(product.getCount(), output.getMaxStackSize() - output.getCount());
                    if (moved > 0) {
                        output.grow(moved);
                        product.shrink(moved);
                    }
                }
            }
            for (int i = 0; i < outputs.size() && !product.isEmpty(); i++) {
                if (outputs.get(i).isEmpty()) {
                    outputs.set(i, product.split(Math.min(product.getCount(), product.getMaxStackSize())));
                }
            }
            if (!product.isEmpty()) {
                overflow.add(product);
            }
        }
        return overflow;
    }

    @Override
    protected boolean isValidInput(int slot, ItemStack stack) {
        return ghosts.accepts(stack);
    }

    @Override
    protected boolean isValidTool(int slot, ItemStack stack) {
        return PrintingPlaten.isPlaten(stack);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ghosts.load(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ghosts.save(output);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable(ItemPress.CONTAINER_TRANSLATION_KEY);
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ItemPressMenu(containerId, inventory, this, ghosts, dataAccess);
    }
}
