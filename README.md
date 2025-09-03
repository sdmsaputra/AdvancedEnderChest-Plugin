# AdvancedEnderChest

AdvancedEnderChest is a premium, feature-rich Ender Chest replacement for PaperMC servers. It provides a highly customizable and administration-friendly alternative to the vanilla Ender Chest system, complete with database support, extensive staff controls, and deep configuration options.

## Features

- **Custom Sized EnderChests:** Replace the default 3-row Ender Chest with GUIs ranging from 1 to 6 rows.
- **Permission-Based Size:** Control the maximum size of a player's Ender Chest using permissions (`advancedenderchest.size.<1-6>`).
- **Database Support:** Store player data safely and efficiently.
  - **SQLite:** Default, easy-to-use file-based database.
  - **MySQL:** Optional, for larger networks requiring a central database.
  - **Async Operations:** All database queries are performed asynchronously to prevent server lag.
- **Database Migration:** Seamlessly migrate all plugin data between SQLite and MySQL using a simple command.
- **Comprehensive Staff Tools:**
  - View and edit any player's Ender Chest in real-time.
  - Permission-based view-only mode (`advancedenderchest.staff.view`) and edit mode (`advancedenderchest.staff.edit`).
  - **Staff Action Logging:** All staff interactions (viewing, editing) are logged to `logs/staff-actions.log` with timestamps for accountability.
- **Slot Unlock System:** Grant players access to more rows as they progress. Admins can unlock rows for players via a command.
- **PlaceholderAPI Support:** Expose plugin data to other plugins with a set of placeholders.
- **Fully Configurable:**
  - Customize all messages in any language. Comes with 10 pre-configured languages.
  - Configure custom sounds for opening and closing the Ender Chest.
  - Set a custom GUI title with placeholder support.
- **Inactive Player Cleanup:** Automatically purge data for players who have been inactive for a configurable number of days to save space.

---

## Commands

The main command is `/enderchest`. Aliases: `/aec`, `/advancedenderchest`.

| Command                               | Description                                     | Permission                       |
| ------------------------------------- | ----------------------------------------------- | -------------------------------- |
| `/aec open [player]`                  | Open your or another player's Ender Chest.      | `advancedenderchest.open`        |
| `/aec reload`                         | Reload the configuration and message files.     | `advancedenderchest.reload`      |
| `/aec unlock <player> <rows>`         | Unlock a specific number of rows for a player.  | `advancedenderchest.unlock`      |
| `/aec cleanup`                        | Manually start the inactive player data cleanup.| `advancedenderchest.cleanup`     |
| `/aec migrate <sqlite/mysql>`         | Migrate data to a different database type.      | `advancedenderchest.migrate`     |

---

## Permissions

| Permission                        | Description                                          | Default |
| --------------------------------- | ---------------------------------------------------- | ------- |
| `advancedenderchest.open`         | Allows opening your own Ender Chest via command.     | `true`  |
| `advancedenderchest.reload`       | Allows use of the `/aec reload` command.             | `op`    |
| `advancedenderchest.unlock`       | Allows use of the `/aec unlock` command.             | `op`    |
| `advancedenderchest.cleanup`      | Allows use of the `/aec cleanup` command.            | `op`    |
| `advancedenderchest.migrate`      | Allows use of the `/aec migrate` command.            | `op`    |
| `advancedenderchest.staff.view`   | Allows viewing other players' Ender Chests.          | `op`    |
| `advancedenderchest.staff.edit`   | Allows editing other players' Ender Chests.          | `op`    |
| `advancedenderchest.size.1`       | Grants access to a 1-row Ender Chest.                | `true`  |
| `advancedenderchest.size.2`       | Grants access to a 2-row Ender Chest.                | `false` |
| `advancedenderchest.size.3`       | Grants access to a 3-row Ender Chest.                | `false` |
| `advancedenderchest.size.4`       | Grants access to a 4-row Ender Chest.                | `false` |
| `advancedenderchest.size.5`       | Grants access to a 5-row Ender Chest.                | `false` |
| `advancedenderchest.size.6`       | Grants access to a 6-row Ender Chest.                | `false` |

---

## Configuration

The plugin's behavior is controlled by `config.yml` and the messages are in the `lang/` folder.

### `config.yml`
```yaml
# Database settings (sqlite or mysql)
database:
  type: "sqlite"
  mysql:
    host: "localhost"
    # ... and other mysql settings

# Default language file to use (e.g., "en.yml")
language: "en"

# Automatically delete data for players inactive for this many days. (0 to disable)
cleanup:
  inactive-days: 90

# Custom sounds on open/close
sounds:
  open: "ENTITY_ENDER_CHEST_OPEN,1.0,1.0"
  close: "ENTITY_ENDER_CHEST_CLOSE,1.0,1.0"

# Default GUI title. Placeholders: %player%, %rows%, %total_slots%
gui:
  title: "&5%player%'s EnderChest"
```

### `messages.yml` (and other lang files)
All user-facing messages are 100% configurable in the `lang/` folder. You can create your own translations by copying `en.yml` and changing the values.

---

## Placeholders

AdvancedEnderChest provides the following placeholders if you have [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) installed:

- `%advancedenderchest_rows%`: The maximum number of rows the player is allowed to have (based on permissions).
- `%advancedenderchest_used%`: The number of rows the player has currently unlocked.
- `%advancedenderchest_used_slots%`: The number of slots the player is currently using.
- `%advancedenderchest_total_slots%`: The total number of slots available in the player's unlocked rows (`used` * 9).

---

## Installation

1.  Stop your server.
2.  Place the `AdvancedEnderChest-1.0.0-ALPHA.jar` file into your `plugins` directory.
3.  (Optional) If you want placeholders, ensure you have [PlaceholderAPI](https://www.spigotmc.org/resources/placeholderapi.6245/) installed.
4.  Start your server. The configuration files will be generated.
5.  Configure the `config.yml` and `lang/` files to your liking.
6.  Run `/aec reload` to apply configuration changes.
7.  Set up permissions for your players and staff.
