Resolve (Minecraft 1.20.1 Forge)
=================================

Standalone single-player mod built around Resolve, a combat-reactive
resource system with personal enhancement, attack enhancement, necromancy,
domains, and an emotion-driven companion (Eidolon).

Current Foundation (Steps 1-2)
------------------------------
- Resolve resource capability with persistent player data across saves and death
- Percentage-based passive, combat, and low-health Resolve regeneration
- Combat-weighted max Resolve growth (100 starting max -> 1000 hard max)
- Hostile-only combat detection (Enemy mobs and mobs targeting the player)
- Vigor personal enhancement (V key): toggleable at >= 35% Resolve (40% after
  low-Resolve shutoff), 1%/s drain counting toward growth, +15% damage reduction,
  and +10% movement speed via capped attribute modifiers
- Bottom-left Resolve HUD bar with [Combat] and [Vigor] indicators
- Keybinds registered under the "Resolve" category
- Operator debug commands:
  - /resolve status
  - /resolve spend <amount>
  - /resolve set <amount>
  - /resolve setmax <amount>

Configuration
-------------
Test values can be tuned without rebuilding in:
  config/resolve-common.toml

Building & Running
------------------
Build mod JAR:
  ./gradlew build

Launch test client:
  ./gradlew runClient
