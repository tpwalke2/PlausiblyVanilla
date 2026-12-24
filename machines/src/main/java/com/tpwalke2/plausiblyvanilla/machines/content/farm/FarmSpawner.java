package com.tpwalke2.plausiblyvanilla.machines.content.farm;

import com.tpwalke2.plausiblyvanilla.machines.content.Tuning;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.SpawnerHeart;
import com.tpwalke2.plausiblyvanilla.machines.core.farm.MobFarmTuning;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.AABB;

/**
 * Turns a Spawner Heart into spawns through the vanilla spawner, so spawn rules, positions, the mob cap and
 * {@code finalizeSpawn} are vanilla's. The Heart's {@code custom_data} holds the {@code SpawnData} and
 * {@code SpawnPotentials} its spawner had (ticket 13); {@link #read} checks them with {@link SpawnData#CODEC}
 * and {@link #spawnWave} loads them into a fresh {@link BaseSpawner} with the tuned settings and a zero delay,
 * then ticks it once: one vanilla spawn wave. The Mob Farm's own cycle replaces the spawner's delay.
 */
public final class FarmSpawner {
    private static final String ENTITY_KEY = SpawnData.ENTITY_TAG;
    /** The vanilla entity flag that stops a mob despawning; stripped so farm mobs stay non-persistent. */
    private static final String PERSISTENCE_KEY = "PersistenceRequired";
    private static final String DELAY_KEY = "Delay";
    private static final String SPAWN_COUNT_KEY = "SpawnCount";
    private static final String MAX_NEARBY_ENTITIES_KEY = "MaxNearbyEntities";
    private static final String REQUIRED_PLAYER_RANGE_KEY = "RequiredPlayerRange";
    private static final String SPAWN_RANGE_KEY = "SpawnRange";

    /**
     * What a Heart makes the farm spawn: the spawner NBT to load ({@code SpawnData} or {@code SpawnPotentials},
     * persistence stripped) and its one mob type, for the mob cap.
     */
    public record FarmMobs(CompoundTag spawnerData, EntityType<?> type) {}

    private FarmSpawner() {}

    /**
     * The mobs {@code heart} spawns, or empty when it names no mob or more than one type, names a mob outside
     * {@code #plausiblyvanilla_machines:spawner_heart_mobs} (unknown and modded ids included), or its data does not
     * parse. Never throws.
     */
    public static Optional<FarmMobs> read(ItemStack heart) {
        if (!SpawnerHeart.isHeart(heart)) {
            return Optional.empty();
        }
        CompoundTag tag = heart.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        Optional<EntityType<?>> type = SpawnerHeart.soleMobId(tag).filter(SpawnerHeart::isAllowedMob)
                .flatMap(id -> BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(id)));
        if (type.isEmpty()) {
            return Optional.empty();
        }
        CompoundTag spawnerData = new CompoundTag();
        Optional<ListTag> potentials = tag.getList(SpawnerHeart.SPAWN_POTENTIALS_KEY).filter(list -> !list.isEmpty());
        if (potentials.isPresent()) {
            // Without SpawnData the spawner draws a weighted potential every wave, as vanilla does after each spawn.
            if (SpawnData.LIST_CODEC.parse(NbtOps.INSTANCE, potentials.get()).result().isEmpty()) {
                return Optional.empty();
            }
            ListTag list = potentials.get();
            for (int i = 0; i < list.size(); i++) {
                list.getCompound(i).flatMap(entry -> entry.getCompound(SpawnerHeart.POTENTIAL_DATA_KEY)).ifPresent(FarmSpawner::stripPersistence);
            }
            spawnerData.put(SpawnerHeart.SPAWN_POTENTIALS_KEY, list);
        } else {
            Optional<CompoundTag> data = tag.getCompound(SpawnerHeart.SPAWN_DATA_KEY);
            if (data.isEmpty() || SpawnData.CODEC.parse(NbtOps.INSTANCE, data.get()).result().isEmpty()) {
                return Optional.empty();
            }
            stripPersistence(data.get());
            spawnerData.put(SpawnerHeart.SPAWN_DATA_KEY, data.get());
        }
        return Optional.of(new FarmMobs(spawnerData, type.get()));
    }

    /** How many of {@code mobs}' type are within the tuned spawn range of {@code pos}, counted as vanilla counts its cap. */
    public static int nearby(ServerLevel level, BlockPos pos, FarmMobs mobs, Tuning tuning) {
        int range = tuning.getInt(MobFarmTuning.SPAWN_RANGE, MobFarmTuning.DEFAULT_SPAWN_RANGE);
        AABB box = new AABB(pos).inflate(Math.max(0, range));
        return level.getEntities((Entity) null, box,
                entity -> entity.isAlive() && entity.getType() == mobs.type()).size();
    }

    /** Whether the tuned player range of {@code pos} holds a living, non-spectator player (vanilla's spawner check). */
    public static boolean playerNear(ServerLevel level, BlockPos pos, Tuning tuning) {
        int range = tuning.getInt(MobFarmTuning.REQUIRED_PLAYER_RANGE, MobFarmTuning.DEFAULT_REQUIRED_PLAYER_RANGE);
        return level.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, range);
    }

    /** One vanilla spawn wave of {@code mobs} around {@code pos}, with the tuned count, cap and ranges. */
    public static void spawnWave(ServerLevel level, BlockPos pos, FarmMobs mobs, Tuning tuning) {
        CompoundTag settings = mobs.spawnerData().copy();
        settings.putShort(DELAY_KEY, (short) 0);
        settings.putInt(SPAWN_COUNT_KEY, Math.max(0, tuning.getInt(MobFarmTuning.SPAWN_COUNT, MobFarmTuning.DEFAULT_SPAWN_COUNT)));
        settings.putInt(MAX_NEARBY_ENTITIES_KEY, tuning.getInt(MobFarmTuning.MAX_NEARBY_ENTITIES, MobFarmTuning.DEFAULT_MAX_NEARBY_ENTITIES));
        settings.putInt(REQUIRED_PLAYER_RANGE_KEY,
                tuning.getInt(MobFarmTuning.REQUIRED_PLAYER_RANGE, MobFarmTuning.DEFAULT_REQUIRED_PLAYER_RANGE));
        settings.putInt(SPAWN_RANGE_KEY, Math.max(0, tuning.getInt(MobFarmTuning.SPAWN_RANGE, MobFarmTuning.DEFAULT_SPAWN_RANGE)));
        BaseSpawner spawner = new BaseSpawner() {
            @Override
            public void broadcastEvent(Level eventLevel, BlockPos eventPos, int eventId) {
                // The only event is the client display spin reset; the farm shows no spinning mob.
            }
        };
        spawner.load(level, pos, TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), settings));
        spawner.serverTick(level, pos);
    }

    private static void stripPersistence(CompoundTag spawnData) {
        spawnData.getCompound(ENTITY_KEY).ifPresent(entity -> entity.remove(PERSISTENCE_KEY));
    }
}
