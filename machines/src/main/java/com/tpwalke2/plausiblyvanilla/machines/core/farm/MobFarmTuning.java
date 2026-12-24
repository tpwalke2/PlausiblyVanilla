package com.tpwalke2.plausiblyvanilla.machines.core.farm;

/**
 * Tuning keys and built-in defaults for the Mob Farm, read from
 * {@code data/plausiblyvanilla_machines/plausiblyvanilla_machines/tuning/mob_farm.json}. Defaults apply when a key is missing.
 * Spawn defaults are the vanilla spawner's, except the player range (vanilla 16, here 128). Which mob it
 * spawns comes from the Spawner Heart, not tuning.
 */
public final class MobFarmTuning {
    /** Shortest cycle delay in ticks before Efficiency (vanilla spawner: 200). */
    public static final String MIN_SPAWN_DELAY = "mob_farm.min_spawn_delay";
    public static final int DEFAULT_MIN_SPAWN_DELAY = 200;
    /** Longest cycle delay in ticks before Efficiency (vanilla spawner: 800). */
    public static final String MAX_SPAWN_DELAY = "mob_farm.max_spawn_delay";
    public static final int DEFAULT_MAX_SPAWN_DELAY = 800;
    /** Spawn attempts per cycle (vanilla spawner: 4). */
    public static final String SPAWN_COUNT = "mob_farm.spawn_count";
    public static final int DEFAULT_SPAWN_COUNT = 4;
    /** The farm waits while this many of its mobs are within the spawn range (vanilla spawner: 6). */
    public static final String MAX_NEARBY_ENTITIES = "mob_farm.max_nearby_entities";
    public static final int DEFAULT_MAX_NEARBY_ENTITIES = 6;
    /** Horizontal spawn radius in blocks (vanilla spawner: 4). */
    public static final String SPAWN_RANGE = "mob_farm.spawn_range";
    public static final int DEFAULT_SPAWN_RANGE = 4;
    /** The farm runs only while a player is within this many blocks (vanilla spawner: 16). */
    public static final String REQUIRED_PLAYER_RANGE = "mob_farm.required_player_range";
    public static final int DEFAULT_REQUIRED_PLAYER_RANGE = 128;
    /** Fuel units every cycle costs (the machine base never charges less than 1). */
    public static final String FUEL_COST = "mob_farm.fuel_cost";
    public static final int DEFAULT_FUEL_COST = 1;
    /** Extra fuel units per Efficiency level on the Heart; Fuel Efficiency scales this, never the baseline. */
    public static final String FUEL_SURCHARGE_PER_EFFICIENCY_LEVEL = "mob_farm.fuel_surcharge_per_efficiency_level";
    public static final int DEFAULT_FUEL_SURCHARGE_PER_EFFICIENCY_LEVEL = 1;
    /** Cycle speed-up per Efficiency level: the delay is divided by {@code 1 + level x this}. */
    public static final String EFFICIENCY_SPEEDUP_PER_LEVEL = "mob_farm.efficiency_speedup_per_level";
    public static final double DEFAULT_EFFICIENCY_SPEEDUP_PER_LEVEL = 0.2;

    private MobFarmTuning() {}
}
