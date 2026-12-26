"""Fleet additions: guided-missile frigate (the big Superb Warfare gun platform) and a landing craft (LCU) that ferries ground vehicles."""
import math
from fleet_common import *
from fleet_interior import *
from fleet_ships import make_hull, rail, gun, fittings, hpad, tier, lower, bollards, finish, liferaft


# ============================================================ Guided-missile frigate
def frigate():
    D, zb, zs, hw0, wl = 44, -320, 320, 46, 18
    dk = lambda z: D + (10 if z < -128 else 0)
    inner = {"floor": 8, "ranges": [(-152, 136)], "hatches": [(8, 24, -56, -20)]}
    hull, B, Hb = make_hull(zb, zs, hw0, wl, dk, 0.36, flare=9, inner=inner, fine=True, counter=36)
    # interior layout is the corvette's (walk-tested): lower deck, tier 1, bridge
    ex = lower([(-152, -104, "bunks"), (-104, -56, "bunks"), (-56, -8, "stairs"), (-8, 40, "mess"), (40, 136, "engine")], dk, 8, Hb, (8, 24, -56, -20))
    ex += step_run(2, -116, -128, 14, 26, D, D, D + 10, 2) + step_run(2, -116, -128, -26, -14, D, D, D + 10, 2)      # ladders up to the forecastle
    ex += tier(28, -90, 60, D, 36, [(-90, -52, "officers"), (-52, -8, "stairs"), (-8, 24, "mess"), (24, 60, "stores")], doors_z=(-70, 40),
               front=[(-7, 7, D, D + DOOR_H, "door")], back=[(-7, 7, D, D + DOOR_H, "door")], stair=(-24, -8, -42, -14), ceil_hole=(-24, -8, -42, -14), only=-1)
    ex += tier(22, -70, -6, D + 36, 36, [(-70, -6, "bridge")], doors_z=(-38,), front=[(-18, 18, D + 48, D + 64, "win")], back=[(-7, 7, D + 36, D + 36 + DOOR_H, "door")], only=1)
    ex += [box(-23, D + 72, -72, 23, D + 74, -4, DARK, up=WALK)]
    for s in (-1, 1):                                                                            # bridge wings with nav lights
        ex += [box(s * 22, D + 36, -58, s * 42, D + 38, -28, DARK, up=WALK), box(s * 41, D + 49, -45, s * 42.4, D + 54, -41, RED if s > 0 else GREEN)]
        ex += [tube((s * 42, D + 38, z), (s * 42, D + 49, z), 1.1, SPIN) for z in (-58, -43, -28)] + [tube((s * 42, D + 49, -58), (s * 42, D + 49, -28), 0.9, SPIN)]
        ex += [tube((s * 22, D + 49, z), (s * 42, D + 49, z), 0.9, SPIN) for z in (-58, -28)]
        ex += [box(s * 14, D + 74, -12, s * 20, D + 81, -6, WHITE)]                              # SATCOM domes
        ex += liferaft(s * 24, D + 36, 20) + [box(s * 28, D + 26, -86, s * 28.6, D + 30, 56, DARK)]   # grab rail / cable tray along the deckhouse
    # ---- pyramid mast with panel radars, yard and fire-control director
    ex += H.solid(6, 36, 14, D + 36, D + 84, c=4) + H.solid(12, 30, 9, D + 84, D + 118, c=3)
    for s in (-1, 1):
        ex += [rbox(s * 14.6, D + 62, 21, 0.8, 16, 14, [0, 0, 0], WHITE), box(s * 9.2, D + 92, 15, s * 10, D + 108, 27, WHITE)]
    ex += [box(-7, D + 92, 11.2, 7, D + 108, 12, WHITE), box(-9, D + 118, 12, 9, D + 120, 30, DARK, up=WALK),
           tube((-26, D + 104, 21), (26, D + 104, 21), 1.4, DARK), tube((0, D + 120, 21), (0, D + 150, 21), 1.8, SPIN), box(-1.4, D + 150, 20, 1.4, D + 156, 22, RED),
           box(-4, D + 84, 36, 4, D + 92, 44, DARK), rbox(0, D + 96, 40, 9, 9, 5, [-20, 0, 0], WHITE)]
    for s in (-1, 1): ex += [tube((s * 26, D + 104, 21), (s * 26, D + 96, 21), 0.8, DARK), tube((s * 13, D + 104, 21), (s * 13, D + 98, 21), 0.8, DARK)]
    # ---- raked funnel on the after end of the deckhouse
    P = [0, D + 36, 49]
    ex += [rbox(0, D + 58, 49, 20, 44, 16, [-6, 0, 0], HULL, pivot=P), rbox(0, D + 82, 49.2, 21, 5, 17, [-6, 0, 0], SOOT, pivot=P),
           rbox(0, D + 70, 49.1, 20.6, 4, 16.6, [-6, 0, 0], DARK, pivot=P)]
    for s in (-1, 1): ex += [rbox(s * 10.2, D + 54, 49, 0.6, 14, 10, [-6, 0, 0], GRILLE, pivot=P), tube((s * 4, D + 84, 50), (s * 4, D + 90, 51), 3, SOOT)]
    # ---- VLS forward of the bridge
    ex += [box(-14, D, -122, 14, D + 3, -96, DARK, up=WALK)]
    for i in range(3):
        for j in range(4): ex.append(box(-12 + j * 6.2, D + 3, -120 + i * 8, -6.8 + j * 6.2, D + 3.8, -113.6 + i * 8, DARK))
    # ---- midships: anti-ship missile canisters crossing the centreline, torpedo tubes
    ex += [box(-16, D, 68, 16, D + 5, 100, HULL)]
    for s in (-1, 1):
        for k in range(4): ex.append(rbox(s * 9, D + 9 + (k % 2) * 6, 73 + (k // 2) * 6 + (0 if s > 0 else 13), 26, 5, 5, [0, 0, s * 18], DARK))
        ex += [rbox(s * 31, D + 5 + j * 0.01, 122 + j * 0, 4.4, 4.4, 30, [0, s * (6 + 5 * j), 0], WHITE, pivot=[s * 31, D + 5, 110]) for j in range(2)]
    # ---- hangar and helideck
    ex += tier(26, 104, 176, D, 36, [(104, 176, "hangar")], doors_z=(140,), front=[(-7, 7, D, D + DOOR_H, "door")], back=[(-20, 20, D, D + 34, "door")])
    ex += [box(-36, D - 1, 176, 36, D, 308, DARK, up=WALK)] + hpad(-36, 36, 176, 308, D, cz=242)
    for s in (-1, 1):
        ex += [box(s * 36, D, 178, s * 38, D + 2, 308, RED)] + [box(s * 35, D, z, s * 38, D + 5, z + 2, DARK) for z in range(182, 306, 24)]
    ex += rail(B, dk, -204, 104, 14) + rail(B, dk, 184, 308, 24, 5) + bollards(B, dk, (-296, -212, -112, 62, 312))
    ex += [tube((0, D, 317), (0, D + 40, 317), 1.3, SPIN)]
    fit, prop = fittings(B, dk, zb, zs, wl, -204, counter=36); ex += fit
    guns = [gun("mount_a", 0, D + 10, -236, "large", 0, 300, [-8, 75]), gun("mount_b", 0, D + 10, -168, "heavy", 0, 300, [-5, 60]),
            gun("mount_ciws_fwd", 0, D + 74, -38, "medium", 0, 360, [-5, 85]), gun("mount_ciws_aft", 0, D + 36, 150, "medium", 180, 360, [-5, 85]),
            gun("mount_waist_l", 34, D, 84, "light", 90, 180, [-10, 60]), gun("mount_waist_r", -34, D, 84, "light", -90, 180, [-10, 60]),
            gun("mount_roof_l", 14, D + 36, 115, "light", 90, 240, [-10, 80]), gun("mount_roof_r", -14, D + 36, 115, "light", -90, 240, [-10, 80])]
    radar = bone("radar", "hull", [0, D + 156, 21], [box(-3, D + 156, 18, 3, D + 161, 24, DARK), box(-24, D + 161, 19.8, 24, D + 165, 22.2, HULL),
                                                      box(-24, D + 162, 19.4, 24, D + 164, 19.8, GRILLE)])
    meta = {"id": "frigate_ffg", "name": "Guided-Missile Frigate", "tier": 3, "seat_capacity": 8,
            "payload": "crew + 1 helicopter; 8 SBW gun rings: A (Mk 42) and B (Mle 1934 / Mk 42) forward, 2 HPJ-11 CIWS, 4 light",
            "hull_rgb": (128, 134, 140), "belly_rgb": (104, 40, 36),
            "seats": {"helm": [10, D + 36, -40], "co_helm": [-10, D + 36, -40], "captain": [0, D + 36, -20], "bunks": [27, 8, -130]},
            "decks": {"forecastle": [[-24, D + 10, -276], [24, D + 10, -132]], "main_deck_walkway_l": [[31, D, -124], [B(0) - 3, D, 104]],
                      "main_deck_walkway_r": [[-(B(0) - 3), D, -124], [-31, D, 104]], "helideck": [[-36, D, 176], [36, D, 308]], "tier1_floor": [[-28, D, -89], [28, D, 59]],
                      "bridge_floor": [[-20, D + 36, -69], [20, D + 36, -7]], "bridge_roof": [[-22, D + 74, -72], [22, D + 74, -4]], "hangar_floor": [[-24, D, 105], [24, D, 175]],
                      "lower_deck": [[-30, 8, -152], [30, 8, 136]]},
            "interior": ["lower deck (floor y=8): 2 bunk rooms -152..-56, stair hatch -56..-20 (x 8..22), mess/galley -20..40, engine room 40..136",
                         "tier 1: officers, stair to bridge, wardroom, stores; tier 2: bridge with wings; hangar aft"],
            "mounts": [g[1] for g in guns],
            "scale": 0.6, "bounds_w": 46, "bounds_h": 16, "bounds_off": [0, 6, 0], "view": (35, -25)}
    return finish(hull, ex, [g[0] for g in guns], radar, meta, extra_bones=[prop]), meta


def frigate_anims():
    return anim_file("frigate_ffg", {"idle": {"loop": True, "bones": {"radar": {"rotation": [0, 0, 0]}}},
                                     "radar_spin": {"loop": True, "animation_length": 4.0, "bones": spin({"radar": 1}, 4.0)}})


# ============================================================ Landing craft utility
def lcu():
    HW, WW, F, TOP, Z0, ZA, Z1 = 48, 32, 14, 46, -184, 96, 184          # hull / well half width, well floor, wall top = aft deck, bow, well end, stern
    hull = [box(-HW, 0, -168, HW, 10, Z1 - 10, BELLY), box(-HW, 10, -168, HW, F, Z1, HULL, up=PLATE),
            box(-HW, 5, -176, HW, F, -168, BELLY, up=PLATE), box(-HW, 10, Z0, HW, F, -176, BELLY, up=PLATE),       # raked bow chin under the ramp
            box(-HW, 5, Z1 - 10, HW, 10, Z1 - 4, BELLY), box(-HW, F, ZA, HW, TOP, Z1, HULL, up=WALK)]             # stern rake, machinery block under the aft deck
    ex = []
    for s in (-1, 1):
        hull.append(box(s * WW, F, Z0, s * HW, TOP, ZA, HULL, up=WALK))                                           # wing walls (walkway on top)
        ex += [box(s * (WW - 1.2), F, z, s * WW, TOP - 3, z + 2, DARK) for z in range(-172, ZA - 4, 24)]           # well stiffeners
        ex += [box(s * (WW - 1.6), TOP - 3, Z0, s * WW, TOP, ZA, DARK), box(s * HW, 26, Z0 + 8, s * (HW + 1), 29, Z1 - 4, DARK),
               box(s * HW, 9.4, -166, s * (HW + 0.35), 11.6, Z1 - 6, DARK)]                                        # coaming, fender strake, boot-topping
        ex += [box(s * (HW + 1), 22, z, s * (HW + 3), 34, z + 5, TIRE) for z in (-120, -40, 40, 120)]              # tyre fenders
        ex += [box(s * WW, TOP, Z0, s * HW, TOP + 18, Z0 + 10, HULL), box(s * (WW + 3), TOP + 18, Z0 + 2, s * (HW - 3), TOP + 22, Z0 + 8, DARK),
               box(s * (WW + 6), TOP, Z0 + 14, s * (HW - 6), TOP + 7, Z0 + 24, DARK)]                              # ramp posts, sheaves, ramp winches
        ex += [box(s * 20, F, z, s * 20.8, F + 0.3, z + 10, WHITE) for z in range(-170, 60, 20)]                   # lane marks
        for z in range(-160, 60, 44): ex += dring(s * 27, F, z) + dring(s * 4, F, z)
        ex += [box(s * 30, TOP, 168, s * 38, TOP + 30, 178, HULL), box(s * 30.6, TOP + 30, 168.6, s * 37.4, TOP + 35, 177.4, SOOT)]   # exhaust stacks
        ex += liferaft(s * 41, TOP, 148) + [box(s * 21.6, TOP + 20, 138, s * 23, TOP + 25, 142, RED if s > 0 else GREEN)]
        for z in (100, 180):
            ex += [box(s * 43 - 1.4, TOP, z - 1.4, s * 43 + 1.4, TOP + 7, z + 1.4, DARK), box(s * 43 - 2.4, TOP + 6, z - 2.4, s * 43 + 2.4, TOP + 8, z + 2.4, DARK)]
    ex += stairs(16, 30, 64, 96, F, TOP, n=8)                                                                    # well deck -> aft deck
    ex += tier(22, 124, 176, TOP, 36, [(124, 176, "bridge")], doors_z=(152,), front=[(-18, 18, TOP + 12, TOP + 28, "win")],
               back=[(-7, 7, TOP, TOP + DOOR_H, "door")], only=-1)
    ex += H.solid(128, 170, 17, TOP + 36, TOP + 44, c=3) + [box(-10, TOP + 44, 132, 10, TOP + 46, 166, DARK, up=WALK), box(-6, TOP + 46, 134, 6, TOP + 51, 140, WHITE)]
    ex += [tube((0, TOP + 46, 152), (0, TOP + 84, 152), 2.6, DARK), tube((-11, TOP + 72, 152), (11, TOP + 72, 152), 1.2, DARK), box(-1.2, TOP + 84, 151, 1.2, TOP + 92, 153, RED)]
    ex += [box(s * 8, TOP + 46, 128, s * 12, TOP + 50, 132, WHITE) for s in (-1, 1)]                             # searchlights
    wall_b, wall_dk = (lambda z: HW), (lambda z: TOP)
    ex += rail(wall_b, wall_dk, Z0 + 12, Z1 - 2, 24, 11)
    ex += [tube((x, TOP, Z1 - 1.6), (x, TOP + 11, Z1 - 1.6), 1.1, SPIN) for x in range(-36, 37, 24)] + [tube((-HW + 1.6, TOP + 11, Z1 - 1.6), (HW - 1.6, TOP + 11, Z1 - 1.6), 0.8, SPIN)]
    ex += [box(-9, 0.5, Z1 - 9, -7.4, 10, Z1 - 3, BELLY), box(7.4, 0.5, Z1 - 9, 9, 10, Z1 - 3, BELLY),                        # twin rudders, stern kedge anchor frame
           box(-6, TOP - 14, Z1, 6, TOP - 2, Z1 + 1.4, DARK), box(-1, TOP - 22, Z1 + 1.4, 1, TOP - 4, Z1 + 2.6, DARK), box(-5, TOP - 24, Z1 + 1.4, 5, TOP - 22, Z1 + 2.6, DARK)]
    ramp = [box(-WW, F, Z0 - 3, WW, F + 50, Z0, HULL, south=PLATE), box(-WW, F + 48, Z0 - 4, WW, F + 51, Z0 + 0.6, DARK)]
    ramp += [box(-WW + 2, F + 4 + i * 6, Z0, WW - 2, F + 5 + i * 6, Z0 + 0.6, DARK) for i in range(7)]            # anti-slip cleats
    ramp += [box(x - 1, F + 1, Z0 - 4.4, x + 1, F + 48, Z0 - 3, DARK) for x in (-28, -14, 0, 14, 28)]             # outer stiffeners
    lg = [("mount_aft_l", 34, 90), ("mount_aft_r", -34, -90)]
    guns = [gun(n, x, TOP, 110, "light", f, 220, [-10, 60]) for n, x, f in lg]
    radar = bone("radar", "hull", [0, TOP + 92, 152], [box(-2.4, TOP + 92, 149.6, 2.4, TOP + 96, 154.4, DARK), box(-14, TOP + 96, 151, 14, TOP + 98.6, 153, HULL)])
    meta = {"id": "lcu_landing", "name": "Landing Craft Utility", "tier": 2, "seat_capacity": 4,
            "payload": "2-3 ground vehicles on the well deck (4 x 17 blocks, bow ramp); 2 light SBW gun rings on the aft deck",
            "hull_rgb": (110, 118, 124), "belly_rgb": (60, 40, 38), "seats": {"helm": [-8, TOP, 144], "co_helm": [-8, TOP, 158]},
            "decks": {"well_deck": [[-WW + 2, F, Z0 + 2], [WW - 2, F, 62]], "aft_deck": [[-HW + 2, TOP, 98], [HW - 2, TOP, 122]],
                      "wing_wall_l": [[WW + 1, TOP, Z0 + 12], [HW - 2, TOP, ZA]], "wing_wall_r": [[-(HW - 2), TOP, Z0 + 12], [-(WW + 1), TOP, ZA]],
                      "pilothouse_floor": [[-20, TOP, 126], [20, TOP, 174]], "bow_ramp_open": [[-WW, F, Z0 - 48], [WW, F, Z0 - 2]]},
            "interior": ["open well deck (floor y=14) with stairs aft (x 16..30, z 64..96) up to the aft deck; pilothouse on the aft deck"],
            "mounts": [g[1] for g in guns],
            "swings": [("bow_ramp", [0, F, Z0], [0, F + 50, Z0], [100, 0, 0], 2, -1, 30)],
            "scale": 1.0, "bounds_w": 28, "bounds_h": 12, "bounds_off": [0, 4, 0], "view": (35, -25)}
    return finish(hull, ex, [g[0] for g in guns], radar, meta, extra_bones=[bone("bow_ramp", "hull", [0, F, Z0], ramp)]), meta


def lcu_anims():
    return anim_file("lcu_landing", {"idle": {"loop": True, "bones": {"bow_ramp": {"rotation": [0, 0, 0]}, "radar": {"rotation": [0, 0, 0]}}},
                                     "radar_spin": {"loop": True, "animation_length": 4.0, "bones": spin({"radar": 1}, 4.0)},
                                     "ramp_open": {"loop": True, "bones": {"bow_ramp": {"rotation": [100, 0, 0]}}}})
