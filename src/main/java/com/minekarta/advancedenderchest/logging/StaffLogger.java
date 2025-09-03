package com.minekarta.advancedenderchest.logging;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Handles logging of staff actions to a file.
 */
public class StaffLogger {

    private final AdvancedEnderChest plugin;
    private final File logFile;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public StaffLogger(AdvancedEnderChest plugin) {
        this.plugin = plugin;
        this.logFile = new File(plugin.getDataFolder(), "logs/staff-actions.log");
        setupLogFile();
    }

    private void setupLogFile() {
        if (!logFile.exists()) {
            try {
                logFile.getParentFile().mkdirs();
                logFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Could not create staff log file!");
                e.printStackTrace();
            }
        }
    }

    /**
     * Logs an action performed by a staff member.
     *
     * @param staff  The staff member who performed the action.
     * @param target The player who was the target of the action. Can be null.
     * @param action The details of the action performed.
     */
    public void logAction(Player staff, Player target, String action) {
        String staffName = staff.getName();
        String targetName = (target != null) ? target.getName() : "N/A";
        String timestamp = dateFormat.format(new Date());

        String logMessage = String.format("[%s] [Staff: %s] [Target: %s] Action: %s",
                timestamp, staffName, targetName, action);

        try (PrintWriter writer = new PrintWriter(new FileWriter(logFile, true))) {
            writer.println(logMessage);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to write to staff log file!");
            e.printStackTrace();
        }
    }

    /**
     * Logs an action performed by a staff member that doesn't involve a target player.
     *
     * @param staff  The staff member who performed the action.
     * @param action The details of the action performed.
     */
    public void logAction(Player staff, String action) {
        logAction(staff, null, action);
    }
}
