package com.tpwalke2.plausiblyvanilla.machines.gametest.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;

/**
 * A mock player for a Mob Farm game test. A farm runs only with a player near, and players are level-wide,
 * so these tests run in their own test environments (own batches): {@link #ENVIRONMENT} for tests that
 * want a player near, {@link #RANGE_ENVIRONMENT} for the one test that needs every player far away. Both
 * hold a {@link FarmEnvironment}, which shortens the cycle and removes every player when the batch ends,
 * passed or failed; a test needs no clean-up of its own.
 */
public final class FarmSession {
    public static final String ENVIRONMENT = "plausiblyvanilla_machines-test:mob_farm";
    public static final String RANGE_ENVIRONMENT = "plausiblyvanilla_machines-test:mob_farm_range";

    private final GameTestHelper helper;
    private final ServerPlayer player;

    private FarmSession(GameTestHelper helper, ServerPlayer player) {
        this.helper = helper;
        this.player = player;
    }

    /** Adds a mock player standing {@code playerAt} (relative to the test). */
    @SuppressWarnings("removal") // the only in-level mock player in 26.4; replace when the pinned version drops it
    public static FarmSession begin(GameTestHelper helper, BlockPos playerAt) {
        FarmSession session = new FarmSession(helper, helper.makeMockServerPlayerInLevel());
        session.movePlayer(playerAt);
        return session;
    }

    /** Moves the player to {@code pos}, relative to the test. */
    public void movePlayer(BlockPos pos) {
        BlockPos absolute = helper.absolutePos(pos);
        player.snapTo(absolute.getX() + 0.5, absolute.getY(), absolute.getZ() + 0.5);
    }
}
