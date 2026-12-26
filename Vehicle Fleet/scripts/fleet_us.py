"""US-style set (also fielded by Thailand): M1165 up-armoured Humvee with ring-mount .50 and UH-60 Black Hawk."""
import math
from fleet_common import *
import fleet_mi17 as M
from fleet_heavy import scale_bones

THAI = ((58, 74, 46), (40, 50, 34))          # Royal Thai Army dark olive
DESERT = ((178, 152, 108), (120, 100, 70))


# ============================================================ M1165 Humvee, Tier 1
def humvee():
    WX, W, R, FZ, RZ = 17, 7, 8, -27, 27
    body, deck, gate, turret = [], [], [], []
    A, X = body.append, body.extend
    for s in (-1, 1):
        A(box(s * 7, 12, -42, s * 11, 16, 44, DARK))                                           # frame
        for z in (FZ, RZ):
            A(box(s * 10, 6, z - 3, s * 15, 13, z + 3, DARK)); A(box(s * 14.5, 5, z - 2.5, s * 17.2, 12, z + 2.5, SPIN))   # portal hubs
            X([tube((s * 9, 9, z - 2), (s * 9.5, 18, z - 2), 1.6, SPIN)])
            A(box(s * 13.5, 18.2, z - 11, s * 20.5, 20.2, z + 11, HULL))                       # fender flare
        A(rbox(s * 15.6, 33.2, -33, 3, 2, 22, [0, 0, s * 35], HULL))
        A(box(s * 12, 20, -44, s * 17.5, 28, -22, HULL))
        A(box(s * 9, 24.5, -45.2, s * 13.2, 28.5, -44, WHITE)); A(box(s * 14, 22.5, -45.2, s * 16.6, 24.8, -44, RED))   # lamp, indicator
    A(box(-17.5, 14, -42, 17.5, 20, 44, BELLY)); A(box(-12, 28, -44, 12, 30, -22, HULL))
    A(rbox(0, 30.2, -34, 24, 1.4, 20, [-6, 0, 0], HULL))                                       # hood crown
    A(box(-12, 22, -45, 12, 28, -44, HULL, north=GRILLE)); A(box(-17.5, 16, -48, 17.5, 21, -44, DARK))
    A(box(-6, 17, -50, 6, 21, -48, SPIN)); A(box(-4, 17.4, -51.4, 4, 19.6, -50, SPIN))         # winch + fairlead
    for s in (-1, 1): A(box(s * 9, 14, -52, s * 11.4, 17, -48, RED))
    # armoured cab
    cz0, cz1 = -22, 16
    A(box(-17.5, 20, cz0, 17.5, 21.5, cz1, DARK))
    for s in (-1, 1):
        A(wall(s, 16.2, 17.8, 21.5, 33, cz0, cz1, HULL))
        A(box(s * 17.8, 22, cz0 + 1, s * 18.8, 32, cz1 - 1, DARK))                              # bolt-on armour appliqué
        for z in (-8, 2): A(box(s * 17.8, 22, z - 0.4, s * 19, 33, z + 0.4, DARK))              # door seams
        A(box(s * 18.8, 28, -17, s * 19.4, 30, -14, SPIN)); A(box(s * 18.8, 28, -4, s * 19.4, 30, -1, SPIN))   # handles
        A(box(s * 17.2, 33, cz0 + 1, s * 17.8, 41, -9, GLASS)); A(box(s * 17.2, 33, -7, s * 17.8, 41, 1.6, GLASS)); A(box(s * 17.2, 33, 3.6, s * 17.8, 41, cz1 - 1, GLASS))
        X([tube((s * 17.2, 33, z), (s * 17.2, 43, z), 1.8, HULL) for z in (cz0, -8, 2.5, cz1)])
        A(box(s * 20.4, 34, -24, s * 22.6, 40, -21.8, DARK)); A(box(s * 17.6, 36, -24, s * 20.4, 37, -23, DARK))   # mirrors
        A(wall(s, 12, 14, 21.5, 33, -30, -29, DARK))
    A(box(-16.5, 42.4, cz0, 16.5, 44, cz1, HULL)); A(box(-17.5, 41, cz0, 17.5, 42.4, cz1, DARK))
    A(rbox(0, 37.5, cz0 - 0.3, 33, 9.4, 0.9, [-14, 0, 0], GLASS)); A(rbox(0, 37.5, cz0 - 0.3, 1.4, 9.8, 1.4, [-14, 0, 0], HULL))
    A(box(-16, 33, cz1 - 0.6, 16, 41, cz1 + 0.4, GLASS)); A(box(-17.5, 21.5, cz1, 17.5, 33, cz1 + 2, HULL))
    A(box(-9, 44, -8, 9, 45.4, 4, DARK)); A(box(-8, 44, -7, 8, 44.8, 3, HULL))                # Low-profile armoured roof plate (no turret)
    A(box(-15, 21.5, -20, 15, 22.5, 15, INTER, up=WALK))
    for z, x in ((-12, -7), (-12, 7), (6, -7), (6, 7)):
        A(box(x - 4, 16, z - 4, x + 4, 18.6, z + 4, INTER))                                    # Low bucket seat cushion (pelvis sits right on cushion)
        A(rbox(x, 26, z + (4 if z < 0 else 5.4), 8, 11, 2.2, [-8, 0, 0], INTER))               # Armoured backrest
    A(box(-15, 25, -21.4, 15, 29, -17, INTER))                                                  # Dash console
    A(rbox(-7, 26.5, -15.5, 6.4, 0.9, 6.4, [-60, 0, 0], DARK))                                 # Steering wheel (LHD at x=-7)
    A(box(-2.4, 21.5, -14, 2.4, 26, 4, DARK))                                                   # Center tunnel / shifter
    for s in (-1, 1): X([tube((s * 14.5, 44, 12), (s * 14.5 + s * 2, 64, 17), 0.9, DARK)])     # whip antennas
    A(box(-3, 44, 13, 3, 47, 17, DARK))
    # bed
    deck += [box(-14, 20, 16, 14, 23, 44, DARK), box(-14, 23, 17, 14, 24, 43, PLATE)]
    for s in (-1, 1):
        deck += [wall(s, 14, 17.5, 21, 32, 16, 44, HULL), tube((s * 15.8, 32.6, 16), (s * 15.8, 32.6, 44), 1.8, DARK)] + dring(s * 12, 24, 24) + dring(s * 12, 24, 38)
        deck += [box(s * 16.2, 32, 18, s * 18.2, 40, 24, DARK), box(s * 17, 34, 25, s * 18.4, 38, 27, SPIN)]       # jerry can racks
    deck.append(box(-14, 24, 16, 14, 33, 17.2, DARK))
    gate += [box(-14, 24, 43.4, 14, 36, 45, HULL, north=PLATE), box(-14.3, 24, 43, -12.7, 36, 45.3, DARK), box(12.7, 24, 43, 14.3, 36, 45.3, DARK),
             box(-3, 31, 45, 3, 34, 45.8, SPIN)]
    X([box(s * 13, 20, 45, s * 17, 27, 47, DARK) for s in (-1, 1)])
    for s in (-1, 1): A(box(s * 12.6, 26, 45, s * 16.4, 31, 45.8, RED))
    bones = [bone("root", None, [0, 0, 0], []),
             bone("body", "root", [0, 0, 0], body, locators={"seat_driver": [-7, 29, -12], "seat_passenger": [7, 29, -12],
                                                              "seat_rear_l": [-7, 29, 6], "seat_rear_r": [7, 29, 6],
                                                              "exo_slot_centre": [0, 24, 30]}),
             bone("cargo_deck", "body", [0, 24, 30], deck), bone("tailgate", "cargo_deck", [0, 24, 44.2], gate)]
    for n, x, z, st in (("fl", WX, FZ, 1), ("fr", -WX, FZ, 1), ("rl", WX, RZ, 0), ("rr", -WX, RZ, 0)):
        p = [x, R, z]
        if st:
            bones += [bone("steer_" + n, "body", p, []), bone("wheel_" + n, "steer_" + n, p, wheel12(x, R, z, W, R))]
        else:
            bones.append(bone("wheel_" + n, "body", p, wheel12(x, R, z, W, R)))
    meta = {"id": "humvee_m1165", "name": "M1165 Up-Armoured Humvee", "tier": 1, "seat_capacity": 4, "payload": "1 Obsolete Exoframe (short bed)",
            "hull_rgb": (84, 92, 62), "belly_rgb": (56, 60, 42), "variants": {"thai": THAI, "desert": DESERT},
            "decks": {"cargo_deck": [[-14, 24, 17], [14, 24, 43]], "tailgate_open": [[-14, 24, 45], [14, 24, 57]]},
            "seats": {"driver": [-7, 29, -12], "passenger": [7, 29, -12], "rear_left": [-7, 29, 6], "rear_right": [7, 29, 6]},
            "extra": ["Clean 4-door up-armoured troop carrier configuration with low-profile roof plate and unobstructed cockpit view."],
            "swings": [("tailgate", [0, 24, 44.2], [0, 36, 44.2], [-90, 0, 0], 2, 1, 8)], "scale": 4.0, "bounds_w": 5, "bounds_h": 5, "view": (35, -18)}
    return bones, meta


def humvee_anims():
    w = {f"wheel_{n}": 0 for n in ("fl", "fr", "rl", "rr")}
    return anim_file("humvee_m1165", {
        "idle": {"loop": True, "bones": {"tailgate": {"rotation": [0, 0, 0]}}},
        "drive": {"loop": True, "animation_length": 0.4, "bones": {**spin(w, 0.4), "tailgate": {"rotation": [0, 0, 0]}}},
        "tailgate_open": {"loop": True, "bones": {"tailgate": {"rotation": [-90, 0, 0]}}}})


# ============================================================ UH-60 Black Hawk, Tier 1 aerial
KB = 0.8


def blackhawk():
    """Sikorsky UH-60 Black Hawk (16 px/m): 15.3m sleek combat assault fuselage, twin General Electric T700 turboshafts
    with circular particle separators and HIRSS upturned exhaust ducts, canted tail pylon (20 deg left tilt for lift),
    all-moving horizontal stabilator, ESSS stub wings with M261 rocket pods, FLIR chin turret, wire strike cutters,
    crashworthy armored bucket seats, and 4-blade titanium main rotor."""
    HW, FL, ROOF = 18, 8, 42
    fus, A = [], None
    A = fus.append; X = fus.extend

    def skin(z0, z1, hw, yb, yt, c=4):
        c = min(c, (yt - yb) / 2 - 0.5, hw - 0.5)
        X([box(-hw, yb + c, z0, hw, yt - c, z1, HULL),
           box(-hw + c, yt - c, z0, hw - c, yt, z1, HULL),
           box(-hw + c, yb, z0, hw - c, yb + c, z1, BELLY)])
        for s in (-1, 1):
            A(rbox(s * (hw - c / 2), yt - c / 2, (z0 + z1) / 2, c * 1.4142, 0.9, z1 - z0, [0, 0, s * 45], HULL))
            A(rbox(s * (hw - c / 2), yb + c / 2, (z0 + z1) / 2, c * 1.4142, 0.9, z1 - z0, [0, 0, -s * 45], BELLY))

    # 1. Aerodynamic Shovel Nose & Avionics Radome (Z: -126 to -94)
    # Nose deck slopes down sharply from windshield base (Y=24.5) to radome tip (Y=17) for 100% open pilot view!
    for z0, z1, hw, yb, yt in [
        (-126, -118, 5.0, 14, 21.5),
        (-118, -110, 8.5, 12, 23.0),
        (-110, -102, 12.5, 10, 24.0),
        (-102, -94, 15.8, FL, 24.8)
    ]:
        skin(z0, z1, hw, yb, yt, 3)

    # Chin sensor turret (AN/AAQ-16 / AN/ZSQ-2 FLIR electro-optical gimbal ball)
    A(rbox(0, 12.5, -114, 6.5, 6.5, 7.5, [0, 0, 0], DARK))
    A(box(-1.8, 11.0, -118.2, 1.8, 14.0, -117.2, GLASS))               # FLIR optical germanium sensor lens
    A(box(-2.5, 14.5, -115, 2.5, 16.0, -113, DARK))                    # Gimbal yoke mount

    # Dual forward pitot-static sensor booms on both nose cheeks
    for s in (-1, 1):
        X([tube((s * 9.5, 20.5, -112), (s * 12.0, 20.5, -128), 1.2, SPIN)])
        A(box(s * 9.0 - 0.5, 19.5, -114, s * 9.0 + 0.5, 21.5, -111, DARK)) # Probe base bracket

    # Wire Strike Protection System (WSPS): Upper windshield cutter, lower chin cutter
    A(box(-0.6, 42.0, -96, 0.6, 52, -92, DARK))                        # Upper triangular notched wire-cutter blade
    A(box(-2.5, 41.5, -97, 2.5, 43.0, -91, DARK))                       # Upper cutter base
    A(box(-0.6, 4.0, -104, 0.6, 12.5, -98, DARK))                       # Lower chin triangular wire-cutter blade
    A(box(-2.5, 11.5, -105, 2.5, 13.0, -98, DARK))                     # Lower cutter mount base

    # 2. Cockpit Shell & Windscreen Framing (Crystal-Clear Panoramic Forward Sector!)
    A(box(-HW + 2, FL, -94, HW - 2, FL + 1.2, 40, INTER, up=WALK))     # Cabin & cockpit floor
    skin(-94, 40, HW, 5.5, FL, 3.5)                                     # Contoured belly fairing

    # Lower cowl & windshield sill (Y=24.5 at Z=-94)
    A(box(-15.8, FL + 1.2, -95.6, 15.8, 24.5, -94, DARK))
    # Upper windshield brow at cabin roof crown (Y=41.5 at Z=-82)
    A(box(-16.0, 41.0, -84, 16.0, 42.6, -81.5, HULL))
    # Center windscreen divider pillar (-38 deg rake)
    A(rbox(0, 33.0, -88.0, 1.6, 17.5, 1.4, [-38, 0, 0], DARK))

    for s in (-1, 1):
        # Outer raked A-pillar frame
        A(rbox(s * 15.6, 33.0, -88.0, 1.5, 17.5, 1.4, [-38, 0, 0], DARK))
        # Main raked windshield panes (-38 deg rake, unobstructed forward visibility!)
        A(rbox(s * 7.8, 33.0, -88.0, 14.0, 17.0, 0.8, [-38, 0, 0], GLASS))
        # Windshield wiper arm
        A(rbox(s * 7.2, 32.0, -88.6, 0.9, 12.0, 0.6, [-38, 0, s * 6], DARK))
        # Lower chin footwell windows (looking directly down at landing LZ!)
        A(box(s * 5.0, 9.5, -94.0, s * 13.5, 19.5, -84.0, GLASS))
        A(box(s * 4.8, 8.8, -94.2, s * 13.7, 10.0, -83.8, DARK))      # Footwell frame
        # Cockpit doors with sliding inspection windows
        A(box(s * 15.8, FL + 1.2, -94, s * 17.5, 23.5, -68, HULL))     # Lower door sill
        A(box(s * 15.8, 37.5, -94, s * 17.5, ROOF, -68, HULL))         # Upper door lintel
        A(box(s * 16.4, 23.5, -90, s * 17.3, 37.5, -70, GLASS))        # Inspection window
        A(box(s * 16.8, 10.5, -88, s * 17.5, 12.5, -70, DARK))         # Pilot boarding footstep
        # Overhead green-tinted skylight panels
        A(rbox(s * 8.0, ROOF - 0.4, -77, 8.5, 0.8, 9.5, [0, 0, 0], GLASS))

        # Crew chief / Door gunner station windows
        A(box(s * (HW - 0.2), 20, -66, s * (HW + 0.35), 36, -50, GLASS))
        A(box(s * (HW + 0.0), FL + 1, -68, s * (HW + 0.5), ROOF - 2, -66, DARK)) # Window frame post
        A(box(s * (HW + 0.0), FL + 1, -50, s * (HW + 0.5), ROOF - 2, -48, DARK))
        # Gunner pintle mount socket & M240 / Minigun swivel
        X([tube((s * (HW + 0.2), FL + 6, -58), (s * (HW + 0.2), FL + 20, -58), 1.6, DARK)])
        A(box(s * (HW + 0.2), FL + 18, -60, s * (HW + 2.5), FL + 21, -56, DARK))

        # Sliding troop cabin doors on recessed rails
        A(box(s * (HW + 0.0), FL + 1.5, -46, s * (HW + 0.5), ROOF - 2, 8, DOOR))
        A(box(s * (HW + 0.3), 22, -34, s * (HW + 0.8), 34, -6, GLASS)) # Sliding door window
        A(box(s * (HW + 0.4), ROOF - 2, -48, s * (HW + 0.9), ROOF - 0.8, 14, DARK)) # Guide rails
        A(box(s * (HW + 0.4), FL + 0.8, -48, s * (HW + 0.9), FL + 2, 14, DARK))
        A(box(s * (HW + 0.4), 19, 6, s * (HW + 0.8), 23, 8, DARK))     # Door latch handle
        # Rear cabin observation window
        A(box(s * (HW + 0.1), 24, 14, s * (HW + 0.5), 34, 28, GLASS))
        A(box(s * (HW - 0.1), 23, 13, s * (HW + 0.3), 35, 29, DARK))   # Frame trim

    # Flat cabin roof (Z: -82 to 40)
    A(box(-16.0, ROOF - 1.4, -82, 16.0, ROOF, -66, HULL))
    for s in (-1, 1): A(wall(s, HW - 1.4, HW, FL, ROOF, -66, 40))
    A(box(-HW, ROOF - 1.4, -66, HW, ROOF, 40, HULL))
    A(box(-HW, FL, 40, HW, ROOF, 41.4, HULL))                          # Rear cabin bulkhead

    # 3. Cockpit Interior Furniture (Studio-Grade Military Detail)
    # Main instrument panel with glowing MFD displays & anti-glare shroud
    A(box(-15, FL + 2.0, -94.5, 15, FL + 14.0, -91.0, INTER))
    A(box(-15.2, FL + 14.0, -95.0, 15.2, FL + 15.8, -89.5, DARK))      # Glare shield hood
    for dx in (-11.0, -4.0, 4.0, 11.0):
        A(box(dx - 2.8, FL + 4.5, -94.8, dx + 2.8, FL + 12.5, -94.2, GLASS)) # MFD screens

    # Center avionics console & pedestal
    A(box(-3.5, FL + 1.2, -91, 3.5, FL + 8.5, -68, INTER))
    A(box(-2.8, FL + 8.5, -89, 2.8, FL + 9.8, -70, DARK))              # Radio / throttle heads

    # Overhead cockpit circuit breaker & switch panel on ceiling
    A(box(-7.0, ROOF - 2.2, -82, 7.0, ROOF - 0.6, -68, INTER))
    A(box(-5.5, ROOF - 2.8, -80, 5.5, ROOF - 2.2, -70, DARK))

    # Pilot (Right seat, sx = +8.5) & Copilot (Left seat, sx = -8.5) armored crashworthy bucket seats
    for s in (-1, 1):
        sx = s * 8.5
        # Seat base frame
        A(box(sx - 4.5, FL + 1.2, -83, sx + 4.5, FL + 4.5, -73, INTER))
        # Ergonomic cushion (cushion top at Y = 14.0 px, perfect pelvis support!)
        A(box(sx - 4.0, FL + 4.5, -82, sx + 4.0, FL + 6.0, -74, DARK))
        # High armored backrest
        A(box(sx - 4.5, FL + 4.5, -74.5, sx + 4.5, FL + 20, -72.0, INTER))
        # Armored side wings
        A(box(sx + s * 3.8, FL + 6.0, -80, sx + s * 4.8, FL + 17, -73, DARK))
        # Padded headrest
        A(box(sx - 2.8, FL + 20, -74.0, sx + 2.8, FL + 24, -72.0, DARK))
        # Cyclic flight control stick with handgrip
        X([tube((sx, FL + 2.0, -87), (sx, FL + 10.5, -87), 1.2, DARK)])
        A(box(sx - 0.7, FL + 10.5, -88, sx + 0.7, FL + 13.0, -86.2, DARK))
        # Collective lever
        A(box(sx + s * 4.8, FL + 2.0, -80, sx + s * 5.8, FL + 6.5, -72, DARK))

    # Cabin troop seats (4 folding crashworthy canvas seats along the cabin walls)
    for i, zc in enumerate((-8, 8, 22, 34)):
        s = -1 if i % 2 == 0 else 1
        A(box(s * 10 - 3.5, FL + 1.2, zc - 3.5, s * 10 + 3.5, FL + 5.5, zc + 3.5, INTER))
        A(box(s * 10 - 3.5, FL + 5.5, zc + 2.5, s * 10 + 3.5, FL + 18, zc + 4.2, INTER))

    # 4. Engine Nacelles (Twin GE T700) & HIRSS Thermal Exhaust Suppressors
    A(box(-12, ROOF, -42, 12, ROOF + 7.5, 16, HULL))                   # Central engine deck
    A(box(-7, ROOF + 7.5, -34, 7, ROOF + 13, -2, HULL))                # Central transmission doghouse
    A(box(-5.5, ROOF + 8, -36, 5.5, ROOF + 12.5, -34, GRILLE))          # Oil cooler forward intake screen
    for s in (-1, 1):
        cx = s * 14.8
        # Sponson engine cowlings
        X(shift(H.solid(-44, 18, 6.4, ROOF + 1, ROOF + 10, c=2.5), dx=cx))
        # Front circular air intake cowl with particle separator spinner cone
        A(box(cx - 5.8, ROOF + 2, -46, cx + 5.8, ROOF + 9.5, -44, HULL))
        A(box(cx - 4.5, ROOF + 3, -46.6, cx + 4.5, ROOF + 8.5, -45.8, GRILLE))
        A(rbox(cx, ROOF + 5.8, -47.2, 3.2, 3.2, 2.5, [0, 0, 0], SPIN))  # Bullet nose spinner
        # Hover Infrared Suppressor System (HIRSS) upturned thermal exhaust ducts
        A(rbox(cx + s * 1.5, ROOF + 6, 20, 6.2, 6.2, 10, [15, s * 22, 0], SOOT))
        A(rbox(cx + s * 1.5, ROOF + 6, 24, 4.8, 4.8, 4, [15, s * 22, 0], DARK))  # Core exhaust nozzle
        A(box(s * 10, ROOF + 3, 20, s * 18, ROOF + 9, 28, SOOT))        # Thermal heat shields
        # Engine maintenance access cowl latches
        A(box(cx - 5, ROOF + 10, -28, cx + 5, ROOF + 10.6, -12, DARK))

    # Avionics spine & blade antennas
    A(box(-1.2, ROOF + 7.5, 4, 1.2, ROOF + 12.5, 18, DARK))
    A(box(-1.6, ROOF + 12.5, 5, 1.6, ROOF + 14, 12, DARK))             # VHF/UHF blade antenna
    # AN/ALQ-144 "disco ball" omnidirectional IR jammer
    A(rbox(0, ROOF + 10, 24, 4.5, 5.5, 4.5, [0, 0, 0], DARK))
    A(rbox(0, ROOF + 13, 24, 3.8, 2.8, 3.8, [0, 0, 0], GLASS))         # Faceted quartz crystal prism

    # 5. Tail Boom, Canted Pylon, All-Moving Stabilator
    for z0, z1, hw, yb, yt in [
        (41, 56, 16.5, 11, 40),
        (56, 72, 13.8, 15, 38.5),
        (72, 88, 11.2, 20, 37.5),
        (88, 104, 8.8, 25, 36.5),
        (104, 118, 6.8, 28, 38.0)
    ]:
        skin(z0, z1, hw, yb, yt, 3)

    # Dorsal tail-rotor drive shaft cover fairing
    A(box(-2.0, 37.5, 41, 2.0, 40.5, 118, HULL))
    # Chaff / Flare Dispenser Buckets (M130) on tail boom flanks
    for s in (-1, 1):
        A(rbox(s * 9.5, 24, 64, 2.2, 5.5, 7.5, [0, s * 12, s * 25], DARK))
        A(box(s * 10.5, 23.5, 63, s * 11.0, 27.5, 69, SOOT))           # Firing block faces

    # Canted vertical tail pylon (canted 20 degrees to port/left, providing lift!)
    A(rbox(0, 56, 122, 3.4, 42, 15, [-22, 0, 20], HULL))
    A(rbox(0, 64, 128, 2.2, 26, 11, [-22, 0, 20], HULL))
    A(box(-1.4, 72, 116, 1.4, 74, 134, DARK))                          # Fin cap fairing
    A(box(-0.9, 74, 122, 0.9, 76.5, 132, RED))                          # Tail strobe beacon
    # Tail rotor gearbox on starboard side
    A(box(1.6, 62, 122, 5.2, 69, 130, DARK))
    # Tail bumper skid protecting tail rotor during flared landings
    X([tube((0, 24, 82), (0, 7.5, 86), 2.0, DARK)])
    A(box(-2.2, 6.5, 82, 2.2, 8.5, 96, DARK))                          # Ground contact shoe

    # All-Moving Horizontal Stabilator (at tail pylon base)
    A(box(-38, 29, 108, 38, 32, 126, HULL))                             # Stabilator wing slab
    A(box(-38, 29, 108, 38, 30.5, 110, DARK))                           # Leading edge de-ice boot
    for s in (-1, 1):
        A(box(s * 37, 28, 108, s * 38.5, 33, 126, HULL))               # Wingtip fence endplates

    # 6. ESSS Weapon Wings & M261 19-Tube Rocket Pods
    for s in (-1, 1):
        # Stub wing shoulder fairing & pylon
        A(box(s * HW, ROOF - 12, -14, s * (HW + 12), ROOF - 7, 2, HULL))
        X([tube((s * (HW + 12), ROOF - 9.5, -6), (s * 36, 24, -6), 2.0, DARK)]) # Wing strut
        A(box(s * 32, 23, -12, s * 38, 26, 0, HULL))                    # Weapon pylon
        # M261 19-round 70mm Hydra rocket pod
        px = s * 35
        X(shift(H.solid(-32, 12, 6.5, 13, 26, c=3), dx=px))
        A(box(px - 5.5, 14, -33, px + 5.5, 25, -31.5, DARK))           # Conical nose fairing
        # Recessed rocket tubes pattern
        for dx, dy in ((0, 0), (2.4, 0), (-2.4, 0), (1.2, 2.2), (-1.2, 2.2), (1.2, -2.2), (-1.2, -2.2)):
            A(box(px + dx - 0.8, 19.5 + dy - 0.8, -33.9, px + dx + 0.8, 19.5 + dy + 0.8, -33.2, DARK))
        # Wingtip navigation formation light
        A(box(s * 37.2, 24.4, -8, s * 38.4, 26.2, -4, RED if s > 0 else GREEN))

    fus_b = bone("fuselage", "root", [0, 0, 0], fus, locators={
        "seat_pilot": [8.5, 19.0, -78], "seat_copilot": [-8.5, 19.0, -78],
        "pax_a": [-10, 19.0, -10], "pax_b": [-10, 19.0, 16], "pax_c": [10, 19.0, -10], "pax_d": [10, 19.0, 16],
        "hook": [0, 6, -4], "exo_hang": [0, -60, 0]
    })

    # 7. Main Rotor Assembly (Mast, Titanium Hub, Swashplate, 4 Blades with Rest Droop)
    hub = [0, 68, -16]; y0 = hub[1]
    mast = [
        box(-2.5, ROOF + 12, hub[2] - 2.5, 2.5, y0 - 3, hub[2] + 2.5, DARK),
        # Stationary & rotating swashplate rings
        box(-5.5, y0 - 3.5, hub[2] - 5.5, 5.5, y0 - 1.5, hub[2] + 5.5, DARK),
        box(-4.8, y0 - 1.5, hub[2] - 4.8, 4.8, y0 + 0.5, hub[2] + 4.8, SPIN),
        # Rotor hub titanium center head & elastomeric dampers
        box(-5.2, y0 + 0.5, hub[2] - 5.2, 5.2, y0 + 4.5, hub[2] + 5.2, DARK),
        box(-3.5, y0 + 4.5, hub[2] - 3.5, 3.5, y0 + 6.0, hub[2] + 3.5, SPIN)
    ]
    bones = [bone("root", None, [0, 0, 0], []), fus_b, bone("main_rotor", "fuselage", hub, mast)]
    for i in range(4):
        arm = f"main_blade_{i + 1}"
        # Blade root cuff with pitch horn control link
        root_cuff = [
            box(4.5, y0 - 1.8, hub[2] - 4.2, 10.5, y0 + 2.2, hub[2] + 4.2, DARK),
            tube((6.5, y0 - 3.0, hub[2] + 3.5), (6.5, y0 + 1.5, hub[2] + 3.5), 1.2, SPIN)
        ]
        bones += [
            bone(arm, "main_rotor", hub, root_cuff, rotation=[0, 90 * i, 0]),
            bone(arm + "_droop", arm, hub, [box(10.5, y0 - 1.0, hub[2] - 4.5, 62, y0 + 0.6, hub[2] + 4.5, BLADE)], rotation=[0, 0, M.DROOP]),
            bone(arm + "_tip", arm + "_droop", [62, y0, hub[2]], [
                box(62, y0 - 1.0, hub[2] - 4.5, 126, y0 + 0.6, hub[2] + 4.5, BLADE),
                box(126, y0 - 1.0, hub[2] - 4.5, 138, y0 + 0.6, hub[2] + 4.5, TIP)
            ], rotation=[0, 0, M.TIP_DROOP])
        ]

    # 8. Starboard Canted Tail Rotor (4 Blades)
    th = [7.5, 65, 124]
    tcubes = [
        box(5.5, th[1] - 2.5, th[2] - 2.5, 9.2, th[1] + 2.5, th[2] + 2.5, DARK),
        box(9.2, th[1] - 1.5, th[2] - 1.5, 10.5, th[1] + 1.5, th[2] + 1.5, SPIN)
    ]
    for k in range(4):
        c = cbox(th[0] + 2.0, th[1] + 12.0, th[2], 1.0, 20, 3.8, BLADE)
        c["pivot"], c["rotation"] = list(th), [90 * k, 0, 0]
        tcubes.append(c)
    bones.append(bone("tail_rotor", "fuselage", th, tcubes))

    # 9. Heavy-Duty Crashworthy Landing Gear
    for nm, sx in (("l", 1), ("r", -1)):
        gear_cubes = [
            tube((sx * 17, 12, -18), (sx * 23.5, 6.5, -6), 2.6, DARK),
            tube((sx * 18, 30, -6), (sx * 23.5, 7.5, -6), 2.2, DARK),
            tube((sx * 20.5, 18, -6), (sx * 23.5, 7.5, -6), 1.6, SPIN),
            box(sx * 20 - 0.5, 14, -7.5, sx * 20 + 0.5, 18, -6.5, DARK)
        ]
        bones.append(bone("gear_" + nm, "fuselage", [sx * 22, 16, -6], gear_cubes))
        bones.append(bone("wheel_" + nm, "gear_" + nm, [sx * 24.5, 5.5, -6], wheel12(sx * 24.5, 5.5, -6, 5.0, 5.5, lugs=False, bolts=True)))

    # Tail wheel: vertical castoring fork + 12-sided wheel at Z = 84
    tw_cubes = [
        tube((0, 18, 83), (0, 6, 84), 2.0, DARK),
        box(-2.5, 5.5, 81.5, 2.5, 7.5, 86.5, DARK)
    ]
    bones.append(bone("gear_nose", "fuselage", [0, 18, 83], tw_cubes))
    bones.append(bone("wheel_nose", "gear_nose", [0, 3.6, 84], wheel12(1.5, 3.6, 84, 3.0, 3.6, lugs=False, bolts=False)))

    # 10. Ventral Exoframe / Cargo Sling Rig (Hidden unless loaded)
    bones += [
        bone("sling_hook", "fuselage", [0, 6, -4], [box(-1.4, 2.5, -5.5, 1.4, 6, -2.5, DARK)]),
        bone("sling_cables", "fuselage", [0, 3, -4], [tube((0, 3, -4), (0, -40, -4), 1.0, DARK)]),
        bone("sling_rig_clamp", "fuselage", [0, -40, -4], [box(-7, -45, -9, 7, -40, 1, DARK)])
    ]

    meta = {
        "id": "uh60_blackhawk", "name": "UH-60 Black Hawk Utility Helicopter", "tier": 1, "seat_capacity": 6,
        "payload": "1 Obsolete Exoframe on the ventral hook (Titan is too heavy); cabin seats 4 troops",
        "hull_rgb": (74, 82, 62), "belly_rgb": (50, 56, 42), "variants": {"thai": THAI, "desert": DESERT},
        "decks": {"cabin_deck": [[-14, FL, -50], [14, FL, 36]]},
        "seats": {
            "pilot": [8.5, 19.0, -78], "copilot": [-8.5, 19.0, -78],
            "pax_a": [-10, 19.0, -10], "pax_b": [-10, 19.0, 16], "pax_c": [10, 19.0, -10], "pax_d": [10, 19.0, 16],
            "exo_hang": [0, -60, 0]
        },
        "extra": [
            "Studio-grade UH-60 Black Hawk: 15.3m sleek fuselage, twin T700 turboshafts with circular particle separators and HIRSS upturned exhaust ducts, canted tail pylon (20 deg lift tilt), all-moving stabilator, ESSS stub wings with M261 rocket pods, FLIR chin ball, wire strike cutters, 4-blade titanium rotor.",
            "Pilot sits in the right seat (+X in model = -X in world). Sling rig is hidden (scale 0) in `idle`/`fly`; play `sling` while an Exoframe is hooked."
        ],
        "scale": 0.75, "bounds_w": 18, "bounds_h": 11, "bounds_off": [0, 3, 0], "view": (35, -22)
    }
    return bones, meta


def blackhawk_anims():
    gone = {b: {"scale": [0, 0, 0]} for b in ("sling_hook", "sling_cables", "sling_rig_clamp")}
    shown = {b: {"scale": [1, 1, 1]} for b in gone}
    flat = {}
    for i in range(1, 5):
        flat[f"main_blade_{i}_droop"] = {"rotation": [0, 0, -M.DROOP]}; flat[f"main_blade_{i}_tip"] = {"rotation": [0, 0, -M.TIP_DROOP]}
    rot = spin({"main_rotor": 1, "tail_rotor": 0}, 0.3); rot["tail_rotor"]["rotation"]["0.3"] = [720, 0, 0]
    return anim_file("uh60_blackhawk", {
        "idle": {"loop": True, "bones": gone},
        "fly": {"loop": True, "animation_length": 0.3, "bones": {**rot, **flat, **gone}},
        "sling": {"loop": True, "animation_length": 0.3, "bones": {**rot, **flat, **shown}}})
