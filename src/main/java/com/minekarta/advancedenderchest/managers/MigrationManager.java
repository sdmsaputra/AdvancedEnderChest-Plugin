package com.minekarta.advancedenderchest.managers;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import com.minekarta.advancedenderchest.database.Database;
import com.minekarta.advancedenderchest.database.MySQLDatabase;
import com.minekarta.advancedenderchest.database.SQLiteDatabase;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.configuration.ConfigurationSection;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class MigrationManager {

    private final AdvancedEnderChest plugin;

    public MigrationManager(AdvancedEnderChest plugin) {
        this.plugin = plugin;
    }

    public CompletableFuture<Boolean> migrate(String targetType) {
        Database sourceDb = plugin.getDatabaseManager().getDatabase();

        CompletableFuture<Map<UUID, String>> chestDataFuture = sourceDb.getAllEnderChestData();
        CompletableFuture<Map<UUID, Integer>> rowsDataFuture = sourceDb.getAllUnlockedRowsData();

        return CompletableFuture.allOf(chestDataFuture, rowsDataFuture).thenCompose(v -> {
            Map<UUID, String> chestData = chestDataFuture.join();
            Map<UUID, Integer> rowsData = rowsDataFuture.join();

            // Setup new temporary database
            HikariDataSource targetDataSource = setupTargetDataSource(targetType);
            if (targetDataSource == null) {
                return CompletableFuture.completedFuture(false);
            }

            Database targetDb;
            if (targetType.equalsIgnoreCase("mysql")) {
                targetDb = new MySQLDatabase(plugin, targetDataSource);
            } else {
                targetDb = new SQLiteDatabase(plugin, targetDataSource);
            }

            targetDb.connect(); // Creates tables

            return targetDb.saveAllData(chestData, rowsData).thenApply(saveResult -> {
                // Disconnect from the temporary database
                targetDb.disconnect();

                // Update config
                plugin.getConfig().set("database.type", targetType);
                plugin.saveConfig();

                return true;
            });
        }).exceptionally(ex -> {
            plugin.getLogger().severe("An error occurred during database migration.");
            ex.printStackTrace();
            return false;
        });
    }

    private HikariDataSource setupTargetDataSource(String type) {
        HikariConfig hikariConfig = new HikariConfig();
        if (type.equalsIgnoreCase("mysql")) {
            ConfigurationSection mysqlConfig = plugin.getConfigManager().getSection("database.mysql");
            hikariConfig.setJdbcUrl("jdbc:mysql://" + mysqlConfig.getString("host") + ":" + mysqlConfig.getInt("port") + "/" + mysqlConfig.getString("database"));
            hikariConfig.setUsername(mysqlConfig.getString("username"));
            hikariConfig.setPassword(mysqlConfig.getString("password"));
        } else {
            File dbFile = new File(plugin.getDataFolder(), "enderchests_migrated.db");
            // To prevent issues, we migrate to a new file, user can rename it later.
            hikariConfig.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
        }
        return new HikariDataSource(hikariConfig);
    }
}
