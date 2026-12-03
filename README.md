# Obs Canon

**Fabric mod for Minecraft 26.3**

Call down devastating orbital strikes using special fishing rods.  
Inspired by the Orbital Strike Cannons from Wemmbu / cubicmetre and the Wither Cannon from Spoke's Unstable SMP.

---

## Features

### Commands (requires OP level 2+)

| Command                              | Description                                      |
|--------------------------------------|--------------------------------------------------|
| `/obs give <type> [1\|2\|3]`          | Gives you the selected rod (optional tier)       |
| `/obs give <player> <type> [1\|2\|3]` | Gives the selected rod to another player         |
| `/obs list`                          | Lists all available shot types + tier info       |

### Tiers (except Stasis)

| Tier | Strength | Description          |
|------|----------|----------------------|
| 1    | 1×       | Normal (default)     |
| 2    | 3×       | Stronger             |
| 3    | 9×       | Very strong          |

Higher tiers spawn more entities, use larger radii, deal more damage, and apply stronger effects.

### Available Shot Types

| Type         | Name               | Effect                                                                 |
|--------------|--------------------|------------------------------------------------------------------------|
| `nuke`       | Nuke Shot          | Clean concentric TNT rings above the target                            |
| `stab`       | Stab Shot          | Vertical column of TNT from high above down to the target              |
| `wither`     | Wither Cannon      | Dense dome of blue wither skulls expanding outward + falling down      |
| `wolf`       | Wolf Rod           | Spawns a pack of heavily buffed wolves at the target                   |
| `minecart`   | TNT Minecart Shot  | Rings of primed TNT Minecarts                                          |
| `boss`       | Boss Cannon        | Spawns Withers + Wardens at the target                                 |
| `withernuke` | Wither Nuke        | Outward wither dome + TNT rings combined                               |
| `arrow`      | Arrow Shot         | Dense rain of critical arrows from above                               |
| `stasis`     | Stasis Rod         | Save your current position, later teleport back (then breaks)          |

### How to use (normal rods)

1. Run `/obs give <type> [tier]` (e.g. `/obs give nuke 2`)
2. You receive a fishing rod with a colored name (higher tiers show II / III)
3. Look at a block (up to ~200 blocks away)
4. **Right-click** → the rod is consumed and the strike is fired at the target

### How to use the Stasis Rod

1. `/obs give stasis`
2. **Right-click** once → saves your **current position** (name changes to "Stasis Rod (Set)")
3. Later **right-click** again → you get teleported back to the saved point **and the rod breaks**

Useful as a one-time escape tool. Stasis has no tiers.

---

## Changelog / Improvements

### Minecraft 26.3 Compatibility
- Updated for Minecraft 26.3 + Java 25
- Fixed entity spawning (uses `EntityTypes` + `EntitySpawnReason`)
- Fixed `WitherSkull` package (`projectile.hurtingprojectile`)
- Fixed NBT accessors, messaging, command registration, and dimension handling
- Clean compile on 26.3

### New Features
- **Tier system** (1 / 2 / 3) for all shots except Stasis
  - Tier 2 = 3× strength
  - Tier 3 = 9× strength
- Rods show tier in their name (e.g. "Nuke Shot II")
- Command supports optional tier argument

### Visual reworks
- **Nuke:** proper concentric rings (less random scatter)
- **Wither:** dense dome; skulls expand outward and fall down (not all homing to the aim point)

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
├── ShotType.java             ← Shot types + rod creation (with tiers)
├── StrikeExecutor.java       ← Actual strike effects (scaled by tier)
├── RodUseHandler.java        ← Right-click + Stasis logic
└── command/
    └── ObsCanonCommand.java   ← / /obs command
```

---

Have fun destroying the world 💥
