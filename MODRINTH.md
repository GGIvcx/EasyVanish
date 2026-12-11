# EasyVanish

Vanish without leaving a trace. Hide yourself (or others) from players, mobs, the server list and chat messages.

EasyVanish makes players invisible, stops mobs and item pickups from giving them away, and shows a list of all vanished players. It was previously released as "Vanish".

## Features

- Vanish yourself or other online players with `/v [player]`
- Permitted players can still see vanished players
- Vanish list GUI with the heads of all vanished players (online and offline, up to 28 heads); text list in the console
- In-game settings menu (`/vsettings`) to toggle options
- Blinking actionbar notice for vanished players (text configurable)
- Suffix behind the name of vanished players (scoreboard teams by default, optionally via LuckPerms; configurable, can be disabled)
- Particle effect when toggling (can be disabled)
- No join/quit messages and no advancements for vanished players (advancements can be re-enabled)
- Vanished players are hidden from the server list and player count (can be disabled)
- By default mobs do not target vanished players and vanished players cannot pick up items
- Silent containers: open chests, trapped chests, barrels, shulker boxes and ender chests without animation, sound, sculk vibration or redstone signal (can be disabled)
- Vanish state persists across server restarts

## Commands

| Command | Description | Permission |
|---|---|---|
| `/v [player]`, `/vanish [player]` | Toggle your own or another online player's vanish | `easysystems.vanish.use` (self), `easysystems.vanish.others` (others) |
| `/vlist`, `/vanishlist` | Show all vanished players | `easysystems.vanish.see` |
| `/vsettings`, `/vanishsettings` | Open the settings menu | `easysystems.vanish.settings` |

`/v` and `/vsettings` are player-only; `/vlist` also works from the console. Players without the permission do not see these commands and get "unknown command".

## Permissions

| Permission | Default | Description |
|---|---|---|
| `easysystems.vanish.*` | op | All vanish permissions |
| `easysystems.vanish.use` | op | Vanish yourself |
| `easysystems.vanish.others` | op | Vanish other players |
| `easysystems.vanish.see` | op | See vanished players and open the list |
| `easysystems.vanish.settings` | op | Change settings in-game |

Permission names can be changed under `Vanish.Permissions.*` in the config.

## Configuration

`plugins/EasyVanish/config.yml`; missing keys are added automatically on startup. Messages use [MiniMessage](https://docs.advntr.dev/minimessage/format.html); the suffix uses legacy `&` color codes. By default the suffix is set via one scoreboard team per player (`ev_…`); a player can only be in one team, so this can conflict with tab/nametag plugins. For that case set `UseLuckPerms: true` to use a temporary LuckPerms suffix instead.

```yaml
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

## Requirements

- Paper 26.3 (`api-version: 26.3`); Spigot/Bukkit is not supported as the plugin uses the Paper API
- Java 25
- [LuckPerms](https://luckperms.net/) (optional, only needed for the opt-in LuckPerms suffix mode)

## Installation

1. Optional: install LuckPerms (only needed for the opt-in LuckPerms suffix mode).
2. Put `EasyVanish-2.0.jar` into your server's `plugins/` folder.
3. If upgrading from the old "Vanish" plugin, remove its jar. Config and vanished data are migrated automatically; old permission nodes (`Vanish.use` etc.) are replaced by `easysystems.vanish.*`, so adjust your permissions.
4. Restart the server.

## Part of EasySystems

EasyVanish is part of the EasySystems plugin suite by Ivcx (EasyBans, EasyDeathCount, EasyHelp, EasyLogs, EasyMaintenance, EasyStats, EasyTeams, EasyTweaks).

## Support

Source and issues: https://github.com/GGIvcx/EasyVanish
