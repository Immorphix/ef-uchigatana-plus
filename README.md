# EF Uchigatana Plus

A small Epic Fight addon for Minecraft 1.20.1 (Forge) that gives the stock
`epicfight:uchigatana` a strict three-position state machine.

At any moment the uchigatana is in exactly one of three states:

- **Sheathed** — blade in the scabbard carried at the hip;
- **In hand** — blade drawn in the right hand, scabbard stays at the left hip;
- **On back** — sheathed weapon carried on the back with both hands free.

The current state is synchronized between server and client and drives both the
rendering and the animation set.

## Behaviour

- Any action animation (basic attack, weapon skill) or item use draws the blade.
- After 5 seconds without sprinting/actions/using items, the blade returns to the scabbard.
- Sprinting while sheathed moves the weapon to the back (`ON_BACK`) with hands-free
  idle/walk/run animations; stopping returns it to the hip.
- Sprinting with the blade drawn keeps it in hand and does not auto-sheathe.
- Sheathed attacks use Epic Fight's sheath draw attacks and Battojutsu skill offset;
  damage/costs are the stock Epic Fight values.
- Re-equipping the uchigatana or re-joining puts it back in the scabbard state.
- A small HUD indicator next to the hotbar shows the current position while holding the uchigatana.
- Subtle vanilla particles/sound feedback on transitions: glint on draw, puff on auto-sheathe.

## Requirements

- Minecraft 1.20.1
- Forge 47.4.x (built with 47.4.29)
- Epic Fight 20.15.5 or newer (20.15.x line)

Install on **both** client and server.

## Compatibility notes

- Only the `epicfight:uchigatana` preset is overridden. Other modded katanas are
  forwarded to the stock Epic Fight preset.
- Works alongside Epic Fight Extra, Nightfall, Resurrection and other addons.
  A Mixin forces this addon's `epicfight:uchigatana` preset after all
  `WeaponCapabilityPresetRegistryEvent` listeners so Epic Fight Extra cannot
  overwrite it.
- For ParCool use **Epic ParCool** (`epic_x_parcool`). Do **not** install both
  Epic ParCool and `epiccompat_parcool` (Epic Compat: ParCool): the latter
  disables Epic Fight's player/armor renderer during parkour actions, making
  armor disappear while vaulting or hanging on a block. Also disable ParCool's
  vanilla Vault animators (`enable_KongVaultAnimator = false`,
  `enable_SpeedVaultAnimator = false` in `parcool-client.toml`) so Epic
  ParCool's EF vault animation is used.
- Does not modify or include Epic Fight textures or models; it uses Epic Fight's
  own models and item skin at runtime.

## Build

```
gradlew build
```

The production jar is `build/libs/ef_uchigatana_plus-1.0.0.jar`.

## License

GNU General Public License v3.0 or later. See `LICENSE`.
Source code: https://github.com/Immorphix/ef-uchigatana-plus — a source archive is also published with the release.
