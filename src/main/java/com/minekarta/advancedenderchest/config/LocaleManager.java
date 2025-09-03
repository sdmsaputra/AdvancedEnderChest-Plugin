package com.minekarta.advancedenderchest.config;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Manages plugin messages and localization.
 */
public class LocaleManager {

    private final AdvancedEnderChest plugin;
    private final ConfigManager configManager;
    private FileConfiguration messages;
    private FileConfiguration defaultMessages;

    /**
     * Constructs a new LocaleManager.
     *
     * @param plugin        The main plugin instance.
     * @param configManager The config manager instance.
     */
    public LocaleManager(AdvancedEnderChest plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        loadMessages();
    }

    /**
     * Loads the appropriate language file based on the config.
     */
    public void loadMessages() {
        String lang = configManager.getLanguage();
        File langFile = new File(plugin.getDataFolder(), "lang/" + lang + ".yml");

        if (!langFile.exists()) {
            plugin.saveResource("lang/" + lang + ".yml", false);
        }

        messages = YamlConfiguration.loadConfiguration(langFile);

        // Load default English messages as a fallback
        try (InputStream defStream = plugin.getResource("lang/en.yml")) {
            if (defStream != null) {
                defaultMessages = YamlConfiguration.loadConfiguration(new InputStreamReader(defStream, StandardCharsets.UTF_8));
                messages.setDefaults(defaultMessages);
            }
        } catch (Exception e) {
            plugin.getLogger().severe("Could not load default language file 'en.yml'.");
            e.printStackTrace();
        }
    }

    /**
     * Gets a message from the loaded language file.
     *
     * @param key The key of the message.
     * @return The formatted message with color codes.
     */
    public String getMessage(String key) {
        String message = messages.getString(key, defaultMessages.getString(key, "&cMessage not found: " + key));
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    /**
     * Gets a message and replaces placeholders.
     *
     * @param key         The key of the message.
     * @param replacements A list of placeholder-value pairs. e.g., "%player%", "Steve".
     * @return The formatted message with placeholders replaced.
     */
    public String getMessage(String key, String... replacements) {
        String message = getMessage(key);
        for (int i = 0; i < replacements.length; i += 2) {
            if (i + 1 < replacements.length) {
                message = message.replace(replacements[i], replacements[i + 1]);
            }
        }
        return message;
    }
}
