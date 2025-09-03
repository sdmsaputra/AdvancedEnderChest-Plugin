package com.minekarta.advancedenderchest.config;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Manages the plugin's configuration from config.yml.
 */
public class ConfigManager {

    private final AdvancedEnderChest plugin;
    private FileConfiguration config;

    /**
     * Constructs a new ConfigManager.
     *
     * @param plugin The main plugin instance.
     */
    public ConfigManager(AdvancedEnderChest plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    /**
     * Loads or reloads the configuration from config.yml.
     */
    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();
    }

    /**
     * Gets the configured database type.
     *
     * @return The database type ("sqlite" or "mysql").
     */
    public String getDatabaseType() {
        return config.getString("database.type", "sqlite");
    }

    /**
     * Gets the default language file name.
     *
     * @return The language file name (e.g., "en").
     */
    public String getLanguage() {
        return config.getString("language", "en");
    }

    /**
     * Gets the number of days a player must be inactive to have their data cleaned up.
     *
     * @return The number of inactive days for cleanup.
     */
    public int getInactiveDays() {
        return config.getInt("cleanup.inactive-days", 90);
    }

    /**
     * Gets a configured sound string.
     *
     * @param soundKey The key of the sound to get (e.g., "open").
     * @return The sound string in "SOUND_NAME,volume,pitch" format, or null if not found.
     */
    public String getSound(String soundKey) {
        return config.getString("sounds." + soundKey);
    }

    /**
     * Gets the default GUI title.
     *
     * @return The GUI title string.
     */
    public String getGuiTitle() {
        return config.getString("gui.title", "&5%player%'s EnderChest");
    }

    /**
     * Gets a configuration section for database settings.
     *
     * @param path The path to the configuration section (e.g., "database.mysql").
     * @return The FileConfiguration section.
     */
    public org.bukkit.configuration.ConfigurationSection getSection(String path) {
        return config.getConfigurationSection(path);
    }
}
