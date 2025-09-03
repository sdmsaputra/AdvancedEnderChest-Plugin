package com.minekarta.advancedenderchest.database;

import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Interface for all database operations.
 * This provides an abstraction layer for different database implementations (e.g., SQLite, MySQL).
 */
public interface Database {

    /**
     * Connects to the database and initializes tables.
     */
    void connect();

    /**
     * Disconnects from the database and closes the connection pool.
     */
    void disconnect();

    /**
     * Retrieves the contents of a player's EnderChest.
     *
     * @param playerUUID The UUID of the player.
     * @return A CompletableFuture that will complete with an array of ItemStacks.
     */
    CompletableFuture<ItemStack[]> getEnderChestContents(UUID playerUUID);

    /**
     * Saves the contents of a player's EnderChest.
     *
     * @param playerUUID The UUID of the player.
     * @param contents   The array of ItemStacks to save.
     * @return A CompletableFuture that completes when the operation is finished.
     */
    CompletableFuture<Void> saveEnderChestContents(UUID playerUUID, ItemStack[] contents);

    /**
     * Retrieves the number of unlocked rows for a player.
     *
     * @param playerUUID The UUID of the player.
     * @return A CompletableFuture that will complete with the number of unlocked rows.
     */
    CompletableFuture<Integer> getUnlockedRows(UUID playerUUID);

    /**
     * Sets the number of unlocked rows for a player.
     *
     * @param playerUUID The UUID of the player.
     * @param rows       The number of rows to set.
     * @return A CompletableFuture that completes when the operation is finished.
     */
    CompletableFuture<Void> setUnlockedRows(UUID playerUUID, int rows);

    /**
     * Retrieves all EnderChest data for database migration.
     *
     * @return A map of player UUIDs to their serialized inventory contents.
     */
    CompletableFuture<Map<UUID, String>> getAllEnderChestData();

    /**
     * Retrieves all unlocked row data for database migration.
     *
     * @return A map of player UUIDs to their number of unlocked rows.
     */
    CompletableFuture<Map<UUID, Integer>> getAllUnlockedRowsData();

    /**
     * Saves all data during a database migration.
     *
     * @param chestData The map of EnderChest contents.
     * @param rowsData  The map of unlocked rows.
     * @return A CompletableFuture that completes when the operation is finished.
     */
    CompletableFuture<Void> saveAllData(Map<UUID, String> chestData, Map<UUID, Integer> rowsData);

    /**
     * Finds players who have not logged in since the given timestamp.
     *
     * @param inactiveSince The timestamp in milliseconds.
     * @return A list of UUIDs of inactive players.
     */
    CompletableFuture<List<UUID>> getInactivePlayers(long inactiveSince);

    /**
     * Deletes all data for a list of players.
     *
     * @param playerUUIDs The list of player UUIDs to delete.
     * @return A CompletableFuture that completes when the operation is finished.
     */
    CompletableFuture<Void> deletePlayerData(List<UUID> playerUUIDs);
}
