package com.tpwalke2.plausiblyvanilla.blocks.fabric;

import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassTable;
import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassVariant;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;

/** Fabric client entrypoint. A failure stops the client at boot. */
public final class PlausiblyVanillaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Water against glass shows a still overlay. Vanilla picks it by class, which slabs and stairs cannot extend.
        for (GlassVariant variant : GlassTable.VARIANTS) {
            Block block = variant.block();
            if (!(block instanceof HalfTransparentBlock)) {
                FluidRenderingRegistry.setBlockTransparency(block, true);
            }
        }
    }
}
