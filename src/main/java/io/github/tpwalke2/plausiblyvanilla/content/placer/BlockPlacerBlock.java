package io.github.tpwalke2.plausiblyvanilla.content.placer;

import io.github.tpwalke2.plausiblyvanilla.content.machine.MachineBlock;
import io.github.tpwalke2.plausiblyvanilla.content.machine.MachineBlockEntity;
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
