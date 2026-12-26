# Prompt v2: strict in-game QA + icon pass for Vehicle Fleet (give this whole file to the testing AI)

Minecraft 1.20.1 Forge, GeckoLib 4.4.4, mod `vehiclefleet`. Run with JDK 17: `cd "Vehicle Fleet" && JAVA_HOME=<temurin17> sh gradlew runClient`. Creative flat world next to an ocean. `/give @s vehiclefleet:<id>` (ids in `src/main/resources/data/vehiclefleet/vehicles.json`).

## Ground rules (the last report broke these)
1. **A PASS needs evidence from the running game**: a screenshot name, or a number you read in game (coordinates, `/data get entity`, the autotest log). Reading the Java and saying "the code does X" is NOT a pass. Mark those "code-read only" and treat them as untested.
2. Do not edit Java, `vehicles.json`, scripts or models. **Exception: Part 8 (icons)**, where you may run the icon tool and replace icon PNGs.
3. For every FAIL: vehicle id, exact steps, expected, actual, screenshot. Do not suggest fixes unless asked; do not stop at the first FAIL, finish every part.
4. If the game cannot do a step (key not bound, no way to measure), say "could not test: <why>". Never guess.
5. Take screenshots from **side, front, top and an angled view** whenever a part says "inspect".
6. Finish with the table in Part 9 filled in for every row.

## Part 1. Seat position (the main complaint: pilot position looked wrong)
For **uh60_blackhawk, mi17_hip, mi26_halo, c17_airlifter, humvee_m1165, technical_4x4, ural_6x6, opv_cutter** (and every other vehicle if time allows), for **every seat** (cycle with the seat key):
- Third-person screenshot from the side with the rider seated, and a first-person screenshot.
- Check: feet do not sink into the floor, hips are on the cushion (not floating more than half a block above it), head does not poke through the roof or windscreen, rider faces forward, rider is inside the cabin/cockpit not outside the hull.
- Record the rider's Y minus the vehicle's Y (`/data get entity @s Pos` and the vehicle's `Pos`) next to the seat height in `vehicles.json`; the rider feet should sit about 0.35 block below the listed seat Y.
- UH-60 specifically: pilot is the **right** seat (-X, the player's right when looking forward), copilot left; four passenger seats on the rear bench; the cyclic and instrument panel are in front of the pilot, not beside or behind.
- Shift to dismount: the player must end up on the ground/deck outside the hull, not stuck inside or falling through.
- Look around with the mouse in first person while the vehicle sits still, and again while it turns: the view must stay free.

## Part 2. Helicopters: uh60_blackhawk, mi17_hip, mi26_halo
Measure with `/data` or F3, report numbers:
- Hold climb on the ground: time from lift-off to 10 blocks up. It must accelerate smoothly (no instant jump). Release: altitude must stay constant for 10 s (report drift in blocks).
- Descend key from 20 blocks: touchdown with no bounce and no damage.
- W: pitch nose DOWN (visible), speed ramps up; release: it coasts for about a second then stops (not instant). S gives slow reverse.
- A and D: report which way the nose turns (A = left) and which way the body **banks** (it must lean into the turn: turning left, the left side goes down). Report if banking is reversed.
- On the ground, A/D turn slower than in the air.
- Fly into a wall, then into a low ceiling (build one): it stops cleanly, no jitter, no clipping through.
- Leave the pilot seat while hovering (second client, `/ride`, or dismount): it must descend slowly and land, not fall, not hover forever.
- Rotors spin only when a pilot is aboard or it is airborne; tail rotor spins; wheels spin when rolling on the ground.
- Slung load: hook an Exoframe if the Obsolete mod is installed, report what happens; if not installed say "not testable".

## Part 3. Airplane: c17_airlifter
- Taxi: W accelerates, A/D steer only while rolling.
- Report the speed at which climb starts working; below about half max speed climb must do nothing.
- Takeoff: nose must rise gradually. **Report the pitch direction explicitly**: climbing = nose up, descending = nose down. A previous version had it reversed; this was supposedly fixed.
- Banking in turns must lean into the turn.
- Cut throttle in flight: speed drops, "[STALL]" message, sinks, nose drops slightly; throttle up recovers.
- Landing and rollout without bounce; walking in the cargo bay while parked and while taxiing.

## Part 4. Ships and blocks on ships: opv_cutter, fac_patrol, corvette_stealth, lpd_assault, coaster_freighter, transport_sub
- Ship floats at its waterline, steers, banks outward in a turn (leans away from the turn like a boat), bow rises a little at speed.
- Walk on deck while it sails and turns; no sliding, no jitter, no falling through at stairs and hatches (go below deck on every ship that has interiors).
- **Blocks:** hold stone, planks, glass, an oak slab, an oak stair, a torch, a flower, leaves, a chest, a furnace.
  - Right-click the deck, the side of a placed block, the top of a placed block: block appears in the ship's 1x1x1 grid.
  - Build a 3x3x3 block and a 1-wide wall 2 high. Walk into the wall (must stop), onto a 1-high block (must step up), under a 2-high arch.
  - Sail in a circle: nothing may stay behind in the world. Take screenshots before and after.
  - Left-click removes a placed block; survival returns the item; creative does not consume items; survival placement consumes one.
  - Stairs/slabs/furnace facing matches where you looked, also after the ship has turned.
  - Torch and flower: report whether you can walk through them (no collision expected).
  - Chest and furnace: expected to be placed as normal world blocks (not carried). Report exactly what happens and where it ends up.
  - Place about 500 blocks (`/fill` is not available for this, use a loop of clicks or note the limit) and report the cap behaviour (limit is 768).
  - Save and quit, reload: blocks still there and in the same cells. Also open to LAN with a second client: blocks visible.
  - Hit the ship with shift in survival: ship drops as item and the placed blocks drop as items.
  - Try placing blocks on a helicopter, the Humvee roof, a truck bed: say whether they appear in sensible places.
- Sound check: placing and breaking make the block's own sound.

## Part 5. Ground vehicles: technical_4x4, humvee_m1165, ural_6x6, recovery_6x6
Accelerate, brake, reverse, steer (front wheels visibly steer, wheels spin), body leans **away** from the turn slightly, climb a 1-block step and a slope, no sinking or flipping, horn key.

## Part 6. Models: inspect every vehicle (side, front, top, angled)
For each id: list anything wrong: floating or detached parts, gaps, parts poking through the hull, flat or stretched textures, missing windows/doors/rotors/wheels, wrong proportions compared with the real vehicle, z-fighting (flicker) patches.
- **uh60_blackhawk (newly rebuilt, review hardest):** compare with a real UH-60. Check: sloped nose with pitot tube, raked windscreen, cockpit doors with windows, sliding cabin doors on rails, raised engine deck with two intakes and exhausts, tall rotor mast with 4 blades, canted tail pylon with left-side tail rotor, low stabilator, tail wheel, two main wheels, stub wings with tanks. Look into the cockpit and cabin: seats, panel, floor. Note what looks least like a Black Hawk and why.
- Check the other helicopters (mi17, mi26) next to the Black Hawk for scale: Black Hawk should be clearly smaller than Mi-17, which is smaller than Mi-26.
- Check every livery with the camo spray (all 7 variants) on the Black Hawk and one ship: texture UVs must not break.
- Check lamps at night with the lights key: glow appears on lamp panels only.

## Part 7. Technical checks
- `logs/latest.log`: list every WARN/ERROR line mentioning `vehiclefleet`, `geckolib`, a missing texture/model/animation, or any Exception. Quote them.
- Run the existing autotest if present (`FleetAutoTest` / `FleetVehicleTest`) and paste its CHECK lines.
- Report FPS (F3) with 5 ships and 3 helicopters in view.

## Part 8. Icons: each vehicle's item icon must be recognisable as that vehicle
Open the creative tab and the inventory with every vehicle item; screenshot the whole grid zoomed in, and also the hotbar at normal size.
- For each icon say whether you can tell what the vehicle is at normal GUI size, and whether any two icons look alike. Icons are 64x64 PNGs in `src/main/resources/assets/vehiclefleet/textures/item/<id>.png`.
- **If an icon is unclear, generic, a plain colour block, shows an outdated model (the UH-60 icon was rendered from the old Mi-17-based model), or looks like another vehicle: fix it yourself.** The renderer is `tools/generate_vehicle_icons.py` (it renders each model isometrically). Steps:
  1. Copy the script to your scratch folder; change `out_dir` (it contains a Windows path) to the textures/item folder above, and run it with Python 3 from `Vehicle Fleet/scripts` on the path (needs `Pillow`).
  2. Look at every result. For vehicles where the default angle hides what makes them unique (rotors seen edge-on, ships seen too small, long aircraft cut off), adjust yaw/pitch/zoom per vehicle and re-render; helicopters should show the rotor disc and tail, ships the bow and superstructure, trucks the cab and bed, the airlifter its wings and T-tail.
  3. Keep icons crisp: nearest-neighbour only, transparent background, subject fills 85-95% of the frame, consistent light direction, a 1px dark outline so they read on both light and dark GUI slots.
  4. Do not touch icons for vehicles that are not in `vehicles.json` (ah1z_viper, ah64_apache, ah6_littlebird, comanche, ec665_tiger, mi28_havoc, uh1y_venom come from another export): inspect them and report, replace only if clearly broken.
  5. Run the game again and re-check. Report before/after screenshots.
- Do not change the model JSON, only PNGs.

## Part 9. Report format
1. Table, one row per check: Part, vehicle, check, PASS / FAIL / could not test / code-read only, evidence (screenshot file or measured number).
2. Numbered FAIL list with the details from rule 3.
3. Measured numbers for Part 2 and 3 (lift-off time, drift, coasting time, takeoff speed).
4. Part 8: list of icons you regenerated and the ones you left alone, with the reason.
5. Log excerpt from Part 7.
6. A short list of the 5 worst problems in order of how much they hurt the player.
