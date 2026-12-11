![Title](https://cdn.modrinth.com/data/cached_images/bc255a6940ee58b4974530854bc34fd8bf782420.png)

# EasyVanish

> Unsichtbar sein, ohne Spuren zu hinterlassen.

![Paper](https://img.shields.io/badge/Paper-26.3-blue) ![Java](https://img.shields.io/badge/Java-25-orange)

EasyVanish macht Spieler unsichtbar, verhindert Störungen durch Mobs und Item-Aufnahme und zeigt eine Liste aller unsichtbaren Spieler (früher unter dem Namen "Vanish" veröffentlicht).

## Features

- Dich selbst unsichtbar machen oder andere Spieler (`/v [player]`)
- Berechtigte Spieler sehen unsichtbare Spieler weiterhin (See-others)
- Vanish-Liste als GUI (Köpfe aller unsichtbaren Spieler, online und offline); in der Konsole als Textliste
- Einstellungsmenü (`/vsettings`) zum Umschalten der Optionen im Spiel
- Actionbar-Hinweis für unsichtbare Spieler (blinkend, Text konfigurierbar)
- Suffix hinter dem Namen unsichtbarer Spieler (standardmäßig über Scoreboard-Teams, optional über LuckPerms; konfigurierbar, abschaltbar)
- Partikeleffekt beim Wechsel (abschaltbar)
- Keine Join-/Quit-Nachricht und keine Advancements für unsichtbare Spieler (Advancements abschaltbar)
- Unsichtbare Spieler werden in Serverliste und Spielerzahl verborgen (abschaltbar)
- Standardmäßig keine Verfolgung durch Mobs und kein Aufheben von Items
- Stille Container: Truhen, Redstone-Truhen, Fässer, Shulkerboxen und Endertruhen lautlos öffnen (keine Deckel-Animation, kein Ton, keine Sculk-Vibration, kein Redstone-Signal); abschaltbar
- Der Vanish-Status bleibt über Server-Neustarts erhalten

## Befehle

| Befehl | Beschreibung | Permission |
|--------|--------------|------------|
| `/v [player]`, `/vanish [player]` | Schaltet deine Unsichtbarkeit oder die eines anderen Online-Spielers um | `easysystems.vanish.use` (selbst), `easysystems.vanish.others` (andere) |
| `/vlist` (Alias `/vanishlist`) | Zeigt alle unsichtbaren Spieler an (online und offline) | `easysystems.vanish.see` |
| `/vsettings` (Alias `/vanishsettings`) | Öffnet das Einstellungsmenü | `easysystems.vanish.settings` |

## Berechtigungen

| Permission | Standard | Beschreibung |
|------------|----------|--------------|
| `easysystems.vanish.*` | op | Alle Vanish-Berechtigungen |
| `easysystems.vanish.use` | op | Sich selbst unsichtbar machen |
| `easysystems.vanish.others` | op | Andere Spieler unsichtbar machen |
| `easysystems.vanish.see` | op | Unsichtbare Spieler sehen und die Liste öffnen |
| `easysystems.vanish.settings` | op | Einstellungen im Spiel ändern |

Die Permission-Namen sind über `Vanish.Permissions.*` in der Config änderbar.

Spieler ohne die passende Berechtigung sehen `/v`, `/vanish`, `/vlist` und `/vsettings` nicht und bekommen "unbekannter Befehl". `/v` ist mit `use` oder `others` sichtbar.

## Konfiguration

`plugins/EasyVanish/config.yml` mit allen Standardwerten (fehlende Keys werden beim Start automatisch ergänzt):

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

| Key | Beschreibung |
|-----|--------------|
| `prefix` | Präfix vor Chat-Rückmeldungen |
| `Vanish.User.Suffix` | Suffix für unsichtbare Spieler (Legacy-Farbcodes mit `&`) |
| `Vanish.User.ActionBarMessage` | Text der Actionbar (blinkt zwischen hell- und dunkelgrün, MiniMessage) |
| `Vanish.Settings.EnableParticles` | Partikel beim Wechsel |
| `Vanish.Settings.EnableSuffix` | Suffix anzeigen |
| `Vanish.Settings.UseLuckPerms` | Suffix über LuckPerms statt über Scoreboard-Teams setzen (nur wirksam, wenn LuckPerms installiert ist; sonst Fallback auf Scoreboard) |
| `Vanish.Settings.EnableActionBar` | Actionbar anzeigen |
| `Vanish.Settings.EnableItemPickup` | Unsichtbare dürfen Items aufheben |
| `Vanish.Settings.EnableMobTarget` | Mobs dürfen unsichtbare Spieler anvisieren |
| `Vanish.Settings.HideAdvancements` | Unsichtbare erhalten keine Advancements |
| `Vanish.Settings.HideFromServerList` | Unsichtbare in Serverliste und Spielerzahl verbergen |
| `Vanish.Settings.SilentContainers` | Container lautlos öffnen (siehe unten) |
| `Vanish.Permissions.*` | Permission-Namen für Nutzen, Nutzen bei anderen, Sehen und Einstellungen |

`prefix` und `ActionBarMessage` verwenden das [MiniMessage-Format](https://docs.advntr.dev/minimessage/format.html). Der `Suffix` nutzt stattdessen klassische Legacy-Farbcodes mit `&`.

Standardmäßig wird der Suffix über ein Scoreboard-Team pro Spieler (`ev_…`) gesetzt und funktioniert ohne weitere Plugins. Ein Spieler kann aber nur in einem Team sein, daher kann das mit Tab-/Nametag-Plugins kollidieren, die Spieler ebenfalls in Teams setzen. Für diesen Fall gibt es den LuckPerms-Modus (`UseLuckPerms: true`), der einen temporären LuckPerms-Suffix setzt.

### Stille Container

Unsichtbare Spieler (nicht im Zuschauermodus) bekommen beim Rechtsklick auf Truhe, Redstone-Truhe, Fass oder Shulkerbox eine virtuelle Kopie des Inhalts; jede Änderung wird sofort in den echten Behälter übernommen. Solange die Kopie offen ist, sind Trichter blockiert; öffnet, zerstört oder sprengt jemand anderes den Behälter, wird die Kopie vorher geschlossen. Endertruhen werden direkt geöffnet. Abgeschlossene (Lock) oder verdeckte Truhen werden unverändert vom Spiel behandelt (mit Geräuschen).

## Installation

1. Optional: LuckPerms installieren (nur für den optionalen LuckPerms-Suffix-Modus nötig).
2. `EasyVanish-2.0.jar` in den Ordner `plugins/` legen.
3. Die alte `Vanish`-Jar entfernen.
4. Server neu starten.

Beim ersten Start wird alles Nötige automatisch übernommen:

- `config.yml` und `vanished.yml` aus `plugins/Vanish` werden nach `plugins/EasyVanish` kopiert (nur wenn dort noch nichts existiert).
- Alte Config-Werte werden migriert: das Präfix (`Vanish.System.Prefix`) wird zum Key `prefix`, alter Standard-Suffix und alte englische Actionbar-Nachricht werden auf die neuen Standards gesetzt.
- Alte Permission-Standards werden ersetzt: `Vanish.use` wird zu `easysystems.vanish.use`, `Vanish.others` zu `easysystems.vanish.others`, `Vanish.seeOthers` zu `easysystems.vanish.see`. Bitte die Rechtevergabe (z. B. in LuckPerms) entsprechend anpassen.

## Build

Voraussetzung: JDK 25 und Maven.

```bash
JAVA_HOME=<JDK 25> mvn clean package
```

Das Ergebnis liegt in `target/EasyVanish-2.0.jar`.

---

Teil von **EasySystems** (Ivcx). Weitere Plugins: EasyBans, EasyDeathCount, EasyHelp, EasyLogs, EasyMaintenance, EasyStats, EasyTeams, EasyTweaks.
