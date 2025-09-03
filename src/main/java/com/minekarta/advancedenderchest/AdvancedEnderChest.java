package com.minekarta.advancedenderchest;

import com.minekarta.advancedenderchest.cleanup.CleanupManager;
import com.minekarta.advancedenderchest.commands.*;
import com.minekarta.advancedenderchest.config.ConfigManager;
import com.minekarta.advancedenderchest.config.LocaleManager;
import com.minekarta.advancedenderchest.data.PlayerDataManager;
import com.minekarta.advancedenderchest.database.DatabaseManager;
import com.minekarta.advancedenderchest.gui.EnderChestManager;
import com.minekarta.advancedenderchest.listeners.EnderChestListener;
import com.minekarta.advancedenderchest.listeners.PlayerListener;
import com.minekarta.advancedenderchest.logging.StaffLogger;
import com.minekarta.advancedenderchest.managers.MigrationManager;
import com.minekarta.advancedenderchest.placeholders.EnderChestExpansion;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main class for the AdvancedEnderChest plugin.
 */
public final class AdvancedEnderChest extends JavaPlugin {

    private ConfigManager configManager;
    private LocaleManager localeManager;
    private DatabaseManager databaseManager;
    private EnderChestManager enderChestManager;
    private CommandManager commandManager;
    private StaffLogger staffLogger;
    private PlayerDataManager playerDataManager;
    private CleanupManager cleanupManager;
    private MigrationManager migrationManager;

    @Override
    public void onEnable() {
        // Initialize managers
        configManager = new ConfigManager(this);
        localeManager = new LocaleManager(this, configManager);
        databaseManager = new DatabaseManager(this, configManager);
        enderChestManager = new EnderChestManager(this);
        commandManager = new CommandManager(this);
        staffLogger = new StaffLogger(this);
        playerDataManager = new PlayerDataManager(this);
        cleanupManager = new CleanupManager(this);
        migrationManager = new MigrationManager(this);

        // Connect to the database
        databaseManager.connect();

        // Register listeners
        getServer().getPluginManager().registerEvents(new EnderChestListener(this, enderChestManager), this);
        getServer().getPluginManager().registerEvents(new PlayerListener(playerDataManager), this);

        // Register commands
        registerCommands();

        // Register PlaceholderAPI expansion
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new EnderChestExpansion(this).register();
            getLogger().info("Successfully registered PlaceholderAPI expansion.");
        } else {
            getLogger().info("PlaceholderAPI not found, placeholders will not be available.");
        }

        // Schedule automated cleanup task
        scheduleCleanupTask();

        getLogger().info("AdvancedEnderChest has been enabled!");
    }

    @Override
    public void onDisable() {
        // Disconnect from the database
        if (databaseManager != null) {
            databaseManager.disconnect();
        }
        getLogger().info("AdvancedEnderChest has been disabled!");
    }

    private void registerCommands() {
        commandManager.registerSubCommand(new ReloadCommand(this));
        commandManager.registerSubCommand(new OpenCommand(this));
        commandManager.registerSubCommand(new UnlockCommand(this));
        commandManager.registerSubCommand(new CleanupCommand(this));
        commandManager.registerSubCommand(new MigrateCommand(this));
        getCommand("enderchest").setExecutor(commandManager);
        getCommand("enderchest").setTabCompleter(commandManager);
    }

    private void scheduleCleanupTask() {
        if (getConfigManager().getInactiveDays() <= 0) {
            getLogger().info("Automated cleanup task is disabled.");
            return;
        }
        // Run once a day, starting after 5 minutes
        long delay = 20L * 60 * 5; // 5 minutes
        long period = 20L * 60 * 60 * 24; // 24 hours

        getServer().getScheduler().runTaskTimerAsynchronously(this, () -> {
            getLogger().info("Running automated cleanup task...");
            cleanupManager.runCleanup().thenAccept(count -> {
                getLogger().info("Automated cleanup task finished. Removed data for " + count + " inactive players.");
            });
        }, delay, period);
    }

    /**
     * Gets the configuration manager.
     * @return The active ConfigManager instance.
     */
    public ConfigManager getConfigManager() {
        return configManager;
    }

    /**
     * Gets the locale manager for handling messages.
     * @return The active LocaleManager instance.
     */
    public LocaleManager getLocaleManager() {
        return localeManager;
    }

    /**
     * Gets the database manager.
     * @return The active DatabaseManager instance.
     */
    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    /**
     * Gets the EnderChest manager.
     * @return The active EnderChestManager instance.
     */
    public EnderChestManager getEnderChestManager() {
        return enderChestManager;
    }

    /**
     * Gets the Staff logger.
     * @return The active StaffLogger instance.
     */
    public StaffLogger getStaffLogger() {
        return staffLogger;
    }

    /**
     * Gets the Player Data manager.
     * @return The active PlayerDataManager instance.
     */
    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    /**
     * Gets the Cleanup manager.
     * @return The active CleanupManager instance.
     */
    public CleanupManager getCleanupManager() {
        return cleanupManager;
    }

    /**
     * Gets the Migration manager.
     * @return The active MigrationManager instance.
     */
    public MigrationManager getMigrationManager() {
        return migrationManager;
    }
}
