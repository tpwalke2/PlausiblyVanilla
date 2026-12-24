package com.tpwalke2.plausiblyvanilla.machines.content.press;

import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Item Press block: the shared Machine block, bound to the press's block entity type. */
public class ItemPressBlock extends MachineBlock {
    public ItemPressBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockEntityType<? extends MachineBlockEntity> machineType() {
        return ItemPress.blockEntityType();
    }
}
