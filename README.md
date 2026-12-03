# Obs Canon

**Fabric mod for Minecraft 26.3**

Call down devastating orbital strikes using special fishing rods.  
Inspired by the Orbital Strike Cannons from Wemmbu / cubicmetre and the Wither Cannon from Spoke's Unstable SMP.

---

## Features

### Commands (requires OP level 2+)

| Command | Description |
|---------|-------------|
| `/obs give <type> [1\|2\|3]` | Gives you the selected rod (optional tier) |
| `/obs give <player> <type> [1\|2\|3]` | Gives the selected rod to another player |
| `/obs list` | Lists all available shot types + tier info |

### Command IDs

| Command ID | In-game name |
|------------|--------------|
| `orbital` | Orbital Strike |
| `stab` | Stab Shot |
| `withercannon` | Wither Cannon |
| `wolfrod` | Wolf Rod |
| `minecartregen` | TNT Minecart Regen |
| `bosscannon` | Boss Cannon |
| `withernuke` | Wither Nuke |
| `arrowcannon` | Arrow Cannon |
| `portalstorm` | Portal Storm |
| `stasisrod` | Stasis Rod |

Old short IDs (`nuke`, `wither`, `wolf`, …) still work as aliases.

Examples:
```
/obs give orbital
/obs give withercannon 2
/obs give portalstorm
```

### Creative Tab

All rods (Tier 1–3) appear in the **Obs Canon** creative tab.

### Crafting (Tier 1 only)

| Rod | Recipe (shapeless) |
|-----|--------------------|
| Orbital Strike | Fishing Rod + 3× TNT + Fire Charge |
| Stab Shot | Fishing Rod + 2× TNT + Iron Sword |
| Wither Cannon | Fishing Rod + Wither Skeleton Skull + 2× Soul Sand |
| Wolf Rod | Fishing Rod + 4× Bone |
| TNT Minecart Regen | Fishing Rod + TNT Minecart + TNT |
| Boss Cannon | Fishing Rod + Nether Star + Wither Skeleton Skull |
| Wither Nuke | Fishing Rod + Wither Skeleton Skull + 2× TNT + Soul Sand |
| Arrow Cannon | Fishing Rod + 8× Arrow |
| Portal Storm | Fishing Rod + 2× Obsidian + Flint and Steel + TNT Minecart |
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
| `orbital` | **Orbital Strike** | Clean concentric TNT rings above the target |
| `stab` | **Stab Shot** | Vertical TNT column |
| `withercannon` | **Wither Cannon** | Dense multi-layer blue wither-skull shells |
| `wolfrod` | **Wolf Rod** | Tamed wolves with Strength I, Regen I, Speed II + wolf armor |
| `minecartregen` | **TNT Minecart Regen** | Rings of TNT minecarts |
| `bosscannon` | **Boss Cannon** | Withers + Wardens at the target |
| `withernuke` | **Wither Nuke** | Wither shells + TNT rings |
| `arrowcannon` | **Arrow Cannon** | Dense critical arrow rain |
| `portalstorm` | **Portal Storm** | Portals spawn gradually in a ~50 block radius, 20–40 blocks above the aim point; TNT minecarts fly out with momentum |
| `stasisrod` | **Stasis Rod** | Save position → teleport back (then breaks) |

### Extra (Unstable-style)

- **Wither death sound** when a player kills another player (PvP)

### How to use (normal rods)

1. Craft a rod or `/obs give <type> [tier]`
2. Look at a block (range from config)
3. **Right-click** → fire (rod breaks if `rodsBreak` is true)

### Stasis Rod

1. Right-click once → save current position
2. Right-click again → teleport back and break the rod

### Portal Storm details

- Portals appear **one after another** (~0.4s apart)
- Random positions in a **~50 block radius** around the aim point
- Always **20–40 blocks above** the aim height
- Real nether portal frames; TNT minecarts leave with momentum toward the center

---

## Config

File: `config/obs-canon.json` (created on first launch)

| Option | Default | Meaning |
|--------|---------|--------|
| `maxRange` | 200 | Aim range (blocks) |
| `rodsBreak` | true | Consume normal rods on use |
| `tier2Multiplier` / `tier3Multiplier` | 3 / 9 | Tier strength |
| `nukeRingCount` | 6 | Orbital Strike rings |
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
