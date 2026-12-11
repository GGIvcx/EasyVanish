![Title](https://cdn.modrinth.com/data/cached_images/bc255a6940ee58b4974530854bc34fd8bf782420.png)

# EasyVanish

> Be invisible without leaving a trace.

![Paper](https://img.shields.io/badge/Paper-26.3-blue) ![Java](https://img.shields.io/badge/Java-25-orange)

EasyVanish makes players invisible, prevents mob interference and item pickup, and shows a list of all invisible players (previously published under the name "Vanish").

## Features

- Make yourself or other players invisible (`/v [player]`)
- Players with permission can still see invisible players (See-others)
- Vanish list as a GUI (heads of all invisible players, online and offline); in the console as a text list
- Settings menu (`/vsettings`) to toggle options in-game
- Actionbar notice for invisible players (blinking, configurable text)
- Suffix after the name of invisible players (by default via scoreboard teams, optionally via LuckPerms; configurable, can be disabled)
- Particle effect when toggling (can be disabled)
- No join/quit message and no advancements for invisible players (advancements can be disabled)
- Invisible players are hidden from the server list and player count (can be disabled)
- By default, no mob targeting and no item pickup
- Silent containers: open chests, trapped chests, barrels, shulker boxes and ender chests silently (no lid animation, no sound, no sculk vibration, no redstone signal); can be disabled
- The vanish status persists across server restarts

## Commands

| Command | Description | Permission |
|--------|--------------|------------|
| `/v [player]`, `/vanish [player]` | Toggles your invisibility or that of another online player | `easysystems.vanish.use` (self), `easysystems.vanish.others` (others) |
| `/vlist` (alias `/vanishlist`) | Shows all invisible players (online and offline) | `easysystems.vanish.see` |
| `/vsettings` (alias `/vanishsettings`) | Opens the settings menu | `easysystems.vanish.settings` |

## Permissions

| Permission | Default | Description |
|------------|----------|--------------|
| `easysystems.vanish.*` | op | All vanish permissions |
| `easysystems.vanish.use` | op | Make yourself invisible |
| `easysystems.vanish.others` | op | Make other players invisible |
| `easysystems.vanish.see` | op | See invisible players and open the list |
| `easysystems.vanish.settings` | op | Change settings in-game |

The permission names can be changed via `Vanish.Permissions.*` in the config.

Players without the matching permission do not see `/v`, `/vanish`, `/vlist` and `/vsettings` and get "unknown command". `/v` is visible with `use` or `others`.

## Configuration

`plugins/EasyVanish/config.yml` with all default values (missing keys are added automatically on startup):

```yaml
# Prefix for chat feedback (MiniMessage format)
prefix: '<gold>EasyVanish</gold> <dark_gray>┃</dark_gray> '
Vanish:
  User:
    Suffix: '&8[&6V&8]'
    ActionBarMessage: You are vanished!
  Settings:
    EnableParticles: true
    EnableSuffix: true
    UseLuckPerms: false
    EnableActionBar: true
    EnableItemPickup: false
    EnableMobTarget: false
    HideAdvancements: true
    HideFromServerList: true
    SilentContainers: true
  Permissions:
    Use: easysystems.vanish.use
    UseOnOthers: easysystems.vanish.others
    SeeVanished: easysystems.vanish.see
    Settings: easysystems.vanish.settings
```

| Key | Description |
|-----|--------------|
| `prefix` | Prefix before chat feedback |
| `Vanish.User.Suffix` | Suffix for invisible players (legacy color codes with `&`) |
| `Vanish.User.ActionBarMessage` | Actionbar text (blinks between light and dark green, MiniMessage) |
| `Vanish.Settings.EnableParticles` | Particles when toggling |
| `Vanish.Settings.EnableSuffix` | Show suffix |
| `Vanish.Settings.UseLuckPerms` | Set the suffix via LuckPerms instead of scoreboard teams (only effective if LuckPerms is installed; otherwise falls back to scoreboard) |
| `Vanish.Settings.EnableActionBar` | Show actionbar |
| `Vanish.Settings.EnableItemPickup` | Invisible players may pick up items |
| `Vanish.Settings.EnableMobTarget` | Mobs may target invisible players |
| `Vanish.Settings.HideAdvancements` | Invisible players receive no advancements |
| `Vanish.Settings.HideFromServerList` | Hide invisible players from the server list and player count |
| `Vanish.Settings.SilentContainers` | Open containers silently (see below) |
| `Vanish.Permissions.*` | Permission names for use, use on others, seeing and settings |

`prefix` and `ActionBarMessage` use the [MiniMessage format](https://docs.advntr.dev/minimessage/format.html). The `Suffix` instead uses classic legacy color codes with `&`.

By default, the suffix is set via a scoreboard team per player (`ev_…`) and works without any additional plugins. However, a player can only be in one team, so this can conflict with tab/nametag plugins that also put players into teams. For this case, there is the LuckPerms mode (`UseLuckPerms: true`), which sets a temporary LuckPerms suffix. LuckPerms only stores the suffix; to show it in the tab list (and above the head), use a tab plugin that reads LuckPerms prefixes/suffixes, such as [TAB](https://github.com/NEZNAMY/TAB).

### Silent containers

Invisible players (not in spectator mode) who right-click a chest, trapped chest, barrel or shulker box get a virtual copy of the contents; every change is applied to the real container immediately. While the copy is open, hoppers are blocked; if someone else opens, destroys or blows up the container, the copy is closed beforehand. Ender chests are opened directly. Locked or hidden chests are handled by the game unchanged (with sounds).

## Installation

1. Optional: install LuckPerms (only needed for the optional LuckPerms suffix mode).
2. Put `EasyVanish-2.0.jar` in the `plugins/` folder.
3. Remove the old `Vanish` jar.
4. Restart the server.

On first start, everything needed is taken over automatically:

- `config.yml` and `vanished.yml` from `plugins/Vanish` are copied to `plugins/EasyVanish` (only if nothing exists there yet).
- Old config values are migrated: the prefix (`Vanish.System.Prefix`) becomes the key `prefix`; the old default suffix and the old English actionbar message are set to the new defaults.
- Old permission defaults are replaced: `Vanish.use` becomes `easysystems.vanish.use`, `Vanish.others` becomes `easysystems.vanish.others`, `Vanish.seeOthers` becomes `easysystems.vanish.see`. Please adjust the permission assignments (e.g. in LuckPerms) accordingly.

## Build

Requirements: JDK 25 and Maven.

```bash
JAVA_HOME=<JDK 25> mvn clean package
```

The result is in `target/EasyVanish-2.0.jar`.

---

Part of **EasySystems** (Ivcx). Other plugins: EasyBans, EasyDeathCount, EasyHelp, EasyLogs, EasyMaintenance, EasyStats, EasyTeams, EasyTweaks.
