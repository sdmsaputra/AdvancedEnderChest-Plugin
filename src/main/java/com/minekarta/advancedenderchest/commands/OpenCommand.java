package com.minekarta.advancedenderchest.commands;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.stream.Collectors;

public class OpenCommand extends SubCommand {

    private final AdvancedEnderChest plugin;

    public OpenCommand(AdvancedEnderChest plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "open";
    }

    @Override
    public String getDescription() {
        return "Opens your or another player's EnderChest.";
    }

    @Override
    public String getSyntax() {
        return "/aec open [player]";
    }

    @Override
    public String getPermission() {
        return "advancedenderchest.open";
    }

    @Override
    public void perform(CommandSender sender, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(plugin.getLocaleManager().getMessage("commands.must-be-player"));
                return;
            }
            Player player = (Player) sender;
            plugin.getEnderChestManager().openEnderChest(player);
            sender.sendMessage(plugin.getLocaleManager().getMessage("enderchest.opening-own"));
            return;
        }

        if (args.length == 1) {
            if (!sender.hasPermission("advancedenderchest.staff.view")) {
                sender.sendMessage(plugin.getLocaleManager().getMessage("commands.no-permission"));
                return;
            }

            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(plugin.getLocaleManager().getMessage("commands.player-not-found", "%player%", args[0]));
                return;
            }

            if (!(sender instanceof Player)) {
                sender.sendMessage("Viewing other players' EnderChests from console is not supported.");
                return;
            }
            Player staff = (Player) sender;
            plugin.getEnderChestManager().openEnderChestFor(staff, target);
            sender.sendMessage(plugin.getLocaleManager().getMessage("enderchest.opening-other", "%player%", target.getName()));
        } else {
            sender.sendMessage(plugin.getLocaleManager().getMessage("commands.invalid-usage", "%usage%", getSyntax()));
        }
    }

    @Override
    public List<String> getSubcommandArgs(Player player, String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return null;
    }
}
