# EasyVanish

Paper plugin for vanishing players, with a vanish list GUI, actionbar notice and LuckPerms suffix (formerly "Vanish"). Requires LuckPerms (`depend`).

## Build

```bash
JAVA_HOME=/home/jan/.jdks/temurin-25 mvn -q clean package
```

Default system java is 21 and cannot compile against paper-api 26.3, so always set JAVA_HOME. Output: `target/EasyVanish-1.0.jar`.

## Structure

Non-standard layout: `pom.xml`, `plugin.yml`, `config.yml` live at the folder root (resources dir is `.`, with filtering), sources in `src/de/ivcx/easyvanish/` (`sourceDirectory` = `src`). `bin/` contains old `.class` files and is not used by the build.

- `Main` (main class `de.ivcx.easyvanish.Main`) - enable/disable, LuckPerms hook, `initConfig()`, actionbar task, static list `Vanished` (player names).
- `Vanish` - toggle logic, `hidePlayer`/`showPlayer`, particles.
- `Msg` - MiniMessage helper (`parse`, `send`, `success`, `error`, `noPermission`) with prefix from config key `prefix` and sounds.
- `SaveArray` - loads/saves `vanished.yml` (`vanished.Players`).
- `Scoreboards` - sets/removes a transient LuckPerms suffix (priority 100).
- `commands/CMDvanish` (`/v`, `/vanish` - two separate commands, same executor), `commands/CMDvlist` (`/vlist`, alias `vanishlist`, GUI with `CMDvlist.Holder`).
- `commands/CMDvsettings` (`/vsettings`, alias `vanishsettings`, perm `easysystems.vanish.settings`) - GUI (`CMDvsettings.Holder`) toggling the boolean `Vanish.Settings.*` values; saves config live (actionbar task checks the flag each tick).
- `listener/SilentContainers` - setting `Vanish.Settings.SilentContainers` (default true): vanished right-click on chest/barrel/shulker opens a virtual copy (`Holder` with snapshot), written through to the real container before each click, 1 tick after and on close, only while the real one still equals the snapshot (else close, hand back net additions). Hoppers blocked meanwhile; other opener/break/explosion/piston/entity-change closes the copy first (no visible lock). Ender chest opens `getEnderChest()` directly. Paper has no native silent-open API.
- `listener/Events` - join/quit, server list ping (hides vanished players), item pickup, mob targeting, advancements, vlist GUI clicks/drags.

Files: `config.yml` (only `prefix`, everything else via `addDefault` in `initConfig`); data folder `plugins/EasyVanish/` with `config.yml` and `vanished.yml`.

Migrations:
- `migrateOldFolder()` - copies `config.yml` and `vanished.yml` from `plugins/Vanish` if the target is missing.
- `initConfig()` - `Vanish.System.Prefix` -> `prefix`, old suffix `&8[&eV&8]` -> `&8[&6V&8]`, English actionbar message -> German, old permission defaults (`Vanish.use/others/seeOthers`) -> `easysystems.vanish.use/others/see`.

## Conventions

- Paper API 26.3 + Adventure/MiniMessage only. Only allowed exception: the `&` -> `§` conversion of the LuckPerms suffix in `Scoreboards`.
- Player names and user input always via `Placeholder.unparsed`.
- All player-facing text German, du-form.
- Permissions: `easysystems.vanish.<action>` (use, others, see) plus `easysystems.vanish.*` with children. The checked node names are read from `Vanish.Permissions.*` in the config (defaults = the plugin.yml nodes). Chat prefix from config key `prefix`, applied through `Msg`.
- Old PascalCase config keys (`Vanish.Settings.*` etc.) are kept for compatibility; new keys lowercase kebab-case.
- Part of the EasySystems suite (siblings: EasyBans, EasyTeams, EasyHelp, EasyDeathCount, EasyTweaks, EasyVanish) - keep structure, texts and design consistent across all of them.

## Dokumentation aktuell halten

Bei jeder Änderung an diesem Plugin (Befehle, Permissions, Config-Keys, Features, Abhängigkeiten, Beschreibung) im selben Commit auch anpassen:
- die `README.md` dieses Plugins
- die Übersichts-README im EasySystems-Repo (`../README.md`, GitHub: GGIvcx/EasySystems): Plugin-Tabelle, Konventionen, Build-Schleife, soweit betroffen. Das Übersichts-Repo wird separat committet und gepusht.

## Design language

Identisch in allen EasySystems-Plugins – bei Änderungen überall anpassen.

Root: /run/media/jan/Massenspeicher A/Jan/Development/workspace spigot/EasySystems
Author: Ivcx. Target: Paper API 26.3 (paper-api 26.3.build.237-stable), Adventure + MiniMessage.

### 1. Text-API
- ALLE Ausgaben über Adventure/MiniMessage (`MiniMessage.miniMessage().deserialize(...)`).
- Kein `§`, kein `ChatColor` (weder org.bukkit noch net.md_5), kein `LegacyComponentSerializer`, kein `translateAlternateColorCodes`.
- Spielernamen/Nutzereingaben NIE roh in MiniMessage-Strings einsetzen: `Placeholder.unparsed("name", value)` bzw. TagResolver verwenden.
- Deprecated Bukkit-String-APIs ersetzen durch Component-Varianten (sendMessage(Component), Bukkit.createInventory(holder, size, Component), meta.displayName/lore, AsyncChatEvent statt AsyncPlayerChatEvent, player.sendActionBar(Component), ...).

### 2. Chat
- Präfix: `<gold>{PluginName}</gold> <dark_gray>┃</dark_gray> ` (PluginName = z.B. EasyBans, EasyTeams, EasyHelp, Vanish).
- Farben (Rollen):
  - Fließtext: `<gray>`
  - Werte, Spielernamen, Zahlen, Befehle: `<yellow>`
  - Erfolg: `<green>` (ganze Nachricht nach Präfix)
  - Fehler: `<red>` (ganze Nachricht nach Präfix)
  - Hervorhebung/Überschrift: `<gold>`
  - Trenner/Klammern: `<dark_gray>`
- Jede Chatnachricht an Spieler beginnt mit dem Präfix (Ausnahme: mehrzeilige Blöcke wie Hilfe/Info → nur Header).
- Header/Footer mehrzeiliger Blöcke:
  - Header: `<dark_gray><st>        </st></dark_gray> <gold>Titel</gold> <dark_gray><st>        </st></dark_gray>`
  - Footer: `<dark_gray><st>                              </st></dark_gray>`
  - Zeilen: `<dark_gray>»</dark_gray> <gray>Label: <yellow>Wert`
- Klickbare Buttons in Chat: `<dark_gray>[</dark_gray><green>Annehmen</green><dark_gray>]</dark_gray>` mit `<hover:show_text:...>` / `<click:run_command:...>`.
- Standardtexte (Deutsch, Du-Form, mit Punkt):
  - Nur Spieler: `<red>Dieser Befehl ist nur für Spieler.`
  - Keine Rechte: `<red>Dafür hast du keine Berechtigung.`
  - Verwendung: `<red>Verwendung: <yellow>/befehl <argument>`
  - Spieler nicht gefunden: `<red>Der Spieler <yellow><name></yellow> wurde nicht gefunden.`
  - Chat-Eingabe-Prompt: `<gray>Gib <...> im Chat ein. <dark_gray>(</dark_gray><yellow>abbrechen</yellow><dark_gray>)</dark_gray>`
  - Abbruch: `<gray>Eingabe abgebrochen.`
- Actionbar/Titel: gleiche Farbrollen, kein Präfix.
- Sprache: ausschließlich Deutsch, Du-Form (auch Konsolen-Logs für Nutzer, Command-Descriptions in plugin.yml).

### 3. Sounds (Player#playSound, Volume 1f, Pitch 1f)
- Erfolg: `Sound.ENTITY_EXPERIENCE_ORB_PICKUP`
- Fehler (Rechte, falsche Verwendung, nicht gefunden): `Sound.ENTITY_VILLAGER_NO`
- GUI-Klick auf aktives Item: `Sound.UI_BUTTON_CLICK`
- Nicht bei jeder Info-Zeile, nur bei Ergebnis einer Aktion.

### 4. GUI
- Titel: `<dark_gray>Titel` (z.B. `<dark_gray>Gebannte Spieler <gray>(1/2)`).
- Füller: `GRAY_STAINED_GLASS_PANE`, displayName `Component.empty()`, alle leeren Slots.
- Item-Namen: Rollenfarbe (gold = Hauptobjekt/Spieler, green = bestätigen/positiv, red = destruktiv, yellow = Option/Navigation, aqua = Sonderfunktion), immer `decoration(ITALIC, false)` (bzw. `<!italic>` in MiniMessage).
- Lore: `<gray>`, Werte `<yellow>`, nicht kursiv. Klick-Hinweis als letzte Lore-Zeile: `<dark_gray>» <yellow>Klicken zum …`.
- Navigation (unterste Reihe):
  - Vorherige Seite: `ARROW`, `<yellow>Vorherige Seite`, Slot = erster Slot der letzten Reihe (bei 54: 45)
  - Nächste Seite: `ARROW`, `<yellow>Nächste Seite`, letzter Slot (bei 54: 53)
  - Zurück: `ARROW`, `<yellow>Zurück`, Mitte der letzten Reihe (bei 54: 49)
  - Schließen: `BARRIER`, `<red>Schließen`, Mitte der letzten Reihe (wenn kein Zurück)
- Bestätigungsdialog: `LIME_WOOL` `<green>Bestätigen`, `RED_WOOL` `<red>Abbrechen`.
- Leerzustand: `BARRIER` `<red>Keine Einträge` (passend formuliert) mittig.
- Klicks/Drags in Plugin-GUIs immer canceln; UI_BUTTON_CLICK bei Klick auf aktives Item.

### 5. plugin.yml
- 2 Spaces Einrückung, Reihenfolge: name, version, main, api-version, author, description, prefix, website (falls vorhanden), depend/softdepend, commands, permissions.
- `name` = Ordnername (EasyBans, EasyTeams, EasyHelp, EasyDeathCount, EasyTweaks, Vanish).
- `version: '${project.version}'` mit Maven resource filtering (falls nicht vorhanden: einrichten).
- `api-version: '26.3'`, `author: Ivcx`, `description:` deutscher Satz, `prefix:` = name.
- Commands: deutsche `description`, `usage` in der Form `/<command> <argument>`.
- Alle Permissions in plugin.yml deklarieren, mit deutscher description und default.

### 6. Permissions
- Schema: `easysystems.<plugin>.<aktion>` lowercase, plugin = bans | teams | help | deathcount | tweaks | vanish.
- Pro Plugin zusätzlich `easysystems.<plugin>.*` mit children.

### 7. Konfigurierbarer Präfix
- Jedes Plugin mit Chat-Rückmeldungen hat eine `config.yml` (in src/main/resources bzw. neben plugin.yml bei Non-Standard-Layout, per saveDefaultConfig) mit dem Top-Level-Key:
  `prefix: '<gold>{PluginName}</gold> <dark_gray>┃</dark_gray> '`
  inkl. deutschem Kommentar darüber: `# Präfix für Chat-Rückmeldungen (MiniMessage-Format)`.
- Der Präfix wird beim Enable (und ggf. Reload) gelesen und von der Msg-Hilfsklasse verwendet. Fehlt der Key → Default.
- Config-Keys generell: lowercase kebab-case auf oberster Ebene, deutsche Kommentare.

### 8. Plugin-Liste
EasyBans, EasyTeams, EasyHelp, EasyDeathCount, EasyTweaks, EasyVanish (vorher "Vanish"). Permission-Kürzel: bans, teams, help, deathcount, tweaks, vanish.
- Vanish state is exposed to other plugins via player metadata key `vanished` (boolean `true`, set in `Vanish.hidePlayer`, removed in `Vanish.showPlayer`; re-set on join/enable).
