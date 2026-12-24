package com.tpwalke2.plausiblyvanilla.machines.content.farm;

import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Mob Farm block: the shared Machine block, bound to the farm's block entity type. */
public class MobFarmBlock extends MachineBlock {
    public MobFarmBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockEntityType<? extends MachineBlockEntity> machineType() {
        return MobFarm.blockEntityType();
    }
}
