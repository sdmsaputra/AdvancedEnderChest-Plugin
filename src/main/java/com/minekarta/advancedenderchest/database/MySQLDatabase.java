package com.minekarta.advancedenderchest.database;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import com.minekarta.advancedenderchest.util.InventorySerializer;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class MySQLDatabase implements Database {

    private final AdvancedEnderChest plugin;
    private final HikariDataSource dataSource;

    public MySQLDatabase(AdvancedEnderChest plugin, HikariDataSource dataSource) {
        this.plugin = plugin;
        this.dataSource = dataSource;
    }

    @Override
    public void connect() {
        try (Connection connection = dataSource.getConnection()) {
            String createEnderChestTable = "CREATE TABLE IF NOT EXISTS enderchest_data (uuid VARCHAR(36) PRIMARY KEY, contents LONGTEXT);";
            String createPlayerDataTale = "CREATE TABLE IF NOT EXISTS player_data (uuid VARCHAR(36) PRIMARY KEY, unlocked_rows INT NOT NULL DEFAULT 1, last_seen BIGINT NOT NULL);";

            try (PreparedStatement ps = connection.prepareStatement(createEnderChestTable)) {
                ps.execute();
            }
            try (PreparedStatement ps = connection.prepareStatement(createPlayerDataTale)) {
                ps.execute();
            }

        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to create MySQL tables.");
            e.printStackTrace();
        }
    }

    @Override
    public void disconnect() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    @Override
    public CompletableFuture<ItemStack[]> getEnderChestContents(UUID playerUUID) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement ps = connection.prepareStatement("SELECT contents FROM enderchest_data WHERE uuid = ?")) {
                ps.setString(1, playerUUID.toString());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return InventorySerializer.itemStackArrayFromBase64(rs.getString("contents"));
                }
            } catch (SQLException | IOException e) {
                e.printStackTrace();
            }
            return new ItemStack[0];
        }, plugin.getServer().getScheduler().getMainThreadExecutor(plugin));
    }

    @Override
    public CompletableFuture<Void> saveEnderChestContents(UUID playerUUID, ItemStack[] contents) {
        return CompletableFuture.runAsync(() -> {
            String serialized = InventorySerializer.itemStackArrayToBase64(contents);
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement ps = connection.prepareStatement("REPLACE INTO enderchest_data (uuid, contents) VALUES(?,?)")) {
                ps.setString(1, playerUUID.toString());
                ps.setString(2, serialized);
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public CompletableFuture<Integer> getUnlockedRows(UUID playerUUID) {
        return CompletableFuture.supplyAsync(() -> {
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement ps = connection.prepareStatement("SELECT unlocked_rows FROM player_data WHERE uuid = ?")) {
                ps.setString(1, playerUUID.toString());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return rs.getInt("unlocked_rows");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return 1; // Default
        });
    }

    @Override
    public CompletableFuture<Void> setUnlockedRows(UUID playerUUID, int rows) {
        return CompletableFuture.runAsync(() -> {
            String sql = "INSERT INTO player_data (uuid, unlocked_rows, last_seen) VALUES(?,?,?) " +
                         "ON DUPLICATE KEY UPDATE unlocked_rows = ?, last_seen = ?;";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement ps = connection.prepareStatement(sql)) {
                long currentTime = System.currentTimeMillis();
                ps.setString(1, playerUUID.toString());
                ps.setInt(2, rows);
                ps.setLong(3, currentTime);
                ps.setInt(4, rows);
                ps.setLong(5, currentTime);
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public CompletableFuture<Map<UUID, String>> getAllEnderChestData() {
        return CompletableFuture.supplyAsync(() -> {
            Map<UUID, String> allChestData = new HashMap<>();
            String sql = "SELECT uuid, contents FROM enderchest_data";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement ps = connection.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    allChestData.put(UUID.fromString(rs.getString("uuid")), rs.getString("contents"));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return allChestData;
        });
    }

    @Override
    public CompletableFuture<Map<UUID, Integer>> getAllUnlockedRowsData() {
        return CompletableFuture.supplyAsync(() -> {
            Map<UUID, Integer> allRowsData = new HashMap<>();
            String sql = "SELECT uuid, unlocked_rows FROM player_data";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement ps = connection.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    allRowsData.put(UUID.fromString(rs.getString("uuid")), rs.getInt("unlocked_rows"));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return allRowsData;
        });
    }

    @Override
    public CompletableFuture<Void> saveAllData(Map<UUID, String> chestData, Map<UUID, Integer> rowsData) {
        return CompletableFuture.runAsync(() -> {
            String chestSql = "REPLACE INTO enderchest_data (uuid, contents) VALUES(?,?)";
            String rowsSql = "INSERT INTO player_data (uuid, unlocked_rows, last_seen) VALUES(?,?,?) ON DUPLICATE KEY UPDATE unlocked_rows = VALUES(unlocked_rows), last_seen = VALUES(last_seen)";

            try (Connection connection = dataSource.getConnection()) {
                connection.setAutoCommit(false);
                try (PreparedStatement psChest = connection.prepareStatement(chestSql);
                     PreparedStatement psRows = connection.prepareStatement(rowsSql)) {

                    for (Map.Entry<UUID, String> entry : chestData.entrySet()) {
                        psChest.setString(1, entry.getKey().toString());
                        psChest.setString(2, entry.getValue());
                        psChest.addBatch();
                    }

                    for (Map.Entry<UUID, Integer> entry : rowsData.entrySet()) {
                        psRows.setString(1, entry.getKey().toString());
                        psRows.setInt(2, entry.getValue());
                        psRows.setLong(3, System.currentTimeMillis());
                        psRows.addBatch();
                    }

                    psChest.executeBatch();
                    psRows.executeBatch();
                    connection.commit();
                } catch (SQLException e) {
                    connection.rollback();
                    e.printStackTrace();
                } finally {
                    connection.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public CompletableFuture<List<UUID>> getInactivePlayers(long inactiveSince) {
        return CompletableFuture.supplyAsync(() -> {
            List<UUID> inactivePlayers = new ArrayList<>();
            String sql = "SELECT uuid FROM player_data WHERE last_seen < ?";
            try (Connection connection = dataSource.getConnection();
                 PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setLong(1, inactiveSince);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    inactivePlayers.add(UUID.fromString(rs.getString("uuid")));
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return inactivePlayers;
        });
    }

    @Override
    public CompletableFuture<Void> deletePlayerData(List<UUID> playerUUIDs) {
        return CompletableFuture.runAsync(() -> {
            String deletePlayerDataSql = "DELETE FROM player_data WHERE uuid = ?";
            String deleteEnderChestSql = "DELETE FROM enderchest_data WHERE uuid = ?";

            try (Connection connection = dataSource.getConnection()) {
                connection.setAutoCommit(false);
                try (PreparedStatement psPlayerData = connection.prepareStatement(deletePlayerDataSql);
                     PreparedStatement psEnderChest = connection.prepareStatement(deleteEnderChestSql)) {

                    for (UUID uuid : playerUUIDs) {
                        psPlayerData.setString(1, uuid.toString());
                        psPlayerData.addBatch();

                        psEnderChest.setString(1, uuid.toString());
                        psEnderChest.addBatch();
                    }
                    psPlayerData.executeBatch();
                    psEnderChest.executeBatch();

                    connection.commit();
                } catch (SQLException e) {
                    connection.rollback();
                    e.printStackTrace();
                } finally {
                    connection.setAutoCommit(true);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });
    }
}
