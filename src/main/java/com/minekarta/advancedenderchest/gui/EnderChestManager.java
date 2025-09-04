package com.minekarta.advancedenderchest.gui;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import com.minekarta.advancedenderchest.util.PermissionUtil;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Manages the creation, opening, and saving of custom EnderChest GUIs.
 */
public class EnderChestManager {

    private final AdvancedEnderChest plugin;
    private final Map<UUID, Inventory> openInventories = new HashMap<>();
    private final Map<UUID, UUID> staffViewingMap = new HashMap<>(); // Staff UUID -> Target UUID

    public EnderChestManager(AdvancedEnderChest plugin) {
        this.plugin = plugin;
    }

    /**
     * Opens a custom EnderChest for the player themselves.
     *
     * @param player The player for whom to open the EnderChest.
     */
    public void openEnderChest(Player player) {
        open(player, player, false);
    }

    /**
     * Opens a target player's EnderChest for a staff member.
     *
     * @param staff  The staff member opening the chest.
     * @param target The player whose chest is being opened.
     */
    public void openEnderChestFor(Player staff, Player target) {
        staffViewingMap.put(staff.getUniqueId(), target.getUniqueId());
        plugin.getStaffLogger().logAction(staff, target, "Opened EnderChest.");
        open(staff, target, true);
    }

    private void open(Player viewer, Player owner, boolean isStaffView) {
        int maxRows = PermissionUtil.getMaxRows(owner);
        int size = maxRows * 9;
        String title = formatTitle(owner, maxRows);

        // Fetch contents and unlocked rows asynchronously
        CompletableFuture<ItemStack[]> contentsFuture = plugin.getDatabaseManager().getDatabase().getEnderChestContents(owner.getUniqueId());
        CompletableFuture<Integer> unlockedRowsFuture = plugin.getDatabaseManager().getDatabase().getUnlockedRows(owner.getUniqueId());

        CompletableFuture.allOf(contentsFuture, unlockedRowsFuture).thenRun(() -> {
            ItemStack[] items = contentsFuture.join();
            int unlockedRows = unlockedRowsFuture.join();

            // Switch back to the main thread to create and open the inventory
            Bukkit.getScheduler().runTask(plugin, () -> {
                Inventory gui = Bukkit.createInventory(viewer, size, title);
                if (items != null && items.length <= size) {
                    gui.setContents(items);
                }

                // Add locked items
                if (unlockedRows < maxRows) {
                    ItemStack lockedItem = getLockedSlotItem();
                    for (int i = unlockedRows * 9; i < size; i++) {
                        gui.setItem(i, lockedItem);
                    }
                }

                openInventories.put(viewer.getUniqueId(), gui);
                viewer.openInventory(gui);
            });
        }).exceptionally(ex -> {
            plugin.getLogger().severe("Failed to load EnderChest for " + owner.getName());
            ex.printStackTrace();
            viewer.sendMessage(plugin.getLocaleManager().getMessage("enderchest.error-loading"));
            if (isStaffView) {
                staffViewingMap.remove(viewer.getUniqueId());
            }
            return null;
        });
    }

    public void saveEnderChestOnClose(Player closer, Inventory inventory) {
        UUID ownerUUID;
        String ownerName;

        if (staffViewingMap.containsKey(closer.getUniqueId())) {
            // Staff is closing a target's inventory
            ownerUUID = staffViewingMap.get(closer.getUniqueId());
            Player owner = Bukkit.getPlayer(ownerUUID);
            ownerName = (owner != null) ? owner.getName() : "OfflinePlayer";

            if(closer.hasPermission("advancedenderchest.staff.edit")) {
                plugin.getStaffLogger().logAction(closer, owner, "Edited and saved EnderChest.");
            }
        } else {
            // Normal player closing their own inventory
            ownerUUID = closer.getUniqueId();
            ownerName = closer.getName();
        }

        plugin.getDatabaseManager().getDatabase()
                .saveEnderChestContents(ownerUUID, inventory.getContents())
                .thenRun(() -> {
                    // Update cache on successful save
                    Player owner = Bukkit.getPlayer(ownerUUID);
                    if (owner != null && owner.isOnline()) {
                        plugin.getPlayerDataManager().updateUsedSlots(owner, inventory.getContents());
                    }
                    plugin.getLogger().info("Successfully saved EnderChest for " + ownerName);
                }).exceptionally(ex -> {
                    plugin.getLogger().severe("Failed to save EnderChest for " + ownerName);
                    ex.printStackTrace();
                    closer.sendMessage(plugin.getLocaleManager().getMessage("enderchest.error-saving"));
                    return null;
                });

        handleDisconnect(closer);
    }

    public boolean isCustomEnderChest(Inventory inventory) {
        return openInventories.values().stream().anyMatch(inv -> inv.equals(inventory));
    }

    public boolean isStaffEditing(Player player) {
        return staffViewingMap.containsKey(player.getUniqueId()) && player.hasPermission("advancedenderchest.staff.edit");
    }

    public boolean isStaffViewing(Player player) {
        return staffViewingMap.containsKey(player.getUniqueId());
    }

    public void handleDisconnect(Player player) {
        openInventories.remove(player.getUniqueId());
        staffViewingMap.remove(player.getUniqueId());
    }

    public ItemStack getLockedSlotItem() {
        ItemStack lockedItem = new ItemStack(Material.BARRIER);
        ItemMeta meta = lockedItem.getItemMeta();
        meta.setDisplayName(plugin.getLocaleManager().getMessage("gui.locked-slot"));
        lockedItem.setItemMeta(meta);
        return lockedItem;
    }

    private String formatTitle(Player player, int rows) {
        String rawTitle = plugin.getConfigManager().getGuiTitle();
        rawTitle = rawTitle.replace("%player%", player.getName());
        rawTitle = rawTitle.replace("%rows%", String.valueOf(rows));
        rawTitle = rawTitle.replace("%total_slots%", String.valueOf(rows * 9));
        return ChatColor.translateAlternateColorCodes('&', rawTitle);
    }
}
