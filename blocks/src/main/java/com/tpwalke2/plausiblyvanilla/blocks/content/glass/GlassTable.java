package com.tpwalke2.plausiblyvanilla.blocks.content.glass;

import com.tpwalke2.plausiblyvanilla.blocks.content.Declaration;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * The one list of glass blocks: every type in every shape. Registration and data generation loop over it.
 * After adding a type, run {@code ./gradlew :blocks:runDatagen}; its brick and chiseled textures come from
 * {@code blocks/scripts/PlaceholderGlassTextures.java}.
 */
public final class GlassTable {
    public static final List<GlassType> TYPES = List.of(
            GlassType.plain(),
            GlassType.stained(DyeColor.RED));

    public static final List<GlassVariant> VARIANTS = TYPES.stream()
            .flatMap(type -> Stream.of(GlassShape.values()).map(shape -> new GlassVariant(type, shape)))
            .toList();

    private GlassTable() {}

    public static List<Declaration<Block>> blocks() {
        return VARIANTS.stream().map(GlassVariant::declareBlock).toList();
    }

    public static List<Declaration<Item>> items() {
        return VARIANTS.stream().map(GlassVariant::declareItem).toList();
    }
}
