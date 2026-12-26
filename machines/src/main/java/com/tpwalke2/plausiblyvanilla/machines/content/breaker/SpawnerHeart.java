package com.tpwalke2.plausiblyvanilla.machines.content.breaker;

import com.tpwalke2.plausiblyvanilla.machines.content.Declaration;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;

/**
 * The Spawner Heart: the Mob Farm's tool item, one item carrying a mob type, enchantable, no durability.
 * The mob type is the spawner's own {@code SpawnData} and {@code SpawnPotentials} NBT, copied into the
 * Heart's {@code custom_data} by the mod-owned loot table (datapack only). Code adds the icon (the Breaker stamps
 * the mob id into {@code custom_model_data} so the item model can tint per mob type), the tooltip line and the
 * creative menu's one Heart per mob.
 */
public final class SpawnerHeart {
    public static final String PATH = "spawner_heart";
    /** Loot table path (under {@code loot_table/}) the Block Breaker rolls when it destroys a spawner. */
    public static final String LOOT_TABLE_PATH = "breaker/spawner_heart";
    public static final String SPAWN_DATA_KEY = "SpawnData";
    public static final String SPAWN_POTENTIALS_KEY = "SpawnPotentials";
    private static final String ENTITY_KEY = "entity";
    /** Key of a {@code SpawnPotentials} entry's spawn data. */
    public static final String POTENTIAL_DATA_KEY = "data";
    private static final String ID_KEY = "id";
    private static final int ENCHANTABILITY = 15;
    private static final String ALLOWED_MOBS_TAG = "spawner_heart_mobs";

    public static final Declaration<Item> ITEM = new Declaration<>(PATH, id -> new SpawnerHeartItem(new Item.Properties()
            .setId(ResourceKey.create(Registries.ITEM, id))
            .stacksTo(1)
            .enchantable(ENCHANTABILITY)));

    private SpawnerHeart() {}

    public static Identifier id() {
        return Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, PATH);
    }

    public static boolean isHeart(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == BuiltInRegistries.ITEM.getValue(id());
    }

    /**
     * The mob entity id a Heart's {@code custom_data} names: the current {@code SpawnData} when present,
     * else the first {@code SpawnPotentials} entry (a vanilla spawner placed by command may have only that).
     * Empty for a Heart with neither, or for a malformed one; never throws.
     */
    public static Optional<String> mobId(ItemStack heart) {
        return mobId(customData(heart));
    }

    /** Same as {@link #mobId(ItemStack)}, for a spawner's saved block entity tag or a Heart's {@code custom_data}. */
    public static Optional<String> mobId(CompoundTag tag) {
        Optional<String> current = tag.getCompound(SPAWN_DATA_KEY).flatMap(SpawnerHeart::entityId);
        if (current.isPresent()) {
            return current;
        }
        return tag.getList(SPAWN_POTENTIALS_KEY)
                .filter(potentials -> !potentials.isEmpty())
                .flatMap(potentials -> potentials.getCompound(0))
                .flatMap(entry -> entry.getCompound(POTENTIAL_DATA_KEY))
                .flatMap(SpawnerHeart::entityId);
    }

    /**
     * The one mob entity id a Heart's {@code custom_data} (or a spawner's saved tag) names, when its
     * {@code SpawnData} and every {@code SpawnPotentials} entry agree. A Heart carries one mob type, so data
     * naming two (only made by command) or none gives empty; never throws.
     */
    public static Optional<String> soleMobId(CompoundTag tag) {
        List<String> ids = mobIds(tag).stream().distinct().toList();
        return ids.size() == 1 ? Optional.of(ids.getFirst()) : Optional.empty();
    }

    /**
     * Every mob entity id a Heart's {@code custom_data} (or a spawner's saved tag) names: the {@code SpawnData}
     * entity, then each {@code SpawnPotentials} entry's. An entry without an id is skipped; never throws.
     */
    private static List<String> mobIds(CompoundTag tag) {
        List<String> ids = new ArrayList<>();
        tag.getCompound(SPAWN_DATA_KEY).flatMap(SpawnerHeart::entityId).ifPresent(ids::add);
        tag.getList(SPAWN_POTENTIALS_KEY).ifPresent(potentials -> {
            for (int i = 0; i < potentials.size(); i++) {
                potentials.getCompound(i).flatMap(entry -> entry.getCompound(POTENTIAL_DATA_KEY)).flatMap(SpawnerHeart::entityId).ifPresent(ids::add);
            }
        });
        return ids;
    }

    /** Stamps the mob id into {@code custom_model_data} for the item model's tint selector; a Heart with no mob id is left as is. */
    public static void stampIcon(ItemStack heart) {
        mobId(heart).ifPresent(id -> heart.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of(), List.of(), List.of(id), List.of())));
    }

    /**
     * The tooltip line naming the one registered mob a Heart carries; empty when it names none, several or an
     * unknown one. Never throws.
     */
    public static Optional<Component> mobTooltipLine(ItemStack heart) {
        return soleMobId(customData(heart))
                .map(Identifier::tryParse)
                .flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional)
                .map(type -> Component.translatable(type.getDescriptionId()).withStyle(ChatFormatting.GRAY));
    }

    /**
     * The Hearts the creative menu lists: one per mob in {@link #allowedMobsTag()}, in tag order, datapack
     * additions included. No plain Heart: it would name no mob and run nothing.
     */
    public static List<ItemStack> creativeStacks(HolderLookup.Provider holders) {
        return holders.lookupOrThrow(Registries.ENTITY_TYPE).get(allowedMobsTag()).stream()
                .flatMap(HolderSet::stream)
                .flatMap(mob -> mob.unwrapKey().stream())
                .map(key -> withMob(key.identifier().toString()))
                .toList();
    }

    /** A Heart as a spawner of {@code mobId} drops it: its {@code SpawnData} and the icon stamp. */
    private static ItemStack withMob(String mobId) {
        CompoundTag entity = new CompoundTag();
        entity.putString(ID_KEY, mobId);
        CompoundTag spawnData = new CompoundTag();
        spawnData.put(ENTITY_KEY, entity);
        CompoundTag data = new CompoundTag();
        data.put(SPAWN_DATA_KEY, spawnData);
        ItemStack heart = new ItemStack(BuiltInRegistries.ITEM.getValue(id()));
        heart.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
        stampIcon(heart);
        return heart;
    }

    /** Entity-type tag of the mobs a Spawner Heart may exist for: those vanilla spawners naturally hold. Datapacks extend it. */
    public static TagKey<EntityType<?>> allowedMobsTag() {
        return TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, ALLOWED_MOBS_TAG));
    }

    /** Whether {@code mobId} names a registered entity type in {@link #allowedMobsTag()}; false for unknown or malformed ids. */
    public static boolean isAllowedMob(String mobId) {
        Identifier id = Identifier.tryParse(mobId);
        return id != null && BuiltInRegistries.ENTITY_TYPE.get(id).map(type -> type.is(allowedMobsTag())).orElse(false);
    }

    private static CompoundTag customData(ItemStack heart) {
        return heart.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    private static Optional<String> entityId(CompoundTag spawnData) {
        return spawnData.getCompound(ENTITY_KEY).flatMap(entity -> entity.getString(ID_KEY));
    }
}
