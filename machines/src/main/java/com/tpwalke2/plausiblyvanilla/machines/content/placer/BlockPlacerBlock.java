package com.tpwalke2.plausiblyvanilla.machines.content.placer;

import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Block Placer block: the shared Machine block, bound to the placer's block entity type. */
public class BlockPlacerBlock extends MachineBlock {
    public BlockPlacerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockEntityType<? extends MachineBlockEntity> machineType() {
        return BlockPlacer.blockEntityType();
    }
}
