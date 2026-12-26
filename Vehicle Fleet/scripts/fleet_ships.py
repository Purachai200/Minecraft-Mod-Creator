"""Three walkable patrol ships with empty gun pedestals (hard-points) for external cannons:
fast attack craft (FAC), offshore patrol vessel (OPV) and a stealth corvette."""
import math
from fleet_common import *
from fleet_interior import *

SLICE = 12


def make_hull(zb, zs, hw0, wl, deck_fn, bow_frac=0.40, stern_frac=0.12, flare=6, inner=None, zstop=None, fine=False, counter=0):
    """Hull as 12 px slices. inner = {'floor': y, 'ranges': [(za, zb)], 'hatches': [(xa, xb, za, zb)]} hollows those slices into a
    below-deck compartment (floor, side walls, deck slab with stair hatches). Returns (cubes, half-width fn, inner-clear half-width fn)."""
    L = zs - zb

    def B(z):
        t = (z - zb) / (bow_frac * L)
        if t < 1: return 3 + (hw0 - 3) * max(0.0, t) ** 0.62 + flare * (1 - max(0.0, t))
        s = (z - (zs - stern_frac * L)) / (stern_frac * L)
        return hw0 * (1 - 0.26 * s) if s > 0 else hw0

    def Hb(z): return max(2.0, B(z) - 5 - 10 * max(0.0, 1 - (z - zb) / (bow_frac * L))) - 3     # clear half width at the lower walls

    out, z = [], zb
    while z < (zstop or zs) - 0.01:
        z1 = min(z + SLICE, zstop or zs); zm = (z + z1) / 2; hw = B(zm); yt = deck_fn(zm)
        bow = max(0.0, 1 - (zm - zb) / (bow_frac * L)); hb = max(2.0, hw - 5 - 10 * bow)
        if inner and any(za <= z and z1 <= zz for za, zz in inner["ranges"]):
            f = inner["floor"]
            out += [box(-hb, 0, z, hb, f, z1, BELLY, up=WALK)]
            for s in (-1, 1):
                out += [wall(s, hb - 3, hb, f, wl, z, z1, BELLY), wall(s, hw - 3, hw, wl, yt - 3, z, z1, HULL), box(s * (hb - 3), wl - 2, z, s * hw, wl, z1, BELLY)]
            hole = next(((xa, xb, z, z1) for xa, xb, za, zz in inner["hatches"] if za <= z and z1 <= zz), None)
            out += slab(-hw, hw, z, z1, yt - 3, 3, hole)
        elif fine and bow > 0:                                    # half slices and a raked forefoot: the keel rises to the waterline at the stem
            for za, zc in ((z, (z + z1) / 2), ((z + z1) / 2, z1)):
                m = (za + zc) / 2; w = B(m); bw = max(0.0, 1 - (m - zb) / (bow_frac * L)); b2 = max(2.0, w - 5 - 10 * bw)
                yk = (wl - 1) * max(0.0, (bw - 0.5) / 0.5) ** 1.5
                if yk < 9: out.append(box(-max(2, b2 - 9), yk, za, max(2, b2 - 9), 10, zc, BELLY))
                out += [box(-b2, max(10, yk), za, b2, wl, zc, BELLY), box(-w, wl, za, w, yt, zc, HULL, up=WALK)]
        elif counter and z >= zs - counter - 0.01:                # stern counter: no keel, so the screw and rudder sit under the run
            out += [box(-hb, 11, z, hb, wl, z1, BELLY), box(-hw, wl, z, hw, yt, z1, HULL, up=WALK)]
        else:
            out += [box(-max(2, hb - 9), 0, z, max(2, hb - 9), 10, z1, BELLY), box(-hb, 10, z, hb, wl, z1, BELLY), box(-hw, wl, z, hw, yt, z1, HULL, up=WALK)]
        z = z1
    if not zstop: out.append(box(-B(zs) * 0.96, wl, zs, B(zs) * 0.96, deck_fn(zs - 1), zs + 1.2, HULL))        # transom
    return out, B, Hb


def rail(B, deck_fn, z0, z1, step=14, h=11, sides=(-1, 1)):
    out, z = [], z0
    pts = []
    while z < z1 + 0.01: pts.append(min(z, z1)); z += step
    for s in sides:
        for z in pts: out.append(tube((s * (B(z) - 1.6), deck_fn(z), z), (s * (B(z) - 1.6), deck_fn(z) + h, z), 1.1, SPIN))
        for a, b in zip(pts, pts[1:]):
            for hh in (h, h * 0.5): out.append(tube((s * (B(a) - 1.6), deck_fn(a) + hh, a), (s * (B(b) - 1.6), deck_fn(b) + hh, b), 0.8, SPIN))
    return out


# Flush gun rings sized for Superb Warfare emplacements (entity widths read from superbwarfare 0.8.9.2):
# mle_1934 4.5, mk_42 3.4, hpj_11 2.8, waveforce_tower 1.75, mortar 0.8, laser_tower 0.9, tow 0.5 blocks.
RING = {"heavy": 74, "large": 56, "medium": 46, "light": 20}      # ring diameter px = deck collider size
FITS = {"heavy": "mle_1934, mk_42, hpj_11, waveforce_tower, type_63", "large": "mk_42, hpj_11, waveforce_tower, type_63",
        "medium": "hpj_11, waveforce_tower, type_63", "light": "tow, laser_tower, mortar"}


def ring(name, x, y, z, cls, parent="hull"):
    """Octagonal deck ring, nothing higher than 0.7 px, so the gun entity stands flat on the pad's deck collider."""
    r = RING[cls] / 2; c = []
    for rr, m, h in ((r, DARK, 0.3), (r - 1.6, SPIN, 0.5), (r - 3.6, WALK, 0.7)):
        w = 2 * rr * math.tan(math.radians(22.5))
        for k in range(4): c.append(rbox(x, y + h / 2, z, 2 * rr, h + 0.01 * k, w, [0, 45 * k, 0], m))
    for k in range(8):                                                                           # holding-down bolts on the steel race
        a = math.radians(22.5 + 45 * k); c.append(cbox(x + (r - 0.8) * math.cos(a), y + 0.6, z + (r - 0.8) * math.sin(a), 1.1, 0.5, 1.1, DARK))
    c += [box(x - 0.8, y + 0.7, z - r + 4, x + 0.8, y + 0.75, z - r + 9, RED), box(x - 0.8, y + 0.7, z + r - 6, x + 0.8, y + 0.75, z + r - 4, WHITE)]   # red = bow index mark
    return bone(name, parent, [x, y, z], c, locators={name: [x, y, z]})


def gun(name, x, y, z, cls, facing, arc, pitch):
    """-> (ring bone, SPECS / vehicles.json entry). y = deck surface under the ring."""
    return ring(name, x, y, z, cls), {"bone": name, "pos": [x, y, z], "class": cls, "size": RING[cls] / 16, "fits": FITS[cls], "facing": facing, "arc": arc, "pitch": pitch}


def fittings(B, dk, zb, zs, wl, bulwark_to, strake=(None, None), anchor_z=None, counter=24):
    """Hull realism shared by the warships: bow bulwark, boot-topping, rubbing strake, anchors, jackstaff, rudder. Returns (cubes, prop bone)."""
    out = []; z = zb + 6
    while z < bulwark_to - 0.01:                                                                 # solid bulwark round the bow instead of open rails
        z1 = min(z + 6, bulwark_to); m = (z + z1) / 2
        for s in (-1, 1): out.append(box(s * (B(m) - 1.2), dk(m), z, s * B(m), dk(m) + 7, z1, HULL))
        z = z1
    out += [box(-B(zb + 3), dk(zb), zb, B(zb + 3), dk(zb) + 7, zb + 6, HULL), tube((0, dk(zb) + 7, zb + 2), (0, dk(zb) + 26, zb + 2), 0.9, SPIN)]
    w0, top = B(zb + 3), dk(zb) + 7; h = (top - wl) / 3
    for k, (f, d) in enumerate(((0.62, 4), (0.33, 8), (0.12, 12))):                              # raked, pointed stem ahead of the first slice
        out.append(box(-max(1.0, w0 * f), wl + k * h, zb - d, max(1.0, w0 * f), top, zb - d + 4, HULL))
    z = strake[0] if strake[0] is not None else zb + 24
    while z < (strake[1] or zs) - 0.01:
        z1 = min(z + SLICE, strake[1] or zs); m = (z + z1) / 2
        for s in (-1, 1):
            out += [box(s * B(m), wl - 0.6, z, s * (B(m) + 0.35), wl + 1.6, z1, DARK),           # boot-topping
                    box(s * B(m), dk(m) - 6, z, s * (B(m) + 0.9), dk(m) - 4, z1, DARK)]          # rubbing strake
        z = z1
    az = anchor_z if anchor_z is not None else zb + 30
    for s in (-1, 1):
        x = s * (B(az) + 0.4); y = dk(az) - 9
        out += [box(x - 0.5, y - 9, az - 1, x + 0.5, y + 1, az + 1, DARK), box(x - 0.6, y - 10.5, az - 4, x + 0.6, y - 8.5, az + 4, DARK),
                box(x - 0.6, y - 8.5, az - 4.6, x + 0.6, y - 5.5, az - 3.2, DARK), box(x - 0.6, y - 8.5, az + 3.2, x + 0.6, y - 5.5, az + 4.6, DARK),
                box(x - 1.2, y, az - 1.8, x + 1.2, y + 3, az + 1.8, SPIN)]                       # stockless anchor in its hawse pipe
    pz = zs - counter / 2 - 3
    out += [tube((0, 5.5, zs - counter - 6), (0, 5.5, pz), 1.6, SPIN), box(-1.2, 3, zs - counter - 8, 1.2, 11, zs - counter - 2, BELLY),      # shaft + A-bracket
            box(-0.9, 0.5, zs - 9, 0.9, 11, zs - 2, BELLY), tube((0, 11, zs - 5.5), (0, wl, zs - 5.5), 1.4, DARK)]                           # rudder + stock
    blades = [cbox(0, 5.5, pz, 2.6, 2.6, 2.4, SPIN)]
    for k in range(4):
        c = cbox(0, 5.5 + 3, pz, 2.2, 4.4, 0.7, SPIN); c["pivot"], c["rotation"] = [0, 5.5, pz], [0, 0, 90 * k + 20]; blades.append(c)
    return out, bone("prop", "hull", [0, 5.5, pz], blades)


def liferaft(x, y, z): return [box(x - 3, y, z - 6, x + 3, y + 5, z + 6, WHITE), box(x - 3.2, y + 2, z - 0.8, x + 3.2, y + 3, z + 0.8, DARK)]


def hpad(x0, x1, z0, z1, y, cz=None, cx=0):
    """Helideck: 'H' and ring in WHITE, edge safety net posts."""
    cz = cz if cz is not None else (z0 + z1) / 2
    c = [box(cx - 12, y + 0.05, cz - 14, cx - 9, y + 0.5, cz + 14, WHITE), box(cx + 9, y + 0.05, cz - 14, cx + 12, y + 0.5, cz + 14, WHITE), box(cx - 9, y + 0.05, cz - 1.5, cx + 9, y + 0.5, cz + 1.5, WHITE)]
    for a in range(0, 360, 20):
        r = 30; x, z = cx + r * math.cos(math.radians(a)), cz + r * math.sin(math.radians(a))
        c.append(box(x - 1.6, y + 0.05, z - 1.6, x + 1.6, y + 0.5, z + 1.6, WHITE))
    return c


def raked_bridge(cx, y, z, w, h, lean=12):
    return [rbox(cx, y + h / 2, z, w, h, 1, [lean, 0, 0], GLASS)] + [rbox(x, y + h / 2, z - 0.2, 1.4, h + 0.6, 1.4, [lean, 0, 0], HULL) for x in range(int(cx - w / 2), int(cx + w / 2) + 1, 12)]


def windows(s, x, y, z0, z1, h=7, w=7, gap=6, mat=WINDOW):
    return [box(s * x, y, z, s * (x + 0.8), y + h, z + w, mat) for z in range(int(z0), int(z1), w + gap)]


def finish(hull, extra, mounts, radar, name_meta, extra_bones=()):
    bones = [bone("root", None, [0, 0, 0], []), bone("hull", "root", [0, 0, 0], hull + extra, locators={m["bone"]: m["pos"] for m in name_meta["mounts"]}),
             *mounts, *extra_bones]
    if radar: bones.append(radar)
    return bones


# ============================================================ walkable parts
def tier(hw, z0, z1, yb, h, rooms, doors_z=(), front=(), back=(), stair=None, ceil_hole=None, only=None):
    """Deckhouse tier: walls with doors + window openings, furnished rooms split by bulkheads, ceiling slab (stair hole)."""
    if stair: ceil_hole = (stair[0], stair[1], stair[2] - 6, stair[3])                          # hole starts 6 px early so the player's head clears the slab on the first steps
    y1, out, ot = yb + h, [], [(zc - 7, zc + 7, yb, yb + DOOR_H, "door") for zc in doors_z]
    z = z0 + 8
    while z + 8 <= z1 - 4:
        if all(abs(z + 4 - zc) > 13 for zc in doors_z): ot.append((z, z + 8, yb + 14, yb + 27, "win"))
        z += 14
    for s in (-1, 1): out += wz(s, hw, yb, y1 - 2, z0, z1, ot)
    out += wx(z0 + T, -hw, hw, yb, y1 - 2, front, ext="north") + wx(z1, -hw, hw, yb, y1 - 2, back, ext="south")
    for i, (za, zb, kind) in enumerate(rooms):
        if i: out += wx(za, -hw + T, hw - T, yb, y1 - 2, [(-7, 7, yb, yb + DOOR_H, "door")])
        out += furnish(kind, hw - T - 1, yb, za + T, zb - T, side_only=only)
    out += slab(-hw, hw, z0, z1, y1 - 2, 2, ceil_hole, top=WALK, bot=INTER)
    if stair: out += stairs(*stair[:4], yb, y1)
    return out


def lower(rooms, dk, floor, Hb, hatch, end_open=None):
    """Below-deck compartments: bulkheads with doors (centre when wide, aisle side when narrow), furniture, hatch stairs."""
    out = []
    for za, zb, kind in rooms:
        hwr = min(Hb(za + 1), Hb(zb - 1)) - 1
        dx = (-7, 7) if hwr >= 22 else (-hwr + 1, min(0.0, -hwr + 15))
        out += wx(za, -(Hb(za) + 2), Hb(za) + 2, floor, dk(za) - 3, [(dx[0], dx[1], floor, floor + DOOR_H, "door")])
        if kind == "stairs": out += stairs(hatch[0], hatch[1], hatch[2] + 10, hatch[3], floor, dk(hatch[3]), n=int((dk(hatch[3]) - floor) // 4))   # 10 px landing under the hole, 4 px risers
        else: out += furnish(kind, hwr, floor, za + T, zb)
    za, zb, _ = rooms[-1]
    return out + wx(zb, -(Hb(zb) + 2), Hb(zb) + 2, floor, dk(zb) - 3, [(-7, 7, floor, end_open, "door")] if end_open else [])


def bollards(B, dk, zs):
    out = []
    for z in zs:
        for s in (-1, 1):
            x = s * (B(z) - 6); y = dk(z)
            out += [box(x - 1.4, y, z - 1.4, x + 1.4, y + 7, z + 1.4, DARK), box(x - 2.4, y + 6, z - 2.4, x + 2.4, y + 8, z + 2.4, DARK)]
    return out


# ============================================================ 1. Fast attack craft
def fac():
    D, zb, zs, hw0, wl = 44, -140, 140, 30, 18
    dk = lambda z: D + (4 if z < -96 else 0)
    inner = {"floor": 8, "ranges": [(-44, 112)], "hatches": [(1, 15, 16, 52)]}
    hull, B, Hb = make_hull(zb, zs, hw0, wl, dk, 0.45, inner=inner, fine=True, counter=24)
    ex = lower([(-44, 16, "bunks"), (16, 52, "stairs"), (52, 112, "engine")], dk, 8, Hb, (1, 15, 16, 52))
    ex += tier(17, 8, 68, D, 36, [(8, 68, "bridge")], doors_z=(24,), front=[(-13, 13, D + 12, D + 28, "win")], back=[(-7, 7, D, D + DOOR_H, "door")], only=-1)
    ex += H.solid(12, 50, 12, D + 36, D + 46, c=4) + [box(-13.4, D + 46, 12, 13.4, D + 48, 60, DARK, up=WALK)]
    for s in (-1, 1):
        ex += [box(s * 9, D, 72, s * 15, D + 36, 78, HULL), box(s * 9, D + 36, 72, s * 15, D + 41, 78, SOOT)]
        ex += liferaft(s * 21, D, 80) + [box(s * 8, D, 79, s * 16, D + 4, 89, DARK)]            # kept clear of the stern gun ring
        ex += [box(s * 15, D + 48, 20, s * 17, D + 54, 40, DARK, up=SPIN)]
    ex += rail(B, dk, -108, 128, 14) + [tube((-B(136) + 1.6, D, 136), (B(136) - 1.6, D, 136), 0.9, SPIN)]
    ex += [tube((0, D + 48, 32), (0, D + 92, 32), 3, DARK), tube((-12, D + 80, 32), (12, D + 80, 32), 1.4, DARK), box(-1.4, D + 92, 31, 1.4, D + 104, 33, RED),
           box(-5, D + 48, 14, 5, D + 54, 20, WHITE)]
    ex += bollards(B, dk, (-120, -34, 90, 126)) + [tube((0, D, 139), (0, D + 38, 139), 1.3, SPIN)]
    fit, prop = fittings(B, dk, zb, zs, wl, -108); ex += fit
    guns = [gun("mount_bow", 0, D, -66, "medium", 0, 280, [-8, 70]), gun("mount_stern", 0, D, 114, "medium", 180, 280, [-8, 70]),
            gun("mount_roof", 0, D + 48, 46, "light", 0, 360, [-15, 60])]
    mounts = [g[0] for g in guns]
    radar = bone("radar", "hull", [0, D + 104, 32], [box(-2.5, D + 104, 29.5, 2.5, D + 108, 34.5, DARK), box(-16, D + 108, 31, 16, D + 110.6, 33, HULL)])
    meta = {"id": "fac_patrol", "name": "Fast Attack Patrol Craft", "tier": 1, "seat_capacity": 6, "payload": "crew only; 3 SBW gun rings (2 medium for HPJ-11 / Type 63, 1 light on the pilothouse roof)",
            "hull_rgb": (120, 128, 136), "belly_rgb": (96, 48, 40), "seats": {"helm": [-8, D, 28], "co_helm": [-8, D, 40], "bunks": [7, 8, -20]},
            "decks": {"foredeck": [[-14, D + 4, -118], [14, D + 4, -97]], "foredeck_main": [[-20, D, -95], [20, D, 6]], "side_walkway_l": [[19, D, 6], [B(40) - 3, D, 120]], "side_walkway_r": [[-(B(40) - 3), D, 6], [-19, D, 120]],
                      "stern_deck": [[-22, D, 66], [22, D, 134]], "pilothouse_floor": [[-17, D, 9], [17, D, 55]], "pilothouse_roof": [[-16, D + 48, 12], [16, D + 48, 52]],
                      "lower_deck": [[-13, 8, -44], [13, 8, 112]]},
            "interior": ["lower deck (floor y=8): bunk room -44..16, stair hatch 16..52 (x 4..17), engine room 52..112", "pilothouse: bridge consoles, rear door, side doors"],
            "mounts": [g[1] for g in guns],
            "scale": 1.3, "bounds_w": 20, "bounds_h": 10, "bounds_off": [0, 3, 0], "view": (35, -22)}
    return finish(hull, ex, mounts, radar, meta, extra_bones=[prop]), meta


# ============================================================ 2. Offshore patrol vessel
def opv():
    D, zb, zs, hw0, wl = 44, -210, 210, 36, 18
    dk = lambda z: D + (14 if z < -96 else 0)
    inner = {"floor": 8, "ranges": [(-150, 102)], "hatches": [(8, 24, -66, -30)]}
    hull, B, Hb = make_hull(zb, zs, hw0, wl, dk, 0.38, inner=inner, fine=True, counter=24)
    ex = lower([(-150, -108, "stores"), (-108, -66, "bunks"), (-66, -14, "stairs"), (-14, 42, "mess"), (42, 102, "engine")], dk, 8, Hb, (8, 24, -66, -30))
    ex += step_run(2, -84, -96, 14, 26, D, D, D + 14, 2) + step_run(2, -84, -96, -26, -14, D, D, D + 14, 2)
    ex += tier(24, -84, -8, D, 36, [(-84, -8, "stairs")], doors_z=(-30,), front=[(-7, 7, D, D + DOOR_H, "door")],
               back=[(-7, 7, D, D + DOOR_H, "door")], stair=(-22, -6, -46, -18), ceil_hole=(-22, -6, -46, -18), only=-1)
    ex += tier(25, -66, -14, D + 36, 36, [(-66, -14, "bridge")], doors_z=(-40,), front=[(-21, 21, D + 48, D + 64, "win")], back=[(-7, 7, D + 36, D + 36 + DOOR_H, "door")], only=1)
    ex += [box(s * 25, D + 36, -66, s * 56, D + 38, -14, DARK, up=WALK) for s in (-1, 1)]
    for s in (-1, 1):
        ex += [tube((s * 56, D + 38, z), (s * 56, D + 49, z), 1.1, SPIN) for z in range(-66, -13, 12)] + [tube((s * 56, D + 49, -66), (s * 56, D + 49, -14), 0.9, SPIN), tube((s * 25, D + 49, -66), (s * 56, D + 49, -66), 0.9, SPIN)]
        ex += [box(s * 55, D + 49, -44, s * 56.4, D + 54, -40, RED if s > 0 else GREEN)]
    ex += [box(-23, D + 72, -68, 23, D + 74, -12, DARK, up=WALK)]
    ex += [rbox(0, D + 35, 8, 28, 70, 24, [-4, 0, 0], HULL, pivot=[0, D, 8]), rbox(0, D + 73, 8.4, 29, 6, 25, [-4, 0, 0], SOOT, pivot=[0, D, 8]),
           rbox(0, D + 50, 8.2, 29, 5, 25, [-4, 0, 0], WHITE, pivot=[0, D, 8]), rbox(0, D + 56, 8.3, 29.2, 3, 25.2, [-4, 0, 0], RED, pivot=[0, D, 8])]
    ex += [tube((0, D + 74, -40), (0, D + 112, -40), 3.2, DARK), tube((-16, D + 100, -40), (16, D + 100, -40), 1.4, DARK), box(-8, D + 112, -46, 8, D + 126, -34, WHITE)]
    ex += tier(26, 40, 88, D, 36, [(40, 88, "hangar")], doors_z=(64,), front=[(-7, 7, D, D + DOOR_H, "door")], back=[(-20, 20, D, D + 34, "door")])
    ex += [box(-34, D - 1, 88, 34, D, 204, DARK, up=WALK)] + hpad(-34, 34, 88, 204, D)
    for s in (-1, 1): ex += [box(s * 34, D, 90, s * 36, D + 2, 204, RED)] + [box(s * 33, D, z, s * 36, D + 5, z + 2, DARK) for z in range(92, 204, 22)]
    ex += rail(B, dk, -184, 36, 14) + rail(B, dk, 92, 205, 22, 5)
    for s in (-1, 1):
        ex += liferaft(s * 32, D, -2) + liferaft(s * 32, D, 12) + [tube((s * 34, D, 118), (s * 34, D + 30, 118), 2, DARK), tube((s * 34, D + 30, 118), (s * 27, D + 34, 118), 1.8, DARK)]
    ex += bollards(B, dk, (-190, -108, 64, 190))
    fit, prop = fittings(B, dk, zb, zs, wl, -184); ex += fit
    guns = [gun("mount_bow", 0, D + 14, -140, "medium", 0, 280, [-8, 75]), gun("mount_hangar", 0, D + 36, 64, "medium", 180, 300, [-5, 85]),
            gun("mount_waist_l", 24, D, 30, "light", 90, 180, [-10, 60]), gun("mount_waist_r", -24, D, 30, "light", -90, 180, [-10, 60]),
            gun("mount_bridge", 0, D + 74, -56, "light", 0, 360, [-10, 80])]                     # forward of the mast (the old pedestal sat inside it)
    mounts = [g[0] for g in guns]
    radar = bone("radar", "hull", [0, D + 126, -40], [box(-3, D + 126, -43, 3, D + 131, -37, DARK), box(-22, D + 131, -41.2, 22, D + 134.4, -38.8, HULL)])
    meta = {"id": "opv_cutter", "name": "Offshore Patrol Vessel", "tier": 2, "seat_capacity": 6, "payload": "crew + 1 helicopter on the helideck (Mi-17 / UH-60 can land); 5 SBW gun rings (2 medium, 3 light)",
            "hull_rgb": (206, 210, 214), "belly_rgb": (96, 44, 38), "seats": {"helm": [10, D + 36, -50], "co_helm": [-10, D + 36, -50], "captain": [0, D + 36, -30], "bunks": [21, 8, -80]},
            "decks": {"forecastle": [[-26, D + 14, -196], [26, D + 14, -96]], "main_deck": [[-28, D, -92], [28, D, 36]], "helideck": [[-34, D, 88], [34, D, 204]],
                      "tier1_floor": [[-28, D, -83], [28, D, -9]], "bridge_floor": [[-23, D + 36, -65], [23, D + 36, -15]], "bridge_wings": [[-56, D + 38, -66], [56, D + 38, -14]],
                      "bridge_roof": [[-23, D + 74, -68], [23, D + 74, -12]], "hangar_floor": [[-24, D, 41], [24, D, 87]], "lower_deck": [[-24, 8, -150], [24, 8, 102]]},
            "interior": ["lower deck (floor y=8): stores -150..-108, bunks -108..-42, stair hatch -42..-6 (x 8..22), mess/galley -6..42, engine room 42..102",
                         "tier 1: officers' cabins + stair to bridge; tier 2: bridge with consoles and wing doors; hangar aft of the funnel"],
            "mounts": [g[1] for g in guns],
            "scale": 0.95, "bounds_w": 30, "bounds_h": 14, "bounds_off": [0, 5, 0], "view": (35, -25)}
    return finish(hull, ex, mounts, radar, meta, extra_bones=[prop]), meta


# ============================================================ 3. Stealth corvette
def corvette():
    D, zb, zs, hw0, wl = 44, -260, 260, 42, 18
    dk = lambda z: D + (8 if z < -152 else 0)
    inner = {"floor": 8, "ranges": [(-152, 136)], "hatches": [(8, 24, -56, -20)]}
    hull, B, Hb = make_hull(zb, zs, hw0, wl, dk, 0.40, flare=10, inner=inner, fine=True, counter=24)
    ex = lower([(-152, -104, "bunks"), (-104, -56, "bunks"), (-56, -8, "stairs"), (-8, 40, "mess"), (40, 136, "engine")], dk, 8, Hb, (8, 24, -56, -20))
    ex += tier(28, -90, 60, D, 36, [(-90, -52, "officers"), (-52, -8, "stairs"), (-8, 24, "mess"), (24, 60, "stores")], doors_z=(-70, 40),
               front=[(-7, 7, D, D + DOOR_H, "door")], back=[(-7, 7, D, D + DOOR_H, "door")], stair=(-24, -8, -42, -14), ceil_hole=(-24, -8, -42, -14), only=-1)
    ex += tier(22, -70, -6, D + 36, 36, [(-70, -6, "bridge")], doors_z=(-38,), front=[(-18, 18, D + 48, D + 64, "win")], back=[(-7, 7, D + 36, D + 36 + DOOR_H, "door")], only=1)
    for s in (-1, 1): ex += [rbox(s * 31, D + 20, -15, 1.6, 40, 150, [0, 0, s * 10], HULL)]
    ex += [box(-23, D + 72, -72, 23, D + 74, -4, DARK, up=WALK)] + H.solid(4, 34, 14, D + 36, D + 106, c=5)
    for s in (-1, 1): ex += [rbox(s * 15, D + 92, 19, 1.4, 22, 20, [0, 0, s * 12], DARK)]
    ex += [box(-11, D + 106, 14, 11, D + 118, 24, WHITE), box(-8, D + 118, 15, 8, D + 122, 23, DARK), tube((0, D + 122, 19), (0, D + 148, 19), 1.6, SPIN)]
    ex += [box(-20, D, -152, 20, D + 2, -108, DARK, up=WALK)]
    for i in range(6):
        for j in range(4): ex.append(box(-17.5 + j * 9.5, D + 2, -148 + i * 7.2, -11.5 + j * 9.5, D + 2.8, -143 + i * 7.2, DARK))
    for s in (-1, 1):
        for k in range(4): ex.append(rbox(s * 33, D + 6 + (k % 2) * 6, 76 + (k // 2) * 6, 5, 5, 24, [-25, 0, 0], DARK))
        ex.append(box(s * 29, D, 68, s * 37, D + 6, 100, HULL))
    ex += tier(26, 104, 152, D, 36, [(104, 152, "hangar")], doors_z=(128,), front=[(-7, 7, D, D + DOOR_H, "door")], back=[(-20, 20, D, D + 34, "door")])
    ex += [box(-36, D - 1, 152, 36, D, 256, DARK, up=WALK)] + hpad(-36, 36, 152, 256, D, cz=204)
    for s in (-1, 1): ex += [box(s * 36, D, 154, s * 38, D + 2, 256, RED)]
    ex += rail(B, dk, -240, 56, 14) + rail(B, dk, 160, 250, 24, 5) + bollards(B, dk, (-240, -146, 90, 240))
    fit, prop = fittings(B, dk, zb, zs, wl, -240); ex += fit
    guns = [gun("mount_bow_main", 0, D + 8, -190, "large", 0, 300, [-8, 75]), gun("mount_ciws_fwd", 0, D + 74, -38, "medium", 0, 360, [-5, 85]),
            gun("mount_ciws_aft", 0, D + 36, 128, "medium", 180, 360, [-5, 85]),
            gun("mount_aux_l", 26, D, -99, "light", 90, 180, [-10, 60]), gun("mount_aux_r", -26, D, -99, "light", -90, 180, [-10, 60])]
    mounts = [g[0] for g in guns]
    radar = bone("radar", "hull", [0, D + 148, 19], [box(-3, D + 148, 16, 3, D + 152, 22, DARK), box(-20, D + 152, 18, 20, D + 155, 20, HULL)])
    meta = {"id": "corvette_stealth", "name": "Stealth Corvette", "tier": 3, "seat_capacity": 8, "payload": "crew + 1 helicopter on the helideck; 5 SBW gun rings: Mk 42 main gun ring on the foredeck, 2 HPJ-11 CIWS rings, 2 light",
            "hull_rgb": (112, 120, 128), "belly_rgb": (70, 44, 40), "seats": {"helm": [10, D + 36, -40], "co_helm": [-10, D + 36, -40], "captain": [0, D + 36, -20], "bunks": [27, 8, -130]},
            "decks": {"foredeck": [[-28, D + 8, -238], [28, D + 8, -156]], "main_deck_walkway_l": [[31, D, -150], [B(0) - 3, D, 104]], "main_deck_walkway_r": [[-(B(0) - 3), D, -150], [-31, D, 104]],
                      "vls_deck": [[-20, D + 2, -152], [20, D + 2, -108]], "helideck": [[-36, D, 152], [36, D, 256]], "tier1_floor": [[-28, D, -89], [28, D, 59]],
                      "bridge_floor": [[-20, D + 36, -69], [20, D + 36, -7]], "bridge_roof": [[-22, D + 74, -72], [22, D + 74, -4]], "hangar_floor": [[-24, D, 105], [24, D, 151]],
                      "lower_deck": [[-30, 8, -152], [30, 8, 136]]},
            "interior": ["lower deck (floor y=8): 2 bunk rooms -152..-56, stair hatch -56..-20 (x 8..22), mess/galley -20..40, engine room 40..136",
                         "tier 1: officers, stair to bridge, wardroom, stores; tier 2: bridge; hangar aft"],
            "mounts": [g[1] for g in guns],
            "scale": 0.72, "bounds_w": 38, "bounds_h": 14, "bounds_off": [0, 5, 0], "view": (35, -25)}
    return finish(hull, ex, mounts, radar, meta, extra_bones=[prop]), meta


def ships_anims(name):
    return lambda: anim_file(name, {"idle": {"loop": True, "bones": {"radar": {"rotation": [0, 0, 0]}}},
                                    "radar_spin": {"loop": True, "animation_length": 4.0, "bones": spin({"radar": 1}, 4.0)}})


def selfcheck():
    """Every gun ring must lie on its deck: inside the hull outline and clear of every solid cube above the ring (0.8 px up to 2 blocks)."""
    import fleet_navy as N, fleet_big as Bg
    for fn in (fac, opv, corvette, N.frigate, N.lcu, Bg.lpd, Bg.sub):
        bones, meta = fn()
        cubes = [c for b in bones if not b["name"].startswith(("mount_", "radar", "lamps")) for c in b.get("cubes", []) if "rotation" not in c]
        for m in meta["mounts"]:
            x, y, z = m["pos"]; r = m["size"] * 8; a = r * 0.72            # test the square inscribed in the octagon
            hit = [c for c in cubes if c["origin"][0] < x + a and c["origin"][0] + c["size"][0] > x - a and c["origin"][2] < z + a and c["origin"][2] + c["size"][2] > z - a
                   and c["origin"][1] < y + 32 and c["origin"][1] + c["size"][1] > y + 0.8]
            under = [c for c in cubes if c["origin"][0] <= x - a + 2 and c["origin"][0] + c["size"][0] >= x + a - 2 and abs(c["origin"][1] + c["size"][1] - y) < 0.01]
            print(f"{meta['id']:18s} {m['bone']:16s} {m['class']:6s} clear={'yes' if not hit else 'NO ' + str([(c['origin'], c['size']) for c in hit[:3]])} deck_under={'yes' if under else 'no'}")
            assert not hit, (meta["id"], m["bone"])


if __name__ == "__main__":
    selfcheck()
