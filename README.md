<div align="center">
  <img src="icon.png" alt="Terra Waystone Logo" width="128" height="128" />
  <h1>Terra Waystone — Nova Addon</h1>
  <p><strong>Standalone XP &amp; optional Copper Energy Waystones for <a href="https://github.com/xenondevs/Nova">Nova</a> on Paper servers.</strong></p>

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

**Terra Waystone** is a server-side [Nova](https://github.com/xenondevs/Nova) addon for Paper servers that adds multi-block **3D Waystones** for balanced, immersive teleportation — with **zero client-side mods required**.

It works **100% standalone** with just Nova using a built-in **deposit-only Experience (XP) storage bar** and **Ender Pearls**. If your server also runs official Nova addons, Terra Waystone automatically detects them and unlocks extra content with zero configuration:
- **With [Nova Machines](https://modrinth.com/plugin/nova-machines):** Automatically unlocks the **Copper Energy Waystone**, powered by Nova Energy instead of XP.
- **With [Nova Simple Upgrades](https://modrinth.com/plugin/nova-simple-upgrades):** Automatically unlocks the in-menu **Upgrades** panel (`Speed`, `Efficiency`, `Range`, and `Energy`).
- **With [Nova Logistics](https://modrinth.com/plugin/nova-logistics):** Supports item & energy cables on all 4 horizontal sides and the bottom face via Nova's Side Config menu.

---

## Two Waystone Types

| Feature | Waystone (XP) | Energy Waystone *(requires `Machines`)* |
| :--- | :--- | :--- |
| **Design** | Smooth Stone + Lodestone 3D pillar | Cut Copper & Chiseled Copper + Lodestone 3D pillar |
| **Power Source** | Stored Experience (Green XP Bar — deposit only) | Nova Energy (Red Energy Bar — cables & generators) |
| **Default Capacity** | `2,000 XP` | `10,000 J` *(up to `100,000 J` with Energy Upgrades)* |
| **Distance Cost** | `0.1 XP / block` *(min `5 XP`)* | `1.0 J / block` *(min `1 J`)* |
| **Interdimensional Cost** | `150 XP` | `2,000 J` |
| **Fuel Cost** | `1` Ender Pearl per teleport | `1` Ender Pearl per teleport |
| **Required Pickaxe** | Wood+ (`hardness: 3.0`, Stone sounds) | Stone+ (`hardness: 3.0`, Copper sounds) |
| **Optional Upgrades** | `Speed`, `Efficiency`, `Range` | `Speed`, `Efficiency`, `Range`, `Energy` |

Both Waystone types share the same teleport network — you can freely teleport from an XP Waystone to an Energy Waystone and vice versa.

---

## Features

### Waystone Menu, XP Bar & Registration
- **Deposit-Only Green XP Bar** *(XP Waystone)* — **Left Click** deposits 1 level, **Shift + Left Click** deposits all XP up to capacity. Withdrawals are disabled so Waystones cannot be abused as risk-free XP banks.
- **First-Time Save & Anvil Naming** — Right-clicking an unregistered Waystone opens a confirmation menu (`Yes` / `No`) followed by a custom **Anvil Naming GUI**.
- **Saved Locations Manager** — Browse all saved Waystones with world name, exact `X / Y / Z` coordinates, and live distance/world warnings:
  - **Left Click:** Select destination.
  - **Right Click:** Rename via Anvil GUI.
  - **Shift + Left Click → Shift + Right Click:** Two-step delete confirmation to prevent accidental removals.
- **Live Cost Preview** — Hovering the **Teleport (`Ender Eye`)** button shows the exact XP or Energy + Ender Pearl cost for the selected destination before you teleport.

### Teleportation & Safety
- **Animated Countdown** — Configurable teleport delay (`10s` default, reducible down to `0s` with Speed upgrades) with Darkness effect, Enderman teleport sounds, and Portal particles.
- **Movement-Cancel Protection** — Moving during the countdown safely cancels the teleport without consuming XP, Energy, or Ender Pearls.
- **Safe Landing Finder** — Scans around the destination Waystone for a safe 2-block-tall air pocket on solid ground so players never suffocate or get stuck inside the Waystone.
- **Interdimensional Travel** — Teleport across Overworld, Nether, and End with its own configurable cost (or disable interdimensional travel per Waystone type).
- **Concurrency & Cleanup** — Locks the Waystone while a teleport is channeling, cancels cleanly if a player disconnects/dies or the Waystone breaks, and removes destroyed Waystones from online players' saved lists.

### Ender Pearl Slot, Automation & Persistence
- **Ghost Ender Pearl Hint** — Empty fuel slot displays a subtle translucent Ender Pearl silhouette and strictly accepts **only Ender Pearls**.
- **Full Vanilla & Nova Automation** — Vanilla **Hoppers**, **Hopper Minecarts**, and **Droppers** pointing into **either the bottom or top block** feed Ender Pearls directly into the slot (hoppers underneath cannot extract pearls). **Nova Logistics** cables work on all 4 horizontal sides + bottom via the built-in **Side Config** button, while adjacent vanilla containers are isolated from Nova's local item network.
- **Full Persistence on Break** — Breaking either half of a Waystone preserves **both stored XP / Energy and stored Ender Pearls** directly inside the dropped Waystone item (nothing spills on the ground).
- **Custom 3D Models & WAILA** — Accurate 3D item, hand, and Nova WAILA icons for both halves of both Waystone types, plus protection checks on placement and Creative middle-click pick-block on both halves.
- **Multi-Language Support** — Ships with English (`en_us`) and Turkish (`tr_tr`) localizations.

---

## Optional `Simple_Upgrades` Support

When [**Simple Upgrades**](https://modrinth.com/plugin/nova-simple-upgrades) is installed, an **Upgrades** button automatically appears in the Waystone GUI (hidden with zero classloading dependency when absent):

| Upgrade | Effect (Default Curve, Levels 1–10) | Applies To |
| :--- | :--- | :--- |
| **Speed** | Reduces teleport countdown by `1s` per level (`10s → 0s`) | Both Waystones |
| **Efficiency** | Reduces XP / Energy cost by `5%` per level (`up to -50%`) | Both Waystones |
| **Range** | Increases max teleport distance by `+1,000` blocks per level (`5,000 → 15,000`) | Both Waystones |
| **Energy** | Multiplies energy capacity (`1.0× → 10.0×`, up to `100,000 J`) | Energy Waystone |

All upgrade curves are customizable via `upgrade_values` in each Waystone's config file.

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

### `waystone.yml`
```yaml
max_xp: 2000
xp_per_block: 0.1
min_xp_cost: 5
interdimensional_xp_cost: 150
teleport_ender_pearl_cost: 1
max_distance: 5000
max_registrations: 10
max_player_waystones: 28
cooldown_seconds: 10
enable_interdimensional: true

upgrade_values:
  speed: [ 0.0, 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0 ]
  efficiency: [ 0.0, 0.05, 0.10, 0.15, 0.20, 0.25, 0.30, 0.35, 0.40, 0.45, 0.50 ]
  range: [ 0, 1000, 2000, 3000, 4000, 5000, 6000, 7000, 8000, 9000, 10000 ]
```

### `energy_waystone.yml`
```yaml
capacity: 10000
energy_per_block: 1.0
min_energy_cost: 1
interdimensional_energy_cost: 2000
teleport_ender_pearl_cost: 1
max_distance: 5000
max_registrations: 10
max_player_waystones: 28
cooldown_seconds: 10
enable_interdimensional: true

upgrade_values:
  speed: [ 0.0, 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0 ]
  efficiency: [ 0.0, 0.05, 0.10, 0.15, 0.20, 0.25, 0.30, 0.35, 0.40, 0.45, 0.50 ]
  energy: [ 1.0, 1.9, 2.8, 3.7, 4.6, 5.5, 6.4, 7.3, 8.2, 9.1, 10.0 ]
  range: [ 0, 1000, 2000, 3000, 4000, 5000, 6000, 7000, 8000, 9000, 10000 ]
```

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
3. Place the JAR into your server's `plugins/` folder alongside Nova (plus optional `Simple_Upgrades`, `Machines`, and `Logistics`).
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
