# Obs Canon

Ein Minecraft Fabric Mod für **26.3** — inspiriert von den Orbital Strike Cannons aus Wemmbu-Videos / cubicmetre.

Mit einem speziellen Fishing Rod kannst du mächtige Shots an die Stelle feuern, auf die du schaust.

## Features

### Commands (OP-Level 2+)

| Command | Beschreibung |
|---------|--------------|
| `/obs give <typ>` | Gibt dir den entsprechenden Rod |
| `/obs give <spieler> <typ>` | Gibt einem anderen Spieler den Rod |
| `/obs list` | Listet alle verfügbaren Typen |

**Verfügbare Typen:**
- `nuke` — Klassischer Nuke-Shot (Ringe aus TNT)
- `stab` — Vertikaler Stab-Shot (Säule aus TNT)
- `wither` — Wither-Skulls die auf das Ziel fliegen
- `wolf` — Pack starker Wölfe am Zielpunkt

### Bedienung

1. `/obs give nuke` (oder einen anderen Typ)
2. Du bekommst eine Angelrute mit farbigem Namen
3. Schau auf einen Block (max. ~200 Blöcke entfernt)
4. **Rechtsklick** mit der Rute → die Rute wird verbraucht und der Shot wird abgefeuert

## Setup (lokal)

1. **Java 25** installieren
2. Repo klonen
3. Mit IntelliJ öffnen → Gradle importieren
4. Run-Config "Minecraft Client" starten

## Build

```bash
./gradlew build
```

JAR liegt in `build/libs/`.

---

Viel Spaß beim Zerlegen der Welt 💥
