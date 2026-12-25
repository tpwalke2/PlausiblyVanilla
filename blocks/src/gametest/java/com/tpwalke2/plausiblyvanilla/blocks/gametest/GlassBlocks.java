package com.tpwalke2.plausiblyvanilla.blocks.gametest;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * The glass blocks the spec asks for, written out here and looked up by id, so a mistake in the generator's
 * table does not repeat itself in what the tests expect.
 */
final class GlassBlocks {
    /** Vanilla glass by the name the ids of its shapes carry. */
    static final Map<String, Block> VANILLA = vanilla();

    private GlassBlocks() {}

    private static Map<String, Block> vanilla() {
        Map<String, Block> glasses = new LinkedHashMap<>();
        glasses.put("glass", Blocks.GLASS);
        for (DyeColor color : DyeColor.values()) {
            glasses.put(color.getName() + "_stained_glass", Blocks.STAINED_GLASS.pick(color));
        }
        return glasses;
    }

    static Block slab(String glass) {
        return block(glass + "_slab");
    }

    static Block stairs(String glass) {
        return block(glass + "_stairs");
    }

    static Block bricks(String glass) {
        return block(glass + "_bricks");
    }

    static Block brickSlab(String glass) {
        return block(glass + "_brick_slab");
    }

    static Block brickStairs(String glass) {
        return block(glass + "_brick_stairs");
    }

    static Block chiseled(String glass) {
        return block("chiseled_" + glass);
    }

    static List<Block> slabs(String glass) {
        return List.of(slab(glass), brickSlab(glass));
    }

    static List<Block> stairBlocks(String glass) {
        return List.of(stairs(glass), brickStairs(glass));
    }

    static List<Block> fullBlocks(String glass) {
        return List.of(bricks(glass), chiseled(glass));
    }

    static List<Block> shapes(String glass) {
        return Stream.of(slabs(glass), stairBlocks(glass), fullBlocks(glass)).flatMap(List::stream).toList();
    }

    static boolean isStained(String glass) {
        return !glass.equals("glass");
    }

    /** Fails on an id nothing is registered under; the registry itself would answer with air. */
    private static Block block(String path) {
        Identifier id = QuartzBlocks.id(path);
        return BuiltInRegistries.BLOCK.getOptional(id).orElseThrow(() -> new IllegalStateException(id + " is not registered"));
    }
}
