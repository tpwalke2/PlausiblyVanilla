package com.tpwalke2.plausiblyvanilla.machines.content.breaker;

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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/** Everything the Block Breaker adds: block, item, block entity type and menu type. */
public final class BlockBreaker {
    public static final String PATH = "block_breaker";
    public static final String CONTAINER_TRANSLATION_KEY = "container." + ModInfo.MOD_ID + "." + PATH;
    private static final int LIT_LIGHT_LEVEL = 13;
    private static final float HARDNESS = 3.5F;

    public static final Declaration<Block> BLOCK = new Declaration<>(PATH, id -> new BlockBreakerBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .instrument(NoteBlockInstrument.BASEDRUM)
            .requiresCorrectToolForDrops()
            .strength(HARDNESS)
            .lightLevel(state -> state.getValue(MachineBlock.LIT) ? LIT_LIGHT_LEVEL : 0)
            .setId(ResourceKey.create(Registries.BLOCK, id))));

    public static final Declaration<Item> ITEM = new Declaration<>(PATH, id -> new BlockItem(BuiltInRegistries.BLOCK.getValue(id),
            new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix()));

    public static final Declaration<BlockEntityType<?>> BLOCK_ENTITY_TYPE = new Declaration<>(PATH,
            id -> new BlockEntityType<>(BlockBreakerBlockEntity::new, Set.of(BuiltInRegistries.BLOCK.getValue(id))));

    public static final Declaration<MenuType<?>> MENU_TYPE = new Declaration<>(PATH,
            id -> new MenuType<>(BlockBreakerMenu::new, FeatureFlags.DEFAULT_FLAGS));

    private BlockBreaker() {}

    public static Identifier id() {
        return Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, PATH);
    }

    public static Block block() {
        return BuiltInRegistries.BLOCK.getValue(id());
    }

    @SuppressWarnings("unchecked")
    public static BlockEntityType<BlockBreakerBlockEntity> blockEntityType() {
        return (BlockEntityType<BlockBreakerBlockEntity>) BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(id());
    }

    @SuppressWarnings("unchecked")
    public static MenuType<BlockBreakerMenu> menuType() {
        return (MenuType<BlockBreakerMenu>) BuiltInRegistries.MENU.getValue(id());
    }
}
