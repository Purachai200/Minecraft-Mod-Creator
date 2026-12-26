"""Mi-26 Halo (Tier 3 strategic lift) and 6x6 recovery truck. Both are built on the existing Mi-17 / hauler geometry."""
import math
from fleet_common import *
import fleet_mi17 as M
import fleet_ground as G

K = 1.5


def scale_bones(bones, k):
    f = lambda v: [round(x * k, 3) for x in v]
    for b in bones:
        b["pivot"] = f(b["pivot"])
        if "locators" in b: b["locators"] = {n: f(p) for n, p in b["locators"].items()}
        for c in b.get("cubes", []):
            c["origin"], c["size"] = f(c["origin"]), f(c["size"])
            if "pivot" in c: c["pivot"] = f(c["pivot"])
    return bones


# ============================================================ Mi-26 Halo (Tier 3 Strategic Heavy-Lift Transport)
def mi26():
    """Mil Mi-26 Halo: The world's largest production transport helicopter.
    Colossal wide-body cargo hull (56 px = 3.5 blocks wide, fits vehicles), elevated two-level flight deck
    with panoramic multi-pane greenhouse, twin 11,400hp Lotarev D-136 turboshafts with giant circular particle separators
    and oval exhausts, 8-blade giant titanium rotor with 214 px radius blades, 5-blade heavy tail rotor on starboard fin,
    downward-folding rear hydraulic cargo loading ramp, heavy-duty tandem dual-wheel sponson gear bogies, and 3-slot heavy sling."""
    HW = 28                             # Half width 28 px (56 px = 3.5 blocks wide!)
    FL = 26                             # Walkable cargo floor height
    ROOF = 78                           # Cargo ceiling / fuselage crown
    YB = 18                             # Belly bottom
    fus, A = [], None
    A = fus.append; X = fus.extend

    def skin(z0, z1, hw, yb, yt, c=5):
        c = min(c, (yt - yb) / 2 - 0.5, hw - 0.5)
        X([box(-hw, yb + c, z0, hw, yt - c, z1, HULL),
           box(-hw + c, yt - c, z0, hw - c, yt, z1, HULL),
           box(-hw + c, yb, z0, hw - c, yb + c, z1, BELLY)])
        for s in (-1, 1):
            A(rbox(s * (hw - c / 2), yt - c / 2, (z0 + z1) / 2, c * 1.4142, 0.9, z1 - z0, [0, 0, s * 45], HULL))
            A(rbox(s * (hw - c / 2), yb + c / 2, (z0 + z1) / 2, c * 1.4142, 0.9, z1 - z0, [0, 0, -s * 45], BELLY))

    # 1. Colossal Forward Fuselage & Multi-tier Nose (Z: -160 to -95)
    # Belly and chin all stay strictly below Y <= 38 (completely underneath flight deck floor!)
    for z0, z1, hw, yb, yt in [
        (-160, -150, 8.5, 26, 38),
        (-150, -138, 15.0, 22, 38),
        (-138, -122, 21.0, 20, 38),
        (-122, -95, 26.5, 18, 38)
    ]:
        skin(z0, z1, hw, yb, yt, 4)

    # Weather radar nose dome
    A(box(-9, 28, -164, 9, 38, -158, DARK))
    A(rbox(0, 33, -164.5, 14, 8, 3, [0, 0, 0], DARK))

    # 2. Elevated Strategic Flight Deck (Two-level Jumbo Cockpit, Z: -136 to -95)
    # Flight deck floor with non-skid plate
    A(box(-25, 38, -136, 25, 40, -95, INTER, up=WALK))

    # Cockpit side walls & panoramic observation windows (Z: -136 to -95)
    for s in (-1, 1):
        A(box(s * 25.2, 40, -136, s * 26.8, 52, -95, HULL))        # Lower window sill
        A(box(s * 25.2, 68, -136, s * 26.8, 78, -95, HULL))        # Upper roof crown
        A(box(s * 25.8, 52, -134, s * 26.4, 68, -96, GLASS))       # Side observation glass
        A(rbox(s * 26.5, 60, -118, 1.8, 14, 16, [0, 0, 0], GLASS)) # Side observation blister bubble
        for z in (-122, -108):
            A(box(s * 25.2, 52, z - 1, s * 26.8, 68, z + 1, DARK)) # Vertical window divider posts

    # Cockpit roof (Z: -132 to -95)
    A(box(-26.5, 76, -132, 26.5, 78, -95, HULL))

    # Aft cockpit bulkhead with doorway leading to cargo bay
    A(box(-26, 40, -95, -6, 76, -93, INTER))
    A(box(6, 40, -95, 26, 76, -93, INTER))
    A(box(-6, 68, -95, 6, 76, -93, INTER))

    # Panoramic Multi-Pane Greenhouse Front Windscreen (-25 deg rake, crystal clear forward view!)
    # Lower cowl & wiper sill
    A(box(-24, 40, -140, 24, 50, -135, DARK))
    # Windshield brow at roof line
    A(box(-25, 75.5, -133, 25, 77.5, -131, HULL))
    # Main panoramic windscreen panes
    A(rbox(0, 63, -134, 14, 23, 0.9, [-25, 0, 0], GLASS))          # Center pane
    for s in (-1, 1):
        A(rbox(s * 12, 63, -134, 14, 23, 0.9, [-25, s * 6, 0], GLASS))     # Pilot / Copilot panes
        A(rbox(s * 21, 62, -133, 11, 21, 0.9, [-20, s * 25, 0], GLASS))    # Outer wrap blister panes
        # Lower chin windows (looking down at landing LZ)
        A(rbox(s * 10, 44, -138, 13, 8, 1.0, [-35, 0, 0], GLASS))
        # Windshield divider posts & wiper arms
        A(rbox(s * 6.8, 63, -134.2, 1.4, 24, 1.4, [-25, 0, 0], DARK))
        A(rbox(s * 17.5, 62, -133.5, 1.8, 22, 1.5, [-22, s * 14, 0], DARK))
        A(rbox(s * 11, 61, -134.8, 0.9, 14, 0.6, [-25, 0, s * 6], DARK))  # Wiper arm
    A(rbox(0, 63, -134.3, 1.6, 24, 1.4, [-25, 0, 0], DARK))        # Center post

    # Flight deck furniture: 4 heavy armored crew seats
    for s in (-1, 1):
        # Pilot (-X) and Copilot (+X) high-back seats
        A(box(s * 12 - 5.5, 40, -122, s * 12 + 5.5, 46, -112, INTER))
        A(box(s * 12 - 4.5, 46, -121, s * 12 + 4.5, 48.5, -113, DARK))     # Cushion
        A(box(s * 12 - 5.5, 46, -113.5, s * 12 + 5.5, 64, -111, INTER))    # Armored backrest
        A(box(s * 12 - 3.5, 64, -113, s * 12 + 3.5, 70, -111, DARK))       # Headrest
        # Cyclic stick & collective
        X([tube((s * 12, 42, -126), (s * 12, 54, -126), 1.6, DARK)])
        A(box(s * 14.5, 42, -122, s * 16.5, 46, -112, DARK))               # Collective console

    # Flight engineer (rear-left) seat
    A(box(-16, 40, -106, -8, 46, -98, INTER))
    A(box(-16, 46, -100, -8, 64, -97.5, INTER))
    # Navigator station (rear-right)
    A(box(8, 40, -108, 18, 52, -98, INTER))
    # Center throttle & avionics pedestal
    A(box(-5, 40, -130, 5, 47, -114, INTER))
    # Main instrument panel & glareshield hood
    A(box(-20, 40, -130, 20, 48, -125, INTER))
    A(box(-20.5, 48, -131, 20.5, 49.5, -124, DARK))
    for s in (-1, 1):
        A(box(s * 11 - 4, 42, -130.4, s * 11 + 4, 47, -129.8, GLASS))      # MFD flight displays

    # 3. Massive Wide-Body Cargo Bay (Z: -95 to +95)
    # Walkable cargo floor with non-skid plate & tie-down rings
    A(box(-HW + 2, FL - 2, -95, HW - 2, FL, 95, WALK))
    skin(-95, 95, HW, YB, FL - 2, 4)                                    # Heavy armored keel plate
    # Sidewalls with vertical structural reinforcement ribs
    for s in (-1, 1):
        A(wall(s, HW - 2.5, HW, FL, ROOF, -95, 95))
        # Sidewall exterior reinforcement stiffener ribs
        for z in range(-80, 90, 24):
            A(box(s * HW, FL + 2, z - 1.5, s * (HW + 1.6), ROOF - 2, z + 1.5, DARK))
            # Round porthole observation windows
            A(box(s * (HW - 0.4), 54, z + 8, s * (HW + 0.4), 64, z + 18, GLASS))
            A(box(s * (HW - 0.6), 53, z + 7, s * (HW + 0.6), 65, z + 19, DARK)) # Window bezel
        # Forward crew entry doors (left and right)
        A(box(s * (HW - 0.2), FL + 1, -84, s * (HW + 0.5), ROOF - 6, -68, DOOR))
        A(box(s * (HW + 0.3), 52, -80, s * (HW + 0.8), 62, -72, GLASS))
        A(box(s * (HW + 0.2), FL - 3, -86, s * (HW + 1.5), FL - 1, -66, DARK)) # Door step
    # Cargo bay roof
    A(box(-HW, ROOF - 2, -95, HW, ROOF, 95, HULL))
    # Interior overhead lighting and static crane rail
    A(box(-2.5, ROOF - 4, -90, 2.5, ROOF - 2, 90, DARK))
    for z in range(-70, 90, 40):
        A(box(-3.5, ROOF - 4.5, z - 3, 3.5, ROOF - 2.5, z + 3, WHITE))  # Cargo bay dome lamps

    # 4. Colossal Twin Lotarev D-136 Turboshafts (11,400 hp each!)
    A(box(-18, ROOF, -80, 18, ROOF + 16, 40, HULL))                    # Central transmission housing
    A(box(-6, ROOF + 16, -30, 6, ROOF + 26, 10, HULL))                 # Rotor mast doghouse cowl
    A(box(-5, ROOF + 17, -34, 5, ROOF + 24, -30, GRILLE))              # Transmission oil cooler intake screen
    for s in (-1, 1):
        cx = s * 23.5
        # Giant engine nacelle body
        X(shift(H.solid(-85, 35, 9.5, ROOF + 2, ROOF + 18, c=3), dx=cx))
        # Front giant circular air intake with particle separator spinner
        A(box(cx - 9.0, ROOF + 2.5, -88, cx + 9.0, ROOF + 17.5, -85, HULL))
        A(box(cx - 7.5, ROOF + 4.0, -89, cx + 7.5, ROOF + 16.0, -87.5, GRILLE))
        A(rbox(cx, ROOF + 10.0, -90.5, 5.5, 5.5, 4.0, [0, 0, 0], SPIN)) # Giant spinner cone
        # Colossal oval titanium exhaust ducts angled outward
        A(rbox(cx + s * 3.5, ROOF + 10, 38, 9.5, 9.5, 16, [12, s * 24, 0], SOOT))
        A(rbox(cx + s * 3.5, ROOF + 10, 44, 7.5, 7.5, 8, [12, s * 24, 0], DARK))
        A(box(s * 15, ROOF + 5, 34, s * 32, ROOF + 16, 50, SOOT))       # Thermal exhaust shields
        # Side engine maintenance walkways
        A(box(cx - 8, ROOF + 18, -60, cx + 8, ROOF + 19, 20, WALK))

    # 5. Massive Tail Boom, Canted Fin & 5-Blade Tail Rotor
    for z0, z1, hw, yb, yt in [
        (95, 115, 24.0, 24, 75),
        (115, 140, 19.5, 34, 72),
        (140, 168, 15.0, 44, 70),
        (168, 198, 11.0, 54, 68),
        (198, 228, 8.0, 62, 67)
    ]:
        skin(z0, z1, hw, yb, yt, 3)

    # Dorsal drive shaft tunnel
    A(box(-3.5, 68, 95, 3.5, 73, 228, HULL))
    # Massive swept vertical fin (Y: 67 to 172, Z: 220 to 275)
    for i in range(8):
        y0 = 67 + 13 * i; y1 = y0 + 13; z0 = 222 + 4.5 * i; z1 = z0 + 38 - 2.5 * i
        A(box(-3.0, y0, z0, 3.0, y1, z1, HULL))
        A(box(-3.5, y0, z0 - 1.5, 3.5, y1, z0, DARK))                   # Leading edge de-ice boot
    A(box(-3.2, 171, 252, 3.2, 174, 270, RED))                          # Fin cap strobe
    # High-mounted horizontal stabilizer with vertical endplate fins
    A(box(-42, 120, 226, 42, 124, 248, HULL))
    for s in (-1, 1):
        A(box(s * 41, 108, 226, s * 43.5, 136, 248, HULL))             # Stabilizer endplate fins
    # Heavy tail bumper shock strut
    X([tube((0, 62, 185), (0, 36, 205), 3.5, DARK)])
    A(box(-3.5, 33, 202, 3.5, 37, 218, DARK))

    # 6. Rear Hydraulic Cargo Ramp (Z: 95 to 155)
    # The ramp drops down to ground level so heavy vehicles can drive in!
    ramp_cubes = [
        box(-22, FL - 1.5, 95, 22, FL + 2, 155, HULL, up=RAMP),         # Diamond tread plate surface
        box(-23, FL - 2.5, 94, 23, FL - 0.5, 156, DARK)                 # Heavy structural frame
    ]
    for z in range(102, 152, 10):
        ramp_cubes.append(box(-21, FL + 2, z, 21, FL + 3.2, z + 2.5, DARK))
    for s in (-1, 1):
        ramp_cubes.append(tube((s * 21, FL + 1, 140), (s * 24, FL + 18, 105), 2.2, SPIN))

    # 7. Heavy-Duty Tandem Sponson Landing Gear
    gnose = [
        tube((0, 38, -115), (0, 16, -115), 4.2, DARK),                 # Giant nose strut
        tube((0, 16, -115), (0, 9, -115), 3.2, SPIN),                  # Chrome oleo piston
        box(-8, 7.5, -117.5, 8, 11, -112.5, DARK)                      # Dual axle cross-beam
    ]
    bones = [
        bone("root", None, [0, 0, 0], []),
        bone("fuselage", "root", [0, 0, 0], fus, locators={
            "seat_pilot": [-12, 53.5, -120], "seat_copilot": [12, 53.5, -120],
            "flight_engineer": [-12, 53.5, -102], "cabin_entry": [0, FL, 90],
            "titan_hang_a": [0, -118, -84], "titan_hang_b": [0, -118, 0], "titan_hang_c": [0, -118, 84]
        }),
        bone("rear_ramp", "fuselage", [0, FL, 95], ramp_cubes),
        bone("gear_nose", "fuselage", [0, 38, -115], gnose),
        bone("wheel_nose", "gear_nose", [0, 8, -115],
             wheel12(-6.0, 8, -115, 6.0, 8.0, lugs=True, bolts=True) +
             wheel12(6.0, 8, -115, 6.0, 8.0, lugs=True, bolts=True))
    ]

    # Main landing gear: Massive sponsons with tandem dual-wheel bogies
    for s, sn in ((1, "l"), (-1, "r")):
        gx = s * 36
        sponson = [
            box(s * 28, 22, -25, s * 42, 46, 45, HULL),
            tube((s * 30, 46, -20), (s * 40, 24, -20), 3.0, DARK),
            tube((s * 30, 46, 40), (s * 40, 24, 40), 3.0, DARK)
        ]
        bogie_cubes = [
            tube((gx, 34, 10), (gx, 16, 10), 4.5, DARK),
            tube((gx, 16, 10), (gx, 10, 10), 3.4, SPIN),
            box(gx - 7, 8.5, -4, gx + 7, 12.5, 24, DARK)
        ]
        wheels = (
            wheel12(gx + s * 2.5, 9, 0, 7.5, 9.0, lugs=True, bolts=True) +
            wheel12(gx + s * 2.5, 9, 20, 7.5, 9.0, lugs=True, bolts=True)
        )
        bones += [
            bone("gear_" + sn, "fuselage", [gx, 34, 10], sponson + bogie_cubes),
            bone("wheel_" + sn, "gear_" + sn, [gx + s * 2.5, 9, 10], wheels)
        ]

    # 8. Giant 8-Blade Titanium Main Rotor Assembly
    hub = [0, 126, -10]; y0 = hub[1]
    mast = [
        box(-4.5, ROOF + 26, hub[2] - 4.5, 4.5, y0 - 4, hub[2] + 4.5, DARK),
        box(-8.5, y0 - 5, hub[2] - 8.5, 8.5, y0 - 1.5, hub[2] + 8.5, DARK),
        box(-7.5, y0 - 1.5, hub[2] - 7.5, 7.5, y0 + 1.5, hub[2] + 7.5, SPIN),
        box(-8.0, y0 + 1.5, hub[2] - 8.0, 8.0, y0 + 7.0, hub[2] + 8.0, DARK),
        box(-5.0, y0 + 7.0, hub[2] - 5.0, 5.0, y0 + 9.5, hub[2] + 5.0, SPIN)
    ]
    bones.append(bone("main_rotor", "fuselage", hub, mast))
    R_IN, R_MID, R_TIP = 14, 100, 214
    for i in range(8):
        arm = f"main_blade_{i + 1}"
        cuff = [
            box(7, y0 - 2.5, hub[2] - 9, 14, y0 + 2.8, hub[2] + 5, DARK),
            tube((9, y0 - 4.5, hub[2] + 4), (9, y0 + 2.0, hub[2] + 4), 1.6, SPIN)
        ]
        bones += [
            bone(arm, "main_rotor", hub, cuff, rotation=[0, 45 * i, 0]),
            bone(arm + "_droop", arm, hub, [box(R_IN, y0 - 1.6, hub[2] - 9.5, R_MID, y0 + 0.4, hub[2] + 5.5, BLADE)], rotation=[0, 0, M.DROOP]),
            bone(arm + "_tip", arm + "_droop", [R_MID, y0, hub[2]], [
                box(R_MID, y0 - 1.6, hub[2] - 9.5, R_TIP - 14, y0 + 0.4, hub[2] + 5.5, BLADE),
                box(R_TIP - 14, y0 - 1.6, hub[2] - 9.5, R_TIP, y0 + 0.4, hub[2] + 5.5, TIP)
            ], rotation=[0, 0, M.TIP_DROOP + 2])
        ]

    # 9. Huge 5-Blade Tail Rotor on Starboard Fin
    th = [8.5, 150, 255]
    tcubes = [
        box(6.0, th[1] - 3.5, th[2] - 3.5, 11.5, th[1] + 3.5, th[2] + 3.5, DARK),
        box(11.5, th[1] - 2.2, th[2] - 2.2, 13.5, th[1] + 2.2, th[2] + 2.2, SPIN)
    ]
    for k in range(5):
        c = cbox(th[0] + 2.4, th[1] + 20.0, th[2], 1.4, 38, 7.0, BLADE)
        c["pivot"], c["rotation"] = list(th), [72 * k, 0, 0]
        tcubes.append(c)
    bones.append(bone("tail_rotor", "fuselage", th, tcubes))

    # 10. Heavy Strategic Ventral Sling Rig (3 Titan attachment points)
    S = (-84, 0, 84); belly = 18
    frame = [box(s * 10, belly - 11, -112, s * 17, belly, 112, DARK) for s in (-1, 1)] + \
            [box(-17, belly - 11, z - 3.5, 17, belly - 4, z + 3.5, DARK) for z in (-105, -84, -42, 0, 42, 84, 105)]
    frame += [box(-6, belly - 20, -6 + z, 6, belly - 11, 6 + z, DARK) for z in S] + \
             [box(-2, belly - 32, z - 2, 2, belly - 20, z + 2, SPIN) for z in S]
    cables = [tube((s * 13, belly - 8, z), (s * 4.5, -38, z), 2.4, SPIN) for s in (-1, 1) for z in (-105, -63, -21, 21, 63, 105)]
    bar = [box(-7, -46, -116, 7, -38, 116, DARK), box(-3, -38.4, -112, 3, -35.6, 112, SPIN)]
    for z in S:
        for dz in (-15, 15):
            zz = z + dz
            bar += [box(-10, -55, zz - 6.5, 10, -46, zz + 6.5, DARK), box(-9, -57, zz - 5.5, 9, -55, zz + 5.5, SOOT),
                    box(-10.6, -53, zz - 7, -9, -45, zz - 5.4, RED), box(9, -53, zz + 5.4, 10.6, -45, zz + 7, RED)]
            bar += [rbox(s * 11, -51, zz, 2, 12, 8, [0, 0, s * 8], SPIN) for s in (-1, 1)] + \
                   [tube((s * 4.5, -46, zz), (s * 9.6, -52, zz), 2.2, SPIN) for s in (-1, 1)]
    bones += [
        bone("sling_hook", "fuselage", [0, belly - 4, 0], frame),
        bone("sling_cables", "fuselage", [0, belly - 6, 0], cables),
        bone("sling_rig_clamp", "fuselage", [0, -38, 0], bar)
    ]

    meta = {
        "id": "mi26_halo", "name": "Mil Mi-26 Halo Strategic Heavy-Lift", "tier": 3,
        "payload": "up to 3 Titans (or 2 Titans + 2 Exoframes) on ventral spreader bar; giant walkable cargo hold fits vehicles",
        "hull_rgb": (112, 120, 88), "belly_rgb": (74, 78, 60), "seat_capacity": 4 + 12 + 12,
        "decks": {"cabin_deck": [[-26, FL, -60], [26, FL, 95]], "flight_deck": [[-20, 38, -136], [20, 38, -95]],
                  "sling_hang_zone": [[-40, -150, -130], [40, -50, 130]]},
        "seats": {"pilot": [-12, 53.5, -120], "copilot": [12, 53.5, -120], "flight_engineer": [-12, 53.5, -102],
                  "titan_hang_a": [0, -118, -84], "titan_hang_b": [0, -118, 0], "titan_hang_c": [0, -118, 84]},
        "extra": [
            "Authentic Mil Mi-26 Halo: Giant 8-blade titanium rotor, 5-blade heavy tail rotor, wide-body strategic cargo hold with hydraulic rear loading ramp, twin 11,400hp Lotarev D-136 turboshafts, tandem sponson gear bogies.",
            "Belly is at y=18 px; heavy sling rig hidden in fly/idle clips."
        ],
        "swings": [("rear_ramp", [0, FL, 95], [0, FL + 2, 155], [30, 0, 0], 2, 1, 10)],
        "scale": 0.5, "bounds_w": 30, "bounds_h": 16, "bounds_off": [0, 4, 0], "view": (35, -22)
    }
    return bones, meta


def scale3(v): return [x * K for x in v]


def mi26_anims():
    flat, gone = {}, {b: {"scale": [0, 0, 0]} for b in ("sling_hook", "sling_cables", "sling_rig_clamp")}
    for i in range(1, 9):
        flat[f"main_blade_{i}_droop"] = {"rotation": [0, 0, -M.DROOP]}; flat[f"main_blade_{i}_tip"] = {"rotation": [0, 0, -(M.TIP_DROOP + 2)]}
    shown = {b: {"scale": [1, 1, 1]} for b in gone}
    shut = {"rear_ramp": {"rotation": [0, 0, 0]}}
    rotors = spin({"main_rotor": 1, "tail_rotor": 0}, 0.4); rotors["tail_rotor"]["rotation"]["0.4"] = [720, 0, 0]
    return anim_file("mi26_halo", {
        "idle": {"loop": True, "bones": {**gone, **shut}},
        "fly": {"loop": True, "animation_length": 0.4, "bones": {**rotors, **flat, **gone, **shut}},
        "sling": {"loop": True, "animation_length": 0.4, "bones": {**rotors, **flat, **shut, **shown}},
        "cargo_open": {"loop": True, "bones": {**gone, "rear_ramp": {"rotation": [30, 0, 0]}}}})


# ============================================================ 6x6 recovery truck
def recovery():
    src, _ = G.hauler()
    keep = [b for b in src if b["name"] not in ("cargo_deck", "drop_side_l", "drop_side_r", "tailgate", "rear_ladder", "cargo_straps")]
    body = next(b for b in keep if b["name"] == "body")
    body["locators"] = {"seat_driver": [-10, 47, -25], "seat_passenger": [10, 47, -25], "seat_centre": [0, 47, -25], "winch_hook": [0, 22, -80]}
    c = body["cubes"]; A = c.append
    # cab-roof light bar, front winch, tool lockers on a short subframe deck
    A(box(-16, 80.4, -34, 16, 83, -26, DARK))
    for i in range(8): A(box(-15 + i * 3.9, 83, -33, -12 + i * 3.9, 85, -27, RED if i % 2 else WHITE))
    A(box(-20, 28, -81, 20, 33, -75, DARK)); A(box(-12, 24, -80, 12, 31, -76, SPIN))
    A(box(-16, 22, -74, 16, 23.6, -70, SPIN))                                              # roller fairlead
    c += [tube((s * 10, 30, -81), (s * 14, 22, -84), 2.2, DARK) for s in (-1, 1)] + [box(s * 11, 18, -88, s * 14, 22, -84, RED) for s in (-1, 1)]
    c += [box(-22, 24, -8, 22, 30, 70, DARK), box(-19, 30, -8, 19, 31.5, 70, WALK)]
    for s in (-1, 1):
        for z0 in (0, 22, 44):
            c += [wall(s, 19, 22.4, 31.5, 54, z0, z0 + 20, HULL), box(s * 22.4, 33, z0 + 1.5, s * 22.9, 52, z0 + 18.5, DOOR), box(s * 22.9, 42, z0 + 15, s * 23.6, 46, z0 + 17.5, DARK)]
        c += [box(s * 19, 54, 0, s * 22.4, 55, 64, DARK), tube((s * 18, 31.5, 70), (s * 18, 64, 70), 2, DARK)]
    c += [box(-5, 24, 70, 5, 31, 78, DARK), box(-3, 26, 78, 3, 30, 80, SPIN)]              # tow pintle
    c += [box(-14, 31.5, 22, 14, 56, 50, DARK)]                                           # crane pedestal under the turntable
    # rotating crane: turntable, cab, lattice boom, hook
    pv = (0, 58, 34)
    base = [box(-14, 56, 20, 14, 58, 52, DARK), box(-11, 58, 24, 11, 74, 48, HULL), box(-9, 60, 21, 9, 71, 24, GLASS), box(-12, 74, 24, 12, 76, 50, DARK),
            box(-8, 62, 46, 8, 80, 52, DARK)]                                                    # counterweight block
    ang = math.radians(40); d = (0, math.sin(ang), math.cos(ang)); u = (0, math.cos(ang), -math.sin(ang)); L = 96
    base_pt = (0, 68, 44); boom = []
    secs = []
    for i in range(9):
        t = i / 8; cc = tuple(base_pt[k] + L * t * d[k] for k in range(3)); h = 5 - 2.6 * t
        secs.append([tuple(cc[k] + (sx * h if k == 0 else 0) + sy * h * u[k] for k in range(3)) for sx, sy in ((-1, -1), (1, -1), (1, 1), (-1, 1))])
    boom += [tube(secs[0][i], secs[-1][i], 1.8, HULL) for i in range(4)]
    for i, s4 in enumerate(secs):
        boom += [tube(s4[j], s4[(j + 1) % 4], 1.0, DARK) for j in range(4)]
        if i < 8: boom += [tube(s4[j], secs[i + 1][(j + 1) % 4], 0.9, DARK) for j in range(4)]
    tip = tuple(base_pt[k] + L * d[k] for k in range(3))
    boom += [box(-3, tip[1] - 2, tip[2] - 2, 3, tip[1] + 3, tip[2] + 3, DARK)]
    hook = [tube((0, tip[1] - 2, tip[2] + 1), (0, tip[1] - 38, tip[2] + 1), 1.2, SPIN), box(-4, tip[1] - 46, tip[2] - 2.5, 4, tip[1] - 38, tip[2] + 4.5, DARK),
            box(-1.2, tip[1] - 54, tip[2] - 0.5, 1.2, tip[1] - 46, tip[2] + 2.5, SPIN), box(-3, tip[1] - 57, tip[2] - 0.5, 3, tip[1] - 54, tip[2] + 2.5, RED)]
    rot_lamp = [box(-2.5, 83, -2 - 30 + 0, 2.5, 87, 3 - 30, DARK), box(-1.5, 87, -29, 1.5, 90, -26, RED), box(-4, 85, -30, 4, 86, -26, WHITE)]
    bones = [b for b in keep] + [
        bone("crane_base", "body", pv, base), bone("crane_boom", "crane_base", base_pt, boom), bone("crane_hook", "crane_boom", tip, hook),
        bone("beacon", "body", [0, 87, -28], rot_lamp)]
    for s, sn in ((1, "l"), (-1, "r")):                                                         # outriggers: beam extends, jack drops
        bones += [bone("outrigger_" + sn, "body", [s * 14, 26, 50], [box(s * 12, 20, 46, s * 24, 26, 54, DARK)]),
                  bone("outrigger_jack_" + sn, "outrigger_" + sn, [s * 24, 26, 50], [box(s * 22, 14, 48, s * 25.6, 26, 52, SPIN), box(s * 20.5, 11, 46.5, s * 27, 14, 53.5, DARK)])]
    meta = {"id": "recovery_6x6", "name": "Heavy 6x6 Recovery Truck", "tier": 2,
            "payload": "recovers downed Titans/vehicles with a 40-degree lattice crane + front winch; carries no deck cargo",
            "hull_rgb": (200, 124, 40), "belly_rgb": (112, 80, 40), "seat_capacity": 3,
            "decks": {"subframe_deck": [[-19, 31.5, -8], [19, 31.5, 70]]},
            "seats": {"driver": [-10, 47, -25], "passenger": [10, 47, -25], "centre": [0, 47, -25], "winch_hook": [0, 22, -80],
                      "crane_tip_rest": [round(tip[0], 1), round(tip[1], 1), round(tip[2], 1)]},
            "extra": ["`outriggers_down` slides the beams out 14 px and drops the jacks 12 px; `crane_work` luffs the boom 20 deg and slews the turntable 30 deg."],
            "scale": 3.0, "bounds_w": 9, "bounds_h": 9, "bounds_off": [0, 2, 0], "view": (35, -18)}
    return bones, meta


def recovery_anims():
    wheels = {f"wheel_{n}": 0 for n in ("fl", "fr", "ml", "mr", "rl", "rr")}
    out = {"outrigger_l": {"position": [14, 0, 0]}, "outrigger_r": {"position": [-14, 0, 0]},
           "outrigger_jack_l": {"position": [0, -12, 0]}, "outrigger_jack_r": {"position": [0, -12, 0]}}
    return anim_file("recovery_6x6", {
        "idle": {"loop": True, "bones": {}},
        "drive": {"loop": True, "animation_length": 0.4, "bones": spin(wheels, 0.4)},
        "beacon": {"loop": True, "animation_length": 1.0, "bones": spin({"beacon": 1}, 1.0)},
        "outriggers_down": {"loop": True, "bones": out},
        "crane_work": {"loop": True, "animation_length": 6.0, "bones": {
            **out, "crane_boom": {"rotation": {"0.0": [0, 0, 0], "3.0": [-20, 0, 0], "6.0": [0, 0, 0]}},
            "crane_base": {"rotation": {"0.0": [0, 0, 0], "3.0": [0, 30, 0], "6.0": [0, 0, 0]}}}}})
