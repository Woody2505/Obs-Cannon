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

### Creative Tab

All rods (Tier 1–3) appear in the **Obs Canon** creative tab.

### Crafting (Tier 1 only)

| Rod | Recipe (shapeless) |
|-----|--------------------|
| Nuke Shot | Fishing Rod + 3× TNT + Fire Charge |
| Stab Shot | Fishing Rod + 2× TNT + Iron Sword |
| Wither Cannon | Fishing Rod + Wither Skeleton Skull + 2× Soul Sand |
| Wolf Rod | Fishing Rod + 4× Bone |
| TNT Minecart Shot | Fishing Rod + TNT Minecart + TNT |
| Boss Cannon | Fishing Rod + Nether Star + Wither Skeleton Skull |
| Wither Nuke | Fishing Rod + Wither Skeleton Skull + 2× TNT + Soul Sand |
| Arrow Shot | Fishing Rod + 8× Arrow |
| Stasis Rod | Fishing Rod + 2× Ender Pearl + Chorus Fruit |

Higher tiers (II / III) are only available via `/obs give`.

### Tiers (except Stasis)

| Tier | Strength | Description |
|------|----------|-------------|
| 1 | 1× | Normal (default, craftable) |
| 2 | 3× | Stronger (configurable) |
| 3 | 9× | Very strong (configurable) |

### Available Shot Types

| Type | Name | Effect |
|------|------|--------|
| `nuke` | Nuke Shot | Clean concentric TNT rings |
| `stab` | Stab Shot | Vertical TNT column |
| `wither` | Wither Cannon | Dense multi-layer blue skull shells |
| `wolf` | Wolf Rod | Buffed wolf pack |
| `minecart` | TNT Minecart Shot | TNT Minecart rings |
| `boss` | Boss Cannon | Withers + Wardens |
| `withernuke` | Wither Nuke | Wither shells + TNT |
| `arrow` | Arrow Shot | Critical arrow rain |
| `stasis` | Stasis Rod | Save position → teleport back (breaks) |

### How to use (normal rods)

1. Craft a rod or `/obs give <type> [tier]`
2. Look at a block (range from config)
3. **Right-click** → fire (rod breaks if `rodsBreak` is true)

### Stasis Rod

1. Right-click once → save current position
2. Right-click again → teleport back and break the rod

---

## Config

File: `config/obs-canon.json` (created on first launch)

| Option | Default | Meaning |
|--------|---------|--------|
| `maxRange` | 200 | Aim range (blocks) |
| `rodsBreak` | true | Consume normal rods on use |
| `tier2Multiplier` / `tier3Multiplier` | 3 / 9 | Tier strength |
| `nukeRingCount` | 6 | Nuke rings |
| `witherBaseLayers` | 5 | Wither shell layers |
| `witherMaxSkullsPerRing` | 220 | Lag cap |
| `arrowBaseCount` / `bossBaseCount` / `wolfBaseCount` | 120 / 2 / 18 | Base counts |

Restart after editing.

---

## Requirements

- Java **25**
- Minecraft **26.3**
- Fabric Loader + Fabric API

---

## Build

```bash
./gradlew build
```

JAR: `build/libs/`

---

Have fun destroying the world 💥
