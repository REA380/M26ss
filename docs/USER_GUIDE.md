# Mi-Sharo Helper — User Guide

Mi-Sharo is your personal Artificial Spirit. This guide covers everything a player needs.

## 1. Summoning & ownership

- Right-click the ground with a **Mi-Sharo Core** to summon your companion. It binds to you
  permanently — ownership cannot be transferred once activated.
- **Elite Core** and **Ultimate Core** summon a companion that already starts at a higher level.
- Each player has exactly one active Mi-Sharo. If yours dies, its inventory drops at the death spot;
  a **Revival Crystal** lets you bring it back.

## 2. Controlling Mi-Sharo

The mod is designed around **clicks, sneaking, items and GUIs — not chat commands.**

| Action | Result |
| --- | --- |
| Right-click Mi-Sharo | Open the control GUI |
| Sneak + right-click | Toggle **Stay / Follow** |
| Right-click with a **Treat** | Feed it (mood, loyalty, energy up) |
| Right-click with an **Upgrade Kit** | Grant one level |
| **Command Tablet** (right-click, held) | Open the GUI of your nearest Mi-Sharo remotely |
| **Companion Bell / Recall Stone** (right-click, held) | Teleport your Mi-Sharo to you |

On servers, only the owner can command or open the GUI (configurable).

## 3. The GUI

- **Stats panel:** level, tier, XP progress, health, energy, hunger, mood and loyalty.
- **Task button:** cycles through the common tasks (Follow, Stay, Guard, Mine Nearby, Mine Iron,
  Mine Diamond, Hunt Monsters, Defend Owner, Auto Pickup).
- **Combat button:** cycles the combat style — Defensive → Balanced → Aggressive → Passive.
- **Stay button:** toggles ordered-to-stay.
- **Inventory:** Mi-Sharo's 27-slot backpack. Shift-click to move items in/out.

## 4. Stats

- **Health** — scales with level.
- **Energy** — spent while working, recovered while idle or resting. At 0 energy it stops working.
- **Hunger** — slowly drains; feed Treats (or enable auto-eat) to keep it up. Starvation lowers mood
  and health.
- **Mood & Loyalty** — raised by feeding, leveling and spending time with you.

## 5. Levels, tiers & skills

- Levels run **1 → 100** on a rising XP curve. Mi-Sharo earns XP by mining, fighting, building, etc.
- Tiers: Novice, Helper, Worker, Professional, Elite, Guardian, Master, Legend, Ancient, Mi-Sharo Prime.
- Every level grants a **skill point** you can invest in one of eight skills: Mining, Building,
  Farming, Combat, Cooking, Fishing, Exploration, Management. Higher skills mean faster, better work.

## 6. Tasks

Over 60 tasks are available across eight categories. The prototype fully implements Follow, Stay,
mining tasks (nearby / iron / coal / gold / diamond / emerald / ancient debris), combat (defend
owner, guard, hunt monsters), auto-pickup, auto-torch and auto-escape. The remaining tasks are
registered and selectable; their behaviours are being expanded across releases.

## 7. Safety & performance

- Mi-Sharo never damages its owner, and the owner cannot damage it.
- It respects the `allowBlockBreaking` / `allowBlockPlacing` config toggles.
- Work is throttled and stat updates are staggered to keep performance impact low.

## 8. Configuration

Edit `config/misharo-common.toml` to tune follow distances, block breaking/placing, auto-torch,
auto-eat, hunger/energy drain rates, combat damage multiplier, max level, escape threshold and
owner-only commands.
