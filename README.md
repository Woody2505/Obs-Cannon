# Obs Canon

**Fabric mod for Minecraft 26.3** · Current: **v1.1**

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
/obs give stab 2
/obs give sideways_stab
/obs give wither_cannon 3
```

---

## Shot Types

| Command ID | Name | Effect |
|------------|------|--------|
| `orbital_strike` | **Orbital Strike** | Clean concentric TNT rings above the target |
| `stab` | **Stab Shot** | Vertical hole: Tier 1 ~to deepslate (Y=0), Tier 2+ to bedrock. TNT stays fixed (no drift) |
| `sideways_stab` | **Sideways Stab** | Horizontal tunnel in look direction |
| `wither_cannon` | **Wither Cannon** | Dense half-dome of wither skulls (open top, closed bottom), 50 blocks above target |
| `wolf_rod` | **Wolf Rod** | Tamed wolves with Strength I, Regen I, Speed II + wolf armor |
| `minecart_regen` | **TNT Minecart Regen** | Rings of TNT minecarts |
| `boss_cannon` | **Boss Cannon** | Withers + Wardens + ~20 Creakings (scales with tier) |
| `wither_nuke` | **Wither Nuke** | Wither dome + TNT rings |
| `arrow_cannon` | **Arrow Cannon** | Dense critical arrow rain |
| `portal_storm` | **Portal Storm** | Floating nether portals (~1s apart); TNT minecarts exit the portals |
| `stasis_rod` | **Stasis Rod** | Save position → teleport back (then breaks) |

Older IDs still work as aliases.

### Item looks (custom models)

Each rod uses **CustomModelData** so it does not look like a normal fishing rod. Themed with vanilla item textures (TNT / skull / bone / …) matching the shot:

| Shot | Looks like |
|------|------------|
| Orbital Strike | TNT |
| Stab / Sideways | Firework / TNT Minecart |
| Wither Cannon | Wither skeleton skull |
| Wolf Rod | Bone |
| Boss Cannon | Nether star |
| Portal Storm | Eye of ender |
| Stasis Rod | Ender pearl |
| … | … |

### v1.1 highlights

- **Stab fix** — fixed TNT column, Tier 1 depth to deepslate, higher tiers to bedrock
- **Sideways Stab** — new horizontal tunnel shot
- **Fire sounds** — each shot type plays a distinct sound on fire
- **Lag caps** in config: `maxWitherSkulls`, `maxPortals`, `maxCreakings`
- **Custom models** per rod type
- **Python helper menu** (`tools/obs_menu.py`)

---

## Python helper menu

Optional desktop tool (not required in-game):

```bash
python tools/obs_menu.py
```

- copy `/obs give …` commands
- edit `obs-canon.json`
- start `gradlew build` / open folders

Needs Python 3 + tkinter.

---

## Tiers

Except Stasis Rod

| Tier | Strength | How to get |
|------|----------|------------|
| **1** | 1× | Craftable (default) |
| **2** | 3× | `/obs give` only |
| **3** | 9× | `/obs give` only |

---

## Crafting (Tier 1 only)

| Rod | Ingredients |
|-----|-------------|
| Orbital Strike | Fishing Rod + 3× TNT + Fire Charge |
| Stab Shot | Fishing Rod + 2× TNT + Iron Sword |
| Sideways Stab | Fishing Rod + 2× TNT + Piston |
| Wither Cannon | Fishing Rod + Wither Skeleton Skull + 2× Soul Sand |
| Wolf Rod | Fishing Rod + 4× Bone |
| TNT Minecart Regen | Fishing Rod + TNT Minecart + TNT |
| Boss Cannon | Fishing Rod + Nether Star + Wither Skeleton Skull |
| Wither Nuke | Fishing Rod + Wither Skeleton Skull + 2× TNT + Soul Sand |
| Arrow Cannon | Fishing Rod + 8× Arrow |
| Portal Storm | Fishing Rod + 2× Obsidian + Flint and Steel + TNT Minecart |
| Stasis Rod | Fishing Rod + 2× Ender Pearl + Chorus Fruit |

---

## Extra

- **Wither death sound** on player kill (PvP)
- **Fire sounds** when a rod is used

---

## Config

File: `config/obs-canon.json` (created on first launch)

| Option | Default | Description |
|--------|---------|-------------|
| `maxRange` | 200 | Aim range |
| `rodsBreak` | true | Consume rods on use |
| `tier2Multiplier` / `tier3Multiplier` | 3 / 9 | Tier strength |
| `nukeRingCount` | 6 | Orbital rings |
| `maxWitherSkulls` | 2000 | Hard lag cap per wither shot |
| `maxPortals` | 24 | Max portals in a storm |
| `maxCreakings` | 60 | Max creakings per boss shot |
| `arrowBaseCount` / `bossBaseCount` / `wolfBaseCount` | 120 / 2 / 18 | Base counts |

Restart after editing.

---

## Requirements

- Java **25**
- Minecraft **26.3**
- Fabric Loader + Fabric API

## Build

```bash
./gradlew build
```

JAR: `build/libs/` — tag a GitHub Release as **v1.1.0** when ready.

---

Have fun destroying the world 💥
