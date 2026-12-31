<div align="center">
  <img src="icon.png" alt="Terra Waystone Logo" width="128" height="128" />
  <h1>Terra Waystone — Nova Addon</h1>
  <p><strong>Standalone XP &amp; optional Energy Waystones for <a href="https://github.com/xenondevs/Nova">Nova</a> on Paper servers.</strong></p>

  <p>
    <a href="https://modrinth.com/plugin/terra-waystones">
      <img src="https://img.shields.io/badge/Download%20on-Modrinth-1bd96a?style=for-the-badge&logo=modrinth&logoColor=white" alt="Download on Modrinth" />
    </a>
  </p>

  <p>
    <a href="https://modrinth.com/plugin/terra-waystones">
      <img src="https://img.shields.io/modrinth/dt/terra-waystones?style=flat-square&logo=modrinth&label=downloads&color=1bd96a" alt="Modrinth Downloads" />
    </a>
    <a href="https://modrinth.com/plugin/terra-waystones">
      <img src="https://img.shields.io/modrinth/v/terra-waystones?style=flat-square&logo=modrinth&label=modrinth&color=1bd96a" alt="Modrinth Version" />
    </a>
    <a href="https://github.com/YusufKGD/Terra-Waystone/stargazers">
      <img src="https://img.shields.io/github/stars/YusufKGD/Terra-Waystone?style=flat-square&logo=github" alt="GitHub Stars" />
    </a>
    <a href="LICENSE">
      <img src="https://img.shields.io/github/license/YusufKGD/Terra-Waystone?style=flat-square&logo=github" alt="License: GPL-3.0" />
    </a>
    <img src="https://img.shields.io/badge/Minecraft-26.4.1-brightgreen?style=flat-square" alt="Minecraft 26.4.1" />
    <img src="https://img.shields.io/badge/Nova-0.26.x-blueviolet?style=flat-square" alt="Nova 0.26.x" />
  </p>
</div>

---

## Overview

**Terra Waystone** is a server-side [Nova](https://github.com/xenondevs/Nova) addon for Paper servers that adds multi-block 3D **Waystones** for fast, balanced teleportation — with **no client-side mods required**.

Out of the box, Terra Waystone runs **100% standalone** with just Nova using a built-in **Experience (XP) storage bar** and **Ender Pearls**. If your server also runs official Nova addons, Terra Waystone automatically unlocks extra integrations:
- **`Machines` installed:** Unlocks the **Copper Energy Waystone**, powered by Nova Energy instead of XP.
- **`Simple_Upgrades` installed:** Unlocks the in-menu **Upgrades** panel (`Speed`, `Efficiency`, `Range`, and `Energy` for Energy Waystone).

---

## Features

- **Standalone XP Waystone**
  - Smooth Stone & Lodestone 2-block tall pillar with matching 3D item and WAILA icon.
  - Built-in **Green XP Storage Bar** — **Left Click** to deposit 1 level, **Shift + Left Click** to deposit all XP (deposit-only so Waystones can't be exploited as risk-free XP banks).
  - Distance-based XP cost (`0.1 XP / block` by default, configurable) + configurable interdimensional teleport cost.
- **Optional Copper Energy Waystone** *(auto-enabled when Nova `Machines` is installed)*
  - Distinct **Cut Copper & Chiseled Copper + Lodestone** aesthetic with matching 3D item and WAILA icon.
  - Powered by Nova Energy (`1.0 J / block` by default) via Nova Logistics cables or Machines generators.
  - Seamlessly links with regular XP Waystones — teleport freely between both types.
- **Optional `Simple_Upgrades` Integration** *(auto-enabled when `Simple_Upgrades` is installed)*
  - **Speed:** Reduces teleport countdown (`10s` → down to `0s`).
  - **Efficiency:** Reduces XP / Energy teleport cost (up to `50%` off by default).
  - **Range:** Extends maximum teleport distance (`+1,000` blocks per level by default).
  - **Energy** *(Energy Waystone only)*: Multiplies internal energy storage capacity.
  - Fully customizable via `upgrade_values` in each Waystone's YAML config.
- **Ender Pearl Fuel Slot & Full Automation**
  - Clear translucent **ghost Ender Pearl** hint when empty; accepts **only Ender Pearls**.
  - Native input from vanilla **Hoppers**, **Hopper Minecarts**, and **Droppers** (pointing into either bottom or top block; hoppers below cannot drain pearls out) as well as **Nova Logistics** item cables.
- **Full Persistence on Break**
  - Breaking a Waystone preserves both its **stored XP / Energy** and its **stored Ender Pearls** directly on the dropped item.
- **Personal Waystone Management**
  - Interactive Anvil naming & renaming GUI, confirmation prompts, safe destination search, movement-cancel protection with portal particles/sounds, and per-waystone & per-player registration limits.
- **Multi-Language Support** — Includes English (`en_us`) and Turkish (`tr_tr`) localizations.

---

## Crafting Recipes

### Waystone (XP)
| Left | Center | Right |
| :---: | :---: | :---: |
| Iron Ingot | Smooth Stone Slab | Iron Ingot |
| Nether Quartz | Lodestone | Nether Quartz |
| Iron Ingot | Smooth Stone | Iron Ingot |

### Energy Waystone *(requires Nova `Machines`)*
| Left | Center | Right |
| :---: | :---: | :---: |
| Amethyst Shard | Advanced Machine Frame | Amethyst Shard |
| Copper Ingot | Waystone | Copper Ingot |
| Block of Copper | Block of Redstone | Block of Copper |

---

## Configuration

Standard Nova block configs are generated in `plugins/TerraWaystones/configs/`:
- `waystone.yml` — `max_xp`, `xp_per_block`, `min_xp_cost`, `interdimensional_xp_cost`, `teleport_ender_pearl_cost`, `max_distance`, `max_registrations`, `max_player_waystones`, `cooldown_seconds`, `enable_interdimensional`, and `upgrade_values`.
- `energy_waystone.yml` — `capacity`, `energy_per_block`, `min_energy_cost`, `interdimensional_energy_cost`, `teleport_ender_pearl_cost`, `max_distance`, `max_registrations`, `max_player_waystones`, `cooldown_seconds`, `enable_interdimensional`, and `upgrade_values`.

---

## Requirements

- **Server:** [Paper](https://papermc.io/) `26.4.1`
- **Java:** Java `25`
- **Required:** [Nova](https://modrinth.com/plugin/nova-framework) `0.26.0-alpha.2`+ (`0.26.x`)
- **Optional:** [Simple Upgrades](https://modrinth.com/plugin/nova-simple-upgrades) (`1.13.x`), [Machines](https://modrinth.com/plugin/nova-machines) (`0.12.x`), [Logistics](https://modrinth.com/plugin/nova-logistics) (`0.10.x`)

---

## Download & Installation

> [!IMPORTANT]
> **Pre-built JAR files are NOT uploaded to GitHub Releases.**
> Please download official builds exclusively from [**Modrinth**](https://modrinth.com/plugin/terra-waystones).

1. Install [**Nova**](https://modrinth.com/plugin/nova-framework) on your Paper `26.4.1` server and start it once.
2. Download the latest `TerraWaystones-<version>+Nova-0.26.jar` from [**Modrinth**](https://modrinth.com/plugin/terra-waystones).
3. Place the JAR into your server's `plugins/` folder alongside Nova (plus optional `Simple_Upgrades` / `Machines` / `Logistics`).
4. Restart your server so Nova rebuilds and serves the updated resource pack.

---

## Building from Source

Requires **JDK 25**:

```bash
./gradlew addonJar
```

The compiled addon JAR will be output to `build/libs/TerraWaystones-<version>+Nova-0.26.jar`.

---

## Contributing & Support

Found a bug or have a feature suggestion?

- Open an issue using the [GitHub Issues](https://github.com/YusufKGD/Terra-Waystone/issues) tracker.
- Pull requests for fixes, optimizations, and additional translations are always welcome!

---

## Credits & License

This project is licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE) and [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md).
