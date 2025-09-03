package com.minekarta.advancedenderchest.placeholders;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import com.minekarta.advancedenderchest.data.PlayerData;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class EnderChestExpansion extends PlaceholderExpansion {

    private final AdvancedEnderChest plugin;

    public EnderChestExpansion(AdvancedEnderChest plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "advancedenderchest";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Minekarta Studio";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true; // We want this expansion to persist
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String identifier) {
        if (player == null) {
            return "";
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayerData(player);
        if (data == null) {
            return "Loading..."; // Data hasn't been cached yet
        }

        switch (identifier) {
            case "rows":
                return String.valueOf(data.getMaxRows());
            case "used":
                return String.valueOf(data.getUnlockedRows());
            case "used_slots":
                return String.valueOf(data.getUsedSlots());
            case "total_slots":
                return String.valueOf(data.getTotalSlots());
            default:
                return null;
        }
    }
}
