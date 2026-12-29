package com.dubaichocolate.craft.expedition;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.common.util.INBTSerializable;

/**
 * Progreso de expedición de un jugador: sellos, familias descubiertas,
 * victorias por familia, planos, reliquias y campamento hogar. Se guarda como
 * dato adjunto del jugador y no se pierde al morir.
 */
public class ExpeditionProgress implements INBTSerializable<CompoundTag> {
    private final Set<String> seals = new LinkedHashSet<>();
    private final Set<String> discovered = new LinkedHashSet<>();
    private final Map<String, Integer> completions = new LinkedHashMap<>();
    private final Set<String> blueprints = new LinkedHashSet<>();
    private final Set<String> relics = new LinkedHashSet<>();
    private String homeCamp = "";

    public Set<String> seals() {
        return Collections.unmodifiableSet(seals);
    }

    public Set<String> discovered() {
        return Collections.unmodifiableSet(discovered);
    }

    public Map<String, Integer> completions() {
        return Collections.unmodifiableMap(completions);
    }

    public Set<String> blueprints() {
        return Collections.unmodifiableSet(blueprints);
    }

    public Set<String> relics() {
        return Collections.unmodifiableSet(relics);
    }

    public String homeCamp() {
        return homeCamp;
    }

    public int completionsOf(String familyId) {
        return completions.getOrDefault(familyId, 0);
    }

    public boolean hasSeal(String familyId) {
        return seals.contains(familyId);
    }

    public boolean addSeal(String familyId) {
        return seals.add(familyId);
    }

    public boolean discover(String familyId) {
        return discovered.add(familyId);
    }

    public int addCompletion(String familyId) {
        int next = completionsOf(familyId) + 1;
        completions.put(familyId, next);
        return next;
    }

    public boolean addBlueprint(String id) {
        return blueprints.add(id);
    }

    public boolean addRelic(String id) {
        return relics.add(id);
    }

    public void setHomeCamp(String id) {
        homeCamp = id == null ? "" : id;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.put("seals", stringList(seals));
        tag.put("discovered", stringList(discovered));
        tag.put("blueprints", stringList(blueprints));
        tag.put("relics", stringList(relics));
        CompoundTag counts = new CompoundTag();
        for (Map.Entry<String, Integer> entry : completions.entrySet()) {
            counts.putInt(entry.getKey(), entry.getValue());
        }
        tag.put("completions", counts);
        tag.putString("home_camp", homeCamp);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        seals.clear();
        seals.addAll(readStringList(tag, "seals"));
        discovered.clear();
        discovered.addAll(readStringList(tag, "discovered"));
        blueprints.clear();
        blueprints.addAll(readStringList(tag, "blueprints"));
        relics.clear();
        relics.addAll(readStringList(tag, "relics"));
        completions.clear();
        CompoundTag counts = tag.getCompound("completions");
        for (String key : counts.getAllKeys()) {
            completions.put(key, counts.getInt(key));
        }
        homeCamp = tag.getString("home_camp");
    }

    private static ListTag stringList(Set<String> values) {
        ListTag list = new ListTag();
        for (String value : values) {
            list.add(StringTag.valueOf(value));
        }
        return list;
    }

    private static Set<String> readStringList(CompoundTag tag, String key) {
        Set<String> result = new LinkedHashSet<>();
        ListTag list = tag.getList(key, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            result.add(list.getString(i));
        }
        return result;
    }
}
