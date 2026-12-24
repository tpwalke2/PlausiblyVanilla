package com.tpwalke2.plausiblyvanilla.machines.content.grinder;

import com.tpwalke2.plausiblyvanilla.machines.content.Declaration;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/**
 * Everything the Ore Grinder adds: block, item, block entity type, menu type and the grinding recipe
 * type and serializer. Registration order (blocks, items, block entity types, ...) lets later
 * declarations look earlier ones up by id.
 */
public final class OreGrinder {
    public static final String PATH = "ore_grinder";
    public static final String CONTAINER_TRANSLATION_KEY = "container." + ModInfo.MOD_ID + "." + PATH;
    private static final int LIT_LIGHT_LEVEL = 13;
    private static final float HARDNESS = 3.5F;

    public static final Declaration<Block> BLOCK = new Declaration<>(PATH, id -> new OreGrinderBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops()
            .strength(HARDNESS)
            .lightLevel(state -> state.getValue(MachineBlock.LIT) ? LIT_LIGHT_LEVEL : 0)
            .setId(ResourceKey.create(Registries.BLOCK, id))));

    public static final Declaration<Item> ITEM = new Declaration<>(PATH, id -> new BlockItem(BuiltInRegistries.BLOCK.getValue(id),
            new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));

    public static final Declaration<BlockEntityType<?>> BLOCK_ENTITY_TYPE = new Declaration<>(PATH,
            id -> new BlockEntityType<>(OreGrinderBlockEntity::new, Set.of(BuiltInRegistries.BLOCK.getValue(id))));

    public static final Declaration<MenuType<?>> MENU_TYPE = new Declaration<>(PATH,
            id -> new MenuType<>(OreGrinderMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static final Declaration<RecipeType<?>> RECIPE_TYPE = new Declaration<>(GrindingRecipe.PATH, id -> GrindingRecipe.TYPE);

    public static final Declaration<RecipeSerializer<?>> RECIPE_SERIALIZER = new Declaration<>(GrindingRecipe.PATH,
            id -> GrindingRecipe.SERIALIZER);

    private OreGrinder() {}

    public static Identifier id() {
        return Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, PATH);
    }

    public static Block block() {
        return BuiltInRegistries.BLOCK.getValue(id());
    }

    @SuppressWarnings("unchecked")
    public static BlockEntityType<OreGrinderBlockEntity> blockEntityType() {
        return (BlockEntityType<OreGrinderBlockEntity>) BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(id());
    }

    @SuppressWarnings("unchecked")
    public static MenuType<OreGrinderMenu> menuType() {
        return (MenuType<OreGrinderMenu>) BuiltInRegistries.MENU.getValue(id());
    }
}
