package com.dubaichocolate.craft.expedition;

import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;

/**
 * Estado compartido de una dungeon generada o colocada, identificada por la
 * dimensión y la posición de su Núcleo de Expedición.
 */
public class DungeonInstance {
    private String family = "";
    private boolean bossDefeated;
    private final Set<Long> openedChests = new LinkedHashSet<>();
    private boolean wavesExhausted;
    private int doorsOpen;
    private long lastResetGameTime;

    public DungeonInstance(String family) {
        this.family = family == null ? "" : family;
    }

    public String family() {
        return family;
    }

    public void setFamily(String family) {
        this.family = family == null ? "" : family;
    }

    public boolean bossDefeated() {
        return bossDefeated;
    }

    public void setBossDefeated(boolean bossDefeated) {
        this.bossDefeated = bossDefeated;
    }

    /** Posiciones de cofres ya abiertos en esta instancia. */
    public Set<Long> openedChests() {
        return java.util.Collections.unmodifiableSet(openedChests);
    }

    public boolean markChestOpened(long posKey) {
        return openedChests.add(posKey);
    }

    public boolean wavesExhausted() {
        return wavesExhausted;
    }

    public void setWavesExhausted(boolean wavesExhausted) {
        this.wavesExhausted = wavesExhausted;
    }

    public int doorsOpen() {
        return doorsOpen;
    }

    public void setDoorsOpen(int doorsOpen) {
        this.doorsOpen = doorsOpen;
    }

    public long lastResetGameTime() {
        return lastResetGameTime;
    }

    public void setLastResetGameTime(long lastResetGameTime) {
        this.lastResetGameTime = lastResetGameTime;
    }

    public void reset(long gameTime) {
        bossDefeated = false;
        openedChests.clear();
        wavesExhausted = false;
        doorsOpen = 0;
        lastResetGameTime = gameTime;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("family", family);
        tag.putBoolean("boss_defeated", bossDefeated);
        ListTag chests = new ListTag();
        for (long key : openedChests) {
            chests.add(LongTag.valueOf(key));
        }
        tag.put("opened_chests", chests);
        tag.putBoolean("waves_exhausted", wavesExhausted);
        tag.putInt("doors_open", doorsOpen);
        tag.putLong("last_reset", lastResetGameTime);
        return tag;
    }

    public static DungeonInstance load(CompoundTag tag) {
        DungeonInstance instance = new DungeonInstance(tag.getString("family"));
        instance.setBossDefeated(tag.getBoolean("boss_defeated"));
        for (long key : tag.getLongArray("opened_chests")) {
            instance.markChestOpened(key);
        }
        instance.setWavesExhausted(tag.getBoolean("waves_exhausted"));
        instance.setDoorsOpen(tag.getInt("doors_open"));
        instance.setLastResetGameTime(tag.getLong("last_reset"));
        return instance;
    }
}
