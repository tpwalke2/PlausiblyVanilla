package com.tpwalke2.plausiblyvanilla.machines.gametest.fixture;

import com.mojang.serialization.MapCodec;
import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.core.farm.MobFarmTuning;
import com.tpwalke2.plausiblyvanilla.machines.core.tuning.TuningSet;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.players.PlayerList;

/**
 * Test environment type {@code plausiblyvanilla_machines-test:farm_session}, for the Mob Farm batches. Setup removes
 * every player and shortens the farm cycle to {@link #FAST_DELAY} ticks (vanilla's 200-800 would make each
 * test minutes long); teardown removes every player and restores the tuning. The runner calls teardown when
 * the batch ends, passed or failed, so a failed test leaks neither its mock player nor the short cycle into
 * later batches. Registered from the test mod's main entrypoint.
 */
public final class FarmEnvironment implements TestEnvironmentDefinition<TuningSet>, ModInitializer {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(FixtureMachine.TEST_MOD_ID, "farm_session");
    /** Cycle delay (min = max) inside the environment, so a cycle's timing is exact. */
    public static final int FAST_DELAY = 20;
    private static final TuningSet FAST = TuningSet.of(Map.of(
            MobFarmTuning.MIN_SPAWN_DELAY, (double) FAST_DELAY,
            MobFarmTuning.MAX_SPAWN_DELAY, (double) FAST_DELAY));
    private static final MapCodec<FarmEnvironment> CODEC = MapCodec.unit(FarmEnvironment::new);

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.TEST_ENVIRONMENT_DEFINITION_TYPE, ID, CODEC);
    }

    @Override
    public TuningSet setup(ServerLevel level) {
        removeAllPlayers(level);
        TuningSet saved = Tunings.currentSet();
        Tunings.replace(TuningSet.merge(List.of(saved, FAST)));
        return saved;
    }

    @Override
    public void teardown(ServerLevel level, TuningSet saved) {
        removeAllPlayers(level);
        Tunings.replace(saved);
    }

    @Override
    public MapCodec<FarmEnvironment> codec() {
        return CODEC;
    }

    private static void removeAllPlayers(ServerLevel level) {
        PlayerList players = level.getServer().getPlayerList();
        List.copyOf(players.getPlayers()).forEach(players::remove);
    }
}
