# Mi-Sharo Helper — Developer Guide

## Project layout

```
com.misharo
├── MiSharoMod                     # @Mod entry point; wires registries, config, network, client
├── api/                           # public, stable API for other mods
│   └── MiSharoAPI
├── client/                        # client-only rendering & GUI
│   ├── ClientSetup                # renderer / layer / screen registration
│   ├── model/MiSharoModel
│   ├── render/MiSharoRenderer
│   └── screen/MiSharoScreen
├── common/
│   ├── combat/CombatStyle
│   ├── config/MiSharoConfig       # Forge config spec (balance & behaviour)
│   ├── entity/MiSharoEntity       # the companion; stats, NBT, interaction, combat
│   ├── entity/ai/                 # goals: follow, survival, mining, auto-pickup, auto-torch
│   ├── inventory/MiSharoMenu      # container menu backing the GUI
│   ├── item/                      # item classes (core, bell, command tablet, base item, rarity)
│   ├── leveling/                  # LevelCurve, MiSharoTier, MiSharoRank
│   ├── memory/                    # MemoryBank, MemoryPoint, MemoryType
│   ├── personality/Personality
│   ├── stats/                     # SkillType, SkillManager
│   └── tasks/                     # TaskType, TaskCategory, TaskManager
├── network/                       # SimpleChannel + packets (task, combat style, sit)
└── registry/                      # DeferredRegisters: items, entities, sounds, menus, tabs
```

## Core systems

### Entity & data
`MiSharoEntity extends TamableAnimal`. Client-visible values (level, XP, energy, hunger, mood,
loyalty, task, personality, combat style) use `SynchedEntityData`. Everything else — inventory,
skills, memory, task queue, lifetime statistics — is persisted via `addAdditionalSaveData` /
`readAdditionalSaveData`. Vanilla entity persistence handles save-on-unload, dimension change and
server stop automatically.

### AI (five layers)
Goals are prioritised to match Chapter 4:
1. Survival (`MiSharoSurvivalGoal`, `FloatGoal`, sit)
2. Owner protection / combat (`MeleeAttackGoal` + owner-hurt target goals)
3. Current work task (`MiSharoMiningGoal`)
4. Automatic chores (`MiSharoAutoPickupGoal`, `MiSharoAutoTorchGoal`)
5. Natural idle movement (stroll / look)

Targeting is gated by `CombatStyle` and the current task, so a Passive companion won't pick fights.

### Tasks
`TaskType` enumerates 60+ tasks, each with a `TaskCategory` and a base priority used by the decision
logic. `TaskManager` holds the current task plus a re-orderable queue (serialised to NBT).

### Networking
`MiSharoNetwork` registers a `SimpleChannel`. Every client→server packet is re-validated server-side
by `PacketUtil.validate` (entity exists, sender is owner, within range) so players cannot control
another player's companion.

## Adding content

- **A new item:** add a `RegistryObject` in `ModItems`, an item model + texture under
  `assets/misharo/`, and lang entries. Use `MiSharoItem` (with a `MiSharoRarity`) for the base
  behaviour, or subclass it for custom `use` logic.
- **A new task behaviour:** add the enum value to `TaskType` (if not present), then implement a
  `Goal` in `common/entity/ai/` gated on `misharo.getCurrentTask()`, and register it in
  `MiSharoEntity#registerGoals`.
- **A new packet:** create the packet class (encode/decode/handle), then register it in
  `MiSharoNetwork#register`.

## Public API (`com.misharo.api.MiSharoAPI`)

```java
MiSharoEntity companion = MiSharoAPI.findNearestOwned(player, 32.0D);
MiSharoAPI.assignTask(companion, TaskType.MINE_DIAMOND);
MiSharoAPI.grantExperience(companion, 50);
int level = MiSharoAPI.getLevel(companion);
```

The API surface is kept stable across minor versions; internal classes are not.

## Building & running

```bash
./gradlew build        # compile + jar
./gradlew runClient    # dev client
./gradlew runServer    # dev server
```
