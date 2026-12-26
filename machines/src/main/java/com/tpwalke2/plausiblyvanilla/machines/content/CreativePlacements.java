package com.tpwalke2.plausiblyvanilla.machines.content;

import com.tpwalke2.plausiblyvanilla.machines.content.blazepower.BlazePowerItems;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.BlockBreaker;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.SpawnerHeart;
import com.tpwalke2.plausiblyvanilla.machines.content.farm.MobFarm;
import com.tpwalke2.plausiblyvanilla.machines.content.grinder.OreGrinder;
import com.tpwalke2.plausiblyvanilla.machines.content.placer.BlockPlacer;
import com.tpwalke2.plausiblyvanilla.machines.content.press.ItemPress;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Where the mod's items sit in vanilla's creative tabs. The Fuel Efficiency books need no entry: vanilla fills
 * them from the enchantment registry. Code, not data: vanilla has no data-driven tabs.
 */
public final class CreativePlacements {
    private static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS = vanillaTab("functional_blocks");
    private static final ResourceKey<CreativeModeTab> REDSTONE_BLOCKS = vanillaTab("redstone_blocks");
    private static final ResourceKey<CreativeModeTab> TOOLS_AND_UTILITIES = vanillaTab("tools_and_utilities");
    private static final ResourceKey<CreativeModeTab> INGREDIENTS = vanillaTab("ingredients");
    private static final ResourceKey<CreativeModeTab> SPAWN_EGGS = vanillaTab("spawn_eggs");

    private static final List<String> MACHINE_PATHS =
            List.of(OreGrinder.PATH, ItemPress.PATH, BlockBreaker.PATH, BlockPlacer.PATH, MobFarm.PATH);
    /** One item path per tool item and tier. */
    private static final List<Function<GrindingTier, String>> TOOL_PATHS = List.of(
            GrindingTier::itemPath, GrindingTier::platenPath, GrindingTier::breakerHeadPath, GrindingTier::placerArmPath);
    /** Vanilla's creative-menu tier order; {@link GrindingTier} has gold before iron. */
    private static final List<GrindingTier> TIER_ORDER = List.of(GrindingTier.WOOD, GrindingTier.STONE,
            GrindingTier.IRON, GrindingTier.GOLD, GrindingTier.DIAMOND, GrindingTier.NETHERITE);

    private CreativePlacements() {}

    public static List<TabPlacement> all() {
        return List.of(
                new TabPlacement(FUNCTIONAL_BLOCKS, Items.BLAST_FURNACE, holders -> stacks(MACHINE_PATHS.stream())),
                new TabPlacement(REDSTONE_BLOCKS, Items.FURNACE, holders -> stacks(MACHINE_PATHS.stream())),
                new TabPlacement(TOOLS_AND_UTILITIES, Items.NETHERITE_HOE, holders -> stacks(toolPaths())),
                new TabPlacement(INGREDIENTS, Items.HEAVY_CORE,
                        holders -> stacks(Stream.of(BlazePowerItems.BLAZE_POWER_CORE_PATH))),
                new TabPlacement(SPAWN_EGGS, Items.CREAKING_HEART, SpawnerHeart::creativeStacks));
    }

    /** By tool item, then tier. */
    private static Stream<String> toolPaths() {
        return TOOL_PATHS.stream().flatMap(path -> TIER_ORDER.stream().map(path));
    }

    /** Vanilla keeps its tab keys private; a key built from the id is the same key. */
    private static ResourceKey<CreativeModeTab> vanillaTab(String path) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace(path));
    }

    private static List<ItemStack> stacks(Stream<String> paths) {
        return paths
                .map(path -> new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, path))))
                .toList();
    }
}
