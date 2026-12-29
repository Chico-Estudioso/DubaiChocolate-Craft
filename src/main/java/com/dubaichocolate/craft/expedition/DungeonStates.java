package com.dubaichocolate.craft.expedition;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Estado de las dungeons de una dimensión, guardado en {@code SavedData} y con
 * clave por la posición empaquetada del Núcleo de Expedición.
 */
public class DungeonStates extends SavedData {
    private static final String DATA_NAME = "dubaichocolate_craft_dungeons";

    public static final SavedData.Factory<DungeonStates> FACTORY =
            new SavedData.Factory<>(DungeonStates::new, DungeonStates::load);

    private final Map<Long, DungeonInstance> instances = new HashMap<>();

    public static DungeonStates get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
    }

    public DungeonInstance getOrCreate(long key, String family) {
        DungeonInstance instance = instances.get(key);
        if (instance == null) {
            instance = new DungeonInstance(family);
            instances.put(key, instance);
            setDirty();
        } else if (instance.family().isBlank() && family != null && !family.isBlank()) {
            instance.setFamily(family);
            setDirty();
        }
        return instance;
    }

    public Optional<DungeonInstance> get(long key) {
        return Optional.ofNullable(instances.get(key));
    }

    /**
     * Instancia más cercana a un punto dentro de un radio en bloques. Las
     * posiciones se miden en el plano horizontal para no depender de la altura.
     */
    public Optional<Map.Entry<Long, DungeonInstance>> nearest(BlockPos center, double maxDistance) {
        double best = maxDistance * maxDistance;
        Map.Entry<Long, DungeonInstance> result = null;
        for (Map.Entry<Long, DungeonInstance> entry : instances.entrySet()) {
            BlockPos pos = BlockPos.of(entry.getKey());
            double dx = pos.getX() - center.getX();
            double dz = pos.getZ() - center.getZ();
            double distance = dx * dx + dz * dz;
            if (distance <= best) {
                best = distance;
                result = entry;
            }
        }
        return Optional.ofNullable(result);
    }

    public int resetNear(BlockPos center, double maxDistance, long gameTime) {
        int count = 0;
        double limit = maxDistance * maxDistance;
        for (Map.Entry<Long, DungeonInstance> entry : instances.entrySet()) {
            BlockPos pos = BlockPos.of(entry.getKey());
            double dx = pos.getX() - center.getX();
            double dz = pos.getZ() - center.getZ();
            if (dx * dx + dz * dz <= limit) {
                entry.getValue().reset(gameTime);
                count++;
            }
        }
        if (count > 0) {
            setDirty();
        }
        return count;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag list = new CompoundTag();
        for (Map.Entry<Long, DungeonInstance> entry : instances.entrySet()) {
            list.put(Long.toString(entry.getKey()), entry.getValue().save());
        }
        tag.put("instances", list);
        return tag;
    }

    public static DungeonStates load(CompoundTag tag, HolderLookup.Provider registries) {
        DungeonStates states = new DungeonStates();
        CompoundTag list = tag.getCompound("instances");
        for (String key : list.getAllKeys()) {
            try {
                states.instances.put(Long.parseLong(key), DungeonInstance.load(list.getCompound(key)));
            } catch (NumberFormatException ignored) {
                // Clave corrupta: se ignora la entrada.
            }
        }
        return states;
    }
}
