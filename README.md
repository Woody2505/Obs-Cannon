# Obs Canon

Ein Minecraft Fabric Mod für Version **26.3**.

## Status

Grundstruktur ist eingerichtet. Bereit für die ersten Features.

## Setup (lokal)

1. **Java 25** installieren (Minecraft 26.3 braucht Java 25).
2. IntelliJ IDEA oder VS Code mit Java-Extension öffnen.
3. Dieses Repo klonen.
4. In IntelliJ: "Open" → den Ordner auswählen → Gradle importieren lassen.
5. Rechtsklick auf `build.gradle` → "Reload Gradle Project".
6. Run-Config "Minecraft Client" starten (wird von Loom erzeugt).

## Build

```bash
./gradlew build
```

Das fertige Mod-JAR liegt dann in `build/libs/`.

## Was als Nächstes?

- Ersten Item / Block hinzufügen
- Oder sag mir, was der Mod können soll (z.B. Obsidian-Kanone, spezielle Blöcke, Commands...)

Viel Spaß beim Modden!
