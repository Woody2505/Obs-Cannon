# Obs Canon

**Fabric mod for Minecraft 26.3**

Call down devastating orbital strikes using special fishing rods.  
Inspired by the Orbital Strike Cannons from Wemmbu / cubicmetre and the Wither Cannon from Spoke's Unstable SMP.

---

## Features

### Commands (requires OP level 2+)

| Command                     | Description                              |
|-----------------------------|------------------------------------------|
| `/obs give <type>`          | Gives you the selected rod               |
| `/obs give <player> <type>` | Gives the selected rod to another player |
| `/obs list`                 | Lists all available shot types           |

### Available Shot Types

| Type         | Name               | Effect                                                                 |
|--------------|--------------------|------------------------------------------------------------------------|
| `nuke`       | Nuke Shot          | Multiple rings of TNT above the target                                 |
| `stab`       | Stab Shot          | Vertical column of TNT from high above down to the target              |
| `wither`     | Wither Cannon      | Spoke-style: dome of blue (dangerous) wither skulls raining from above |
| `wolf`       | Wolf Rod           | Spawns a pack of heavily buffed wolves at the target                   |
| `minecart`   | TNT Minecart Shot  | Rings of primed TNT Minecarts                                          |
| `boss`       | Boss Cannon        | Spawns Withers + Wardens at the target                                 |
| `withernuke` | Wither Nuke        | Blue wither skull dome + TNT rings combined                            |
| `arrow`      | Arrow Shot         | Dense rain of critical arrows from above                               |
| `stasis`     | Stasis Rod         | Save your current position, later teleport back to it                  |

### How to use (normal rods)

1. Run `/obs give <type>` (e.g. `/obs give nuke`)
2. You receive a fishing rod with a colored name
3. Look at a block (up to ~200 blocks away)
4. **Right-click** → the rod is consumed and the strike is fired at the target

### How to use the Stasis Rod

1. `/obs give stasis`
2. **Right-click** once → saves your **current position** (name changes to "Stasis Rod (Set)")
3. Later **right-click** again → you get teleported back to the saved point and the rod resets

This is useful as an escape tool / temporary home point.

---

## Requirements

- Java **25**
- Minecraft **26.3**
- Fabric Loader + Fabric API

---

## Development Setup

1. Clone the repository
2. Open it in IntelliJ IDEA
3. Let Gradle import the project
4. Use the **Minecraft Client** run configuration

### Build

```bash
./gradlew build
```

The finished JAR will be in `build/libs/`.

---

## Project Structure

```
src/main/java/com/woody/obscanon/
├── ObsCanonMod.java          ← Main entry point
├── ShotType.java             ← Shot types + rod creation
├── StrikeExecutor.java       ← Actual strike effects
├── RodUseHandler.java        ← Right-click + Stasis logic
└── command/
    └── ObsCanonCommand.java   ← /obs command
```

---

Have fun destroying the world 💥
