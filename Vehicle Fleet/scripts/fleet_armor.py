"""Ground additions: 8x8 wheeled APC (rear ramp, troop bay) and a 4x4 MRAP. Both carry a light Superb Warfare gun ring on the roof."""
import math
from fleet_common import *
from fleet_interior import wz, wx, T
from fleet_ships import ring, RING, FITS

OLIVE, OLIVE_B = (86, 94, 66), (52, 56, 44)


def roof_ring(y, z):
    """Light roof ring + its vehicles.json / SPECS entry (TOW, laser tower or mortar stands on it and rides along)."""
    return ring("mount_roof", 0, y, z, "light", parent="body"), {"bone": "mount_roof", "pos": [0, y, z], "class": "light", "size": RING["light"] / 16,
                                                                  "fits": FITS["light"], "facing": 0, "arc": 360, "pitch": [-10, 60]}


def wheels(bones, R, W, WX, axles):
    """axles: [(suffix pair, z, steer)], e.g. (("fl", "fr"), -38, True)."""
    for (nl, nr), z, st in axles:
        for n, x in ((nl, WX), (nr, -WX)):
            p = [x, R, z]
            if st: bones += [bone("steer_" + n, "body", p, []), bone("wheel_" + n, "steer_" + n, p, wheel12(x, R, z, W, R))]
            else: bones.append(bone("wheel_" + n, "body", p, wheel12(x, R, z, W, R)))


# ============================================================ 8x8 wheeled APC
def apc():
    R, W, WX, AZ = 9.5, 7, 19.5, (-38, -15, 13, 36)
    FL, ROOF = 14, 46                                                      # troop bay floor, roof top
    body, A = [], None
    A, X = body.append, body.extend
    # ---- lower hull: solid forward (engine / driver), hollow troop bay aft of z=0
    A(box(-14, 9, -50, 14, 22, 0, BELLY)); A(box(-14, 9, 0, 14, FL, 54, BELLY, up=PLATE))
    for s in (-1, 1):
        A(wall(s, 12.5, 14, FL, 22, 0, 54, BELLY))
        A(box(s * 14, 22, -44, s * 22, 24, 56, HULL, up=INTER, down=BELLY))                      # sponson shelf over the wheels = troop bench
        A(wall(s, 20.4, 22, 24, 38, -28, 56, HULL))
        A(rbox(s * 19.2, 41.4, 14, 1.6, 8.4, 84, [0, 0, -s * 35], HULL))                         # roof edge leaning in
        A(box(s * 19.4, 24, 2, s * 20.4, 37, 52, INTER))                                         # seat backs
        for z in AZ:
            X([tube((s * 13, 12, z), (s * 15.5, 21, z), 1.8, SPIN), tube((s * 9, 10, z - 6), (s * 15, 10, z), 1.5, DARK)])   # strut + wishbone
            A(box(s * 15.5, 20, z - 11, s * 23.4, 21.6, z + 11, DARK))                           # wheel-arch liner
        A(box(s * 22, 21.6, 44, s * 23, 12, 45, TIRE)); A(box(s * 22, 21.6, -47, s * 23, 13, -46, TIRE))   # mud flaps
        # side fittings: bolt-on armour, stowage, tools
        for k, z in enumerate((2, 20, 38)):
            A(box(s * 22, 26.5, z, s * 22.8, 37, z + 16, HULL))
            X([box(s * 22.8, y, zz, s * 23.2, y + 1, zz + 1, SPIN) for y in (27.5, 35) for zz in (z + 1.5, z + 13.5)])
        A(box(s * 22, 27, -26, s * 25, 36, -8, HULL)); A(box(s * 25, 28, -25, s * 25.4, 35, -9, DOOR))
        X([tube((s * 22.6, 29 + 3 * (s > 0), -4), (s * 22.6, 29 + 3 * (s > 0), 0), 1.2, DARK)])
        A(box(s * 20, 46, 46, s * 21.6, 49, 49, DARK)); X([tube((s * 20.8, 49, 47.5), (s * 20.8, 80, 49.5), 0.8, DARK)])   # whip antennas
        A(box(s * 15, 30, 56, s * 20, 34, 57, RED)); A(box(s * 15, 26, 56, s * 20, 29, 57, WHITE))                         # tail lamps
        A(box(s * 13, 24, 54, s * 22, ROOF, 56, HULL)); A(box(s * 14, 9, 54, s * 22, 24, 56, BELLY))                       # rear wall beside the ramp
        A(box(s * 22.2, 38, -34, s * 26.5, 40, -32.6, DARK)); A(box(s * 25, 40, -36, s * 26.6, 47, -32.4, DARK))           # mirrors
        X([rbox(s * 15, 47.4, -25 + k * 2.4, 1.7, 1.7, 4.5, [28, s * 18, 0], DARK) for k in range(4)])                       # smoke grenade launchers
        A(box(s * 12.5, 24.5, -52.4, s * 18.5, 29, -51, WHITE)); X([tube((s * 12, 23.6, -53.4), (s * 19, 23.6, -53.4), 0.9, DARK), tube((s * 12, 30, -53.4), (s * 19, 30, -53.4), 0.9, DARK)])
        A(box(s * 9, 13, -56.6, s * 11.4, 16, -54.6, RED))                                                                 # tow shackles
    for z in AZ: A(box(-15, 8, z - 1.6, 15, 11, z + 1.6, DARK))                                                           # axle tubes
    A(box(-13, 42, 54, 13, ROOF, 56, HULL)); A(box(-17.5, 44, -28, 17.5, ROOF, 54, HULL, down=INTER))                      # ramp lintel, roof
    A(box(-20.4, 14, -2, 20.4, 44, 0, INTER))                                                                             # bay bulkhead
    # ---- nose: stepped core hidden under a sloped glacis
    for y0, y1, zf, hw in ((22, 28, -49, 20.4), (28, 34, -42, 20), (34, 40, -35, 19.4), (40, 44, -30, 18.4)): A(box(-hw, y0, zf, hw, y1, -28, HULL))
    A(box(-20.4, 12, -52, 20.4, 22, -44, HULL)); A(rbox(0, 37.2, -39.2, 40.6, 28.6, 1.6, [-50.7, 0, 0], HULL))
    A(rbox(0, 16.5, -53.2, 40.6, 11.5, 1.4, [18, 0, 0], HULL)); A(box(-21.5, 11, -55.4, 21.5, 14.5, -52.6, DARK))          # lower plate, bumper
    A(rbox(0, 33, -44.6, 30, 12, 0.8, [-50.7, 0, 0], DARK, pivot=[0, 37.2, -39.2]))                                        # trim vane
    A(box(-6, 15, -56.6, 6, 20, -54, DARK)); A(box(-5, 16, -57.4, 5, 19, -56.6, SPIN))                                     # winch
    # ---- roof: driver hatch (front left), commander cupola, periscopes, bay hatches, engine grilles (right)
    A(box(4, ROOF, -27, 15, ROOF + 1.4, -16, DOOR)); X([box(5 + 3.4 * k, ROOF + 1.4, -27.6, 7.6 + 3.4 * k, ROOF + 3.2, -26, GLASS) for k in range(3)])
    A(box(-13, ROOF, -22, -2, ROOF + 3, -11, HULL)); A(box(-12, ROOF + 3, -21, -3, ROOF + 4, -12, DOOR))
    X([box(-12.4 + 3.3 * k, ROOF + 1, -23, -10 + 3.3 * k, ROOF + 2.6, -22, GLASS) for k in range(3)])
    A(box(-16, ROOF, -8, -4, ROOF + 0.6, 2, GRILLE)); A(box(-17.6, 30, -22, -22.6, 36, -6, DARK, west=GRILLE)); A(box(-22.6, 31, -5, -24.6, 35, 6, SOOT))
    for s in (-1, 1): A(box(s * 3, ROOF, 30, s * 15, ROOF + 1.2, 50, DOOR)); A(box(s * 8, ROOF + 1.2, 39, s * 10, ROOF + 2, 41, DARK))
    # ---- rear ramp
    ramp = [box(-13, FL, 54.2, 13, 42, 56.2, DOOR, north=PLATE), box(-13.4, FL, 54, -12, 42, 56.6, DARK), box(12, FL, 54, 13.4, 42, 56.6, DARK),
            box(-5, 22, 56.2, 5, 38, 56.8, HULL), box(-1.2, 29, 56.8, 1.2, 31.5, 57.6, SPIN), box(-4, 33, 56.3, 4, 37, 57, GLASS)]
    ramp += [box(-11, FL + 3 + 5 * i, 53.6, 11, FL + 3.8 + 5 * i, 54.2, DARK) for i in range(5)]
    rb, rmeta = roof_ring(ROOF, 14)
    bones = [bone("root", None, [0, 0, 0], []),
             bone("body", "root", [0, 0, 0], body, locators={"seat_driver": [9, 39, -21], "seat_commander": [-7, 39, -16]}),
             bone("rear_ramp", "body", [0, FL, 56], ramp), rb]
    wheels(bones, R, W, WX, [(("fl", "fr"), AZ[0], True), (("ml0", "mr0"), AZ[1], False), (("ml1", "mr1"), AZ[2], False), (("rl", "rr"), AZ[3], False)])
    meta = {"id": "apc_8x8", "name": "8x8 Wheeled Armoured Personnel Carrier", "tier": 2, "seat_capacity": 6,
            "payload": "driver + commander (head-out hatches) and 4 seats on the troop benches; rear ramp; 1 light SBW gun ring on the roof",
            "hull_rgb": OLIVE, "belly_rgb": OLIVE_B,
            "decks": {"troop_bay": [[-12, FL, 2], [12, FL, 53]], "ramp_open": [[-13, 0, 58], [13, 0, 82]]},
            "seats": {"driver": [9, 39, -21], "commander": [-7, 39, -16], "rear_l1": [16, 27, 14], "rear_r1": [-16, 27, 14], "rear_l2": [16, 27, 34], "rear_r2": [-16, 27, 34]},
            "mounts": [rmeta], "extra": ["Driver and commander ride head-out through the roof hatches; the hull forward of z=0 is solid (engine)."],
            "swings": [("rear_ramp", [0, FL, 56], [0, 42, 56], [-120, 0, 0], 2, 1, 10)], "scale": 3.4, "bounds_w": 7, "bounds_h": 6, "view": (35, -18)}
    return bones, meta


def apc_anims():
    w = {f"wheel_{n}": 0 for n in ("fl", "fr", "ml0", "mr0", "ml1", "mr1", "rl", "rr")}
    return anim_file("apc_8x8", {"idle": {"loop": True, "bones": {"rear_ramp": {"rotation": [0, 0, 0]}}},
                                 "drive": {"loop": True, "animation_length": 0.4, "bones": {**spin(w, 0.4), "rear_ramp": {"rotation": [0, 0, 0]}}},
                                 "ramp_open": {"loop": True, "bones": {"rear_ramp": {"rotation": [-120, 0, 0]}}}})


# ============================================================ 4x4 MRAP
def mrap():
    R, W, WX, FZ, RZ = 11, 8.5, 19, -38, 32
    FL, ROOF = 26, 56                                                      # cab floor top, roof top
    body = []; A, X = body.append, body.extend
    # ---- chassis, axles, V-hull
    for s in (-1, 1):
        A(box(s * 8, 14, -56, s * 12, 19, 50, DARK))
        for z in (FZ, RZ):
            X([tube((s * 11, 11, z - 3), (s * 12, 23, z - 3), 2, SPIN), tube((s * 6, 12, z + 6), (s * 12, 16, z + 14), 1.6, DARK)])
            A(box(s * 5, 14.5, z - 13, s * 7.5, 16, z + 13, DARK))                               # leaf pack
        A(rbox(s * 10, 21, 11, 21.5, 1.8, 62, [0, 0, s * 28], BELLY))                            # V-hull blast plates
        A(box(s * 17.4, 22, -20, s * 19, FL, 42, BELLY))
    for z in (FZ, RZ): A(box(-14, 9, z - 1.8, 14, 13, z + 1.8, DARK)); A(box(-4.5, 6.5, z - 4.5, 4.5, 14.5, z + 4.5, DARK))
    X([tube((0, 13, FZ), (0, 13, RZ), 2.2, DARK)]); A(box(-3, 16, -20, 3, 22, 42, BELLY)); A(box(-17.4, FL - 2, -20, 17.4, FL, 42, DARK, up=INTER))
    # ---- armoured cab: walls with real window openings
    for s in (-1, 1):
        X(wz(s, 19, FL, ROOF - 2, -20, 42, [(-16, -4, 40, 51, "win"), (3, 15, 40, 51, "win"), (24, 36, 42, 50, "win")]))
        for za, zb in ((-16, -4), (3, 15), (24, 36)):                                             # bolted armour-glass frames
            X([box(s * 19, 38.6, za - 1.4, s * 19.7, 40, zb + 1.4, DARK), box(s * 19, 51, za - 1.4, s * 19.7, 52.4, zb + 1.4, DARK),
               box(s * 19, 40, za - 1.4, s * 19.7, 51, za, DARK), box(s * 19, 40, zb, s * 19.7, 51, zb + 1.4, DARK)])
        X([box(s * 19, 27, z, s * 19.4, 53, z + 0.6, DARK) for z in (-18.6, 0.6, 19.4)])         # door seams
        X([box(s * 19.4, 34, z, s * 20.2, 36, z + 4, SPIN) for z in (-5, 14)])                   # combat-lock handles
        X([tube((s * 20.6, 17, -17), (s * 20.6, 17, 17), 2.6, DARK), tube((s * 18, 22, -15), (s * 20.6, 17, -15), 1.4, DARK), tube((s * 18, 22, 15), (s * 20.6, 17, 15), 1.4, DARK)])   # step
        A(box(s * 13.5, 23, FZ - 13, s * 24, 25, FZ + 13, HULL)); A(box(s * 16, 24, RZ - 13, s * 24, 26, RZ + 13, HULL))   # fenders
        A(box(s * 23, 25, FZ + 12, s * 24, 13, FZ + 13, TIRE)); A(box(s * 23, 26, RZ + 12, s * 24, 13, RZ + 13, TIRE))
        A(box(s * 19.4, 40, -24, s * 25, 42, -22.4, DARK)); A(box(s * 23.4, 42, -26.4, s * 25.2, 51, -22.2, DARK))          # mirrors
        A(box(s * 19, 28, 20, s * 22.6, 38, 41, HULL)); A(box(s * 22.6, 29, 21, s * 23, 37, 40, DOOR))                    # side stowage bins
        A(box(s * 14, 34, 48, s * 18.4, 40, 49.2, RED)); A(box(s * 14, 30, 48, s * 18.4, 33, 49.2, WHITE))
        A(box(s * 15, ROOF, 36, s * 17.4, ROOF + 3, 39, DARK)); X([tube((s * 16.2, ROOF + 3, 37.5), (s * 16.2, ROOF + 34, 40), 0.8, DARK)])
        A(box(s * 10, ROOF, -19, s * 16, ROOF + 2.4, -16.6, WHITE))                                                        # roof spot lamps
    X(wx(-20 + T, -19, 19, FL, ROOF - 2, [(-16.5, -1.2, 39, 52, "win"), (1.2, 16.5, 39, 52, "win")], ext="north"))
    X(wx(44, -19, 19, FL, ROOF - 2, [(-6, 6, 41, 50, "win")], ext="south"))
    A(box(-7.5, FL, 44, 7.5, 53, 44.8, DOOR)); A(box(4, 36, 44.8, 6.4, 38, 45.8, SPIN))                                  # rear door + handle
    A(box(-19, ROOF - 2, -20, 19, ROOF, 44, HULL, down=INTER)); A(box(-20, ROOF - 3.4, -22.6, 20, ROOF - 1.4, -20, HULL))  # roof, windscreen visor
    A(box(-8, ROOF, -8, 8, ROOF + 1, -1, DOOR))                                                                            # roof hatch ahead of the ring
    # ---- hood, grille, bumper
    A(box(-16, 25, -58, 16, 37, -20, HULL)); A(rbox(0, 38.6, -39, 32, 2, 38.6, [-6, 0, 0], HULL)); A(box(-16, 37, -30, 16, 39, -20, HULL))
    for s in (-1, 1):
        A(rbox(s * 15.4, 37.4, -40, 3.6, 3.2, 36, [0, 0, -s * 38], HULL)); X([box(s * 16, 28 + 3 * k, -50, s * 16.5, 29.6 + 3 * k, -30, GRILLE) for k in range(3)])
        A(box(s * 9.5, 29, -59.4, s * 15, 34.5, -58, WHITE)); A(box(s * 15.2, 26, -59.2, s * 17, 28.4, -58, RED))
        A(box(s * 9, 15, -65.4, s * 11.4, 18, -63.4, RED)); X([tube((s * 14, 19, -63), (s * 14, 36, -61), 2, DARK)])
    A(box(-9, 26, -59.2, 9, 36, -58, HULL, north=GRILLE)); A(box(-21.5, 14, -63.4, 21.5, 21, -58, DARK))
    X([tube((-14, 36, -61), (14, 36, -61), 2, DARK)]); A(box(-6, 21, -63, 6, 25, -58.6, DARK)); A(box(-4.6, 21.6, -64, 4.6, 24.4, -63, SPIN))
    X([tube((-19.6, 30, -21), (-19.6, 58, -21), 2.6, DARK)]); A(box(-21.4, 58, -23, -17.8, 62, -19, DARK))                 # raised air intake
    X([tube((-10, 16, 44), (-10, 16, 52), 2.2, SOOT)])
    # ---- rear step and bumper
    A(box(-19, 19, 44, 19, 25, 50, DARK, up=PLATE)); A(box(-21, 15, 50, 21, 20, 52.4, DARK))
    # ---- interior: dash, wheel, 4 blast seats
    A(box(-17, 34, -18.4, 17, 39, -14, INTER)); A(rbox(-9, 37, -11.5, 7, 0.9, 7, [-62, 0, 0], DARK)); X([tube((-9, 35, -14), (-9, 37, -11.8), 1.4, DARK)])
    for x in (-9, 9):
        for z in (-6, 14):
            A(box(x - 4.5, FL, z - 4, x + 4.5, FL + 4, z + 4.5, INTER)); A(rbox(x, FL + 11, z + 5.4, 9, 14, 2.4, [-8, 0, 0], INTER)); A(box(x - 2.5, FL + 18, z + 5, x + 2.5, FL + 22, z + 6.6, INTER))
    A(box(-3, FL, -14, 3, FL + 6, 20, DARK))
    rb, rmeta = roof_ring(ROOF, 12)
    bones = [bone("root", None, [0, 0, 0], []),
             bone("body", "root", [0, 0, 0], body, locators={"seat_driver": [-9, 33, -3], "seat_passenger": [9, 33, -3], "seat_rear_l": [9, 33, 17], "seat_rear_r": [-9, 33, 17]}), rb]
    wheels(bones, R, W, WX, [(("fl", "fr"), FZ, True), (("rl", "rr"), RZ, False)])
    meta = {"id": "mrap_4x4", "name": "4x4 Mine-Resistant Patrol Vehicle", "tier": 1, "seat_capacity": 4, "payload": "4 crew; 1 light SBW gun ring on the roof",
            "hull_rgb": (98, 104, 84), "belly_rgb": (58, 62, 52),
            "decks": {"roof_deck": [[-17, ROOF, -18], [17, ROOF, 42]]},
            "seats": {"driver": [-9, 33, -3], "passenger": [9, 33, -3], "rear_left": [9, 33, 17], "rear_right": [-9, 33, 17]},
            "mounts": [rmeta], "scale": 3.6, "bounds_w": 6, "bounds_h": 6, "view": (35, -18)}
    return bones, meta


def mrap_anims():
    return anim_file("mrap_4x4", {"idle": {"loop": True, "bones": {}}, "drive": {"loop": True, "animation_length": 0.4, "bones": spin({f"wheel_{n}": 0 for n in ("fl", "fr", "rl", "rr")}, 0.4)}})
