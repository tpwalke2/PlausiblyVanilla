package io.github.tpwalke2.plausiblyvanilla.content.grinder;

import io.github.tpwalke2.plausiblyvanilla.content.machine.MachineBlock;
import io.github.tpwalke2.plausiblyvanilla.content.machine.MachineBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Ore Grinder block: the shared Machine block, bound to the grinder's block entity type. */
public class OreGrinderBlock extends MachineBlock {
    public OreGrinderBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockEntityType<? extends MachineBlockEntity> machineType() {
        return OreGrinder.blockEntityType();
    }
}
