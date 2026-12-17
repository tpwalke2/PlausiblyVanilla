package io.github.tpwalke2.plausiblyvanilla.content.farm;

import io.github.tpwalke2.plausiblyvanilla.content.machine.MachineBlock;
import io.github.tpwalke2.plausiblyvanilla.content.machine.MachineBlockEntity;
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
