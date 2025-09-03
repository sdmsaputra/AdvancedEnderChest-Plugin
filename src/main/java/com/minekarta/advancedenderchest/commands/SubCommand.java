package com.minekarta.advancedenderchest.commands;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * Represents a subcommand for the main /enderchest command.
 */
public abstract class SubCommand {

    /**
     * Gets the name of the subcommand.
     * @return The subcommand's name.
     */
    public abstract String getName();

    /**
     * Gets a brief description of what the subcommand does.
     * @return The subcommand's description.
     */
    public abstract String getDescription();

    /**
     * Gets the correct syntax for using the subcommand.
     * @return The subcommand's syntax (e.g., "/aec open [player]").
     */
    public abstract String getSyntax();

    /**
     * Gets the permission required to use this subcommand.
     * @return The permission node string.
     */
    public abstract String getPermission();

    /**
     * Executes the subcommand.
     *
     * @param sender The CommandSender who executed the command.
     * @param args   The arguments provided for the subcommand.
     */
    public abstract void perform(CommandSender sender, String[] args);

    /**
     * Provides tab completion suggestions for the subcommand's arguments.
     *
     * @param player The player requesting tab completion.
     * @param args   The current arguments typed by the player.
     * @return A list of suggested completions.
     */
    public abstract List<String> getSubcommandArgs(Player player, String[] args);

}
