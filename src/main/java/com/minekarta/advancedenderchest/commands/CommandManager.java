package com.minekarta.advancedenderchest.commands;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CommandManager implements CommandExecutor, TabCompleter {

    private final AdvancedEnderChest plugin;
    private final List<SubCommand> subCommands = new ArrayList<>();

    public CommandManager(AdvancedEnderChest plugin) {
        this.plugin = plugin;
        // Register subcommands here
    }

    public void registerSubCommand(SubCommand subCommand) {
        subCommands.add(subCommand);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            // TODO: Show help message
            sender.sendMessage("Please specify a subcommand.");
            return true;
        }

        String subCommandName = args[0].toLowerCase();
        for (SubCommand subCommand : subCommands) {
            if (subCommand.getName().equalsIgnoreCase(subCommandName)) {
                if (sender.hasPermission(subCommand.getPermission())) {
                    subCommand.perform(sender, Arrays.copyOfRange(args, 1, args.length));
                } else {
                    sender.sendMessage(plugin.getLocaleManager().getMessage("commands.no-permission"));
                }
                return true;
            }
        }

        sender.sendMessage("Unknown subcommand.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player)) {
            return null;
        }
        Player player = (Player) sender;

        if (args.length == 1) {
            return subCommands.stream()
                    .filter(sc -> player.hasPermission(sc.getPermission()))
                    .map(SubCommand::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }

        if (args.length > 1) {
            for (SubCommand subCommand : subCommands) {
                if (subCommand.getName().equalsIgnoreCase(args[0])) {
                    if (player.hasPermission(subCommand.getPermission())) {
                        return subCommand.getSubcommandArgs(player, Arrays.copyOfRange(args, 1, args.length));
                    }
                }
            }
        }

        return null;
    }
}
