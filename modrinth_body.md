# EF Uchigatana Plus

A small **Epic Fight** addon for **Minecraft 1.20.1 (Forge)** that gives the stock `epicfight:uchigatana` a strict, synchronized **three-position state machine**: the sword can be **in the scabbard**, **in the hand**, or **on the back** — never in two places at once. The current position decides both **how the weapon is rendered** and **which animations are played**.

## Why does this addon exist?

In stock Epic Fight the uchigatana technically has two styles (`TWO_HAND` and `SHEATH`), but there is no real state that says *where the sword currently is*:

- The vanilla `RenderKatana` renderer always draws a blade in the main hand and a scabbard in the off hand; the sheathed look is created only by lining both hands up with a sheathing animation.
- There is no separate **"on the back, hands free"** position. The sheathed style uses the same `SHEATH` style for hip/back and special living animations.
- Auto-sheathing is tied to the stock `battojutsu_passive` skill timer. Any action clears it, and addons that replace stock weapon presets or override sheath visuals can desynchronise the visual sheath from the animation — the character can start swinging while the sword still looks sheathed, or show the weapon in the wrong place.
- If another addon replaces the `epicfight:uchigatana` preset (for example Epic Fight Extra's Stance Flow / custom sheath renderer), it takes over the whole stock uchigatana behaviour.

**EF Uchigatana Plus fixes this by making the position itself the source of truth.** One synced state is stored on the server and mirrored to clients; rendering and animations are strictly derived from it. There is no ambiguity and no way for the blade to be drawn and sheathed at the same time.

## The three positions

| State | Visual position | Animation set |
|---|---|---|
| **Sheathed** | Blade inside the scabbard at the hip | `*_uchigatana_sheathing` living/attack animations |
| **In hand** | Blade drawn in the right hand, empty scabbard at the left hip | `*_uchigatana` living animations, `uchigatana_auto1..3` combos |
| **On back** | Sheathed weapon carried on the back, both hands free | Default hands-free Epic Fight living animations |

Only one of these is active at any moment, and only that position is rendered.

## Actions and transitions

- **Attack, weapon skill or item use** → blade is drawn: state becomes **In hand**. Attacks started from **Sheathed** or **On back** still use Epic Fight's sheath-draw combo (`uchigatana_sheath_*`) and Battojutsu draw offset, then continue in the in-hand state.
- **5 seconds without sprinting, actions or using items** → blade returns to the scabbard: state becomes **Sheathed** (at the hip).
- **Sprint while Sheathed** → weapon moves onto the back: state becomes **On back**. This gives the hands-free "run with sword on back" animation. Stopping the sprint returns it to **Sheathed** at the hip.
- **Sprint while In hand** → the sword stays in hand and plays the in-hand run animation; it does not auto-sheathe while sprinting.
- **Re-equipping the uchigatana or rejoining** → starts in **Sheathed**.
- No keybinds, commands or GUI needed — everything is automatic.
- A small HUD indicator next to the hotbar shows the current position (Sheathed / In hand / On back) while holding the uchigatana.
- Changing position adds subtle vanilla particle/sound feedback: a glint and soft blade sound when drawn, a small puff when auto-sheathed, and a slight air puff when moving to the back.

The state is synchronized from server to the owning player and to tracking players, so other players also see the correct position.

## Differences from stock Epic Fight

| | Stock Epic Fight 20.15.5 | EF Uchigatana Plus |
|---|---|---|
| State model | Two weapon styles (`TWO_HAND` / `SHEATH`), no explicit position | One explicit state with three values: `SHEATHED`, `IN_HAND`, `ON_BACK` |
| Sheathing | `battojutsu_passive` timer clears on action | Own passive skill controls the state and 5-second idle timer |
| Hip vs back | No dedicated "on back" style; sheathed motions handle the weapon | **Sheathed** at hip and **On back** are separate states with separate animation sets |
| Rendering | `RenderKatana` always renders both hands; sheathed look depends on animation alignment | Renderer picks the position from the synced state: hands for Sheathed/In hand, chest/back joint for On back |
| Run variants | In-hand run and sheathed run | **In-hand run** (keeps sword in hand) and **hands-free On back run** (weapon on back), both preserved |
| Draw attacks / Battojutsu | Stock sheath combos and Battojutsu offset | Same stock sheath combos, `BATTOJUTSU` innate and stats, with state transition to In hand |
| Preset conflicts | Any addon can replace `epicfight:uchigatana` | Re-applies its preset after all `WeaponCapabilityPresetRegistryEvent` handlers, so addons like Epic Fight Extra cannot take over stock uchigatana |
| Stats / balance | Stock | Fully stock — no damage/stamina/skill values are changed |
| Config | — | None needed; works out of the box |

## Requirements and dependencies

- **Minecraft:** 1.20.1
- **Forge:** 47.4.x (built against 47.4.29; requires `[47.4.0,)`)
- **Epic Fight:** **20.15.5 or newer** in the 1.20.1 Forge line (`epicfight`, mod version range `[20.15.5,)`)
- Must be installed on **both the client and the server** (the state is authoritative on the server, rendering and animations run on the client)
- No other dependencies

## Mod interactions

- **Epic Fight Extra (`epicfightx`)** — tested. Extra replaces stock weapon presets (including `epicfight:uchigatana`) with its own Stance Flow preset. EF Uchigatana Plus uses a Mixin to write its preset after all preset listeners, so the stock uchigatana keeps the three-position system instead of being taken over. Extra's own items, weapons and skills remain untouched. Extra's owned sheath-renderer bug on its own items is outside this addon; if you want to fix that too, Epic Fight Extra Sheath Fix is optional, but set its `uchigatana.fixUchigatana = false` option so it does not replace this addon's renderer for the stock uchigatana.
- **Epic Fight Nightfall (`efn`)** — compatible; Nightfall keeps its own weapon types, weapons and animations. It does not override the stock uchigatana preset.
- **Epic Fight: Resurrection (`cdmoveset`)** — compatible; its own katana moveset and weapons use separate `cdmoveset:*` capabilities. The optional `Corrupt Animation` resource pack is separate from this addon.
- **Epic Fight: Clash Blade (`efclash_blade`)** — compatible; adds its skill/camera without touching uchigatana animation state.
- **Epic ParCool (`epic_x_parcool`)** — recommended ParCool compatibility; it animates parkour actions (vault/climb/hang) with Epic Fight animations and works with the uchigatana state machine. For the cleanest result, turn off ParCool's own vanilla Vault animators in `parcool-client.toml`: `enable_KongVaultAnimator = false` and `enable_SpeedVaultAnimator = false`, so only Epic ParCool's EF vault animation runs.
- **Epic Compat: ParCool (`epiccompat_parcool`)** — **do not use it together with Epic ParCool**. It forces Epic Fight to skip rendering the player model while any ParCool action is active, which makes armor disappear during Vault or hanging on a block. Remove `epiccompat_parcool` if you use `epic_x_parcool`.
- **Epic Fight Smart Items, Sword Soaring, Photon & Epic Fight, Weapon Leveling compat, Skill Tree, Extra Skill Slots** — compatible; they do not override the stock uchigatana capability.
- **Other modded katanas** (Simply Swords, Simply More, Dungeons and Combat, Nightfall, Resurrection, etc.) — this addon only takes over the actual `epicfight:uchigatana` item. Every other item routed to the `epicfight:uchigatana` preset is forwarded to Epic Fight's original preset builder and keeps stock behaviour.
- **Resource packs / model packs** — no textures or models are bundled; the addon uses the installed Epic Fight uchigatana models and your resource pack's look. Custom model data on the uchigatana is copied to the scabbard at render time.
- **Addons that overwrite base Epic Fight skill parameters** — this addon ships its own passive skill and its own skill parameter file; it does not modify base skill costs. If another mod overwrites `data/epicfight/skill_parameters/*`, those global changes remain that mod's responsibility.

## Installation

1. Install Minecraft 1.20.1, Forge 47.4.x and Epic Fight 20.15.5+.
2. Put `ef_uchigatana_plus-1.0.0.jar` into the `mods/` folder of the server and every client.
3. Launch the game and equip the Epic Fight uchigatana (`epicfight:uchigatana`).

## License and source

GPL-3.0-or-later. Source code: https://github.com/Immorphix/ef-uchigatana-plus — the matching source archive is also attached to the release files.
