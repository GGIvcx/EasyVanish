![Title](https://cdn.modrinth.com/data/cached_images/bc255a6940ee58b4974530854bc34fd8bf782420.png)

# EasyVanish

EasyVanish macht Spieler unsichtbar, verhindert Störungen durch Mobs und Item-Aufnahme und zeigt eine Liste aller unsichtbaren Spieler (früher unter dem Namen "Vanish" veröffentlicht).

Teil der **EasySystems**-Pluginreihe von Ivcx.

## Features

- Dich selbst unsichtbar machen oder andere Spieler (`/v [Spieler]`)
- Berechtigte Spieler sehen unsichtbare Spieler weiterhin (See-others)
- Vanish-Liste als GUI (Köpfe aller unsichtbaren Spieler, online und offline); in der Konsole als Textliste
- Actionbar-Hinweis für unsichtbare Spieler (blinkend, Text konfigurierbar)
- LuckPerms-Suffix über dem Kopf unsichtbarer Spieler (konfigurierbar, abschaltbar)
- Partikeleffekt beim Wechsel (abschaltbar)
- Unsichtbare Spieler haben keine Join-/Quit-Nachricht, bekommen keine Advancements und werden (standardmäßig) nicht von Mobs verfolgt und heben keine Items auf
- Unsichtbare Spieler öffnen Truhen, Redstone-Truhen, Fässer, Shulkerboxen und Endertruhen lautlos (keine Deckel-Animation, kein Ton, keine Sculk-Vibration, kein Redstone-Signal bei Redstone-Kisten); abschaltbar
- Der Vanish-Status bleibt über Server-Neustarts erhalten

## Voraussetzungen

- Paper 26.3
- Java 25
- LuckPerms

## Installation

1. `EasyVanish-1.0.jar` in den Ordner `plugins/` legen.
2. Die alte `Vanish`-Jar entfernen.
3. Server neu starten.

Beim ersten Start wird alles Nötige automatisch übernommen:

- `config.yml` und `vanished.yml` aus `plugins/Vanish` werden nach `plugins/EasyVanish` kopiert (nur wenn dort noch nichts existiert).
- Alte Config-Werte werden migriert: altes Präfix (`Vanish.System.Prefix`) wird zum neuen Key `prefix`, alter Standard-Suffix und alte englische Actionbar-Nachricht werden auf die neuen Standards gesetzt.
- Alte Permission-Standards werden ersetzt: `Vanish.use` wird zu `easysystems.vanish.use`, `Vanish.others` zu `easysystems.vanish.others`, `Vanish.seeOthers` zu `easysystems.vanish.see`. Bitte passe deine Permission-Vergabe (z. B. in LuckPerms) entsprechend an.

## Befehle

| Befehl | Aliase | Beschreibung | Permission |
|--------|--------|--------------|------------|
| `/v [Spieler]` | `/vanish` | Schaltet deine Unsichtbarkeit oder die eines anderen Spielers um | `easysystems.vanish.use` (selbst), `easysystems.vanish.others` (andere) |
| `/vlist` | `/vanishlist` | Zeigt alle unsichtbaren Spieler an (online und offline) | `easysystems.vanish.see` |

## Permissions

| Permission | Standard | Beschreibung |
|------------|----------|--------------|
| `easysystems.vanish.*` | op | Gewährt alle Vanish-Berechtigungen |
| `easysystems.vanish.use` | op | Erlaubt es, dich selbst unsichtbar zu machen |
| `easysystems.vanish.others` | op | Erlaubt es, andere Spieler unsichtbar zu machen |
| `easysystems.vanish.see` | op | Erlaubt es, unsichtbare Spieler zu sehen und die Liste zu öffnen |

## Konfiguration

Die Datei `plugins/EasyVanish/config.yml` mit allen Standardwerten (fehlende Keys werden beim Start automatisch ergänzt):

```yaml
# Präfix für Chat-Rückmeldungen (MiniMessage-Format)
prefix: '<gold>EasyVanish</gold> <dark_gray>┃</dark_gray> '
Vanish:
  User:
    Suffix: '&8[&6V&8]'
    ActionBarMessage: Du bist unsichtbar!
  Settings:
    EnableParticles: true
    EnableSuffix: true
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
```

| Key | Beschreibung |
|-----|--------------|
| `prefix` | Präfix vor Chat-Rückmeldungen |
| `Vanish.User.Suffix` | LuckPerms-Suffix für unsichtbare Spieler |
| `Vanish.User.ActionBarMessage` | Text der Actionbar (blinkt zwischen hell- und dunkelgrün) |
| `Vanish.Settings.EnableParticles` | Partikel beim Wechsel |
| `Vanish.Settings.EnableSuffix` | Suffix anzeigen |
| `Vanish.Settings.EnableActionBar` | Actionbar anzeigen (Änderung wirkt nach Neustart) |
| `Vanish.Settings.EnableItemPickup` | Unsichtbare dürfen Items aufheben |
| `Vanish.Settings.EnableMobTarget` | Mobs dürfen unsichtbare Spieler anvisieren |
| `Vanish.Settings.SilentContainers` | Unsichtbare öffnen Container lautlos (siehe unten) |
| `Vanish.Permissions.*` | Permission-Namen für Nutzen, Nutzen bei anderen und Sehen |

`prefix` und `ActionBarMessage` verwenden das [MiniMessage-Format](https://docs.advntr.dev/minimessage/format.html). Der `Suffix` wird an LuckPerms übergeben und nutzt stattdessen klassische Legacy-Farbcodes mit `&`.

Stille Container: Unsichtbare Spieler (nicht im Zuschauermodus) bekommen beim Rechtsklick auf Truhe, Redstone-Truhe, Fass oder Shulkerbox eine virtuelle Kopie des Inhalts; jede Änderung wird sofort in den echten Behälter übernommen. Solange die Kopie offen ist, sind Trichter blockiert; öffnet, zerstört oder sprengt jemand anderes den Behälter, wird die Kopie vorher geschlossen. Endertruhen werden direkt geöffnet. Abgeschlossene (Lock) oder verdeckte Truhen werden unverändert vom Spiel behandelt (mit Geräuschen).

Hinweis: Die Spielerliste im Server-Menü wird nicht verändert, unsichtbare Spieler sind dort weiterhin sichtbar.

## Bauen

```bash
JAVA_HOME=/pfad/zu/jdk-25 mvn clean package
```

Das Ergebnis liegt in `target/EasyVanish-1.0.jar`.
