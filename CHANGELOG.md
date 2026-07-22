# Changelog

All notable changes to Mi-Sharo Helper are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/) and the project uses semantic versioning.

## [0.1.0] - Prototype

Initial playable prototype (Phase 1) plus foundations for Phases 2–3.

### Added
- Forge 1.20.1 (47.3.0) project scaffold, build config and packaging.
- `MiSharoEntity` companion: synched stats (level, XP, energy, hunger, mood, loyalty, task,
  personality, combat style), NBT persistence for inventory/skills/memory/task-queue/statistics.
- Five-layer AI: survival/auto-escape, owner protection & melee combat, mining task, auto-pickup,
  auto-torch, follow-owner, and natural idle movement. Combat-style-aware target selection.
- Mining task for nearby ores and specific ores (iron, coal, gold, diamond, emerald, ancient debris)
  with drops stored in the companion's inventory and mining XP/skill gains.
- Level system (1–100) with XP curve, tiers, ranks and an 8-branch skill tree.
- Task framework: 60+ tasks across 8 categories with a serialisable task queue.
- World memory system (home, bed, death, villages, mines, farms, warehouses, portals, structures).
- Companion GUI: stats panel, task/combat/stay controls and a 27-slot inventory, with server-side
  ownership + range validation on all packets.
- 30+ items: Mi-Sharo/Elite/Ultimate Cores, crystals, consumables, backpacks, tools, control items
  (Command Tablet, Companion Bell, Recall Stone), blueprints, badges and cosmetic gear, plus a
  creative spawn egg and tab.
- Sounds, entity renderer/model, placeholder textures, and English + Arabic translations.
- Forge config for behaviour and balance; public `MiSharoAPI` for add-ons.
- User and developer documentation.

### Notes
- Some later-phase task behaviours (advanced building/blueprints, farming/fishing/cooking execution,
  exploration path-finding) are registered and selectable but still being expanded.
