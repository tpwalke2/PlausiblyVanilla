package com.tpwalke2.plausiblyvanilla.blocks.content.glass;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

/**
 * A vanilla glass block that gets every {@link GlassShape}.
 *
 * @param vanilla the block the shapes are crafted from and behave like
 * @param color null for plain glass
 */
public record GlassType(Block vanilla, @Nullable DyeColor color) {
    static GlassType plain() {
        return new GlassType(Blocks.GLASS, null);
    }

    static GlassType stained(DyeColor color) {
        return new GlassType(Blocks.STAINED_GLASS.pick(color), color);
    }

    /** Id path of the vanilla block, which the ids of its shapes are built from. */
    public String path() {
        return BuiltInRegistries.BLOCK.getKey(vanilla).getPath();
    }

    /** The registered block of this glass in {@code shape}. */
    public Block block(GlassShape shape) {
        return new GlassVariant(this, shape).block();
    }

    /** True for the vanilla block and for every shape of it. */
    boolean includes(Block block) {
        return block == vanilla || block instanceof GlassShapeBlock shape && shape.glassType().equals(this);
    }
}
