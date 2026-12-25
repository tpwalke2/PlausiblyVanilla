package com.tpwalke2.plausiblyvanilla.blocks.content.quartz;

import com.tpwalke2.plausiblyvanilla.blocks.content.Declaration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.PushReaction;

/** The quartz door and trapdoor: vanilla shapes, quartz block properties, moved by hand only. */
public final class QuartzDoors {
    public static final String DOOR_PATH = "quartz_door";
    public static final String TRAPDOOR_PATH = "quartz_trapdoor";

    /** Vanilla's stone set, except that a wind charge does not move the block. */
    static final BlockSetType HAND_ONLY = new BlockSetType(
            BlockSetType.STONE.canOpenByHand(),
            false,
            BlockSetType.STONE.canButtonBeActivatedByArrows(),
            BlockSetType.STONE.pressurePlateSensitivity(),
            BlockSetType.STONE.blockSoundSet(),
            BlockSetType.STONE.doorClose(),
            BlockSetType.STONE.doorOpen(),
            BlockSetType.STONE.trapdoorClose(),
            BlockSetType.STONE.trapdoorOpen(),
            BlockSetType.STONE.pressurePlateClickOff(),
            BlockSetType.STONE.pressurePlateClickOn(),
            BlockSetType.STONE.buttonClickOff(),
            BlockSetType.STONE.buttonClickOn());

    public static final Declaration<Block> DOOR = new Declaration<>(DOOR_PATH,
            id -> new QuartzDoorBlock(quartz(id).pushReaction(PushReaction.POPPED)));

    public static final Declaration<Block> TRAPDOOR = new Declaration<>(TRAPDOOR_PATH,
            id -> new QuartzTrapdoorBlock(quartz(id).isValidSpawn((state, level, pos, type) -> false)));

    public static final Declaration<Item> DOOR_ITEM = new Declaration<>(DOOR_PATH,
            id -> new DoubleHighBlockItem(BuiltInRegistries.BLOCK.getValue(id), blockItem(id)));

    public static final Declaration<Item> TRAPDOOR_ITEM = new Declaration<>(TRAPDOOR_PATH,
            id -> new BlockItem(BuiltInRegistries.BLOCK.getValue(id), blockItem(id)));

    private QuartzDoors() {}

    /** Copied from the quartz block, so break time, tool, sound and map color follow it. */
    private static BlockBehaviour.Properties quartz(Identifier id) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.QUARTZ_BLOCK).noOcclusion().setId(ResourceKey.create(Registries.BLOCK, id));
    }

    private static Item.Properties blockItem(Identifier id) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix();
    }
}
