package com.tpwalke2.plausiblyvanilla.machines.content.efficiency;

import com.tpwalke2.plausiblyvanilla.machines.content.Declaration;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import org.apache.commons.lang3.mutable.MutableFloat;

/**
 * Fuel Efficiency: the {@code plausiblyvanilla_machines:fuel_surcharge_factor} enchantment-effect component and the
 * code that reads it. An enchantment carrying the component supplies a value effect that turns 1.0 into the
 * factor the fuel surcharge is multiplied by (the shipped enchantment uses {@code multiply} with a factor
 * falling 25% per level). Any enchantment, in any datapack, may carry it. The 1-unit baseline is never
 * touched: that floor lives in {@code FuelCost}.
 */
public final class FuelEfficiency {
    public static final String ENCHANTMENT_PATH = "fuel_efficiency";
    public static final String EFFECT_PATH = "fuel_surcharge_factor";
    public static final ResourceKey<Enchantment> ENCHANTMENT = ResourceKey.create(Registries.ENCHANTMENT,
            Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, ENCHANTMENT_PATH));

    private static final DataComponentType<EnchantmentValueEffect> EFFECT_TYPE = DataComponentType.<EnchantmentValueEffect>builder()
            .persistent(EnchantmentValueEffect.CODEC)
            .build();

    public static final Declaration<DataComponentType<?>> EFFECT = new Declaration<>(EFFECT_PATH, id -> EFFECT_TYPE);

    private FuelEfficiency() {}

    /**
     * The multiplier on {@code tool}'s fuel surcharge: 1.0 with no Fuel Efficiency, falling as enchantments
     * carrying the effect apply. Not clamped here; {@code FuelCost} clamps to [0, 1].
     */
    public static double surchargeFactor(ServerLevel level, ItemStack tool) {
        ItemEnchantments enchantments = tool.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (enchantments.isEmpty()) {
            return 1.0;
        }
        MutableFloat factor = new MutableFloat(1.0f);
        RandomSource random = level.getRandom();
        enchantments.entrySet().forEach(entry ->
                entry.getKey().value().modifyUnfilteredValue(EFFECT_TYPE, random, entry.getIntValue(), factor));
        return factor.floatValue();
    }
}
