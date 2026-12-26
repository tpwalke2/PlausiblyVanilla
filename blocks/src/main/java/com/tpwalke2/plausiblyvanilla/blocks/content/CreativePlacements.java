package com.tpwalke2.plausiblyvanilla.blocks.content;

import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassShape;
import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassTable;
import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassVariant;
import com.tpwalke2.plausiblyvanilla.blocks.content.quartz.QuartzDoors;
import com.tpwalke2.plausiblyvanilla.blocks.core.ModInfo;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/** Where the mod's items sit in vanilla's creative tabs. Code, not data: vanilla has no data-driven tabs. */
public final class CreativePlacements {
    private static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS = vanillaTab("building_blocks");
    private static final ResourceKey<CreativeModeTab> COLORED_BLOCKS = vanillaTab("colored_blocks");

    /** Menu order of the glass family's shapes; {@link GlassShape} is declared in another. */
    private static final List<GlassShape> SHAPE_ORDER = List.of(GlassShape.STAIRS, GlassShape.SLAB, GlassShape.BRICKS,
            GlassShape.BRICK_STAIRS, GlassShape.BRICK_SLAB, GlassShape.CHISELED);
    /** Vanilla's creative-menu color order; {@link DyeColor} and {@link GlassTable#TYPES} are in another. */
    private static final List<DyeColor> COLOR_ORDER = List.of(DyeColor.WHITE, DyeColor.LIGHT_GRAY, DyeColor.GRAY,
            DyeColor.BLACK, DyeColor.BROWN, DyeColor.RED, DyeColor.ORANGE, DyeColor.YELLOW, DyeColor.LIME, DyeColor.GREEN,
            DyeColor.CYAN, DyeColor.LIGHT_BLUE, DyeColor.BLUE, DyeColor.PURPLE, DyeColor.MAGENTA, DyeColor.PINK);

    private CreativePlacements() {}

    public static List<TabPlacement> all() {
        return List.of(
                new TabPlacement(BUILDING_BLOCKS, Items.SMOOTH_QUARTZ_SLAB,
                        holders -> List.of(stack(QuartzDoors.DOOR_PATH), stack(QuartzDoors.TRAPDOOR_PATH))),
                new TabPlacement(COLORED_BLOCKS, Items.STAINED_GLASS_PANE.pick(DyeColor.PINK),
                        holders -> glass()));
    }

    /** By shape, then color, plain glass first. */
    private static List<ItemStack> glass() {
        return GlassTable.VARIANTS.stream()
                .sorted(Comparator.<GlassVariant>comparingInt(variant -> SHAPE_ORDER.indexOf(variant.shape()))
                        .thenComparingInt(variant -> colorRank(variant.type().color())))
                .map(variant -> new ItemStack(variant.block()))
                .toList();
    }

    private static int colorRank(@Nullable DyeColor color) {
        return color == null ? -1 : COLOR_ORDER.indexOf(color);
    }

    /** Vanilla keeps its tab keys private; a key built from the id is the same key. */
    private static ResourceKey<CreativeModeTab> vanillaTab(String path) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace(path));
    }

    private static ItemStack stack(String path) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, path)));
    }
}
