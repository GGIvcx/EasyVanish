# Changelog

## 2.0

"Vanish" is now **EasyVanish**, part of the EasySystems plugin family.

### Breaking changes
- Requires **Paper 26.3** and **Java 25**. Spigot/Bukkit and 1.21.x are no longer supported.
- Default permissions renamed: `Vanish.use` → `easysystems.vanish.use`, `Vanish.others` → `easysystems.vanish.others`, `Vanish.seeOthers` → `easysystems.vanish.see`. Update your permission setup accordingly.
- Prefix and messages use MiniMessage instead of `&` color codes. The name-tag suffix still uses `&` codes.

### New
- `/vlist` (`/vanishlist`): GUI with the heads of all vanished players (online and offline), text list in the console
- `/vsettings` (`/vanishsettings`): in-game menu to toggle all options
- Vanished players are hidden from the server list and player count (toggleable)
- Silent containers: open chests, barrels, shulker boxes and ender chests without animation, sound, sculk vibration or redstone signal (toggleable)
- Blinking actionbar notice while vanished (text configurable, toggleable)
- No join/quit messages and no advancement announcements for vanished players (advancements toggleable)
- Optional LuckPerms suffix mode (`Vanish.Settings.UseLuckPerms`) for servers whose tab/nametag plugins use scoreboard teams
- Commands are hidden from tab completion for players without permission
- Other plugins can detect vanished players via the `vanished` player metadata

### Changed
- Name-tag suffix still uses scoreboard teams by default; no other plugin is required
- Unified EasySystems look: chat prefix, colors, GUI layout and sounds
- New default suffix color `&8[&6V&8]`

### Migration
- `config.yml` and `vanished.yml` are copied automatically from `plugins/Vanish/` on first start
- Unchanged old defaults (permissions, prefix, suffix) are updated automatically; custom values are kept

## 1.0

- Initial release as "Vanish" for Spigot/Paper 1.21.8
