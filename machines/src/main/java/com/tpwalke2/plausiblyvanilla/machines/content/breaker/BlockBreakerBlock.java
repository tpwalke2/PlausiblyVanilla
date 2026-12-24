package com.tpwalke2.plausiblyvanilla.machines.content.breaker;

import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Block Breaker block: the shared Machine block, bound to the breaker's block entity type. */
public class BlockBreakerBlock extends MachineBlock {
    public BlockBreakerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockEntityType<? extends MachineBlockEntity> machineType() {
        return BlockBreaker.blockEntityType();
    }
}
