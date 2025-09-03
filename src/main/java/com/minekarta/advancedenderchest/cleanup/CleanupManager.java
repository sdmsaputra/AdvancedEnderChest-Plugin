package com.minekarta.advancedenderchest.cleanup;

import com.minekarta.advancedenderchest.AdvancedEnderChest;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Manages the cleanup of inactive player data.
 */
public class CleanupManager {

    private final AdvancedEnderChest plugin;

    public CleanupManager(AdvancedEnderChest plugin) {
        this.plugin = plugin;
    }

    /**
     * Runs the cleanup process.
     *
     * @return A CompletableFuture that completes with the number of players whose data was deleted.
     */
    public CompletableFuture<Integer> runCleanup() {
        int inactiveDays = plugin.getConfigManager().getInactiveDays();
        if (inactiveDays <= 0) {
            // Cleanup is disabled, return 0
            return CompletableFuture.completedFuture(0);
        }

        long inactiveMillis = TimeUnit.DAYS.toMillis(inactiveDays);
        long inactiveSince = System.currentTimeMillis() - inactiveMillis;

        return plugin.getDatabaseManager().getDatabase().getInactivePlayers(inactiveSince)
                .thenCompose(playersToDelete -> {
                    if (playersToDelete == null || playersToDelete.isEmpty()) {
                        return CompletableFuture.completedFuture(0);
                    }
                    // Delete the data and then return the count of deleted players
                    return plugin.getDatabaseManager().getDatabase().deletePlayerData(playersToDelete)
                            .thenApply(v -> playersToDelete.size());
                });
    }
}
