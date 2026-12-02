# Obs Canon

**Fabric Mod für Minecraft 26.3**

Orbital Strike Cannons mit speziellen Angelruten — inspiriert von Wemmbu / cubicmetre und dem Wither Cannon aus Spoke's Unstable SMP.

---

## Features

### Commands (benötigt OP-Level 2+)

| Command                        | Beschreibung                              |
|--------------------------------|-------------------------------------------|
| `/obs give <typ>`              | Gibt dir den Rod des gewählten Typs       |
| `/obs give <spieler> <typ>`    | Gibt einem anderen Spieler den Rod        |
| `/obs list`                    | Zeigt alle verfügbaren Typen              |

### Verfügbare Shot-Typen

| Typ       | Name            | Effekt                                                                 |
|-----------|-----------------|------------------------------------------------------------------------|
| `nuke`    | Nuke Shot       | Mehrere Ringe aus TNT über dem Ziel                                    |
| `stab`    | Stab Shot       | Vertikale TNT-Säule von oben bis zum Ziel                              |
| `wither`  | Wither Cannon   | Spoke-Style: Dom aus blauen (dangerous) Wither-Skulls regnet von oben  |
| `wolf`    | Wolf Rod        | Spawnt ein Pack stark gebuffter Wölfe am Zielpunkt                     |

### So funktioniert es

1. Hole dir einen Rod mit `/obs give <typ>`
2. Du bekommst eine Angelrute mit farbigem Namen
3. Schau auf einen Block (Reichweite ca. 200 Blöcke)
4. **Rechtsklick** → die Rute wird verbraucht und der Shot wird abgefeuert

---

## Installation / Setup

### Voraussetzungen
- Java **25**
- Minecraft **26.3**
- Fabric Loader + Fabric API

### Entwicklung (IntelliJ)
1. Repo klonen
2. Mit IntelliJ öffnen
3. Gradle-Projekt importieren lassen
4. Run-Config **Minecraft Client** starten

### Build
```bash
./gradlew build
```
Das fertige JAR liegt danach in `build/libs/`.

---

## Projektstruktur (wichtigste Dateien)

```
src/main/java/com/woody/obscanon/
├── ObsCanonMod.java          ← Haupteinstieg
├── ShotType.java             ← Typen + Rod-Erstellung
├── StrikeExecutor.java       ← Die eigentlichen Shots
├── RodUseHandler.java        ← Rechtsklick-Erkennung
└── command/
    └── ObsCanonCommand.java   ← /obs Command
```

---

Viel Spaß beim Zerlegen der Welt 💥
