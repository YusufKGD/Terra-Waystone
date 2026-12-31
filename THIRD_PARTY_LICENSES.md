# Third-Party Licenses & Attributions

This project (**Terra Waystone** for Nova) is licensed under the **GNU General Public License v3.0 (GPL-3.0)**.
See [LICENSE](LICENSE) for the full license text.

---

## 1. Nova Framework (by XenonDevs)

- **Repository:** https://github.com/xenondevs/Nova
- **License:** GNU Lesser General Public License v3.0 (LGPL-3.0)
- **Usage:** Runtime framework / API dependency (not shaded into the addon JAR).

---

## 2. Nova Addons — Simple Upgrades & Machines (by XenonDevs)

- **Repository:** https://github.com/xenondevs/Nova-Addons
- **License:** GNU General Public License v3.0 (GPL-3.0)
- **Usage:** Optional runtime integrations (`Simple_Upgrades` for Waystone speed/efficiency/range/energy upgrades, and `Machines` for the optional Energy Waystone variant and its crafting recipe). Neither addon is shaded into the JAR.

---

## 3. Vanilla Minecraft Textures

- The 3D Waystone and Energy Waystone item/block models reference vanilla Minecraft textures directly by resource location at runtime (`minecraft:block/smooth_stone`, `minecraft:block/smooth_stone_slab_side`, `minecraft:block/lodestone_side`, `minecraft:block/lodestone_top`, `minecraft:block/cut_copper`, `minecraft:block/chiseled_copper`) without redistributing them.
- `src/main/resources/assets/textures/item/ender_pearl_ghost.png` is a desaturated, semi-transparent empty-slot placeholder icon derived from the standard Ender Pearl silhouette to hint at the Ender Pearl fuel slot.
