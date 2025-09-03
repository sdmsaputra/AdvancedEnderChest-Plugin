package com.minekarta.advancedenderchest.listeners;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import com.minekarta.advancedenderchest.gui.EnderChestManager;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * Listener for handling interactions with EnderChests and custom GUIs.
 */
public class EnderChestListener implements Listener {

    private final AdvancedEnderChest plugin;
    private final EnderChestManager enderChestManager;

    public EnderChestListener(AdvancedEnderChest plugin, EnderChestManager enderChestManager) {
        this.plugin = plugin;
        this.enderChestManager = enderChestManager;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null || clickedBlock.getType() != Material.ENDER_CHEST) {
            return;
        }

        event.setCancelled(true);
        Player player = event.getPlayer();
        enderChestManager.openEnderChest(player);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClose(InventoryCloseEvent event) {
        Inventory inventory = event.getInventory();
        if (enderChestManager.isCustomEnderChest(inventory)) {
            Player player = (Player) event.getPlayer();
            enderChestManager.saveEnderChestOnClose(player, inventory);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory inventory = event.getInventory();
        if (!enderChestManager.isCustomEnderChest(inventory)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();

        // Prevent interaction with locked slots
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem != null && clickedItem.isSimilar(enderChestManager.getLockedSlotItem())) {
            event.setCancelled(true);
            player.sendMessage(plugin.getLocaleManager().getMessage("gui.locked-slot"));
            return;
        }

        // Prevent staff with view-only perms from editing
        if (enderChestManager.isStaffViewing(player) && !enderChestManager.isStaffEditing(player)) {
            event.setCancelled(true);
            player.sendMessage(plugin.getLocaleManager().getMessage("commands.no-permission"));
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        enderChestManager.handleDisconnect(event.getPlayer());
    }
}
