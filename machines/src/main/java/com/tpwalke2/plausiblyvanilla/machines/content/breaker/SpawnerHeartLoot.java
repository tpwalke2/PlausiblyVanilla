package com.tpwalke2.plausiblyvanilla.machines.content.breaker;

import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Rolls the mod-owned Spawner Heart table for a spawner the Block Breaker is about to destroy. The table
 * is the mod's own (vanilla's {@code blocks/spawner} stays untouched), and reads the spawner's block
 * entity, so the caller must pass it in before the block is removed.
 */
public final class SpawnerHeartLoot {
    private static final Logger LOG = ModInfo.logger(ModInfo.LOG_LOOT);
    private static final ResourceKey<LootTable> TABLE = ResourceKey.create(Registries.LOOT_TABLE,
            Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, SpawnerHeart.LOOT_TABLE_PATH));

    private SpawnerHeartLoot() {}

    /**
     * Whether the Breaker may destroy this spawner for a Heart: the table is loaded and the spawner holds one
     * mob type, in {@code #plausiblyvanilla_machines:spawner_heart_mobs}. Otherwise it is refused and spends nothing.
     */
    public static boolean canDrop(ServerLevel level, @Nullable BlockEntity spawner) {
        return lookup(level).isPresent() && spawner != null
                && SpawnerHeart.soleMobId(spawner.saveWithFullMetadata(level.registryAccess())).filter(SpawnerHeart::isAllowedMob).isPresent();
    }

    private static Optional<LootTable> lookup(ServerLevel level) {
        return level.getServer().reloadableRegistries().lookup().lookup(Registries.LOOT_TABLE)
                .flatMap(loot -> loot.get(TABLE))
                .map(Holder.Reference::value);
    }

    /**
     * The drops for destroying {@code state} at {@code pos} with {@code head}, each Heart stamped with its
     * icon. Empty (after an error log) when the table is missing: a failure, distinct from a table that
     * drops nothing.
     */
    public static Optional<List<ItemStack>> roll(ServerLevel level, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity,
                                                 ItemStack head) {
        if (!canDrop(level, blockEntity)) {
            LOG.error("Spawner at {} holds no Spawner Heart mob, or the table {} is missing; it was left in place", pos, TABLE.identifier());
            return Optional.empty();
        }
        Optional<LootTable> table = lookup(level);
        if (table.isEmpty()) { // unreachable after canDrop, kept for a reload racing the roll
            LOG.error("Spawner Heart loot table {} not found; the spawner was left in place", TABLE.identifier());
            return Optional.empty();
        }
        LootParams.Builder builder = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.TOOL, head)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity);
        List<ItemStack> drops = table.get().getRandomItems(builder.create(LootContextParamSets.BLOCK), level.getRandom());

        drops.forEach(SpawnerHeart::stampIcon);
        return Optional.of(drops);
    }
}
