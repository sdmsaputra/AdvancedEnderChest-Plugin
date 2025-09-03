package com.minekarta.advancedenderchest.data;

/**
 * A Plain Old Java Object (POJO) to cache player data for synchronous access,
 * primarily for PlaceholderAPI.
 */
public class PlayerData {

    private int maxRows;
    private int unlockedRows;
    private int usedSlots;
    private int totalSlots;

    public PlayerData(int maxRows, int unlockedRows, int usedSlots) {
        this.maxRows = maxRows;
        this.unlockedRows = unlockedRows;
        this.usedSlots = usedSlots;
        this.totalSlots = unlockedRows * 9;
    }

    // Getters
    public int getMaxRows() {
        return maxRows;
    }

    public int getUnlockedRows() {
        return unlockedRows;
    }

    public int getUsedSlots() {
        return usedSlots;
    }

    public int getTotalSlots() {
        return totalSlots;
    }

    // Setters for updating the cache
    public void setMaxRows(int maxRows) {
        this.maxRows = maxRows;
    }

    public void setUnlockedRows(int unlockedRows) {
        this.unlockedRows = unlockedRows;
        this.totalSlots = unlockedRows * 9;
    }

    public void setUsedSlots(int usedSlots) {
        this.usedSlots = usedSlots;
    }
}
