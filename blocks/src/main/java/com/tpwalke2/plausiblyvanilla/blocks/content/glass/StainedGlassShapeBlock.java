package com.tpwalke2.plausiblyvanilla.blocks.content.glass;

import net.minecraft.util.CommonColors;
import net.minecraft.world.level.block.BeaconBeamBlock;

/** Stained glass in any shape: tints a beacon beam like the vanilla block of its color. */
public interface StainedGlassShapeBlock extends GlassShapeBlock, BeaconBeamBlock {
    @Override
    default int getColor() {
        return CommonColors.TEXTURE_TINT_COLORS.pick(glassType().color());
    }
}
