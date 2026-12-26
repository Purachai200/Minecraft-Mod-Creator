# Vehicle Fleet - collider and seat anchors

Model space: nose -Z, +X vehicle left, +Y up, **16 px = 1 block**, ground y=0. Values are px; blocks = px / 16.

Atlas: `textures/entity/<id>.png` is **1024x1024** = 16x16 cells of 64 px (UVs are written for 1024; the painter works on 512 and doubles).
Every cube face maps one texel per model px (2 texels/px in the export) into the cell of its material, so repainting a cell repaints every part using it.

| cell | material | use |
|---|---|---|
| 0 | HULL | weathered military paint (tinted per vehicle), rust drips, chipped edges |
| 1 | BELLY | lower hull / anti-fouling / underbody, heavier grime |
| 2 | GLASS | alpha-0 glazing with streaks (needs translucent render type) |
| 3 | DARK | frames, chassis, hydraulics, greebles |
| 4 / 18 | BLADE / TIP | rotor blades / yellow tip band |
| 5 | WALK | non-skid deck grit with rust bloom |
| 6 | TIRE | tyre rubber |
| 7 | SPIN | bare steel, chrome oleo, cables |
| 9 | SOOT | exhaust staining | 
| 10 | GRILLE | radiator / intake grille |
| 11 / 12 / 17 | RED / GREEN / WHITE | lamps, binders, markings |
| 13 | WINDOW | opaque lit windows (ship superstructure) |
| 14 | INTER | interior panels and seats |
| 15 | RAMP | **diamond tread plate** (bed liners, ramps) |
| 16 | DOOR | doors and hatches, same tint as HULL |

## Heavy Tactical Technical 4x4 (`technical_4x4`) - Tier 1
Payload: **1 Obsolete Exoframe only**
Player seat capacity: **2**

Liveries: `technical_4x4.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-21.8, 21.8], y [0.3, 85.6], z [-58, 66]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `cargo_deck`: [-14, 24, 5] -> [14, 24, 55]  =  [-0.88, 1.5, 0.31] -> [0.88, 1.5, 3.44] (size [1.75, 0.0, 3.12] blocks, give the slab ~0.25 block thickness under the surface)
- `tailgate_open`: [-14, 24, 56.6] -> [14, 24, 70.6]  =  [-0.88, 1.5, 3.54] -> [0.88, 1.5, 4.41] (size [1.75, 0.0, 0.87] blocks, give the slab ~0.25 block thickness under the surface)

Seat / slot anchors (px):

- `driver`: [7.5, 29, -13.5]
- `passenger`: [-7.5, 29, -13.5]
- `gunner_stand`: [0, 24, 30]

## Heavy 6x6 Off-Road Hauler (`ural_6x6`) - Tier 2
Payload: **1 kneeling Titan or 2 Exoframes**
Player seat capacity: **3**

Liveries: `ural_6x6.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-28.5, 28.5], y [0.4, 124.6], z [-78, 84.1]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `cargo_deck`: [-19, 32, -7] -> [19, 32, 69]  =  [-1.19, 2.0, -0.44] -> [1.19, 2.0, 4.31] (size [2.38, 0.0, 4.75] blocks, give the slab ~0.25 block thickness under the surface)
- `tailgate_open`: [-19, 32, 71] -> [19, 32, 85]  =  [-1.19, 2.0, 4.44] -> [1.19, 2.0, 5.31] (size [2.38, 0.0, 0.88] blocks, give the slab ~0.25 block thickness under the surface)

Seat / slot anchors (px):

- `driver`: [-10, 47, -25]
- `passenger`: [10, 47, -25]
- `centre`: [0, 47, -25]

## Mil Mi-17 Hip Heavy Tactical Transport (`mi17_hip`) - Tier 2
Payload: **1 Titan or 2 Exoframes, underslung on the ventral rig (also walkable troop hold)**
Player seat capacity: **14**

Liveries: `mi17_hip.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-67.3, 152], y [-37.0, 170.0], z [-114.0, 200.0]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `cabin_deck`: [-18, 34, -37] -> [18, 34, 63]  =  [-1.12, 2.12, -2.31] -> [1.12, 2.12, 3.94] (size [2.25, 0.0, 6.25] blocks, give the slab ~0.25 block thickness under the surface)
- `flight_deck`: [-13, 34, -96] -> [13, 34, -38]  =  [-0.81, 2.12, -6.0] -> [0.81, 2.12, -2.38] (size [1.62, 0.0, 3.62] blocks, give the slab ~0.25 block thickness under the surface)
- `sling_envelope_hang_zone`: [-24, -90, -40] -> [24, -30, 40]  =  [-1.5, -5.62, -2.5] -> [1.5, -1.88, 2.5] (size [3.0, 3.75, 5.0] blocks, give the slab ~0.25 block thickness under the surface)

Seat / slot anchors (px):

- `pilot`: [-8, 50.4, -70]
- `copilot`: [8, 50.4, -70]
- `troop_row_left_x`: 16
- `troop_row_right_x`: -16
- `sling_attach`: [0, -28, 0]
- `titan_hang_point`: [0, -60, 0]
- Sling rig is modelled deployed (bar at y=-30) but hidden (scale 0) in `idle`/`fly`/`cargo_open`; play `sling` only while a Titan/Exoframe is hooked, so an empty Mi-17 shows nothing below the belly.
- Blades are modelled drooped; `fly` levels them (-3 / -5 deg on the droop bones) while `main_rotor` spins.

## Civilian Coaster Tramp Freighter (`coaster_freighter`) - Tier 3
Payload: **2 Titans in the well, or 4-6 Exoframes (well + walkable deck perimeter)**
Player seat capacity: **4**

Liveries: `coaster_freighter.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-89.2, 89.2], y [0.0, 331.0], z [-338.0, 335.4]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `well_floor`: [-53.3, 36.4, -228.8] -> [53.3, 36.4, 46.8]  =  [-3.33, 2.27, -14.3] -> [3.33, 2.27, 2.92] (size [6.66, 0.0, 17.23] blocks, give the slab ~0.25 block thickness under the surface)
- `main_deck_port_walkway`: [58.5, 57.2, -254.8] -> [75.4, 57.2, 130.0]  =  [3.66, 3.58, -15.93] -> [4.71, 3.58, 8.12] (size [1.06, 0.0, 24.05] blocks, give the slab ~0.25 block thickness under the surface)
- `main_deck_starboard_walkway`: [-75.4, 57.2, -254.8] -> [-58.5, 57.2, 130.0]  =  [-4.71, 3.58, -15.93] -> [-3.66, 3.58, 8.12] (size [1.06, 0.0, 24.05] blocks, give the slab ~0.25 block thickness under the surface)
- `forecastle`: [-52.0, 75.4, -335.4] -> [52.0, 75.4, -262.6]  =  [-3.25, 4.71, -20.96] -> [3.25, 4.71, -16.41] (size [6.5, 0.0, 4.55] blocks, give the slab ~0.25 block thickness under the surface)
- `poop_deck`: [-57.2, 57.2, 247.0] -> [57.2, 57.2, 330.2]  =  [-3.58, 3.58, 15.44] -> [3.58, 3.58, 20.64] (size [7.15, 0.0, 5.2] blocks, give the slab ~0.25 block thickness under the surface)
- `bridge_wings`: [-88.4, 153.4, 166.4] -> [88.4, 153.4, 210.6]  =  [-5.53, 9.59, 10.4] -> [5.53, 9.59, 13.16] (size [11.05, 0.0, 2.76] blocks, give the slab ~0.25 block thickness under the surface)
- `tier1_floor`: [-54.6, 57.2, 131.3] -> [54.6, 57.2, 243.1]  =  [-3.41, 3.58, 8.21] -> [3.41, 3.58, 15.19] (size [6.83, 0.0, 6.99] blocks, give the slab ~0.25 block thickness under the surface)
- `tier2_floor`: [-46.8, 104.0, 146.9] -> [46.8, 104.0, 243.1]  =  [-2.92, 6.5, 9.18] -> [2.92, 6.5, 15.19] (size [5.85, 0.0, 6.01] blocks, give the slab ~0.25 block thickness under the surface)
- `bridge_floor`: [-41.6, 150.8, 162.5] -> [41.6, 150.8, 219.7]  =  [-2.6, 9.43, 10.16] -> [2.6, 9.43, 13.73] (size [5.2, 0.0, 3.57] blocks, give the slab ~0.25 block thickness under the surface)
- `lower_deck`: [-52.0, 10.4, 57.2] -> [52.0, 10.4, 306.8]  =  [-3.25, 0.65, 3.58] -> [3.25, 0.65, 19.18] (size [6.5, 0.0, 15.6] blocks, give the slab ~0.25 block thickness under the surface)

Walkable interior:

- lower deck (floor y=8): engine room 44..124, stair hatch 124..156 (x 8..22), crew bunks 156..236
- tier 1: cabins, stairs, mess; tier 2: officers; tier 3: bridge with wing doors

Seat / slot anchors (px):

- `helm`: [0.0, 161.2, 166.4]
- `titan_slot_a`: [0.0, 36.4, -156.0]
- `titan_slot_b`: [0.0, 36.4, -26.0]
- Hull keel y=0; design waterline y~24 (low freeboard 20 px). Coamings are 10 px above the main deck, hold them as solid collider walls.
- Walkable surfaces are decks only - superstructure tiers need their own collider if you want interior access.

## Mil Mi-26 Halo Strategic Heavy-Lift (`mi26_halo`) - Tier 3
Payload: **up to 3 Titans (or 2 Titans + 2 Exoframes) on ventral spreader bar; giant walkable cargo hold fits vehicles**
Player seat capacity: **28**

Liveries: `mi26_halo.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-52.5, 256.8], y [-68.4, 226.8], z [-199.2, 328.8]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `cabin_deck`: [-31.2, 31.2, -72.0] -> [31.2, 31.2, 114.0]  =  [-1.95, 1.95, -4.5] -> [1.95, 1.95, 7.12] (size [3.9, 0.0, 11.62] blocks, give the slab ~0.25 block thickness under the surface)
- `flight_deck`: [-24.0, 45.6, -163.2] -> [24.0, 45.6, -114.0]  =  [-1.5, 2.85, -10.2] -> [1.5, 2.85, -7.12] (size [3.0, 0.0, 3.07] blocks, give the slab ~0.25 block thickness under the surface)
- `sling_hang_zone`: [-48.0, -180.0, -156.0] -> [48.0, -60.0, 156.0]  =  [-3.0, -11.25, -9.75] -> [3.0, -3.75, 9.75] (size [6.0, 7.5, 19.5] blocks, give the slab ~0.25 block thickness under the surface)

Seat / slot anchors (px):

- `pilot`: [-14.4, 64.2, -144.0]
- `copilot`: [14.4, 64.2, -144.0]
- `flight_engineer`: [-14.4, 64.2, -122.4]
- `titan_hang_a`: [0.0, -141.6, -100.8]
- `titan_hang_b`: [0.0, -141.6, 0.0]
- `titan_hang_c`: [0.0, -141.6, 100.8]
- Authentic Mil Mi-26 Halo: Giant 8-blade titanium rotor, 5-blade heavy tail rotor, wide-body strategic cargo hold with hydraulic rear loading ramp, twin 11,400hp Lotarev D-136 turboshafts, tandem sponson gear bogies.
- Belly is at y=18 px; heavy sling rig hidden in fly/idle clips.

## Heavy 6x6 Recovery Truck (`recovery_6x6`) - Tier 2
Payload: **recovers downed Titans/vehicles with a 40-degree lattice crane + front winch; carries no deck cargo**
Player seat capacity: **3**

Liveries: `recovery_6x6.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-28.5, 28.5], y [0.4, 167.9], z [-88, 122.0]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `subframe_deck`: [-19, 31.5, -8] -> [19, 31.5, 70]  =  [-1.19, 1.97, -0.5] -> [1.19, 1.97, 4.38] (size [2.38, 0.0, 4.88] blocks, give the slab ~0.25 block thickness under the surface)

Seat / slot anchors (px):

- `driver`: [-10, 47, -25]
- `passenger`: [10, 47, -25]
- `centre`: [0, 47, -25]
- `winch_hook`: [0, 22, -80]
- `crane_tip_rest`: [0, 129.7, 117.5]
- `outriggers_down` slides the beams out 14 px and drops the jacks 12 px; `crane_work` luffs the boom 20 deg and slews the turntable 30 deg.

## M1165 Up-Armoured Humvee (`humvee_m1165`) - Tier 1
Payload: **1 Obsolete Exoframe (short bed)**
Player seat capacity: **4**

Liveries: `humvee_m1165.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-22.6, 22.6], y [0.3, 64.7], z [-52, 47]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `cargo_deck`: [-14, 24, 17] -> [14, 24, 43]  =  [-0.88, 1.5, 1.06] -> [0.88, 1.5, 2.69] (size [1.75, 0.0, 1.62] blocks, give the slab ~0.25 block thickness under the surface)
- `tailgate_open`: [-14, 24, 45] -> [14, 24, 57]  =  [-0.88, 1.5, 2.81] -> [0.88, 1.5, 3.56] (size [1.75, 0.0, 0.75] blocks, give the slab ~0.25 block thickness under the surface)

Seat / slot anchors (px):

- `driver`: [-7, 29, -12]
- `passenger`: [7, 29, -12]
- `rear_left`: [-7, 29, 6]
- `rear_right`: [7, 29, 6]
- Clean 4-door up-armoured troop carrier configuration with low-profile roof plate and unobstructed cockpit view.

## UH-60 Black Hawk Utility Helicopter (`uh60_blackhawk`) - Tier 1
Payload: **1 Obsolete Exoframe on the ventral hook (Titan is too heavy); cabin seats 4 troops**
Player seat capacity: **6**

Liveries: `uh60_blackhawk.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-41.5, 138], y [-45, 87.0], z [-126, 134]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `cabin_deck`: [-14, 8, -50] -> [14, 8, 36]  =  [-0.88, 0.5, -3.12] -> [0.88, 0.5, 2.25] (size [1.75, 0.0, 5.38] blocks, give the slab ~0.25 block thickness under the surface)

Seat / slot anchors (px):

- `pilot`: [8.5, 19.0, -78]
- `copilot`: [-8.5, 19.0, -78]
- `pax_a`: [-10, 19.0, -10]
- `pax_b`: [-10, 19.0, 16]
- `pax_c`: [10, 19.0, -10]
- `pax_d`: [10, 19.0, 16]
- `exo_hang`: [0, -60, 0]
- Studio-grade UH-60 Black Hawk: 15.3m sleek fuselage, twin T700 turboshafts with circular particle separators and HIRSS upturned exhaust ducts, canted tail pylon (20 deg lift tilt), all-moving stabilator, ESSS stub wings with M261 rocket pods, FLIR chin ball, wire strike cutters, 4-blade titanium rotor.
- Pilot sits in the right seat (+X in model = -X in world). Sling rig is hidden (scale 0) in `idle`/`fly`; play `sling` while an Exoframe is hooked.

## Fast Attack Patrol Craft (`fac_patrol`) - Tier 1
Payload: **crew only; 3 SBW gun rings (2 medium for HPJ-11 / Type 63, 1 light on the pilothouse roof)**
Player seat capacity: **6**

Liveries: `fac_patrol.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-40.2, 40.2], y [0.0, 201.0], z [-197.6, 183.6]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `foredeck`: [-18.2, 62.4, -153.4] -> [18.2, 62.4, -126.1]  =  [-1.14, 3.9, -9.59] -> [1.14, 3.9, -7.88] (size [2.27, 0.0, 1.71] blocks, give the slab ~0.25 block thickness under the surface)
- `foredeck_main`: [-26.0, 57.2, -123.5] -> [26.0, 57.2, 7.8]  =  [-1.62, 3.58, -7.72] -> [1.62, 3.58, 0.49] (size [3.25, 0.0, 8.21] blocks, give the slab ~0.25 block thickness under the surface)
- `side_walkway_l`: [24.7, 57.2, 7.8] -> [35.1, 57.2, 156.0]  =  [1.54, 3.58, 0.49] -> [2.19, 3.58, 9.75] (size [0.65, 0.0, 9.26] blocks, give the slab ~0.25 block thickness under the surface)
- `side_walkway_r`: [-35.1, 57.2, 7.8] -> [-24.7, 57.2, 156.0]  =  [-2.19, 3.58, 0.49] -> [-1.54, 3.58, 9.75] (size [0.65, 0.0, 9.26] blocks, give the slab ~0.25 block thickness under the surface)
- `stern_deck`: [-28.6, 57.2, 85.8] -> [28.6, 57.2, 174.2]  =  [-1.79, 3.58, 5.36] -> [1.79, 3.58, 10.89] (size [3.58, 0.0, 5.52] blocks, give the slab ~0.25 block thickness under the surface)
- `pilothouse_floor`: [-22.1, 57.2, 11.7] -> [22.1, 57.2, 71.5]  =  [-1.38, 3.58, 0.73] -> [1.38, 3.58, 4.47] (size [2.76, 0.0, 3.74] blocks, give the slab ~0.25 block thickness under the surface)
- `pilothouse_roof`: [-20.8, 119.6, 15.6] -> [20.8, 119.6, 67.6]  =  [-1.3, 7.47, 0.97] -> [1.3, 7.47, 4.22] (size [2.6, 0.0, 3.25] blocks, give the slab ~0.25 block thickness under the surface)
- `lower_deck`: [-16.9, 10.4, -57.2] -> [16.9, 10.4, 145.6]  =  [-1.06, 0.65, -3.58] -> [1.06, 0.65, 9.1] (size [2.11, 0.0, 12.68] blocks, give the slab ~0.25 block thickness under the surface)

Walkable interior:

- lower deck (floor y=8): bunk room -44..16, stair hatch 16..52 (x 4..17), engine room 52..112
- pilothouse: bridge consoles, rear door, side doors

Gun hard-points (`mount_*` bones; `pos` = gun pivot in px, facing deg: 0 = bow, +90 = left/+X; arc = traverse; pitch = elevation limits):

- `mount_bow` pos [0.0, 57.2, -85.8] ([0.0, 3.58, -5.36] blocks), medium, facing 0, arc 280, pitch [-8, 70], ring 3.738 blocks, fits SBW: hpj_11, waveforce_tower, type_63
- `mount_stern` pos [0.0, 57.2, 148.2] ([0.0, 3.58, 9.26] blocks), medium, facing 180, arc 280, pitch [-8, 70], ring 3.738 blocks, fits SBW: hpj_11, waveforce_tower, type_63
- `mount_roof` pos [0.0, 119.6, 59.8] ([0.0, 7.47, 3.74] blocks), light, facing 0, arc 360, pitch [-15, 60], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar

Seat / slot anchors (px):

- `helm`: [-10.4, 57.2, 36.4]
- `co_helm`: [-10.4, 57.2, 52.0]
- `bunks`: [9.1, 10.4, -26.0]

## Offshore Patrol Vessel (`opv_cutter`) - Tier 2
Payload: **crew + 1 helicopter on the helideck (Mi-17 / UH-60 can land); 5 SBW gun rings (2 medium, 3 light)**
Player seat capacity: **6**

Liveries: `opv_cutter.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-73.5, 73.5], y [0.0, 231.9], z [-288.6, 274.6]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `forecastle`: [-33.8, 75.4, -254.8] -> [33.8, 75.4, -124.8]  =  [-2.11, 4.71, -15.93] -> [2.11, 4.71, -7.8] (size [4.22, 0.0, 8.12] blocks, give the slab ~0.25 block thickness under the surface)
- `main_deck`: [-36.4, 57.2, -119.6] -> [36.4, 57.2, 46.8]  =  [-2.27, 3.58, -7.47] -> [2.27, 3.58, 2.92] (size [4.55, 0.0, 10.4] blocks, give the slab ~0.25 block thickness under the surface)
- `helideck`: [-44.2, 57.2, 114.4] -> [44.2, 57.2, 265.2]  =  [-2.76, 3.58, 7.15] -> [2.76, 3.58, 16.57] (size [5.53, 0.0, 9.42] blocks, give the slab ~0.25 block thickness under the surface)
- `tier1_floor`: [-36.4, 57.2, -107.9] -> [36.4, 57.2, -11.7]  =  [-2.27, 3.58, -6.74] -> [2.27, 3.58, -0.73] (size [4.55, 0.0, 6.01] blocks, give the slab ~0.25 block thickness under the surface)
- `bridge_floor`: [-29.9, 104.0, -84.5] -> [29.9, 104.0, -19.5]  =  [-1.87, 6.5, -5.28] -> [1.87, 6.5, -1.22] (size [3.74, 0.0, 4.06] blocks, give the slab ~0.25 block thickness under the surface)
- `bridge_wings`: [-72.8, 106.6, -85.8] -> [72.8, 106.6, -18.2]  =  [-4.55, 6.66, -5.36] -> [4.55, 6.66, -1.14] (size [9.1, 0.0, 4.22] blocks, give the slab ~0.25 block thickness under the surface)
- `bridge_roof`: [-29.9, 153.4, -88.4] -> [29.9, 153.4, -15.6]  =  [-1.87, 9.59, -5.53] -> [1.87, 9.59, -0.97] (size [3.74, 0.0, 4.55] blocks, give the slab ~0.25 block thickness under the surface)
- `hangar_floor`: [-31.2, 57.2, 53.3] -> [31.2, 57.2, 113.1]  =  [-1.95, 3.58, 3.33] -> [1.95, 3.58, 7.07] (size [3.9, 0.0, 3.74] blocks, give the slab ~0.25 block thickness under the surface)
- `lower_deck`: [-31.2, 10.4, -195.0] -> [31.2, 10.4, 132.6]  =  [-1.95, 0.65, -12.19] -> [1.95, 0.65, 8.29] (size [3.9, 0.0, 20.48] blocks, give the slab ~0.25 block thickness under the surface)

Walkable interior:

- lower deck (floor y=8): stores -150..-108, bunks -108..-42, stair hatch -42..-6 (x 8..22), mess/galley -6..42, engine room 42..102
- tier 1: officers' cabins + stair to bridge; tier 2: bridge with consoles and wing doors; hangar aft of the funnel

Gun hard-points (`mount_*` bones; `pos` = gun pivot in px, facing deg: 0 = bow, +90 = left/+X; arc = traverse; pitch = elevation limits):

- `mount_bow` pos [0.0, 75.4, -182.0] ([0.0, 4.71, -11.38] blocks), medium, facing 0, arc 280, pitch [-8, 75], ring 3.738 blocks, fits SBW: hpj_11, waveforce_tower, type_63
- `mount_hangar` pos [0.0, 104.0, 83.2] ([0.0, 6.5, 5.2] blocks), medium, facing 180, arc 300, pitch [-5, 85], ring 3.738 blocks, fits SBW: hpj_11, waveforce_tower, type_63
- `mount_waist_l` pos [31.2, 57.2, 39.0] ([1.95, 3.58, 2.44] blocks), light, facing 90, arc 180, pitch [-10, 60], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar
- `mount_waist_r` pos [-31.2, 57.2, 39.0] ([-1.95, 3.58, 2.44] blocks), light, facing -90, arc 180, pitch [-10, 60], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar
- `mount_bridge` pos [0.0, 153.4, -72.8] ([0.0, 9.59, -4.55] blocks), light, facing 0, arc 360, pitch [-10, 80], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar

Seat / slot anchors (px):

- `helm`: [13.0, 104.0, -65.0]
- `co_helm`: [-13.0, 104.0, -65.0]
- `captain`: [0.0, 104.0, -39.0]
- `bunks`: [27.3, 10.4, -104.0]

## Stealth Corvette (`corvette_stealth`) - Tier 3
Payload: **crew + 1 helicopter on the helideck; 5 SBW gun rings: Mk 42 main gun ring on the foredeck, 2 HPJ-11 CIWS rings, 2 light**
Player seat capacity: **8**

Liveries: `corvette_stealth.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-55.8, 55.8], y [0.0, 258.7], z [-353.6, 339.6]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `foredeck`: [-36.4, 67.6, -309.4] -> [36.4, 67.6, -202.8]  =  [-2.27, 4.22, -19.34] -> [2.27, 4.22, -12.68] (size [4.55, 0.0, 6.66] blocks, give the slab ~0.25 block thickness under the surface)
- `main_deck_walkway_l`: [40.3, 57.2, -195.0] -> [50.7, 57.2, 135.2]  =  [2.52, 3.58, -12.19] -> [3.17, 3.58, 8.45] (size [0.65, 0.0, 20.64] blocks, give the slab ~0.25 block thickness under the surface)
- `main_deck_walkway_r`: [-50.7, 57.2, -195.0] -> [-40.3, 57.2, 135.2]  =  [-3.17, 3.58, -12.19] -> [-2.52, 3.58, 8.45] (size [0.65, 0.0, 20.64] blocks, give the slab ~0.25 block thickness under the surface)
- `vls_deck`: [-26.0, 59.8, -197.6] -> [26.0, 59.8, -140.4]  =  [-1.62, 3.74, -12.35] -> [1.62, 3.74, -8.78] (size [3.25, 0.0, 3.57] blocks, give the slab ~0.25 block thickness under the surface)
- `helideck`: [-46.8, 57.2, 197.6] -> [46.8, 57.2, 332.8]  =  [-2.92, 3.58, 12.35] -> [2.92, 3.58, 20.8] (size [5.85, 0.0, 8.45] blocks, give the slab ~0.25 block thickness under the surface)
- `tier1_floor`: [-36.4, 57.2, -115.7] -> [36.4, 57.2, 76.7]  =  [-2.27, 3.58, -7.23] -> [2.27, 3.58, 4.79] (size [4.55, 0.0, 12.03] blocks, give the slab ~0.25 block thickness under the surface)
- `bridge_floor`: [-26.0, 104.0, -89.7] -> [26.0, 104.0, -9.1]  =  [-1.62, 6.5, -5.61] -> [1.62, 6.5, -0.57] (size [3.25, 0.0, 5.04] blocks, give the slab ~0.25 block thickness under the surface)
- `bridge_roof`: [-28.6, 153.4, -93.6] -> [28.6, 153.4, -5.2]  =  [-1.79, 9.59, -5.85] -> [1.79, 9.59, -0.33] (size [3.58, 0.0, 5.52] blocks, give the slab ~0.25 block thickness under the surface)
- `hangar_floor`: [-31.2, 57.2, 136.5] -> [31.2, 57.2, 196.3]  =  [-1.95, 3.58, 8.53] -> [1.95, 3.58, 12.27] (size [3.9, 0.0, 3.74] blocks, give the slab ~0.25 block thickness under the surface)
- `lower_deck`: [-39.0, 10.4, -197.6] -> [39.0, 10.4, 176.8]  =  [-2.44, 0.65, -12.35] -> [2.44, 0.65, 11.05] (size [4.88, 0.0, 23.4] blocks, give the slab ~0.25 block thickness under the surface)

Walkable interior:

- lower deck (floor y=8): 2 bunk rooms -152..-56, stair hatch -56..-20 (x 8..22), mess/galley -20..40, engine room 40..136
- tier 1: officers, stair to bridge, wardroom, stores; tier 2: bridge; hangar aft

Gun hard-points (`mount_*` bones; `pos` = gun pivot in px, facing deg: 0 = bow, +90 = left/+X; arc = traverse; pitch = elevation limits):

- `mount_bow_main` pos [0.0, 67.6, -247.0] ([0.0, 4.22, -15.44] blocks), large, facing 0, arc 300, pitch [-8, 75], ring 4.55 blocks, fits SBW: mk_42, hpj_11, waveforce_tower, type_63
- `mount_ciws_fwd` pos [0.0, 153.4, -49.4] ([0.0, 9.59, -3.09] blocks), medium, facing 0, arc 360, pitch [-5, 85], ring 3.738 blocks, fits SBW: hpj_11, waveforce_tower, type_63
- `mount_ciws_aft` pos [0.0, 104.0, 166.4] ([0.0, 6.5, 10.4] blocks), medium, facing 180, arc 360, pitch [-5, 85], ring 3.738 blocks, fits SBW: hpj_11, waveforce_tower, type_63
- `mount_aux_l` pos [33.8, 57.2, -128.7] ([2.11, 3.58, -8.04] blocks), light, facing 90, arc 180, pitch [-10, 60], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar
- `mount_aux_r` pos [-33.8, 57.2, -128.7] ([-2.11, 3.58, -8.04] blocks), light, facing -90, arc 180, pitch [-10, 60], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar

Seat / slot anchors (px):

- `helm`: [13.0, 104.0, -52.0]
- `co_helm`: [-13.0, 104.0, -52.0]
- `captain`: [0.0, 104.0, -26.0]
- `bunks`: [35.1, 10.4, -169.0]

## Guided-Missile Frigate (`frigate_ffg`) - Tier 3
Payload: **crew + 1 helicopter; 8 SBW gun rings: A (Mk 42) and B (Mle 1934 / Mk 42) forward, 2 HPJ-11 CIWS, 4 light**
Player seat capacity: **8**

Liveries: `frigate_ffg.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-61.0, 61.0], y [0.0, 271.7], z [-431.6, 417.6]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `forecastle`: [-31.2, 70.2, -358.8] -> [31.2, 70.2, -171.6]  =  [-1.95, 4.39, -22.43] -> [1.95, 4.39, -10.72] (size [3.9, 0.0, 11.7] blocks, give the slab ~0.25 block thickness under the surface)
- `main_deck_walkway_l`: [40.3, 57.2, -161.2] -> [55.9, 57.2, 135.2]  =  [2.52, 3.58, -10.07] -> [3.49, 3.58, 8.45] (size [0.98, 0.0, 18.52] blocks, give the slab ~0.25 block thickness under the surface)
- `main_deck_walkway_r`: [-55.9, 57.2, -161.2] -> [-40.3, 57.2, 135.2]  =  [-3.49, 3.58, -10.07] -> [-2.52, 3.58, 8.45] (size [0.98, 0.0, 18.52] blocks, give the slab ~0.25 block thickness under the surface)
- `helideck`: [-46.8, 57.2, 228.8] -> [46.8, 57.2, 400.4]  =  [-2.92, 3.58, 14.3] -> [2.92, 3.58, 25.02] (size [5.85, 0.0, 10.72] blocks, give the slab ~0.25 block thickness under the surface)
- `tier1_floor`: [-36.4, 57.2, -115.7] -> [36.4, 57.2, 76.7]  =  [-2.27, 3.58, -7.23] -> [2.27, 3.58, 4.79] (size [4.55, 0.0, 12.03] blocks, give the slab ~0.25 block thickness under the surface)
- `bridge_floor`: [-26.0, 104.0, -89.7] -> [26.0, 104.0, -9.1]  =  [-1.62, 6.5, -5.61] -> [1.62, 6.5, -0.57] (size [3.25, 0.0, 5.04] blocks, give the slab ~0.25 block thickness under the surface)
- `bridge_roof`: [-28.6, 153.4, -93.6] -> [28.6, 153.4, -5.2]  =  [-1.79, 9.59, -5.85] -> [1.79, 9.59, -0.33] (size [3.58, 0.0, 5.52] blocks, give the slab ~0.25 block thickness under the surface)
- `hangar_floor`: [-31.2, 57.2, 136.5] -> [31.2, 57.2, 227.5]  =  [-1.95, 3.58, 8.53] -> [1.95, 3.58, 14.22] (size [3.9, 0.0, 5.69] blocks, give the slab ~0.25 block thickness under the surface)
- `lower_deck`: [-39.0, 10.4, -197.6] -> [39.0, 10.4, 176.8]  =  [-2.44, 0.65, -12.35] -> [2.44, 0.65, 11.05] (size [4.88, 0.0, 23.4] blocks, give the slab ~0.25 block thickness under the surface)

Walkable interior:

- lower deck (floor y=8): 2 bunk rooms -152..-56, stair hatch -56..-20 (x 8..22), mess/galley -20..40, engine room 40..136
- tier 1: officers, stair to bridge, wardroom, stores; tier 2: bridge with wings; hangar aft

Gun hard-points (`mount_*` bones; `pos` = gun pivot in px, facing deg: 0 = bow, +90 = left/+X; arc = traverse; pitch = elevation limits):

- `mount_a` pos [0.0, 70.2, -306.8] ([0.0, 4.39, -19.18] blocks), large, facing 0, arc 300, pitch [-8, 75], ring 4.55 blocks, fits SBW: mk_42, hpj_11, waveforce_tower, type_63
- `mount_b` pos [0.0, 70.2, -218.4] ([0.0, 4.39, -13.65] blocks), heavy, facing 0, arc 300, pitch [-5, 60], ring 6.013 blocks, fits SBW: mle_1934, mk_42, hpj_11, waveforce_tower, type_63
- `mount_ciws_fwd` pos [0.0, 153.4, -49.4] ([0.0, 9.59, -3.09] blocks), medium, facing 0, arc 360, pitch [-5, 85], ring 3.738 blocks, fits SBW: hpj_11, waveforce_tower, type_63
- `mount_ciws_aft` pos [0.0, 104.0, 195.0] ([0.0, 6.5, 12.19] blocks), medium, facing 180, arc 360, pitch [-5, 85], ring 3.738 blocks, fits SBW: hpj_11, waveforce_tower, type_63
- `mount_waist_l` pos [44.2, 57.2, 109.2] ([2.76, 3.58, 6.83] blocks), light, facing 90, arc 180, pitch [-10, 60], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar
- `mount_waist_r` pos [-44.2, 57.2, 109.2] ([-2.76, 3.58, 6.83] blocks), light, facing -90, arc 180, pitch [-10, 60], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar
- `mount_roof_l` pos [18.2, 104.0, 149.5] ([1.14, 6.5, 9.34] blocks), light, facing 90, arc 240, pitch [-10, 80], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar
- `mount_roof_r` pos [-18.2, 104.0, 149.5] ([-1.14, 6.5, 9.34] blocks), light, facing -90, arc 240, pitch [-10, 80], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar

Seat / slot anchors (px):

- `helm`: [13.0, 104.0, -52.0]
- `co_helm`: [-13.0, 104.0, -52.0]
- `captain`: [0.0, 104.0, -26.0]
- `bunks`: [35.1, 10.4, -169.0]

## Landing Craft Utility (`lcu_landing`) - Tier 2
Payload: **2-3 ground vehicles on the well deck (4 x 17 blocks, bow ramp); 2 light SBW gun rings on the aft deck**
Player seat capacity: **4**

Liveries: `lcu_landing.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-66.3, 66.3], y [0.0, 194.7], z [-244.9, 242.6]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `well_deck`: [-39.0, 18.2, -236.6] -> [39.0, 18.2, 80.6]  =  [-2.44, 1.14, -14.79] -> [2.44, 1.14, 5.04] (size [4.88, 0.0, 19.82] blocks, give the slab ~0.25 block thickness under the surface)
- `aft_deck`: [-59.8, 59.8, 127.4] -> [59.8, 59.8, 158.6]  =  [-3.74, 3.74, 7.96] -> [3.74, 3.74, 9.91] (size [7.47, 0.0, 1.95] blocks, give the slab ~0.25 block thickness under the surface)
- `wing_wall_l`: [42.9, 59.8, -223.6] -> [59.8, 59.8, 124.8]  =  [2.68, 3.74, -13.97] -> [3.74, 3.74, 7.8] (size [1.06, 0.0, 21.77] blocks, give the slab ~0.25 block thickness under the surface)
- `wing_wall_r`: [-59.8, 59.8, -223.6] -> [-42.9, 59.8, 124.8]  =  [-3.74, 3.74, -13.97] -> [-2.68, 3.74, 7.8] (size [1.06, 0.0, 21.77] blocks, give the slab ~0.25 block thickness under the surface)
- `pilothouse_floor`: [-26.0, 59.8, 163.8] -> [26.0, 59.8, 226.2]  =  [-1.62, 3.74, 10.24] -> [1.62, 3.74, 14.14] (size [3.25, 0.0, 3.9] blocks, give the slab ~0.25 block thickness under the surface)
- `bow_ramp_open`: [-41.6, 18.2, -301.6] -> [41.6, 18.2, -241.8]  =  [-2.6, 1.14, -18.85] -> [2.6, 1.14, -15.11] (size [5.2, 0.0, 3.74] blocks, give the slab ~0.25 block thickness under the surface)

Walkable interior:

- open well deck (floor y=14) with stairs aft (x 16..30, z 64..96) up to the aft deck; pilothouse on the aft deck

Gun hard-points (`mount_*` bones; `pos` = gun pivot in px, facing deg: 0 = bow, +90 = left/+X; arc = traverse; pitch = elevation limits):

- `mount_aft_l` pos [44.2, 59.8, 143.0] ([2.76, 3.74, 8.94] blocks), light, facing 90, arc 220, pitch [-10, 60], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar
- `mount_aft_r` pos [-44.2, 59.8, 143.0] ([-2.76, 3.74, 8.94] blocks), light, facing -90, arc 220, pitch [-10, 60], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar

Seat / slot anchors (px):

- `helm`: [-10.4, 59.8, 187.2]
- `co_helm`: [-10.4, 59.8, 205.4]

## 8x8 Wheeled Armoured Personnel Carrier (`apc_8x8`) - Tier 2
Payload: **driver + commander (head-out hatches) and 4 seats on the troop benches; rear ramp; 1 light SBW gun ring on the roof**
Player seat capacity: **6**

Liveries: `apc_8x8.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-30.6, 30.6], y [0.4, 92.1], z [-66.0, 66.2]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `troop_bay`: [-13.8, 16.1, 2.3] -> [13.8, 16.1, 60.95]  =  [-0.86, 1.01, 0.14] -> [0.86, 1.01, 3.81] (size [1.73, 0.0, 3.67] blocks, give the slab ~0.25 block thickness under the surface)
- `ramp_open`: [-14.95, 0.0, 66.7] -> [14.95, 0.0, 94.3]  =  [-0.93, 0.0, 4.17] -> [0.93, 0.0, 5.89] (size [1.87, 0.0, 1.72] blocks, give the slab ~0.25 block thickness under the surface)

Gun hard-points (`mount_*` bones; `pos` = gun pivot in px, facing deg: 0 = bow, +90 = left/+X; arc = traverse; pitch = elevation limits):

- `mount_roof` pos [0.0, 52.9, 16.1] ([0.0, 3.31, 1.01] blocks), light, facing 0, arc 360, pitch [-10, 60], ring 1.438 blocks, fits SBW: tow, laser_tower, mortar

Seat / slot anchors (px):

- `driver`: [10.35, 44.85, -24.15]
- `commander`: [-8.05, 44.85, -18.4]
- `rear_l1`: [18.4, 31.05, 16.1]
- `rear_r1`: [-18.4, 31.05, 16.1]
- `rear_l2`: [18.4, 31.05, 39.1]
- `rear_r2`: [-18.4, 31.05, 39.1]
- Driver and commander ride head-out through the roof hatches; the hull forward of z=0 is solid (engine).

## 4x4 Mine-Resistant Patrol Vehicle (`mrap_4x4`) - Tier 1
Payload: **4 crew; 1 light SBW gun ring on the roof**
Player seat capacity: **4**

Liveries: `mrap_4x4.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-29.0, 29.0], y [0.4, 103.6], z [-75.2, 60.3]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `roof_deck`: [-19.55, 64.4, -20.7] -> [19.55, 64.4, 48.3]  =  [-1.22, 4.03, -1.29] -> [1.22, 4.03, 3.02] (size [2.44, 0.0, 4.31] blocks, give the slab ~0.25 block thickness under the surface)

Gun hard-points (`mount_*` bones; `pos` = gun pivot in px, facing deg: 0 = bow, +90 = left/+X; arc = traverse; pitch = elevation limits):

- `mount_roof` pos [0.0, 64.4, 13.8] ([0.0, 4.03, 0.86] blocks), light, facing 0, arc 360, pitch [-10, 60], ring 1.438 blocks, fits SBW: tow, laser_tower, mortar

Seat / slot anchors (px):

- `driver`: [-10.35, 37.95, -3.45]
- `passenger`: [10.35, 37.95, -3.45]
- `rear_left`: [10.35, 37.95, 19.55]
- `rear_right`: [-10.35, 37.95, 19.55]

## Mil Mi-24 Hind Assault Gunship (`mi24_hind`) - Tier 2
Payload: **pilot + weapons officer in tandem cockpits, 4 troops in the cabin**
Player seat capacity: **6**

Liveries: `mi24_hind.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-55.9, 138], y [0.1, 116.3], z [-140, 164.0]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `cabin_deck`: [-12, 10, -56] -> [12, 10, 18]  =  [-0.75, 0.62, -3.5] -> [0.75, 0.62, 1.12] (size [1.5, 0.0, 4.62] blocks, give the slab ~0.25 block thickness under the surface)

Seat / slot anchors (px):

- `pilot`: [0, 34, -68]
- `gunner`: [0, 24, -94]
- `pax_a`: [6, 18, -40]
- `pax_b`: [-6, 18, -40]
- `pax_c`: [6, 18, -8]
- `pax_d`: [-6, 18, -8]
- Mi-24V layout: stepped tandem canopies, twin TV3-117 with dust filters, 5-blade main rotor (r 138 px), 3-blade tail rotor on the left of the swept fin, anhedral stub wings with 4 rocket pods and wingtip ATGM rails (decorative), light-blue underside.

## JAS 39 Gripen Multirole Fighter (`jas39_gripen`) - Tier 1
Payload: **pilot only (single-seat fighter; stores are decorative)**
Player seat capacity: **1**

Liveries: `jas39_gripen.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-74.5, 74.5], y [0.1, 93.0], z [-116.4, 121]

Walkable deck colliders (walking surface; box min / max, px -> blocks):


Seat / slot anchors (px):

- `pilot`: [0, 36, -60]
- Delta-canard layout: side intakes with splitter plates, all-moving canards, cropped delta wing with tip rails, single afterburning engine, swept fin with RWR pod, centreline drop tank. Flies with the fixed-wing model (needs a runway run to take off); the gear stays down.

## LPD Amphibious Assault Ship (`lpd_assault`) - Tier 3
Payload: **well deck dock for 3+ Titans / 8 Exoframes (stern gate opens to a ramp); flight deck for 2 helicopters (Mi-26 fits)**
Player seat capacity: **10**

Liveries: `lpd_assault.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-67.6, 67.6], y [0.0, 296.9], z [-364.0, 370.6]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `foredeck`: [-31.2, 67.6, -312.0] -> [31.2, 67.6, -117.0]  =  [-1.95, 4.22, -19.5] -> [1.95, 4.22, -7.31] (size [3.9, 0.0, 12.19] blocks, give the slab ~0.25 block thickness under the surface)
- `island_walkway_l`: [36.4, 67.6, -67.6] -> [63.7, 67.6, 26.0]  =  [2.27, 4.22, -4.22] -> [3.98, 4.22, 1.62] (size [1.71, 0.0, 5.85] blocks, give the slab ~0.25 block thickness under the surface)
- `island_walkway_r`: [-63.7, 67.6, -67.6] -> [-36.4, 67.6, 26.0]  =  [-3.98, 4.22, -4.22] -> [-2.27, 4.22, 1.62] (size [1.71, 0.0, 5.85] blocks, give the slab ~0.25 block thickness under the surface)
- `tier1_floor`: [-33.8, 67.6, -66.3] -> [33.8, 67.6, 19.5]  =  [-2.11, 4.22, -4.14] -> [2.11, 4.22, 1.22] (size [4.22, 0.0, 5.36] blocks, give the slab ~0.25 block thickness under the surface)
- `tier2_floor`: [-31.2, 114.4, -61.1] -> [31.2, 114.4, 14.3]  =  [-1.95, 7.15, -3.82] -> [1.95, 7.15, 0.89] (size [3.9, 0.0, 4.71] blocks, give the slab ~0.25 block thickness under the surface)
- `bridge_floor`: [-28.6, 161.2, -55.9] -> [28.6, 161.2, 9.1]  =  [-1.79, 10.07, -3.49] -> [1.79, 10.07, 0.57] (size [3.58, 0.0, 4.06] blocks, give the slab ~0.25 block thickness under the surface)
- `island_link`: [-13.0, 161.2, 10.4] -> [13.0, 161.2, 26.0]  =  [-0.81, 10.07, 0.65] -> [0.81, 10.07, 1.62] (size [1.62, 0.0, 0.97] blocks, give the slab ~0.25 block thickness under the surface)
- `flight_deck`: [-52.0, 161.2, 26.0] -> [52.0, 161.2, 361.4]  =  [-3.25, 10.07, 1.62] -> [3.25, 10.07, 22.59] (size [6.5, 0.0, 20.96] blocks, give the slab ~0.25 block thickness under the surface)
- `well_floor`: [-44.2, 26.0, 28.6] -> [44.2, 26.0, 361.4]  =  [-2.76, 1.62, 1.79] -> [2.76, 1.62, 22.59] (size [5.53, 0.0, 20.8] blocks, give the slab ~0.25 block thickness under the surface)
- `stern_gate_open`: [-44.2, 26.0, 364.0] -> [44.2, 26.0, 483.6]  =  [-2.76, 1.62, 22.75] -> [2.76, 1.62, 30.23] (size [5.53, 0.0, 7.48] blocks, give the slab ~0.25 block thickness under the surface)
- `lower_deck`: [-39.0, 10.4, -254.8] -> [39.0, 10.4, 26.0]  =  [-2.44, 0.65, -15.93] -> [2.44, 0.65, 1.62] (size [4.88, 0.0, 17.55] blocks, give the slab ~0.25 block thickness under the surface)

Walkable interior:

- lower deck (floor y=8): 2 bunk rooms -196..-100, stores -100..-52, stair hatch -52..-16 (x 8..22), engine room -16..20
- island: tier 1 mess + stairs, tier 2 officers, tier 3 bridge (floor 124 = flight deck level, link bridge at z 8..20)
- well deck: floor y=20, clear height ~100 px (Titans fit), open to the stern gate; bulkhead door at z 21 into the engine room

Gun hard-points (`mount_*` bones; `pos` = gun pivot in px, facing deg: 0 = bow, +90 = left/+X; arc = traverse; pitch = elevation limits):

- `mount_bow` pos [0.0, 68.9, -247.0] ([0.0, 4.31, -15.44] blocks), large, facing 0, arc 290, pitch [-8, 75], ring 4.55 blocks, fits SBW: mk_42, hpj_11, waveforce_tower, type_63
- `mount_island` pos [0.0, 208.0, -41.6] ([0.0, 13.0, -2.6] blocks), light, facing 0, arc 360, pitch [-5, 85], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar
- `mount_aft_l` pos [36.4, 161.2, 340.6] ([2.27, 10.07, 21.29] blocks), light, facing 90, arc 200, pitch [-10, 70], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar
- `mount_aft_r` pos [-36.4, 161.2, 340.6] ([-2.27, 10.07, 21.29] blocks), light, facing -90, arc 200, pitch [-10, 70], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar

Seat / slot anchors (px):

- `helm`: [13.0, 161.2, -31.2]
- `co_helm`: [-13.0, 161.2, -31.2]
- `captain`: [0.0, 161.2, -13.0]
- `bunks`: [26.0, 10.4, -221.0]

## Transport Submarine (`transport_sub`) - Tier 2
Payload: **2 Exoframes in the stores bay (kneeling); 1 light SBW gun ring on the casing**
Player seat capacity: **14**

Liveries: `transport_sub.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-70.2, 70.2], y [-9.1, 224.9], z [-338.0, 351.0]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `interior_floor`: [-40.3, 20.8, -221.0] -> [40.3, 20.8, 221.0]  =  [-2.52, 1.3, -13.81] -> [2.52, 1.3, 13.81] (size [5.04, 0.0, 27.62] blocks, give the slab ~0.25 block thickness under the surface)
- `casing_deck_fore`: [-10.4, 117.78, -221.0] -> [10.4, 117.78, -75.4]  =  [-0.65, 7.36, -13.81] -> [0.65, 7.36, -4.71] (size [1.3, 0.0, 9.1] blocks, give the slab ~0.25 block thickness under the surface)

Walkable interior:

- pressure hull (floor y=16, clear ~70 px): bunks -170..-122, mess/galley -122..-60, stair hall -60..20 (45 deg stair rising to the crown hatch), control room 20..68, stores bay 68..170
- topside: walkable casing deck over the hull crown (x +-8) and the sail's open bridge; stair top at y=90 meets the casing deck at z=16

Gun hard-points (`mount_*` bones; `pos` = gun pivot in px, facing deg: 0 = bow, +90 = left/+X; arc = traverse; pitch = elevation limits):

- `mount_deck` pos [0.0, 117.78, -169.0] ([0.0, 7.36, -10.56] blocks), light, facing 0, arc 300, pitch [-8, 60], ring 1.625 blocks, fits SBW: tow, laser_tower, mortar

Seat / slot anchors (px):

- `helm`: [0.0, 20.8, 39.0]
- `co_helm`: [20.8, 20.8, 39.0]
- `captain`: [-20.8, 20.8, 39.0]
- `bunks`: [31.2, 20.8, -195.0]
- `exo_a`: [0.0, 20.8, 117.0]
- `exo_b`: [0.0, 20.8, 182.0]
- Hull centre y=46 (radius 44 px); design waterline for surfacing ~ y=60. Submerged play needs a swim/air-pocket rule in Java: the hull interior is dry model volume only.
- `prop` spins about Z.

## C-17 Style Strategic Airlifter (`c17_airlifter`) - Tier 3
Payload: **2 Titans (standing) or up to 4 Exoframes on the cargo deck; 24 jump seats**
Player seat capacity: **27**

Liveries: `c17_airlifter.png` (default), `_thai.png` (Royal Thai Army olive), `_desert.png`

Model extents px: x [-427.2, 427.2], y [0.5, 326.4], z [-400.8, 408.0]

Walkable deck colliders (walking surface; box min / max, px -> blocks):

- `flight_deck`: [-28.8, 48.0, -393.6] -> [28.8, 48.0, -302.4]  =  [-1.8, 3.0, -24.6] -> [1.8, 3.0, -18.9] (size [3.6, 0.0, 5.7] blocks, give the slab ~0.25 block thickness under the surface)
- `crew_rest`: [-38.4, 48.0, -297.6] -> [38.4, 48.0, -230.4]  =  [-2.4, 3.0, -18.6] -> [2.4, 3.0, -14.4] (size [4.8, 0.0, 4.2] blocks, give the slab ~0.25 block thickness under the surface)
- `cargo_deck`: [-48.0, 48.0, -225.6] -> [48.0, 48.0, 324.0]  =  [-3.0, 3.0, -14.1] -> [3.0, 3.0, 20.25] (size [6.0, 0.0, 34.35] blocks, give the slab ~0.25 block thickness under the surface)
- `ramp_open`: [-48.0, -2.4, 327.6] -> [48.0, 48.0, 396.0]  =  [-3.0, -0.15, 20.48] -> [3.0, 3.0, 24.75] (size [6.0, 3.15, 4.27] blocks, give the slab ~0.25 block thickness under the surface)

Walkable interior:

- flight deck (-328..-252): 2 pilot seats, consoles, windscreen; crew rest (-248..-190): bunks + head; door to the cargo bay at z=-190
- cargo bay (-188..270): 24 jump seats along the walls, 2 roller tracks, tie-down ring grid; clear height ~76 px; rear ramp is the entrance (open -135 deg: slope from y=40 at z=270 to ground at ~z=313)

Seat / slot anchors (px):

- `pilot`: [-14.4, 67.68, -355.2]
- `copilot`: [14.4, 67.68, -355.2]
- `loadmaster`: [0.0, 48.0, -240.0]
- `titan_slot_a`: [0.0, 48.0, -72.0]
- `titan_slot_b`: [0.0, 48.0, 120.0]
- Wings are decoration (you cannot stand on them without a collider); T-tail fin reaches y~275. Engines are static (no fan animation).
