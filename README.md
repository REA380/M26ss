# Mi-Sharo Helper

**Mi-Sharo Helper** is a Minecraft Forge mod that adds a living, intelligent companion — an
*Artificial Spirit* bound permanently to each player. Mi-Sharo is not a traditional NPC or a
command-only helper: it has its own stats, levels, skills, personality, combat style, memory,
inventory and a queue of tasks. It follows you, protects you, mines, fights, lights up caves,
collects drops and grows stronger the more it does.

- **Minecraft:** 1.20.1
- **Forge:** 47.3.0
- **Java:** 17
- **Mod ID:** `misharo`
- **License:** MIT

## Highlights

- **One companion per player**, bound by UUID and persisted through NBT (survives relog, dimension
  changes, server restarts).
- **Five-layer AI** (Chapter 4): Survival → Owner Protection → Current Task → Automatic Chores →
  Natural Movement.
- **60+ tasks** across 8 categories (movement, mining, farming, building, combat, management,
  exploration, automatic).
- **Levels 1–100** with tiers (Novice → Mi-Sharo Prime), ranks, an 8-branch skill tree and XP curve.
- **Control by clicking, sneaking and items/GUI — never chat commands.** Only the owner may command
  or open the GUI (configurable, recommended for servers).
- **30+ items** including the summoning Cores, crystals, backpacks, badges, blueprints and cosmetics.
- **Server-safe networking** with ownership + range validation on every packet.
- **Config-driven balance** (`config/misharo-common.toml`) and a small **public API** for add-ons.

## Building

```bash
./gradlew build
```

The mod jar is produced at `build/libs/misharo-<version>.jar`. Copy it into your `mods/` folder.

To launch a development client / server:

```bash
./gradlew runClient
./gradlew runServer
```

## Quick start (in game)

1. Craft or obtain a **Mi-Sharo Core** (creative tab *Mi-Sharo Helper*).
2. **Right-click the ground** with it to summon your Mi-Sharo — it is now bound to you.
3. **Right-click** Mi-Sharo to open its GUI (stats, tasks, combat style, inventory).
4. **Sneak + right-click** to toggle *Stay / Follow*.
5. Feed a **Treat** to raise mood & loyalty; use an **Upgrade Kit** to grant a level.
6. Use the **Command Tablet** to open the GUI from a distance, or the **Companion Bell / Recall
   Stone** to teleport it back to you.

See [`docs/USER_GUIDE.md`](docs/USER_GUIDE.md) for the full player guide and
[`docs/DEVELOPER_GUIDE.md`](docs/DEVELOPER_GUIDE.md) for the architecture and extension API.
