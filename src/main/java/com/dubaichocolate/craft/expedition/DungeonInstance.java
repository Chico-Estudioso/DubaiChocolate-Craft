package com.dubaichocolate.craft.expedition;

import net.minecraft.nbt.CompoundTag;

/**
 * Estado compartido de una dungeon generada o colocada, identificada por la
 * dimensión y la posición de su Núcleo de Expedición.
 */
public class DungeonInstance {
    private String family = "";
    private boolean bossDefeated;
    private int openedChests;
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

    public int openedChests() {
        return openedChests;
    }

    public void setOpenedChests(int openedChests) {
        this.openedChests = openedChests;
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
        openedChests = 0;
        wavesExhausted = false;
        doorsOpen = 0;
        lastResetGameTime = gameTime;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("family", family);
        tag.putBoolean("boss_defeated", bossDefeated);
        tag.putInt("opened_chests", openedChests);
        tag.putBoolean("waves_exhausted", wavesExhausted);
        tag.putInt("doors_open", doorsOpen);
        tag.putLong("last_reset", lastResetGameTime);
        return tag;
    }

    public static DungeonInstance load(CompoundTag tag) {
        DungeonInstance instance = new DungeonInstance(tag.getString("family"));
        instance.setBossDefeated(tag.getBoolean("boss_defeated"));
        instance.setOpenedChests(tag.getInt("opened_chests"));
        instance.setWavesExhausted(tag.getBoolean("waves_exhausted"));
        instance.setDoorsOpen(tag.getInt("doors_open"));
        instance.setLastResetGameTime(tag.getLong("last_reset"));
        return instance;
    }
}
