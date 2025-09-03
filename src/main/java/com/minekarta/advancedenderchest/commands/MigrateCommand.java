package com.minekarta.advancedenderchest.commands;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class MigrateCommand extends SubCommand {

    private final AdvancedEnderChest plugin;

    public MigrateCommand(AdvancedEnderChest plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "migrate";
    }

    @Override
    public String getDescription() {
        return "Migrates data from one database type to another.";
    }

    @Override
    public String getSyntax() {
        return "/aec migrate <sqlite|mysql>";
    }

    @Override
    public String getPermission() {
        return "advancedenderchest.migrate";
    }

    @Override
    public void perform(CommandSender sender, String[] args) {
        if (args.length != 1) {
            sender.sendMessage(plugin.getLocaleManager().getMessage("commands.invalid-usage", "%usage%", getSyntax()));
            return;
        }

        String type = args[0].toLowerCase();
        if (!type.equals("sqlite") && !type.equals("mysql")) {
            sender.sendMessage(plugin.getLocaleManager().getMessage("commands.invalid-usage", "%usage%", getSyntax()));
            return;
        }

        String currentType = plugin.getConfigManager().getDatabaseType();
        if (currentType.equalsIgnoreCase(type)) {
            sender.sendMessage(plugin.getLocaleManager().getMessage("migrate.already-using", "%type%", type));
            return;
        }

        sender.sendMessage(plugin.getLocaleManager().getMessage("migrate.starting", "%type%", type));

        plugin.getMigrationManager().migrate(type).thenAccept(success -> {
            if (success) {
                sender.sendMessage(plugin.getLocaleManager().getMessage("migrate.success", "%type%", type));
                sender.sendMessage("A server restart is required to apply the changes.");
            } else {
                sender.sendMessage(plugin.getLocaleManager().getMessage("migrate.error"));
            }
        });
    }

    @Override
    public List<String> getSubcommandArgs(Player player, String[] args) {
        if (args.length == 1) {
            return Arrays.asList("sqlite", "mysql").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return null;
    }
}
