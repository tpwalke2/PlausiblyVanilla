package com.tpwalke2.plausiblyvanilla.blocks.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.tpwalke2.plausiblyvanilla.blocks.content.quartz.MobProofDoor;
import com.tpwalke2.plausiblyvanilla.blocks.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.blocks.core.safety.Guard;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Lets a door opt out of what zombies and vindicators do to wooden doors. Vanilla has no tag or event for it. */
@Mixin(DoorBlock.class)
abstract class DoorBlockMixin {
    @Unique
    private static final Logger PLAUSIBLYVANILLA_BLOCKS$LOG = ModInfo.logger(ModInfo.LOG_DOOR);

    /** The overload taking a level and position calls this one. */
    @ModifyReturnValue(method = "isWoodenDoor(Lnet/minecraft/world/level/block/state/BlockState;)Z", at = @At("RETURN"))
    private static boolean plausiblyvanilla_blocks$mobProofDoorIsNotWooden(boolean vanillaAnswer, BlockState state) {
        return Guard.call(PLAUSIBLYVANILLA_BLOCKS$LOG, "Mob-proof door check",
                () -> MobProofDoor.isWoodenDoor(state, vanillaAnswer), vanillaAnswer);
    }
}
