package com.tpwalke2.plausiblyvanilla.machines.content.haste;

import com.tpwalke2.plausiblyvanilla.machines.content.Declaration;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import java.util.List;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.alchemy.Potion;

/**
 * The Haste and Mining Fatigue potions, which vanilla has effects for but no potion. Only the potion
 * registrations are code; brewing recipes are datapack JSON. Durations mirror Swiftness and Slowness
 * (vanilla splash and lingering scaling then applies on its own): Haste 3:00, extended 8:00, II 1:30;
 * Mining Fatigue 1:30, extended 4:00, no tier II.
 */
public final class HastePotions {
    public static final String HASTE_PATH = "haste";
    public static final String LONG_HASTE_PATH = "long_haste";
    public static final String STRONG_HASTE_PATH = "strong_haste";
    public static final String MINING_FATIGUE_PATH = "mining_fatigue";
    public static final String LONG_MINING_FATIGUE_PATH = "long_mining_fatigue";

    public static final int HASTE_TICKS = 3 * 60 * 20;
    public static final int LONG_HASTE_TICKS = 8 * 60 * 20;
    public static final int STRONG_HASTE_TICKS = 90 * 20;
    public static final int MINING_FATIGUE_TICKS = 90 * 20;
    public static final int LONG_MINING_FATIGUE_TICKS = 4 * 60 * 20;
    public static final int TIER_II_AMPLIFIER = 1;

    public static final Declaration<Potion> HASTE = haste(HASTE_PATH, HASTE_TICKS, 0);
    public static final Declaration<Potion> LONG_HASTE = haste(LONG_HASTE_PATH, LONG_HASTE_TICKS, 0);
    public static final Declaration<Potion> STRONG_HASTE = haste(STRONG_HASTE_PATH, STRONG_HASTE_TICKS, TIER_II_AMPLIFIER);
    public static final Declaration<Potion> MINING_FATIGUE = miningFatigue(MINING_FATIGUE_PATH, MINING_FATIGUE_TICKS);
    public static final Declaration<Potion> LONG_MINING_FATIGUE = miningFatigue(LONG_MINING_FATIGUE_PATH, LONG_MINING_FATIGUE_TICKS);

    public static final List<Declaration<Potion>> ALL = List.of(HASTE, LONG_HASTE, STRONG_HASTE, MINING_FATIGUE, LONG_MINING_FATIGUE);

    private HastePotions() {}

    /**
     * Potion name, which keys the lang entries. Tiers of one potion share it (as vanilla's Swiftness tiers do);
     * mod-prefixed so it cannot collide with another mod's.
     */
    public static String name(String path) {
        return ModInfo.MOD_ID + "." + path;
    }

    private static Declaration<Potion> haste(String path, int ticks, int amplifier) {
        return new Declaration<>(path, id -> new Potion(name(HASTE_PATH), new MobEffectInstance(MobEffects.HASTE, ticks, amplifier)));
    }

    private static Declaration<Potion> miningFatigue(String path, int ticks) {
        return new Declaration<>(path, id -> new Potion(name(MINING_FATIGUE_PATH), new MobEffectInstance(MobEffects.MINING_FATIGUE, ticks)));
    }
}
