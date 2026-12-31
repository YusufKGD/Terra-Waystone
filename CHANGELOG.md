# Changelog

All notable changes to **Terra Waystone** will be documented in this file.

## [1.0.0] - 2027-01-01

### Added
- **Standalone XP Waystone** (`terrawaystones:waystone`) with built-in deposit-only Green XP storage bar, distance-based XP cost, and Ender Pearl fuel slot with translucent ghost Ender Pearl placeholder.
- **Optional Copper Energy Waystone** (`terrawaystones:energy_waystone`) automatically enabled when Nova `Machines` is installed, powered by Nova Energy with distance-based cost (`1.0 J / block` default).
- **Optional `Simple_Upgrades` Integration** automatically adding the Upgrades menu (`Speed`, `Efficiency`, `Range`, and `Energy`) when `Simple_Upgrades` is installed, with zero runtime dependency when absent.
- **Custom 3D Item & WAILA Models** matching both the Smooth Stone Waystone and Copper Energy Waystone multi-block structures.
- **Full Automation Support**: Native Hopper, Hopper Minecart, and Dropper Ender Pearl insertion (`WaystoneHopperMixin`) + Nova Logistics item/energy cable support.
- **Full Item Persistence**: Stored XP / Energy and stored Ender Pearls are preserved inside the dropped Waystone item when broken.
- **Standardized Nova Configs** (`waystone.yml` & `energy_waystone.yml`) with full `upgrade_values` customization.
- **Localizations**: English (`en_us`) and Turkish (`tr_tr`).
- Built for **Paper 26.4.1**, **Java 25**, and **Nova 0.26.x**.
