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
| 2    | 3×       | Stronger (configurable) |
| 3    | 9×       | Very strong (configurable) |

Higher tiers spawn more entities, use larger radii, deal more damage, and apply stronger effects.

### Available Shot Types

| Type         | Name               | Effect                                                                 |
|--------------|--------------------|------------------------------------------------------------------------|
| `nuke`       | Nuke Shot          | Clean concentric TNT rings above the target                            |
| `stab`       | Stab Shot          | Vertical column of TNT from high above down to the target              |
| `wither`     | Wither Cannon      | Dense multi-layer bowl of blue wither skulls                           |
| `wolf`       | Wolf Rod           | Spawns a pack of heavily buffed wolves at the target                   |
| `minecart`   | TNT Minecart Shot  | Rings of primed TNT Minecarts                                          |
| `boss`       | Boss Cannon        | Spawns Withers + Wardens at the target                                 |
| `withernuke` | Wither Nuke        | Wither shells + TNT rings combined                                     |
| `arrow`      | Arrow Shot         | Dense rain of critical arrows from above                               |
| `stasis`     | Stasis Rod         | Save your current position, later teleport back (then breaks)          |

### How to use (normal rods)

1. Run `/obs give <type> [tier]` (e.g. `/obs give nuke 2`)
2. You receive a fishing rod with a colored name (higher tiers show II / III)
3. Look at a block (range from config, default ~200 blocks)
4. **Right-click** → the strike is fired (rod breaks if `rodsBreak` is true)

### How to use the Stasis Rod

1. `/obs give stasis`
2. **Right-click** once → saves your **current position** (name changes to "Stasis Rod (Set)")
3. Later **right-click** again → teleport back **and the rod breaks**

Stasis has no tiers.

---

## Config

On first launch the mod creates:

`config/obs-canon.json`

Example values:

```json
{
  "maxRange": 200.0,
  "rodsBreak": true,
  "tier2Multiplier": 3,
  "tier3Multiplier": 9,
  "nukeRingCount": 6,
  "witherBaseLayers": 5,
  "witherMaxSkullsPerRing": 220,
  "arrowBaseCount": 120,
  "bossBaseCount": 2,
  "wolfBaseCount": 18
}
```

| Option | Meaning |
|--------|--------|
| `maxRange` | How far you can aim (blocks) |
| `rodsBreak` | Whether normal rods are consumed on use |
| `tier2Multiplier` / `tier3Multiplier` | Strength for tier 2 / 3 |
| `nukeRingCount` | How many TNT rings the nuke uses |
| `witherBaseLayers` | Base number of wither shell layers |
| `witherMaxSkullsPerRing` | Cap against lag |
| `arrowBaseCount` / `bossBaseCount` / `wolfBaseCount` | Base counts (then × tier factor) |

Edit the file, then restart the game / server for changes to apply.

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
├── ObsCanonConfig.java       ← config/obs-canon.json
├── ShotType.java             ← Shot types + rod creation
├── StrikeExecutor.java       ← Strike effects
├── RodUseHandler.java        ← Right-click + Stasis
└── command/
    └── ObsCanonCommand.java   ← /obs command
```

---

Have fun destroying the world 💥
