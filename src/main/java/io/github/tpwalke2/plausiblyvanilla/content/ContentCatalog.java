package io.github.tpwalke2.plausiblyvanilla.content;

import io.github.tpwalke2.plausiblyvanilla.content.blazepower.BlazePowerItems;
import io.github.tpwalke2.plausiblyvanilla.content.breaker.BlockBreaker;
import io.github.tpwalke2.plausiblyvanilla.content.breaker.BreakerHeadItems;
import io.github.tpwalke2.plausiblyvanilla.content.breaker.SpawnerHeart;
import io.github.tpwalke2.plausiblyvanilla.content.placer.BlockPlacer;
import io.github.tpwalke2.plausiblyvanilla.content.placer.PlacerArmItems;
import io.github.tpwalke2.plausiblyvanilla.content.efficiency.FuelEfficiency;
import io.github.tpwalke2.plausiblyvanilla.content.farm.MobFarm;
import io.github.tpwalke2.plausiblyvanilla.content.gear.GrindingGearItems;
import io.github.tpwalke2.plausiblyvanilla.content.grinder.OreGrinder;
import io.github.tpwalke2.plausiblyvanilla.content.haste.HastePotions;
import io.github.tpwalke2.plausiblyvanilla.content.haste.SilverfishScale;
import io.github.tpwalke2.plausiblyvanilla.content.press.ItemPress;
import io.github.tpwalke2.plausiblyvanilla.content.press.PrintingPlatenItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Everything the mod adds to the game, in one loader-neutral place. Features append their
 * declarations here as they land; the adapter loops over them. The adapter registers each list in
 * the order below, so a declaration may look up what an earlier list registered.
 */
public final class ContentCatalog {
    private ContentCatalog() {}

    public static List<Declaration<Block>> blocks() {
        return List.of(OreGrinder.BLOCK, ItemPress.BLOCK, BlockBreaker.BLOCK, BlockPlacer.BLOCK, MobFarm.BLOCK);
    }

    public static List<Declaration<Item>> items() {
        List<Declaration<Item>> items = new ArrayList<>();
        items.add(BlazePowerItems.BLAZE_POWER_CORE);
        items.addAll(GrindingGearItems.ALL);
        items.add(OreGrinder.ITEM);
        items.addAll(PrintingPlatenItems.ALL);
        items.add(ItemPress.ITEM);
        items.addAll(BreakerHeadItems.ALL);
        items.add(BlockBreaker.ITEM);
        items.add(SpawnerHeart.ITEM);
        items.addAll(PlacerArmItems.ALL);
        items.add(BlockPlacer.ITEM);
        items.add(MobFarm.ITEM);
        items.add(SilverfishScale.ITEM);
        return List.copyOf(items);
    }

    public static List<Declaration<BlockEntityType<?>>> blockEntityTypes() {
        return List.of(OreGrinder.BLOCK_ENTITY_TYPE, ItemPress.BLOCK_ENTITY_TYPE, BlockBreaker.BLOCK_ENTITY_TYPE, BlockPlacer.BLOCK_ENTITY_TYPE,
                MobFarm.BLOCK_ENTITY_TYPE);
    }

    public static List<Declaration<MenuType<?>>> menuTypes() {
        return List.of(OreGrinder.MENU_TYPE, ItemPress.MENU_TYPE, BlockBreaker.MENU_TYPE, BlockPlacer.MENU_TYPE, MobFarm.MENU_TYPE);
    }

    public static List<Declaration<RecipeType<?>>> recipeTypes() {
        return List.of(OreGrinder.RECIPE_TYPE);
    }

    public static List<Declaration<RecipeSerializer<?>>> recipeSerializers() {
        return List.of(OreGrinder.RECIPE_SERIALIZER);
    }

    public static List<Declaration<Potion>> potions() {
        return HastePotions.ALL;
    }

    public static List<Declaration<DataComponentType<?>>> enchantmentEffectComponents() {
        return List.of(FuelEfficiency.EFFECT);
    }
}
