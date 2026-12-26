# Prompt: seat position screenshots for Vehicle Fleet (give this whole file to the testing AI)

Goal: show with real screenshots where every driver/pilot/crew seat actually puts the player. Earlier reports only gave numbers (eye height, roof clearance) and outside views, which cannot show a rider standing inside a helm wheel or floating over a missing floor. Seat heights and positions of ships and the C-17 were just changed in `vehicles.json`; verify them in the running game.

Run: `cd "Vehicle Fleet" && JAVA_HOME=<temurin17> sh gradlew runClient` (JDK 17). Creative flat world, ocean nearby, daytime, clear weather. `/give @s vehiclefleet:<id>`.

## Rules
1. **Do not edit any file** (no Java, no JSON, no scripts, no `FleetAutoTest.java`). If you want to add a test, say so in the report instead.
2. A PASS needs screenshots you took in the running game by pressing F2 yourself or via the screenshot tool, named as listed below. Numbers alone are not enough. Do not use screenshots from earlier runs.
3. Never write "PASS" from reading code. If you cannot take a shot, write "could not test" and why.
4. Do not move the player after mounting except to change camera (F5). Shots must show the seat the game really chose.

## Vehicles and seats to cover
Every seat of: `coaster_freighter` (helm), `fac_patrol` (helm, co_helm), `opv_cutter` (helm, co_helm, captain), `corvette_stealth` (helm, co_helm, captain), `lpd_assault` (helm, co_helm, captain), `transport_sub` (helm, co_helm, captain), `c17_airlifter` (pilot, copilot, loadmaster), `uh60_blackhawk` (pilot, copilot, 4 pax), `mi17_hip` (pilot, copilot), `mi26_halo` (pilot, copilot, flight_engineer), `humvee_m1165`, `technical_4x4`, `ural_6x6`, `recovery_6x6` (driver and passenger).
Cycle seats with the seat key. For each seat take these four shots; file name `seat_<id>_<seatname>_<view>.png`:

| view | how | what it must show |
| --- | --- | --- |
| `fp` | first person, looking straight ahead | the view from the seat: you see out through the window or windscreen, you can see the wheel, panel or controls in front of you, not the inside of a box, a pillar or a wall |
| `side` | F5 third person, then turn the camera until you look at the rider from the side, zoomed as close as the game allows (use /tp is NOT allowed; if the camera cannot get close, use the F5 front-facing view) | the rider's whole body: feet, hips, head, and the floor, seat or chair under them |
| `front` | F5 camera facing the rider | where the rider is relative to the wheel or controls |
| `top` | straight down if possible (look at the rider from above the cabin roof using the camera distance) or skip with a reason | rider centred in the cabin or bridge, not against or inside a wall |

## What to judge from the pictures (answer yes/no for each seat, with the file name)
1. Feet: standing on the floor (not sunk into it, not hovering). If sunk, how deep, in rough fractions of the legs.
2. Hips: sitting on a seat or at a sensible height for the pose, not floating in the air with nothing under them.
3. Head: inside the cabin, not through the roof, windscreen frame or ceiling.
4. Body vs. controls: the wheel, console, yoke or stick is in FRONT of the rider and not overlapping their torso or legs. Report any seat where the rider stands inside the wheel, a pedestal or a console.
5. Floor under the seat: a real floor exists under the rider. For `opv_cutter` co_helm and `corvette_stealth` co_helm this is suspected missing; say whether the rider hovers or sinks.
6. Direction: the rider faces the bow/nose and sits on the correct side (UH-60 pilot on the right; ships' helm on the centre line).
7. View: from `fp` you can see forward and the player's own body or arm does not block the view.

Special extra checks:
- `transport_sub` helm: still suspected to overlap a low console; take two extra `side` shots with the mouse looking left and right.
- `c17_airlifter`: take `fp` through the windscreen and say whether the flight deck is entered from inside (stairs or ladder) or the rider appears to sit above or outside the fuselage.
- `lpd_assault` and `coaster_freighter`: check from the outside as well (`outside_<id>.png`, F5 from 15 blocks away) that the rider is visible inside the bridge windows, at the window height, in the right room.
- UH-60 pax: all four on the rear bench, none overlapping another.
- Two riders: board with a second client or `/ride` if possible and check that two seats at nearly the same position (fac_patrol helm and co_helm) do not stack on top of each other.
- Dismount (Shift) from every ship and aircraft: standing on deck or ground outside, not inside the hull or in water below.

## Report
1. A table with one row per seat: id, seat, feet, hips, head, body-vs-controls, floor, direction, view, then the four file names. Use PASS / FAIL (give the problem in plain words) / could not test.
2. A list of every FAIL with the picture name, what is wrong, and an estimate of how many blocks (or pixels in the picture) it is off and in which direction (up/down/forward/back/left/right). This is what we need to tune the numbers, so be specific: "pilot stands inside the wheel, about half a block too far forward".
3. The 5 worst seats, worst first.
4. Anything else you saw that looks wrong in the cockpits (missing controls, empty floor, glass texture issues).
