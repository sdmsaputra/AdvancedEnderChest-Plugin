package com.minekarta.advancedenderchest.commands;

import com.minekarta.advancedenderchest.AdvancedEnderChest;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class UnlockCommand extends SubCommand {

    private final AdvancedEnderChest plugin;

    public UnlockCommand(AdvancedEnderChest plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "unlock";
    }

    @Override
    public String getDescription() {
        return "Unlocks a specific number of rows for a player.";
    }

    @Override
    public String getSyntax() {
        return "/aec unlock <player> <rows>";
    }

    @Override
    public String getPermission() {
        return "advancedenderchest.unlock";
    }

    @Override
    public void perform(CommandSender sender, String[] args) {
        if (args.length != 2) {
            sender.sendMessage(plugin.getLocaleManager().getMessage("commands.invalid-usage", "%usage%", getSyntax()));
            return;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage(plugin.getLocaleManager().getMessage("commands.player-not-found", "%player%", args[0]));
            return;
        }

        int rows;
        try {
            rows = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            sender.sendMessage(plugin.getLocaleManager().getMessage("unlock.invalid-rows"));
            return;
        }

        if (rows < 1 || rows > 6) {
            sender.sendMessage(plugin.getLocaleManager().getMessage("unlock.invalid-rows"));
            return;
        }

        plugin.getDatabaseManager().getDatabase().setUnlockedRows(target.getUniqueId(), rows)
                .thenRun(() -> {
                    // Update cache on successful unlock
                    plugin.getPlayerDataManager().updateUnlockedRows(target, rows);
                    sender.sendMessage(plugin.getLocaleManager().getMessage("unlock.success",
                            "%player%", target.getName(),
                            "%rows%", String.valueOf(rows)
                    ));
                }).exceptionally(ex -> {
                    sender.sendMessage("An error occurred while unlocking rows. See console.");
                    ex.printStackTrace();
                    return null;
                });
    }

    @Override
    public List<String> getSubcommandArgs(Player player, String[] args) {
        if (args.length == 1) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (args.length == 2) {
            return Stream.of("1", "2", "3", "4", "5", "6")
                    .filter(num -> num.startsWith(args[1]))
                    .collect(Collectors.toList());
        }
        return null;
    }
}
