package com.tpwalke2.plausiblyvanilla.blocks.content.quartz;

import net.minecraft.world.level.block.state.BlockState;

/**
 * A door mobs can neither break nor force open. Vanilla takes every door a hand opens for a wooden one, and zombies
 * and vindicators act on wooden doors only.
 */
public interface MobProofDoor {
    /** Hook for {@code DoorBlock.isWoodenDoor}: vanilla's answer, except that a mob-proof door is never wooden. */
    static boolean isWoodenDoor(BlockState state, boolean vanillaAnswer) {
        return vanillaAnswer && !(state.getBlock() instanceof MobProofDoor);
    }
}
