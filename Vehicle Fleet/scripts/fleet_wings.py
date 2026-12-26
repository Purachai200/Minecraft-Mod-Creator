"""Aircraft additions (16 px = 1 m): Mil Mi-24 Hind assault gunship and JAS 39 Gripen multirole fighter."""
import math
from fleet_common import *
from fleet_interior import wz
import fleet_mi17 as M


def lerp(a, b, t): return a + (b - a) * t


def skin(out, z0, z1, hw, yb, yt, c=3, mat=HULL, belly=BELLY, cx=0):
    """Fuselage slice with 45 deg chamfered corners (octagonal section)."""
    c = min(c, (yt - yb) / 2 - 0.5, hw - 0.5)
    out += [box(cx - hw, yb + c, z0, cx + hw, yt - c, z1, mat), box(cx - hw + c, yt - c, z0, cx + hw - c, yt, z1, mat), box(cx - hw + c, yb, z0, cx + hw - c, yb + c, z1, belly)]
    for s in (-1, 1):
        out += [rbox(cx + s * (hw - c / 2), yt - c / 2, (z0 + z1) / 2, c * 1.4142, 0.9, z1 - z0, [0, 0, s * 45], mat),
                rbox(cx + s * (hw - c / 2), yb + c / 2, (z0 + z1) / 2, c * 1.4142, 0.9, z1 - z0, [0, 0, -s * 45], belly)]


def canopy(out, z0, z1, y0, h, hw, rake=8):
    """Framed greenhouse: side and roof panes, chamfered shoulder panes, raked windscreen, frame hoops."""
    out += [box(s * (hw - 0.5), y0, z0, s * hw, y0 + h - 3, z1, GLASS) for s in (-1, 1)]
    out += [box(-hw + 2.6, y0 + h - 0.6, z0 + 1, hw - 2.6, y0 + h, z1, GLASS)]
    out += [rbox(s * (hw - 1.4), y0 + h - 1.6, (z0 + z1) / 2, 4.2, 0.5, z1 - z0, [0, 0, s * 45], GLASS) for s in (-1, 1)]
    out += [rbox(0, y0 + h / 2, z0 - rake / 2, 2 * hw - 1, math.hypot(h, rake), 0.6, [-math.degrees(math.atan2(rake, h)), 0, 0], GLASS)]
    for z in (z0, z1):
        out += [box(s * (hw - 0.2), y0, z - 0.6, s * (hw + 0.3), y0 + h - 3, z + 0.6, DARK) for s in (-1, 1)] + [box(-hw + 2.6, y0 + h - 0.2, z - 0.6, hw - 2.6, y0 + h + 0.3, z + 0.6, DARK)]
    out += [box(-0.5, y0 + h - 0.2, z0, 0.5, y0 + h + 0.3, z1, DARK)]


def swept(out, s, x0, x1, n, zl, zt, y, t0, t1, mat=HULL, belly=None):
    """Swept surface as n spanwise strips; zl(x) / zt(x) = leading / trailing edge."""
    for i in range(n):
        xa, xb = lerp(x0, x1, i / n), lerp(x0, x1, (i + 1) / n); xm = (xa + xb) / 2; t = lerp(t0, t1, (i + 0.5) / n)
        out.append(box(s * xa, y - t / 2, zl(xm), s * xb, y + t / 2, zt(xm), mat, **({"down": belly} if belly is not None else {})))


def rotor(bones, hub, n, r, mast_from, parent="fuselage", chord=8.5):
    """Main rotor: mast, swashplate, hub, n blades with rest droop (levelled by the `fly` clip)."""
    x, y0, z = hub
    mast = [box(-2.6, mast_from, z - 2.6, 2.6, y0 - 3, z + 2.6, DARK), box(-5.6, y0 - 3.5, z - 5.6, 5.6, y0 - 1.5, z + 5.6, DARK),
            box(-4.8, y0 - 1.5, z - 4.8, 4.8, y0 + 0.5, z + 4.8, SPIN), box(-5.4, y0 + 0.5, z - 5.4, 5.4, y0 + 4.5, z + 5.4, DARK), box(-3.4, y0 + 4.5, z - 3.4, 3.4, y0 + 6.5, z + 3.4, SPIN)]
    bones.append(bone("main_rotor", parent, hub, mast)); mid = r * 0.45; h = chord / 2
    for i in range(n):
        arm = f"main_blade_{i + 1}"
        bones += [bone(arm, "main_rotor", hub, [box(4.5, y0 - 1.8, z - 4, 10.5, y0 + 2.2, z + 4, DARK), tube((6.5, y0 - 3, z + 3.4), (6.5, y0 + 1.5, z + 3.4), 1.2, SPIN)], rotation=[0, 360 / n * i, 0]),
                  bone(arm + "_droop", arm, hub, [box(10.5, y0 - 1, z - h, mid, y0 + 0.6, z + h, BLADE)], rotation=[0, 0, M.DROOP]),
                  bone(arm + "_tip", arm + "_droop", [mid, y0, z], [box(mid, y0 - 1, z - h, r - 10, y0 + 0.6, z + h, BLADE), box(r - 10, y0 - 1, z - h, r, y0 + 0.6, z + h, TIP)], rotation=[0, 0, M.TIP_DROOP])]


def heli_anims(name, n):
    flat = {}
    for i in range(1, n + 1):
        flat[f"main_blade_{i}_droop"] = {"rotation": [0, 0, -M.DROOP]}; flat[f"main_blade_{i}_tip"] = {"rotation": [0, 0, -M.TIP_DROOP]}
    rot = spin({"main_rotor": 1, "tail_rotor": 0}, 0.3); rot["tail_rotor"]["rotation"]["0.3"] = [720, 0, 0]
    return anim_file(name, {"idle": {"loop": True, "bones": {}}, "fly": {"loop": True, "animation_length": 0.3, "bones": {**rot, **flat}}})


def gear(bones, name, top, axle, r, w, twin=False, parent="fuselage"):
    """Oleo leg from top to the axle + wheel bone `wheel_<name>` (spins about X)."""
    x, y, z = axle
    leg = [tube(top, (x * 0.92, y + 1, z), 2.4, DARK), tube((top[0], top[1] - 2, top[2]), (x * 0.92, y + 4, z), 1.5, SPIN), box(x * 0.92 - 1.4, y - 0.8, z - 0.8, x * 0.92 + 1.4, y + 0.8, z + 0.8, DARK)]
    tyres = wheel12(-w * 0.75, y, z, w, r, lugs=False, bolts=False) + wheel12(w * 0.75, y, z, w, r, lugs=False, bolts=False) if twin else wheel12(x, y, z, w, r, lugs=False, bolts=True)
    bones += [bone("gear_" + name, parent, list(top), leg), bone("wheel_" + name, "gear_" + name, [x, y, z], tyres)]


# ============================================================ Mil Mi-24 Hind
def hind():
    fus = []; A, X = fus.append, fus.extend
    # ---- nose and the stepped tandem cockpits ("double bubble")
    for z0, z1, hw, yb, yt in ((-140, -130, 4, 15, 23), (-130, -118, 7, 12, 27), (-118, -108, 9.5, 10, 29)): skin(fus, z0, z1, hw, yb, yt)
    skin(fus, -108, -84, 10.5, 10, 28); canopy(fus, -104, -86, 28, 11, 8.2)                        # weapons officer
    skin(fus, -84, -58, 11.5, 10, 38); canopy(fus, -80, -61, 38, 11, 8.6, rake=6)                  # pilot, a step higher
    for z, y in ((-92, 28), (-66, 38)): X([box(-3.2, y - 6, z, 3.2, y + 6, z + 2, INTER), box(-2.4, y + 6, z + 0.2, 2.4, y + 9.5, z + 1.8, INTER)])   # armoured seats
    X([cbox(0, 8.6, -122, 5.4, 4.2, 6.5, DARK), tube((0, 8, -125), (0, 6.6, -136), 1.7, SPIN), cbox(-6.6, 8.6, -112, 5, 5, 9, DARK), box(-8, 7, -116.9, -5.2, 10.2, -116.5, GLASS),
       cbox(6.4, 9, -110, 4, 4, 7, DARK), tube((5, 24, -138), (5, 24, -153), 0.9, SPIN), box(4.4, 23, -140, 5.6, 25, -137, DARK)])      # chin gun, sight, radio pod, air-data boom
    # ---- troop cabin: hollow, windows both sides
    A(box(-13, 8, -58, 13, 10, 20, BELLY, up=INTER)); A(box(-13, 44, -58, 13, 46, 20, HULL, down=INTER))
    A(box(-13, 10, -58, 13, 44, -56.4, INTER)); A(box(-13, 10, 18.4, 13, 44, 20, INTER))
    for s in (-1, 1):
        X(wz(s, 13, 10, 44, -56.4, 18.4, [(-50, -42, 27, 35, "win"), (-34, -26, 27, 35, "win"), (-10, -2, 27, 35, "win"), (6, 14, 27, 35, "win")]))
        X([rbox(s * 12, 45, -19, 3.4, 0.9, 78, [0, 0, s * 45], HULL), rbox(s * 12, 9, -19, 3.4, 0.9, 78, [0, 0, -s * 45], BELLY)])
        X([box(s * 13, 12, z, s * 13.3, 42, z + 0.6, DARK) for z in (-39, -21.6)] + [box(s * 13, 26.4, -39, s * 13.3, 27, -21, DARK), box(s * 13.3, 22, -24.6, s * 13.9, 23.4, -22.4, SPIN)])   # clamshell door
        X([box(s * 13, 6, -36, s * 15, 7.2, -24, DARK)])                                                                              # boarding step
        A(box(s * 2, 10, -50, s * 8, 15, 12, INTER))                                                                                  # back-to-back troop benches
        # ---- TV3-117 engines: dust-filter intakes, cowls, exhausts turned outboard
        X([box(s * 1, 46, -74, s * 12, 57, 6, HULL), rbox(s * 11, 56, -34, 3, 0.9, 80, [0, 0, s * 45], HULL), box(s * 3, 47.5, -80, s * 10, 55.5, -74, DARK),
           box(s * 4.8, 49.5, -82, s * 8.2, 53.5, -80, SPIN), rbox(s * 13.2, 51.5, -8, 5.5, 6.5, 11, [0, -s * 28, 0], SOOT), box(s * 12, 48, -52, s * 12.5, 55, -30, GRILLE)])
        # ---- stub wings with anhedral, two pylons and a wingtip ATGM rail each
        ca, sa = math.cos(math.radians(12)), math.sin(math.radians(12)); root = [s * 13, 31, -10]
        A(rbox(s * 33, 31, -10, 40, 2.6, 22, [0, 0, s * 12], HULL, pivot=root)); A(rbox(s * 33, 31.2, -20.5, 40, 1.6, 1.4, [0, 0, s * 12], DARK, pivot=root))
        for d, pod in ((15, 1), (29, 1)):
            x, y = s * (13 + d * ca), 31 - d * sa
            X([box(x - 0.9, y - 5, -18, x + 0.9, y - 1, -2, DARK), cbox(x, y - 8.2, -10, 6.4, 6.4, 26, DARK), cbox(x, y - 8.2, -23.3, 5.6, 5.6, 0.8, GRILLE),
               cbox(x, y - 8.2, 4.6, 4.4, 4.4, 3.4, DARK)])                                                                            # 32-round rocket pod
        x, y = s * (13 + 40 * ca), 31 - 40 * sa
        X([box(x - 0.7, y - 10, -21, x + 0.7, y + 1.4, 1, HULL)] + [cbox(x + dx, y - 8.6, -11, 2.8, 2.8, 24, HULL) for dx in (-2.4, 2.4)] + [cbox(x + dx, y - 8.6, -23.2, 2.2, 2.2, 0.6, RED) for dx in (-2.4, 2.4)])
        A(box(x - 0.6, y + 1.4, -12, x + 0.6, y + 3.2, -8, RED if s > 0 else GREEN))
    X([box(-12, 46, 6, 12, 54, 30, HULL), box(-4, 57, -42, 4, 61, -4, HULL), box(-3.4, 57, 8, 3.4, 60.4, 14, DARK), box(-2.4, 60.4, 9, 2.4, 63.4, 13, SPIN)])   # APU fairing, rotor pylon, IR jammer
    # ---- tail boom, swept fin, stabilator, bumper
    for i in range(5):
        t0, t1 = i / 5, (i + 1) / 5
        skin(fus, 20 + 22 * i, 42 + 22 * i, lerp(10, 4, (t0 + t1) / 2), lerp(18, 35, (t0 + t1) / 2), lerp(46, 45, (t0 + t1) / 2), 2.4)
    for k in range(7): A(box(-1.6 + 0.25 * k, 45 + 6 * k, 124 + 4.2 * k, 1.6 + 0.25 * k, 51 + 6 * k, 152 + 2.4 * k - (4 if k == 6 else 0), HULL))
    X([box(-26, 38, 118, 26, 39.8, 130, HULL), tube((0, 34, 124), (0, 26, 132), 1.8, DARK), box(-1, 25, 130, 1, 26.6, 136, SPIN), box(-0.6, 87, 150, 0.6, 90, 153, RED),
       box(-4.6, 40, 60, -4, 44, 76, DARK), box(4, 40, 60, 4.6, 44, 76, DARK), tube((0, 46, 30), (0, 52, 100), 0.7, SPIN)])                # flare dispensers, HF wire
    bones = [bone("root", None, [0, 0, 0], []), bone("fuselage", "root", [0, 0, 0], fus, locators={"seat_pilot": [0, 34, -68], "seat_gunner": [0, 24, -94]})]
    rotor(bones, [0, 72, -20], 5, 138, 61)
    th = [5.4, 81, 152]
    tc = [box(2, th[1] - 2.4, th[2] - 2.4, 6.6, th[1] + 2.4, th[2] + 2.4, DARK), box(6.6, th[1] - 1.5, th[2] - 1.5, 8, th[1] + 1.5, th[2] + 1.5, SPIN)]
    for k in range(3):
        c = cbox(th[0] + 0.6, th[1] + 15.5, th[2], 1, 27, 4.2, BLADE); c["pivot"], c["rotation"] = list(th), [120 * k, 0, 0]; tc.append(c)
    bones.append(bone("tail_rotor", "fuselage", th, tc))
    for nm, s in (("l", 1), ("r", -1)): gear(bones, nm, (s * 12, 14, -6), (s * 19.5, 5.5, -4), 5.5, 4.6)
    gear(bones, "nose", (0, 11, -90), (0, 3.8, -92), 3.8, 2.6, twin=True)
    meta = {"id": "mi24_hind", "name": "Mil Mi-24 Hind Assault Gunship", "tier": 2, "seat_capacity": 6, "plane": False,
            "payload": "pilot + weapons officer in tandem cockpits, 4 troops in the cabin",
            "hull_rgb": (98, 106, 74), "belly_rgb": (150, 172, 188), "decks": {"cabin_deck": [[-12, 10, -56], [12, 10, 18]]},
            "seats": {"pilot": [0, 34, -68], "gunner": [0, 24, -94], "pax_a": [6, 18, -40], "pax_b": [-6, 18, -40], "pax_c": [6, 18, -8], "pax_d": [-6, 18, -8]},
            "extra": ["Mi-24V layout: stepped tandem canopies, twin TV3-117 with dust filters, 5-blade main rotor (r 138 px), 3-blade tail rotor on the left of the swept fin, "
                      "anhedral stub wings with 4 rocket pods and wingtip ATGM rails (decorative), light-blue underside."],
            "scale": 0.72, "bounds_w": 19, "bounds_h": 11, "bounds_off": [0, 3, 0], "view": (35, -22)}
    return bones, meta


def hind_anims(): return heli_anims("mi24_hind", 5)


# ============================================================ JAS 39 Gripen
def gripen():
    fus = []; A, X = fus.append, fus.extend
    for z0, z1, hw, yb, yt in ((-116, -108, 1.7, 30.8, 34.4), (-108, -98, 3.4, 29, 36.5), (-98, -86, 5.4, 27, 38.5), (-86, -76, 7, 25.5, 40), (-76, -44, 8.5, 24, 41),
                               (-44, -20, 10, 23, 45), (-20, 40, 11.5, 22, 46), (40, 72, 10.5, 23, 45), (72, 96, 8.6, 25.5, 43)): skin(fus, z0, z1, hw, yb, yt, 3.2)
    skin(fus, 96, 110, 7.2, 27, 41, 3, DARK, DARK); A(box(-5, 29, 109.6, 5, 39, 110.6, SOOT)); A(box(-7.8, 26.4, 94, 7.8, 41.6, 97, SPIN))        # afterburner nozzle + ring
    X([tube((0, 32.6, -116), (0, 32.6, -131), 0.8, SPIN), box(-4.2, 46, -40, 4.2, 49.5, 46, HULL), box(-3, 49.5, -38, 3, 51, 20, HULL)])               # pitot, dorsal spine
    # ---- bubble canopy, ejection seat, HUD
    canopy(fus, -70, -46, 41, 9.5, 7.2, rake=9)
    X([rbox(0, 46.4, -41.6, 12, 0.6, 10.4, [-28, 0, 0], GLASS), box(-3.4, 30, -54, 3.4, 45, -51.6, INTER), box(-2.6, 45, -53.8, 2.6, 48.6, -51.8, INTER),
       box(-2, 42, -69.4, 2, 45.6, -69, GLASS), box(-6, 38, -72, 6, 41.4, -68, DARK)])
    for s in (-1, 1):
        # ---- side intakes with splitter plates, canards on the intake shoulders
        X([box(s * 8.5, 27, -52, s * 15.2, 40, -20, HULL), box(s * 9.6, 28.2, -52.5, s * 14.4, 38.8, -52, DARK), box(s * 8.7, 25.6, -59, s * 9.3, 41.4, -50, HULL),
           box(s * 10, 25, -20, s * 14.4, 42.5, 14, HULL), rbox(s * 14.2, 39.6, -36, 2.6, 0.8, 32, [0, 0, s * 45], HULL)])
        swept(fus, s, 15, 37, 5, lambda x: -47 + (x - 15) * 0.95, lambda x: -23 + (x - 15) * 0.12, 40.4, 2.0, 1.1)
        # ---- cropped delta wing, elevon line, tip rail + missile, two pylons
        swept(fus, s, 11.5, 68, 12, lambda x: -18 + (x - 11.5) * 1.44, lambda x: 85 - (x - 11.5) * 0.14, 31, 3.4, 1.4, belly=BELLY)
        X([box(s * 14, 32.2, 70, s * 64, 32.7, 71, DARK), box(s * 67, 29.8, 58, s * 69.6, 32.4, 84, DARK), cbox(s * 71, 31, 66, 2.4, 2.4, 42, WHITE), cbox(s * 71, 31, 44.4, 1.6, 1.6, 1.4, DARK),
           cbox(s * 71, 31, 84, 7, 0.5, 6, WHITE), cbox(s * 71, 31, 84, 0.5, 7, 6, WHITE), box(s * 69.6, 30.4, 60, s * 70.2, 31.8, 63, RED if s > 0 else GREEN)])
        X([box(s * 30 - 0.8, 24.6, 22, s * 30 + 0.8, 29.6, 46, DARK), cbox(s * 30, 21.6, 32, 5, 5, 40, DARK), cbox(s * 30, 21.6, 10.6, 3.4, 3.4, 3, SPIN),
           cbox(s * 30, 21.6, 50, 9, 0.6, 5, DARK), cbox(s * 30, 21.6, 50, 0.6, 9, 5, DARK)])                                              # guided bomb
        X([box(s * 48 - 0.7, 26.4, 42, s * 48 + 0.7, 30, 62, DARK), cbox(s * 48, 24.6, 50, 2.6, 2.6, 40, WHITE), cbox(s * 48, 24.6, 68, 7, 0.5, 5, WHITE), cbox(s * 48, 24.6, 68, 0.5, 7, 5, WHITE)])
        X([box(s * 4, 20.6, 60, s * 4.8, 23, 92, HULL), box(s * 11.6, 30, 86, s * 12.4, 36, 100, DARK)])                                  # ventral strakes, airbrakes
    X([box(11.6, 27, -30, 12.2, 29.4, -22, DARK), box(-1, 14.6, -6, 1, 22, 26, DARK)])                                                    # gun port, tank pylon
    for z0, z1, hw in ((-22, -12, 2.2), (-12, 32, 3.6), (32, 44, 2.2)): skin(fus, z0, z1, hw, 18.2 - hw, 18.2 + hw, 1.2, HULL, HULL)       # centreline drop tank
    # ---- swept fin with RWR pod
    for k in range(8): A(box(-1.5 + 0.1 * k, 46 + 5.5 * k, 34 + 7.4 * k, 1.5 - 0.1 * k, 51.5 + 5.5 * k, 101 + 2.3 * k, HULL))
    X([box(-1.7, 88.5, 90, 1.7, 91.5, 121, DARK), box(-0.5, 52, 96, 0.5, 86, 96.6, DARK), box(-0.6, 91.5, 116, 0.6, 93, 119, WHITE)])
    bones = [bone("root", None, [0, 0, 0], []), bone("fuselage", "root", [0, 0, 0], fus, locators={"seat_pilot": [0, 36, -60]})]
    gear(bones, "nose", (0, 25, -64), (0, 3.4, -66), 3.4, 2.2, twin=True)
    for nm, s in (("l", 1), ("r", -1)): gear(bones, nm, (s * 10.5, 24, 18), (s * 17, 4.6, 18), 4.6, 3.6)
    meta = {"id": "jas39_gripen", "name": "JAS 39 Gripen Multirole Fighter", "tier": 1, "seat_capacity": 1, "plane": True,
            "payload": "pilot only (single-seat fighter; stores are decorative)", "hull_rgb": (112, 118, 126), "belly_rgb": (150, 156, 164),
            "decks": {}, "seats": {"pilot": [0, 36, -60]},
            "extra": ["Delta-canard layout: side intakes with splitter plates, all-moving canards, cropped delta wing with tip rails, single afterburning engine, swept fin with RWR pod, "
                      "centreline drop tank. Flies with the fixed-wing model (needs a runway run to take off); the gear stays down."],
            "scale": 1.5, "bounds_w": 12, "bounds_h": 9, "bounds_off": [0, 2.5, 0], "view": (35, -22)}
    return bones, meta


def gripen_anims():
    w = {"wheel_nose": 0, "wheel_l": 0, "wheel_r": 0}
    return anim_file("jas39_gripen", {"idle": {"loop": True, "bones": {}}, "fly": {"loop": True, "bones": {}}, "taxi": {"loop": True, "animation_length": 0.4, "bones": spin(w, 0.4)}})
