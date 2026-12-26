# Prompt: in-game QA for Vehicle Fleet (give this whole file to the testing AI)

You can launch Minecraft 1.20.1 (Forge, GeckoLib 4) with the Vehicle Fleet jar (`cd "Vehicle Fleet" && ./gradlew runClient`, JDK 17) and drive it with screenshots/keys. **Do not edit code or assets.** Test, then report. Quote what you saw; if you did not test something, say "not tested". Use creative mode, a flat world with an ocean next to it, `/give @s vehiclefleet:<id>` (ids: uh60_blackhawk, mi17_hip, mi26_halo, c17_airlifter, opv_cutter, fac_patrol, corvette_stealth, lpd_assault, humvee_m1165, technical_4x4 ...).

For every FAIL give: vehicle id, steps, expected, actual, screenshot name.

## 1. Seats and view
For each vehicle: right-click to mount.
- Rider's body sits on the seat cushion/pilot seat (not sunk into the floor, not floating, not outside the cabin). Check pilot AND at least two other seats (press the seat-switch key to cycle).
- In first person you can **turn your head freely** (mouse) while the vehicle turns; the camera must not be snapped to the vehicle heading. Third person works.
- Shift/dismount puts you on the ground beside the vehicle (ships: on deck), not inside it.

## 2. Helicopters (uh60, mi17, mi26)
- Hold Jump/climb: lifts off smoothly (accelerates over about a second), no sudden jump. Release: **holds altitude** (no slow drift up or down).
- Descend key: sinks smoothly, touches down without bouncing, no fall damage.
- W: nose pitches slightly down, speeds up; release W: the helicopter **drifts a little then stops** (not an instant stop).
- A/D: nose swings smoothly; on the ground turning is slower than in the air. Body banks into turns.
- Leave the pilot seat while hovering (second player or `/ride`): it should descend slowly, not fall or hover forever.
- Fly into a wall and into a low ceiling: it stops, does not clip or oscillate.
- Rotors spin while a pilot is aboard and when airborne.

## 3. Airplane (c17_airlifter)
- On a runway: W accelerates, A/D steers on the ground only when rolling. Jump/climb at low speed does nothing. Above about half max speed, climb makes the nose rise gradually and it lifts off.
- In the air: nose pitches up while climbing, down while descending (**report if the nose moves the opposite way** - the pitch sign was never verified in game; it is the first thing to check). Banks into turns.
- Cut the throttle in the air: speed drops, the "[STALL]" message appears, it sinks gently and nose goes down slightly; throttle up recovers.
- Landing: descend onto the runway gently, it rolls out and stops with S/no throttle, no bounce.
- Walk inside the cargo bay while parked and while taxiing: you stay on the floor.

## 4. Ships and placing blocks on them (opv_cutter, fac_patrol, corvette_stealth, lpd_assault, coaster_freighter)
- Ship floats at its waterline (hull not sunk past the deck, not hovering), steers with A/D, slow ships turn slowly.
- Walk on deck while it sails and turns: you move with it, no sliding off, no jitter.
- Hold a normal block (stone, planks, glass, a slab, a stair) and **right-click the deck**: the block appears in a 1x1x1 grid aligned to the ship, not to the world.
  - Place several, stack them 3 high, place against the side of an existing block.
  - **Sail and turn the ship: the blocks must stay in place on the deck and rotate with it.** Report any block left behind in the water or in the air.
  - You can walk on top of / bump into the placed blocks like solid blocks (step up onto 1 block, stopped by a 2-high wall).
  - Left-click a placed block removes it and, in survival, gives the item back. Placing consumes the item in survival, not in creative.
  - Stairs/slabs placed at different facings show the right facing.
  - Reload the world (save and quit, reopen): the blocks are still on the ship, in the same cells.
  - Join a second client (LAN) and confirm the blocks are visible there.
  - Pick the ship up with shift + hit in survival: placed blocks drop as items.
- Chests/containers (blocks with inventories) are **not** carried: they should still be placed in the world as before. Report what happens.
- Try placing blocks on helicopters, the Humvee roof, and a truck bed: report whether it works or looks wrong.

## 5. Ground vehicles
- Humvee, technical, trucks: accelerate, brake, reverse, steer; wheels turn, front wheels steer; body leans a little.
- Climb a 1-block step and a slope; no stuck-in-ground or flip.

## 6. Output
Table of PASS / FAIL / not tested per section, then the FAIL list with the details above. Also report any crash, log errors (`logs/latest.log` lines containing `vehiclefleet` or `Exception`), and anything that looks visually wrong with the **models** (floating parts, gaps, wrong proportions, textures stretched), with a screenshot from side, front and top of each vehicle.
