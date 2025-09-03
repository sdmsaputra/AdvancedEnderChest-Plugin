package com.minekarta.advancedenderchest.data;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import com.minekarta.advancedenderchest.util.PermissionUtil;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages a cache of player data for quick, synchronous access by placeholders.
 */
public class PlayerDataManager {

    private final AdvancedEnderChest plugin;
    private final Map<UUID, PlayerData> playerDataCache = new ConcurrentHashMap<>();

    public PlayerDataManager(AdvancedEnderChest plugin) {
        this.plugin = plugin;
    }

    /**
     * Asynchronously loads a player's data into the cache.
     *
     * @param player The player to load data for.
     */
    public void loadPlayerData(Player player) {
        UUID uuid = player.getUniqueId();

        CompletableFuture<Integer> unlockedRowsFuture = plugin.getDatabaseManager().getDatabase().getUnlockedRows(uuid);
        CompletableFuture<ItemStack[]> contentsFuture = plugin.getDatabaseManager().getDatabase().getEnderChestContents(uuid);

        CompletableFuture.allOf(unlockedRowsFuture, contentsFuture).thenRun(() -> {
            int maxRows = PermissionUtil.getMaxRows(player);
            int unlockedRows = unlockedRowsFuture.join();
            ItemStack[] contents = contentsFuture.join();

            int usedSlots = (int) Arrays.stream(contents).filter(item -> item != null && !item.getType().isAir()).count();

            playerDataCache.put(uuid, new PlayerData(maxRows, unlockedRows, usedSlots));
            plugin.getLogger().info("Loaded data for " + player.getName() + " into cache.");
        }).exceptionally(ex -> {
            plugin.getLogger().warning("Failed to load data for " + player.getName() + " into cache.");
            ex.printStackTrace();
            return null;
        });
    }

    /**
     * Removes a player's data from the cache.
     *
     * @param player The player to remove.
     */
    public void unloadPlayerData(Player player) {
        playerDataCache.remove(player.getUniqueId());
        plugin.getLogger().info("Unloaded data for " + player.getName() + " from cache.");
    }

    /**
     * Gets the cached data for a player.
     *
     * @param player The player to get data for.
     * @return The PlayerData object, or null if not cached.
     */
    public PlayerData getPlayerData(Player player) {
        return playerDataCache.get(player.getUniqueId());
    }

    /**
     * Updates the used slots in the cache for a player.
     *
     * @param player    The player to update.
     * @param contents  The new inventory contents.
     */
    public void updateUsedSlots(Player player, ItemStack[] contents) {
        PlayerData data = getPlayerData(player);
        if (data != null) {
            int usedSlots = (int) Arrays.stream(contents).filter(item -> item != null && !item.getType().isAir()).count();
            data.setUsedSlots(usedSlots);
        }
    }

    /**
     * Updates the unlocked rows in the cache for a player.
     *
     * @param player The player to update.
     * @param newUnlockedRows The new number of unlocked rows.
     */
    public void updateUnlockedRows(Player player, int newUnlockedRows) {
        PlayerData data = getPlayerData(player);
        if (data != null) {
            data.setUnlockedRows(newUnlockedRows);
        }
    }
}
