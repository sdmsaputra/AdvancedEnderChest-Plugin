package com.minekarta.advancedenderchest.util;

import org.bukkit.entity.Player;

/**
 * Utility class for checking player permissions.
 */
public class PermissionUtil {

    /**
     * Gets the maximum number of rows a player is allowed in their EnderChest.
     * This is determined by checking permissions in descending order (from 6 to 1).
     *
     * @param player The player to check.
     * @return The maximum number of rows allowed. Defaults to 1.
     */
    public static int getMaxRows(Player player) {
        for (int i = 6; i > 0; i--) {
            if (player.hasPermission("advancedenderchest.size." + i)) {
                return i;
            }
        }
        // The plugin.yml should grant advancedenderchest.size.1 by default,
        // but this is a safe fallback.
        return 1;
    }
}
