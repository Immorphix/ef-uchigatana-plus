# 1.0.0

Initial release.

- Adds a strict three-position state machine for `epicfight:uchigatana`: **Sheathed**, **In hand**, **On back**.
- State is synced to the client and drives both item rendering and the Epic Fight animation/living-motion set.
- Attack/skill/item-use draws the blade; 5 seconds of inactivity sheathes it; sprinting while sheathed carries it on the back with hands-free animations.
- Uses stock Epic Fight sheath-draw attacks and Battojutsu behaviour.
- Forces its `epicfight:uchigatana` preset after all weapon preset event listeners, so it cannot be overwritten by Epic Fight Extra.
