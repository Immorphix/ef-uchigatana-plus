# 1.1.1

- Removed the HUD position indicator: the current sword position is already obvious from the visible model and animations, so no extra UI is needed.

# 1.1.0

- Visual polish: draw/unsheathe glint particles and subtle sword sound on changing position; soft puff on auto-sheathe.
- Added a small HUD indicator next to the hotbar showing the current position: Sheathed / In hand / On back.
- Localized state names (English / Russian).

# 1.0.1

- Fixed weapon state being forced to `IN_HAND` by every `MainFrameAnimation` action. Now only real `AttackAnimation`s (basic attacks, sheath draw, Battojutsu) draw the blade.
- Fixes parkour actions (Epic ParCool vault/climb/hang animations) resetting the player model animation mid-action and breaking armor rendering. Non-attack action animations no longer touch the uchigatana state or rebuild living motions.

# 1.0.0

Initial release.

- Adds a strict three-position state machine for `epicfight:uchigatana`: **Sheathed**, **In hand**, **On back**.
- State is synced to the client and drives both item rendering and the Epic Fight animation/living-motion set.
- Attack/skill/item-use draws the blade; 5 seconds of inactivity sheathes it; sprinting while sheathed carries it on the back with hands-free animations.
- Uses stock Epic Fight sheath-draw attacks and Battojutsu behaviour.
- Forces its `epicfight:uchigatana` preset after all weapon preset event listeners, so it cannot be overwritten by Epic Fight Extra.
