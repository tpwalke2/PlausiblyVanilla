package com.tpwalke2.plausiblyvanilla.machines.content;

import com.tpwalke2.plausiblyvanilla.machines.content.blazepower.BlazePowerItems;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.BlockBreaker;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.BreakerHeadItems;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.SpawnerHeart;
import com.tpwalke2.plausiblyvanilla.machines.content.placer.BlockPlacer;
import com.tpwalke2.plausiblyvanilla.machines.content.placer.PlacerArmItems;
import com.tpwalke2.plausiblyvanilla.machines.content.efficiency.FuelEfficiency;
import com.tpwalke2.plausiblyvanilla.machines.content.farm.MobFarm;
import com.tpwalke2.plausiblyvanilla.machines.content.gear.GrindingGearItems;
import com.tpwalke2.plausiblyvanilla.machines.content.grinder.OreGrinder;
import com.tpwalke2.plausiblyvanilla.machines.content.haste.HastePotions;
import com.tpwalke2.plausiblyvanilla.machines.content.haste.SilverfishScale;
import com.tpwalke2.plausiblyvanilla.machines.content.press.ItemPress;
import com.tpwalke2.plausiblyvanilla.machines.content.press.PrintingPlatenItems;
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
