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

| Command ID | Name on the rod |
|------------|-----------------|
| `orbital_strike` | Orbital Strike |
| `stab` | Stab Shot |
| `wither_cannon` | Wither Cannon |
| `wolf_rod` | Wolf Rod |
| `minecart_regen` | TNT Minecart Regen |
| `boss_cannon` | Boss Cannon |
| `wither_nuke` | Wither Nuke |
| `arrow_cannon` | Arrow Cannon |
| `portal_storm` | Portal Storm |
| `stasis_rod` | Stasis Rod |

Older IDs (`nuke`, `wither`, `withercannon`, …) still work as aliases.

Examples:
```
/obs give orbital_strike
/obs give wither_cannon 2
/obs give portal_storm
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
| `orbital_strike` | **Orbital Strike** | Clean concentric TNT rings above the target |
| `stab` | **Stab Shot** | Vertical TNT column |
| `wither_cannon` | **Wither Cannon** | Dense half-dome of wither skulls above the target. Center collapses downward first, then spreads outward |
| `wolf_rod` | **Wolf Rod** | Tamed wolves with Strength I, Regen I, Speed II + wolf armor |
| `minecart_regen` | **TNT Minecart Regen** | Rings of TNT minecarts |
| `boss_cannon` | **Boss Cannon** | Withers + Wardens + ~20 Creakings (scales with tier) |
| `wither_nuke` | **Wither Nuke** | Wither dome + TNT rings |
| `arrow_cannon` | **Arrow Cannon** | Dense critical arrow rain |
| `portal_storm` | **Portal Storm** | Floating nether portals spawn over ~1 second each in a ~50 block radius; TNT minecarts exit straight out of the portals |
| `stasis_rod` | **Stasis Rod** | Save position → teleport back (then breaks) |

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

- Portals appear **one after another** (~1 second apart)
- Random positions in a **~50 block radius** around the aim point
- Always **20–40 blocks above** the aim height
- Real nether portal frames; TNT minecarts spawn just in front of the opening and fly straight outward

### Wither Cannon details

- Forms a dense hemispherical dome of wither skulls above the target
- Center of the dome falls downward first
- Outer parts follow with more outward motion, creating a collapsing-from-middle effect
- Density and size scale with tier

---

## Config

File: `config/obs-canon.json` (created on first launch)

| Option | Default | Meaning |
|--------|---------|--------|
| `maxRange` | 200 | Aim range (blocks) |
| `rodsBreak` | true | Consume normal rods on use |
| `tier2Multiplier` / `tier3Multiplier` | 3 / 9 | Tier strength |
| `nukeRingCount` | 6 | Orbital Strike rings |
| `witherBaseLayers` | 5 | Wither shell layers (legacy / fallback) |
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
