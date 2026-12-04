# DimensionBlocker

**Project:** Friday SMP  
**Platform:** Paper 1.21.11  
**Java:** 21

A configurable dimension-entry protection plugin. It does not delete worlds, modify player inventories, or remove existing items.

## Configuration

The plugin blocks nothing by default. Edit `plugins/DimensionBlocker/config.yml`:

- `blocked-worlds`: exact Bukkit world names or world keys (for example `world_nether`, `world_the_end`, or `minecraft:world_nether`).
- `blocked-environments`: `NORMAL`, `NETHER`, or `THE_END`.
- `fallback-world`: safe world used if a player joins while located in a blocked world.

Custom dimensions/worlds can be listed by their loaded Bukkit world name or key under `blocked-worlds`.

## Protection

- Player portal travel and cross-world teleports (including command/plugin teleports).
- Non-player portal travel.
- Players who join while already inside a blocked world.
- Respawn destinations in blocked worlds.
- Permission bypass: `dimensionblocker.bypass`.

## Command

- `/dimensionblocker reload` (aliases: `/dblock reload`, `/db reload`)

Permission: `dimensionblocker.admin` (default: operator).

## Build

Run `./gradlew build` or use the GitHub Actions workflow. The JAR is generated in `build/libs/`.
