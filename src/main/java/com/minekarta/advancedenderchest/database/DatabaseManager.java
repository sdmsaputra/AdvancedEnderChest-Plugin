package com.minekarta.advancedenderchest.database;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import com.minekarta.advancedenderchest.config.ConfigManager;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.configuration.ConfigurationSection;

import java.io.File;
import java.io.IOException;

/**
 * Manages the connection to the database and provides access to the data access object.
 */
public class DatabaseManager {

    private final AdvancedEnderChest plugin;
    private final ConfigManager configManager;
    private HikariDataSource dataSource;
    private Database database;

    /**
     * Constructs a new DatabaseManager.
     *
     * @param plugin        The main plugin instance.
     * @param configManager The config manager instance.
     */
    public DatabaseManager(AdvancedEnderChest plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    /**
     * Connects to the database specified in the configuration.
     */
    public void connect() {
        String dbType = configManager.getDatabaseType().toLowerCase();
        plugin.getLogger().info("Connecting to " + dbType + " database...");

        HikariConfig hikariConfig = new HikariConfig();

        if (dbType.equals("mysql")) {
            setupMySQL(hikariConfig);
            database = new MySQLDatabase(plugin, dataSource);
        } else { // Default to SQLite
            setupSQLite(hikariConfig);
            database = new SQLiteDatabase(plugin, dataSource);
        }

        database.connect();
        plugin.getLogger().info("Database connection successful.");
    }

    private void setupMySQL(HikariConfig hikariConfig) {
        ConfigurationSection mysqlConfig = configManager.getSection("database.mysql");
        hikariConfig.setJdbcUrl("jdbc:mysql://" + mysqlConfig.getString("host") + ":" + mysqlConfig.getInt("port") + "/" + mysqlConfig.getString("database"));
        hikariConfig.setUsername(mysqlConfig.getString("username"));
        hikariConfig.setPassword(mysqlConfig.getString("password"));

        ConfigurationSection poolSettings = mysqlConfig.getConfigurationSection("pool-settings");
        hikariConfig.setMaximumPoolSize(poolSettings.getInt("maximum-pool-size", 10));
        hikariConfig.setMinimumIdle(poolSettings.getInt("minimum-idle", 5));
        hikariConfig.setConnectionTimeout(poolSettings.getLong("connection-timeout", 30000));
        hikariConfig.setIdleTimeout(poolSettings.getLong("idle-timeout", 600000));
        hikariConfig.setMaxLifetime(poolSettings.getLong("max-lifetime", 1800000));

        this.dataSource = new HikariDataSource(hikariConfig);
    }

    private void setupSQLite(HikariConfig hikariConfig) {
        File dbFile = new File(plugin.getDataFolder(), "enderchests.db");
        if (!dbFile.exists()) {
            try {
                if (!dbFile.getParentFile().exists()) {
                    dbFile.getParentFile().mkdirs();
                }
                dbFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Unable to create SQLite database file!");
                e.printStackTrace();
                return;
            }
        }
        hikariConfig.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
        this.dataSource = new HikariDataSource(hikariConfig);
    }

    /**
     * Disconnects from the database.
     */
    public void disconnect() {
        if (database != null) {
            database.disconnect();
            plugin.getLogger().info("Database connection closed.");
        }
    }

    /**
     * Gets the active database implementation.
     *
     * @return The Database object.
     */
    public Database getDatabase() {
        return database;
    }
}
