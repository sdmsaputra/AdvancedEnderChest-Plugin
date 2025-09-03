package com.minekarta.advancedenderchest.commands;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class CleanupCommand extends SubCommand {

    private final AdvancedEnderChest plugin;

    public CleanupCommand(AdvancedEnderChest plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "cleanup";
    }

    @Override
    public String getDescription() {
        return "Forces a cleanup of inactive player data.";
    }

    @Override
    public String getSyntax() {
        return "/aec cleanup";
    }

    @Override
    public String getPermission() {
        return "advancedenderchest.cleanup";
    }

    @Override
    public void perform(CommandSender sender, String[] args) {
        sender.sendMessage(plugin.getLocaleManager().getMessage("cleanup.starting"));

        plugin.getCleanupManager().runCleanup().thenAccept(count -> {
            sender.sendMessage(plugin.getLocaleManager().getMessage("cleanup.finished", "%count%", String.valueOf(count)));
        }).exceptionally(ex -> {
            sender.sendMessage("An error occurred during cleanup. See console.");
            ex.printStackTrace();
            return null;
        });
    }

    @Override
    public List<String> getSubcommandArgs(Player player, String[] args) {
        return Collections.emptyList();
    }
}
