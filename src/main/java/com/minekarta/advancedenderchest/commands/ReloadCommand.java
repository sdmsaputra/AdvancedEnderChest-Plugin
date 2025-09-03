package com.minekarta.advancedenderchest.commands;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class ReloadCommand extends SubCommand {

    private final AdvancedEnderChest plugin;

    public ReloadCommand(AdvancedEnderChest plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "reload";
    }

    @Override
    public String getDescription() {
        return "Reloads the plugin's configuration files.";
    }

    @Override
    public String getSyntax() {
        return "/aec reload";
    }

    @Override
    public String getPermission() {
        return "advancedenderchest.reload";
    }

    @Override
    public void perform(CommandSender sender, String[] args) {
        plugin.getConfigManager().loadConfig();
        plugin.getLocaleManager().loadMessages();
        sender.sendMessage(plugin.getLocaleManager().getMessage("commands.reload"));
    }

    @Override
    public List<String> getSubcommandArgs(Player player, String[] args) {
        return Collections.emptyList();
    }
}
