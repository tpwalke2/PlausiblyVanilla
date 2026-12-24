package com.tpwalke2.plausiblyvanilla.machines.gametest.fixture;

import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import java.util.Set;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Registers the game-test-only fixture Machine (test mod main entrypoint; never shipped). */
public final class FixtureMachine implements ModInitializer {
    /** Test mod id, as build.gradle sets it: main mod id plus "-test". */
    public static final String TEST_MOD_ID = ModInfo.MOD_ID + "-test";
    public static final String PATH = "fixture_machine";
    public static final Identifier ID = Identifier.fromNamespaceAndPath(TEST_MOD_ID, PATH);
    public static Block BLOCK;
    public static Item ITEM;
    public static BlockEntityType<FixtureMachineBlockEntity> TYPE;

    @Override
    public void onInitialize() {
        BLOCK = Registry.register(BuiltInRegistries.BLOCK, ID, new FixtureMachineBlock(
                BlockBehaviour.Properties.of().strength(3.5F).setId(ResourceKey.create(Registries.BLOCK, ID))));
        ITEM = Registry.register(BuiltInRegistries.ITEM, ID, new BlockItem(BLOCK,
                new Item.Properties().setId(ResourceKey.create(Registries.ITEM, ID)).useBlockDescriptionPrefix()));
        TYPE = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ID,
                new BlockEntityType<>(FixtureMachineBlockEntity::new, Set.of(BLOCK)));
    }

    private static final class FixtureMachineBlock extends MachineBlock {
        FixtureMachineBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected BlockEntityType<? extends MachineBlockEntity> machineType() {
            return TYPE;
        }
    }
}
