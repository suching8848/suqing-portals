# SuQing's Portals / 蘇清的传送门

[简体中文](README.md) · [English](README.en.md)

## B42.23.0 · 2026-12-26

[0.1.6-rc.21+guard.5.427c0395](https://steamcommunity.com/sharedfiles/filedetails/?id=3834693880) · [Release checks](publishing/42.23.0-3834693880.json)

Travel Guard now checks for PZO 427c0395-dirty and ZombieBuddy 2.3.4 in single-player. Review and reapprove its JAR. Portal pairing, power use and the save format are unchanged.

Offline checks passed. All 307 files matched the anonymous Steam download. In-game testing is pending.

## Earlier releases and usage notes

## B42.23.0 · 2026-12-23

[0.1.6-rc.21+guard.5.c6429016](https://steamcommunity.com/sharedfiles/filedetails/?id=3834693880) · [Release checks](publishing/42.23.0-3834693880.json)

Travel Guard now checks for PZO c6429016-dirty and ZombieBuddy 2.3.4 in single-player. Review and approve the updated Travel Guard JAR. Portal pairing and power use are unchanged.

Offline checks passed. Every file matched the anonymous Steam download. In-game testing is pending.

## Earlier releases and usage notes

## B42.23.0 · 2026-12-20

[0.1.6-rc.21+guard.5](https://steamcommunity.com/sharedfiles/filedetails/?id=3834693880) · [Release verification](publishing/42.23.0-3834693880.json)

Travel Guard 0.1.0-rc.5 targets PZO b14d4982 and ZombieBuddy 2.3.4. Reapprove the Travel Guard JAR and restart. The base portal and older branches are unchanged.

The optional Viewpoint resource pack remains on the older branch.

Verified the anonymous Steam download file by file. Offline checks passed. In-game testing is pending. Get the complete runtime from the Workshop. [Branch manifest](publishing/branches-42.23.0.json)

## Earlier releases and usage notes

## B42.23.0 · 2026-12-15

[3834693880 · 0.1.6-rc.21+b42.23.0](https://steamcommunity.com/sharedfiles/filedetails/?id=3834693880) · [SHA-256](publishing/42.23.0-3834693880.json)

Adds a 42.23.0 branch with the existing Mod IDs and keeps previous builds. Travel protection requires ZombieBuddy 2.3.4, PZO 25212dd7 and fresh JAR approval. Viewpoint resources are deferred.Version selection, Lua and configuration were checked offline. In-game checks are pending.

The [branch manifest](publishing/branches-42.23.0.json) lists Workshop file hashes. Install the complete release from the original Workshop page linked above. Some assets and compiled files are distributed in the Workshop package only.

---

## 0.1.6-rc.19 · 2026-11-30

Public release 0.1.6-rc.19. All 167 downloaded files matched the release package. [Steam Workshop](https://steamcommunity.com/sharedfiles/filedetails/?id=3834693880) · [Verification](publishing/verification-20261130.json)

Adds LiveWire 2.3.2 power checks and outage settlement, and recovers locks left by interrupted trips. Offline checks cover Build 42.22.2 single-player. The new interactions await in-game confirmation.

Supports LiveWire 2.2.0. Standalone LiveWire charging reserves one normal simulation step of demand from wired third-party appliances.

Version **0.1.6-rc.19** targets **B42.22.2 single-player**. The mod ID is `SuQingPortals`. It uses pure Lua, with optional Viewpoint visuals.

Supports Live Wire 2.1.8 and retains the charging settlement fix for mixed ISA grids. Charging rounds down to a native battery increment and debits the charge actually stored. Improves destination checks, return protection and recovery on reload.

The candidate uses the LiveWire 2.0.0, 2.0.1, 2.0.2, 2.0.3, 2.1.0 through 2.1.6, 2.1.8, 2.2.0–2.2.1 and 2.3.0–2.3.2 coverage, equipment circuit, and inverter idle-power interfaces. It retains the portal entity, four original slots and schema3 save format. The user accepted **0.1.5** in the B42.21 single-player isolated setup on November 8, 2026. Single-player autosaves confirmed mixed-grid charging on rc.11. Offline storage and mixed-grid settlement checks passed on rc.13. In-game validation is pending. See the [power compatibility notes](docs/供电兼容说明.md) for scope and energy rules.

Workshop updates use the existing item `3834693880`. [Steam Workshop](https://steamcommunity.com/sharedfiles/filedetails/?id=3834693880) · [Current publication record](publishing/workshop-item.json) · [GitHub source](https://github.com/suching8848/suqing-portals)

This release requires the bundled [Travel Guard](docs/optional-companions.md) in the Mods menu. Enabling Portals also enables Travel Guard and its ZombieBuddy dependency. Travel Guard requires JAR approval and supports the verified B42.22.2, PZ Optimization and ZombieBuddy 2.3.4 single-player setup. This version cannot be enabled on B42.21. The Viewpoint models remain optional.

## Building and travel

Build two fixed gates, right-click either to open management, name them and choose the other gate to form a two-way pair. Each gate has four independent vanilla car-battery slots accepting `Base.CarBattery1/2/3`. Install, retrieve and recharge the same original batteries.

Each gate consumes 8 small metal sheets, 4 metal pipes, 8 electrical wires, 16 scrap electronics, 1 high-end camera and 1 handheld walkie-talkie. Requires Electrical 4 and Welding 3. All six vanilla handheld walkie-talkies, including the makeshift model, are accepted; ordinary radios and large HAM stations are not substitutes. An unbroken screwdriver, welding torch and welding mask are retained tools. No additional torch fuel or welding rods are consumed in this version. Install car batteries after building. Native construction handles requirements, consumption and cancellation; existing gates are not charged the new recipe again.

A trip spends energy **entirely from departure batteries**, adjustable in sandbox from 0.5 to 4 full-car-battery equivalents, default 2. Four full batteries fund 8/2/1 departures at costs of 0.5/2/4. **Arrival needs neither batteries nor local electricity**; returning requires enough energy at that gate. Travel does not consume the battery items themselves.

Resizable management uses four compact slots in a 2×2 layout. It shows battery names, condition, charge, pairing, available trips, power sources and charging status. Normal screens aim to fit all information; small windows or large fonts retain necessary scrolling, with transfer fixed in the footer. The supply-giver menu, grant code and sandbox test-tools option have been removed. Obtain materials and skills through normal play.

Four directions and sixteen occupancy masks produce 64 standard 128×256 sprites with matching Viewpoint models. Only the installed battery bays are shown. The selected C artwork, “Rainy Homecoming”, and the existing icon are retained.

## Charging and energy settlement

Two sandbox settings are provided: trip energy 0.5–4, default 2; total gate charging rate 0.05–4 full-battery equivalents per game hour, default 0.5. This is the **whole gate's total rate**, not a full rate per slot. At the default rate and with sufficient supply, four empty batteries take eight game hours to fill; replacing the default trip's two equivalents takes four hours.

Charging requires a loaded gate, a verified local provider and a healthy battery with room for charge. Indoor grid supply takes priority; otherwise one covering source pays. Empty slots, full/damaged batteries, transfer locks, unloading or lost power create no portal charging debit. Offline or unloaded time earns no catch-up charge.

- **Fuel generators:** independently debit fuel for energy actually and successfully stored, at `0.3 L × GeneratorFuelConsumption` per full-battery equivalent. A 0.5 charging rate and native default multiplier 0.1 add **0.015 L per game hour**, excluding ordinary generator and other-appliance consumption. Available fuel limits the charging step.
- **Optional Immersive Solar Arrays 1.2.15 or 1.2.16.** Workshop `3781944805`, Mod ID `ISA`. Charging debits one selected bank's real original-battery storage. Its solar supply proxy is not treated as a fuel generator. Ordinary generator support does not require ISA. Both versions have been reviewed. Unknown versions, unverifiable interfaces and `ISA-Fix` combinations are rejected by the bridge; a local electricity flag cannot create free charge. The separate `Immersive Solar Arrays [BETA]-Fix / 3592668881` package is outside support.
- **Optional LiveWire 1.7.2, 2.0.0, 2.0.1, 2.0.2, 2.0.3, 2.1.0 through 2.1.6, 2.1.8, 2.2.0–2.2.1 and 2.3.0–2.3.2.** With `batman_LiveWire` from Workshop item `3821807453` enabled, a gate can draw stored energy from loaded battery cabinets on a network whose inverter is supplying power. Indoor mains, independent generators and supported ISA sources take priority. The gate's appliance circuit must be enabled. Networks with a linked LiveWire backup generator or without usable cabinet storage are ineligible. See the power compatibility notes for rates and the scope of Extended breaker boards.
- **Panels and estimates:** the generator-panel wrapper shows additional portal demand and a combined total. The portal is not registered as a Java-native appliance. Native total load and ISA `updateDrain` remain intact to avoid double billing. BGI and other estimates based solely on native total load may overestimate remaining time because they do not include this independent debit. Actual fuel/storage changes take precedence.

See [power compatibility notes](docs/供电兼容说明.md) for exact settlement rules.

## Persistence, removal and limits

Supports characters and carried items within one world. **Vehicles, trailers and multiplayer are not supported.** Original batteries remain in native gate storage, preserving identity, condition, charge, name and custom data. Dedicated four-slot controls isolate the regular container rail, drag/drop and nearby crafting routes; third-party code that directly scans world items lies outside those native UI guards.

Demolition unpairs a gate and releases its original batteries. Ordinary furniture pickup is unsupported. Retrieve batteries and unpair before disabling the mod. Schema3 is unchanged. Version 0.1.0 gates may adopt their native storage in place; invalid data or an unresolved trip blocks migration while preserving storage. Any separate world containing batteries installed by the 0.1.1 Java build must first return them under the corresponding old build. The pure-Lua release does not decode, erase or recreate opaque Java item records.

Travel validates the destination identity and exit before completion. Failure returns the character and refunds through the original-battery receipt. An unloaded source or externally moved originals retain a recovery record; retry the recovery context action. No replacement battery is fabricated. World data, character files and chunks are not one cross-file atomic transaction, so extreme power loss or corrupt saves retain consistency limits. Keep logs instead of clearing world data after an abnormal result.

## Development and repeat checks

- See the [user test steps](docs/用户测试步骤.md) for isolated outage and single-player regression procedures.
- `tools/validate_release.py` runs standalone Kahlua, native API/resource checks, energy settlement and ISA interoperability without starting a game world.
- `mods/SuQingPortals` contains runtime files. `art/` retains reference provenance, prompts, masters and reproducible model resources.
- `publishing/Release_0.1.5` contains the B42.21 Workshop build’s acceptance and publication materials. The previous records are in `publishing/Release_0.1.4`.

The user performs all gameplay operation. Existing isolated entries and outage templates remain available for repeat checks; actual paths/lists belong to their deployment/template receipts. Historical notes do not establish personal enablement. Complete this round's full save and relevant configuration backup before personal deployment; recovery follows that verified backup receipt.
