# Obs Canon

**Fabric mod for Minecraft 26.3**

Call down devastating orbital strikes using special fishing rods.  
Inspired by the Orbital Strike Cannons from Wemmbu / cubicmetre and the Wither Cannon from Spoke's Unstable SMP.

---

## Quick Start

1. Install Fabric Loader + Fabric API for Minecraft **26.3**
2. Put the mod JAR in your `mods` folder
3. In-game use `/obs give <type> [1|2|3]` or craft a Tier 1 rod
4. Look at a block and **right-click** to fire

---

## Commands

Requires OP level 2+

| Command | Description |
|---------|-------------|
| `/obs give <type> [1\|2\|3]` | Gives you the selected rod (optional tier) |
| `/obs give <player> <type> [1\|2\|3]` | Gives the selected rod to another player |
| `/obs list` | Lists all available shot types + tier info |

**Examples**
```
/obs give orbital_strike
/obs give wither_cannon 3
/obs give portal_storm
```

---

## Shot Types

| Command ID | Name | Effect |
|------------|------|--------|
| `orbital_strike` | **Orbital Strike** | Clean concentric TNT rings above the target |
| `stab` | **Stab Shot** | Vertical TNT column |
| `wither_cannon` | **Wither Cannon** | Dense half-dome of wither skulls (open top, closed bottom). Spawns 50 blocks above the target. Center collapses first |
| `wolf_rod` | **Wolf Rod** | Tamed wolves with Strength I, Regen I, Speed II + wolf armor |
| `minecart_regen` | **TNT Minecart Regen** | Rings of TNT minecarts |
| `boss_cannon` | **Boss Cannon** | Withers + Wardens + ~20 Creakings (scales with tier) |
| `wither_nuke` | **Wither Nuke** | Wither dome + TNT rings |
| `arrow_cannon` | **Arrow Cannon** | Dense critical arrow rain |
| `portal_storm` | **Portal Storm** | Floating nether portals spawn over ~1 second each in a ~50 block radius; TNT minecarts exit straight out of the portals |
| `stasis_rod` | **Stasis Rod** | Save position → teleport back (then breaks) |

Older IDs (`nuke`, `wither`, `withercannon`, …) still work as aliases.

### Special Behavior

**Wither Cannon**
- Dense hemispherical dome of wither skulls
- Open side on top, closed side at the bottom
- Spawns **50 blocks** above the aimed block
- Center falls first, outer parts follow with more outward motion
- Size and density scale with tier

**Portal Storm**
- Portals appear one after another (~1 second apart)
- Random positions in a ~50 block radius
- Always 20–40 blocks above the aim height
- Real nether portal frames
- TNT minecarts spawn just in front of the opening and fly straight outward

**Stasis Rod**
1. Right-click once → save current position
2. Right-click again → teleport back and break the rod

---

## Tiers

Except Stasis Rod

| Tier | Strength | How to get |
|------|----------|------------|
| **1** | 1× | Craftable (default) |
| **2** | 3× | `/obs give` only |
| **3** | 9× | `/obs give` only |

Strength multipliers are configurable.

---

## Crafting (Tier 1 only)

All recipes are shapeless.

| Rod | Ingredients |
|-----|-------------|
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

All rods (Tier 1–3) also appear in the **Obs Canon** creative tab.

---

## Extra

- **Wither death sound** plays when a player kills another player (PvP)

---

## Config

File: `config/obs-canon.json` (created on first launch)

| Option | Default | Description |
|--------|---------|-------------|
| `maxRange` | 200 | Aim range (blocks) |
| `rodsBreak` | true | Consume normal rods on use |
| `tier2Multiplier` | 3 | Tier 2 strength |
| `tier3Multiplier` | 9 | Tier 3 strength |
| `nukeRingCount` | 6 | Orbital Strike rings |
| `witherMaxSkullsPerRing` | 220 | Lag cap for wither skulls |
| `arrowBaseCount` | 120 | Base arrow count |
| `bossBaseCount` | 2 | Base boss count |
| `wolfBaseCount` | 18 | Base wolf count |

Restart the game after editing.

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

The finished JAR is in `build/libs/`.

---

Have fun destroying the world 💥
