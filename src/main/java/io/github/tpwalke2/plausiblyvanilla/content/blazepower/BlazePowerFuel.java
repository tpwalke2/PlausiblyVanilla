package io.github.tpwalke2.plausiblyvanilla.content.blazepower;

import io.github.tpwalke2.plausiblyvanilla.content.Tunings;
import io.github.tpwalke2.plausiblyvanilla.core.blazepower.BlazePowerTuning;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/** Live Blaze Power numbers from datapack tuning. Read at use time so {@code /reload} applies. */
public final class BlazePowerFuel {
    private BlazePowerFuel() {}

    /** Fuel units one item of {@code stack} adds to a Reserve; 0 when it is not fuel. */
    public static int unitsFor(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return Math.max(0, Tunings.current().getInt(BlazePowerTuning.fuelUnitsKey(id), BlazePowerTuning.defaultFuelUnits(id)));
    }

    public static boolean isFuel(ItemStack stack) {
        return unitsFor(stack) > 0;
    }

    public static int reserveCap() {
        return Math.max(1, Tunings.current().getInt(BlazePowerTuning.RESERVE_CAP, BlazePowerTuning.DEFAULT_RESERVE_CAP));
    }
}
