"""Builds exoframe.geo.json: the OBSOLETE-style exoframe (boxy open cockpit tub, plantigrade legs, exposed hydraulics,
rear power pack) plus every armor set (tools/armor_sets/<set_id>.py), weapons, validation and the UV manifest.

Pipeline: build_exoframe_geo.py -> build_exoframe_anims.py -> generate_high_fidelity_textures.py
          -> scratch/build_weapon_textures_and_uvs.py (repacks weapon UVs into y 736+ and paints them).
"""
import json
import math
import os
import sys

sys.path.insert(0, os.path.dirname(__file__))
from armor_sets import load_all                       # noqa: E402
from armor_sets._common import *                       # noqa: E402,F401,F403  (primitives, Anchors, rider envelope)

HERE = os.path.dirname(__file__)
OUT = os.path.normpath(os.path.join(HERE, "..", "src/main/resources/assets/obsolete/geo/exoframe.geo.json"))

# Bone hierarchy: (name, parent, pivot, default uv). Pivots are final; joints are the animation contract.
BONES = [
    ('root', None, [0, 0, 0], None),
    ('pelvis', 'root', [0, 18, 0], [0, 0]),
    ('pelvis_wheel', 'pelvis', [0, 16.8, 3.6], [50, 0]),
    ('torso', 'pelvis', [0, 20, 0], [0, 50]),
    ('upper_back_seat', 'torso', [0, 25, 3.5], [80, 50]),
    ('head', 'torso', [0, 32, -1], [160, 0]),
    ('armor_head', 'head', [0, 32, -1], [200, 0]),
    ('armor_head_usmc', 'head', [0, 32, -1], [260, 0]),
    ('armor_head_dome', 'head', [0, 32, -1], [330, 0]),
    ('armor_head_votoms', 'head', [0, 32, -1], [400, 0]),
    ('armor_head_hood', 'head', [0, 32, -1], [400, 170]),
    ('armor_chest', 'torso', [0, 20, 0], [200, 50]),
    ('armor_chest_usmc', 'torso', [0, 20, 0], [260, 50]),
    ('armor_chest_cerberus', 'torso', [0, 20, 0], [330, 50]),
    ('armor_chest_hood', 'torso', [0, 20, 0], [400, 220]),
    ('armor_roll_cage', 'torso', [0, 20, 0], [0, 240]),
    ('backpack_cargo', 'torso', [0, 24, 8], [80, 240]),
    ('backpack_ammo', 'torso', [0, 24, 8], [140, 240]),
    ('backpack_usmc', 'torso', [0, 24, 8], [260, 220]),
    ('backpack_cerberus', 'torso', [0, 24, 8], [330, 220]),
    ('backpack_missile_pod', 'torso', [0, 32, 2], [400, 100]),
    ('left_arm', 'torso', [9.0, 31.0, -0.5], [0, 130]),
    ('armor_left_shoulder', 'left_arm', [9.0, 31.0, -0.5], [200, 120]),
    ('armor_left_shoulder_usmc', 'left_arm', [9.0, 31.0, -0.5], [260, 120]),
    ('armor_left_shoulder_cerberus', 'left_arm', [9.0, 31.0, -0.5], [330, 120]),
    ('left_forearm', 'left_arm', [9.0, 24.6, -0.5], [50, 130]),
    ('left_hand', 'left_forearm', [9.0, 16.6, -0.5], [90, 130]),
    ('right_arm', 'torso', [-9.0, 31.0, -0.5], [0, 130]),
    ('armor_right_shoulder', 'right_arm', [-9.0, 31.0, -0.5], [200, 120]),
    ('armor_right_shoulder_usmc', 'right_arm', [-9.0, 31.0, -0.5], [260, 120]),
    ('armor_right_shoulder_cerberus', 'right_arm', [-9.0, 31.0, -0.5], [330, 120]),
    ('armor_right_shoulder_red', 'right_arm', [-9.0, 31.0, -0.5], [400, 50]),
    ('right_forearm', 'right_arm', [-9.0, 24.6, -0.5], [50, 130]),
    ('right_hand', 'right_forearm', [-9.0, 16.6, -0.5], [90, 130]),
    ('right_hand_weapon_mount', 'right_hand', [-7.0, 16.0, -2.0], None),
    ('weapon_assault_rifle', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [0, 320]),
    ('weapon_sniper_amr', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [80, 320]),
    ('weapon_machine_gun', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [180, 320]),
    ('weapon_minigun_m134', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [280, 320]),
    ('weapon_rocket_launcher', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [0, 400]),
    ('weapon_rpg7_heavy', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [120, 400]),
    ('tool_mining_drill', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [240, 400]),
    ('tool_chainsaw', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [360, 400]),
    ('left_thigh', 'pelvis', [4.5, 17, 0], [0, 180]),
    ('armor_left_leg', 'left_thigh', [4.5, 17, 0], [200, 170]),
    ('armor_left_leg_usmc', 'left_thigh', [4.5, 17, 0], [260, 170]),
    ('armor_left_leg_cerberus', 'left_thigh', [4.5, 17, 0], [330, 170]),
    ('left_shin', 'left_thigh', [4.5, 9, -2.8], [50, 180]),
    ('left_knee_wheel', 'left_shin', [6.8, 9, -2.5], [90, 180]),
    ('left_foot', 'left_shin', [4.5, 2, 2.2], [130, 180]),
    ('right_thigh', 'pelvis', [-4.5, 17, 0], [0, 180]),
    ('armor_right_leg', 'right_thigh', [-4.5, 17, 0], [200, 170]),
    ('armor_right_leg_usmc', 'right_thigh', [-4.5, 17, 0], [260, 170]),
    ('armor_right_leg_cerberus', 'right_thigh', [-4.5, 17, 0], [330, 170]),
    ('right_shin', 'right_thigh', [-4.5, 9, -2.8], [50, 180]),
    ('right_knee_wheel', 'right_shin', [-6.8, 9, -2.5], [90, 180]),
    ('right_foot', 'right_shin', [-4.5, 2, 2.2], [130, 180]),
    ('armor_head_polar', 'head', [0, 32, -1], [462, 0]),
    ('armor_chest_polar', 'torso', [0, 20, 0], [462, 30]),
    ('backpack_manpads', 'torso', [0, 32, 2], [200, 240]),
    ('armor_left_shoulder_polar', 'left_arm', [9.0, 31.0, -0.5], [462, 70]),
    ('armor_right_shoulder_polar', 'right_arm', [-9.0, 31.0, -0.5], [462, 70]),
    ('armor_left_shoulder_outlander', 'left_arm', [9.0, 31.0, -0.5], [430, 170]),
    ('armor_right_shoulder_outlander', 'right_arm', [-9.0, 31.0, -0.5], [430, 170]),
    ('armor_left_leg_polar', 'left_thigh', [4.5, 17, 0], [462, 100]),
    ('armor_right_leg_polar', 'right_thigh', [-4.5, 17, 0], [462, 100]),
    ('armor_left_leg_outlander', 'left_thigh', [4.5, 17, 0], [430, 240]),
    ('armor_right_leg_outlander', 'right_thigh', [-4.5, 17, 0], [430, 240]),
    ('canopy_usmc', 'torso', [0, 20, 0], [260, 50]),
    ('canopy_cerberus', 'torso', [0, 20, 0], [330, 50]),
    ('canopy_polar', 'torso', [0, 20, 0], [462, 30]),
    ('canopy_hood', 'torso', [0, 20, 0], [400, 220]),
    ('armor_left_shin_sand', 'left_shin', [4.5, 9, -2.8], [200, 0]),
    ('armor_right_shin_sand', 'right_shin', [-4.5, 9, -2.8], [200, 0]),
    ('armor_left_shin_usmc', 'left_shin', [4.5, 9, -2.8], [260, 0]),
    ('armor_right_shin_usmc', 'right_shin', [-4.5, 9, -2.8], [260, 0]),
    ('armor_left_shin_cerberus', 'left_shin', [4.5, 9, -2.8], [330, 0]),
    ('armor_right_shin_cerberus', 'right_shin', [-4.5, 9, -2.8], [330, 0]),
    ('armor_left_shin_polar', 'left_shin', [4.5, 9, -2.8], [462, 0]),
    ('armor_right_shin_polar', 'right_shin', [-4.5, 9, -2.8], [462, 0]),
    ('armor_left_shin_outlander', 'left_shin', [4.5, 9, -2.8], [400, 0]),
    ('armor_right_shin_outlander', 'right_shin', [-4.5, 9, -2.8], [400, 0]),
    ('armor_left_ski', 'left_foot', [4.5, 2, 2.2], [462, 130]),
    ('armor_right_ski', 'right_foot', [-4.5, 2, 2.2], [462, 130]),
    ('armor_head_salvage', 'head', [0, 32, -1], [512, 0]),
    ('armor_chest_salvage', 'torso', [0, 20, 0], [512, 30]),
    ('canopy_salvage', 'torso', [0, 20, 0], [512, 30]),
    ('armor_left_shoulder_salvage', 'left_arm', [9.0, 31.0, -0.5], [512, 80]),
    ('armor_right_shoulder_salvage', 'right_arm', [-9.0, 31.0, -0.5], [512, 80]),
    ('armor_left_leg_salvage', 'left_thigh', [4.5, 17, 0], [512, 120]),
    ('armor_right_leg_salvage', 'right_thigh', [-4.5, 17, 0], [512, 120]),
    ('armor_left_shin_salvage', 'left_shin', [4.5, 9, -2.8], [512, 0]),
    ('armor_right_shin_salvage', 'right_shin', [-4.5, 9, -2.8], [512, 0]),
    ('backpack_salvage', 'torso', [0, 24, 8], [512, 160]),
    ('armor_head_shiden', 'head', [0, 32, -1], [597, 0]),
    ('armor_chest_shiden', 'torso', [0, 20, 0], [597, 30]),
    ('canopy_shiden', 'torso', [0, 20, 0], [597, 30]),
    ('armor_left_shoulder_shiden', 'left_arm', [9.0, 31.0, -0.5], [597, 80]),
    ('armor_right_shoulder_shiden', 'right_arm', [-9.0, 31.0, -0.5], [597, 80]),
    ('armor_left_leg_shiden', 'left_thigh', [4.5, 17, 0], [597, 120]),
    ('armor_right_leg_shiden', 'right_thigh', [-4.5, 17, 0], [597, 120]),
    ('armor_left_shin_shiden', 'left_shin', [4.5, 9, -2.8], [597, 0]),
    ('armor_right_shin_shiden', 'right_shin', [-4.5, 9, -2.8], [597, 0]),
    ('backpack_shiden', 'torso', [0, 24, 8], [597, 160]),
    ('armor_head_khamsin', 'head', [0, 32, -1], [682, 0]),
    ('armor_chest_khamsin', 'torso', [0, 20, 0], [682, 30]),
    ('canopy_khamsin', 'torso', [0, 20, 0], [682, 30]),
    ('armor_left_shoulder_khamsin', 'left_arm', [9.0, 31.0, -0.5], [682, 80]),
    ('armor_right_shoulder_khamsin', 'right_arm', [-9.0, 31.0, -0.5], [682, 80]),
    ('armor_left_leg_khamsin', 'left_thigh', [4.5, 17, 0], [682, 120]),
    ('armor_right_leg_khamsin', 'right_thigh', [-4.5, 17, 0], [682, 120]),
    ('armor_left_shin_khamsin', 'left_shin', [4.5, 9, -2.8], [682, 0]),
    ('armor_right_shin_khamsin', 'right_shin', [-4.5, 9, -2.8], [682, 0]),
    ('backpack_khamsin', 'torso', [0, 24, 8], [682, 160]),
    ('armor_head_riverine', 'head', [0, 32, -1], [767, 0]),
    ('armor_chest_riverine', 'torso', [0, 20, 0], [767, 30]),
    ('canopy_riverine', 'torso', [0, 20, 0], [767, 30]),
    ('armor_left_shoulder_riverine', 'left_arm', [9.0, 31.0, -0.5], [767, 80]),
    ('armor_right_shoulder_riverine', 'right_arm', [-9.0, 31.0, -0.5], [767, 80]),
    ('armor_left_leg_riverine', 'left_thigh', [4.5, 17, 0], [767, 120]),
    ('armor_right_leg_riverine', 'right_thigh', [-4.5, 17, 0], [767, 120]),
    ('armor_left_shin_riverine', 'left_shin', [4.5, 9, -2.8], [767, 0]),
    ('armor_right_shin_riverine', 'right_shin', [-4.5, 9, -2.8], [767, 0]),
    ('backpack_riverine', 'torso', [0, 24, 8], [767, 160]),
    ('armor_head_specter', 'head', [0, 32, -1], [852, 0]),
    ('armor_chest_specter', 'torso', [0, 20, 0], [852, 30]),
    ('canopy_specter', 'torso', [0, 20, 0], [852, 30]),
    ('armor_left_shoulder_specter', 'left_arm', [9.0, 31.0, -0.5], [852, 80]),
    ('armor_right_shoulder_specter', 'right_arm', [-9.0, 31.0, -0.5], [852, 80]),
    ('armor_left_leg_specter', 'left_thigh', [4.5, 17, 0], [852, 120]),
    ('armor_right_leg_specter', 'right_thigh', [-4.5, 17, 0], [852, 120]),
    ('armor_left_shin_specter', 'left_shin', [4.5, 9, -2.8], [852, 0]),
    ('armor_right_shin_specter', 'right_shin', [-4.5, 9, -2.8], [852, 0]),
    ('backpack_specter', 'torso', [0, 24, 8], [852, 160]),
    ('armor_head_valkyrie', 'head', [0, 32, -1], [937, 0]),
    ('armor_chest_valkyrie', 'torso', [0, 20, 0], [937, 30]),
    ('canopy_valkyrie', 'torso', [0, 20, 0], [937, 30]),
    ('armor_left_shoulder_valkyrie', 'left_arm', [9.0, 31.0, -0.5], [937, 80]),
    ('armor_right_shoulder_valkyrie', 'right_arm', [-9.0, 31.0, -0.5], [937, 80]),
    ('armor_left_leg_valkyrie', 'left_thigh', [4.5, 17, 0], [937, 120]),
    ('armor_right_leg_valkyrie', 'right_thigh', [-4.5, 17, 0], [937, 120]),
    ('armor_left_shin_valkyrie', 'left_shin', [4.5, 9, -2.8], [937, 0]),
    ('armor_right_shin_valkyrie', 'right_shin', [-4.5, 9, -2.8], [937, 0]),
    ('backpack_valkyrie', 'torso', [0, 24, 8], [937, 160]),
    ('weapon_battle_rifle', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [0, 520]),
    ('weapon_autocannon_30mm', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [120, 520]),
    ('weapon_shotgun_breacher', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [240, 520]),
    ('weapon_grenade_launcher', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [360, 520]),
    ('weapon_recoilless_rifle', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [480, 520]),
    ('weapon_atgm_guided', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [600, 520]),
    ('weapon_flamethrower', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [720, 520]),
    ('weapon_vibro_blade', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [840, 520]),
    ('weapon_antitank_rifle', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [0, 736]),
    ('weapon_pile_bunker', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [0, 736]),
    ('weapon_smoke_launcher', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [0, 736]),
    ('armor_head_police', 'head', [0, 32, -1], [0, 660]),
    ('canopy_police', 'torso', [0, 20, 0], [0, 660]),
    ('armor_chest_police', 'torso', [0, 20, 0], [0, 660]),
    ('weapon_riot_shield', 'left_hand', [9.0, 16.6, -0.5], [0, 840]),
    ('weapon_stun_baton', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [120, 840]),
    ('armor_head_rescue', 'head', [0, 32, -1], [250, 660]),
    ('canopy_rescue', 'torso', [0, 20, 0], [250, 660]),
    ('armor_chest_rescue', 'torso', [0, 20, 0], [250, 660]),
    ('backpack_rescue', 'torso', [0, 24, 8], [250, 660]),
    ('armor_float_ring', 'pelvis', [0, 17, 0], [500, 660]),
    ('backpack_radar', 'torso', [0, 24, 8], [750, 660]),
    ('weapon_fishing_rod', 'right_hand_weapon_mount', [-7.0, 16.0, -2.0], [240, 840]),
    # Articulated weapon sub-bones for reload & firing animations (parented to each weapon so hide/show inherits)
    ('weapon_assault_rifle_mag', 'weapon_assault_rifle', [-8.0, 11.8, -5.2], [0, 736]),
    ('weapon_assault_rifle_bolt', 'weapon_assault_rifle', [-8.0, 14.3, -4.0], [0, 736]),
    ('weapon_sniper_amr_mag', 'weapon_sniper_amr', [-8.0, 11.5, -5.8], [0, 736]),
    ('weapon_sniper_amr_bolt', 'weapon_sniper_amr', [-8.0, 14.3, -1.0], [0, 736]),
    ('weapon_machine_gun_mag', 'weapon_machine_gun', [-4.2, 11.5, -5.6], [0, 736]),
    ('weapon_machine_gun_bolt', 'weapon_machine_gun', [-8.0, 15.0, -7.6], [0, 736]),
    ('weapon_minigun_m134_mag', 'weapon_minigun_m134', [-4.8, 10.6, 1.5], [0, 736]),
    ('weapon_minigun_m134_bolt', 'weapon_minigun_m134', [-8.0, 13.4, -8.0], [0, 736]),
    ('weapon_rocket_launcher_mag', 'weapon_rocket_launcher', [-8.0, 14.2, 2.2], [0, 736]),
    ('weapon_rpg7_heavy_mag', 'weapon_rpg7_heavy', [-8.0, 14.0, -14.5], [0, 736]),
    ('weapon_battle_rifle_mag', 'weapon_battle_rifle', [-8.0, 12.0, -5.1], [0, 736]),
    ('weapon_battle_rifle_bolt', 'weapon_battle_rifle', [-8.0, 15.1, -9.8], [0, 736]),
    ('weapon_autocannon_30mm_mag', 'weapon_autocannon_30mm', [-5.5, 12.6, -6.0], [0, 736]),
    ('weapon_autocannon_30mm_bolt', 'weapon_autocannon_30mm', [-8.0, 15.6, -12.0], [0, 736]),
    ('weapon_shotgun_breacher_mag', 'weapon_shotgun_breacher', [-8.0, 9.2, -5.6], [0, 736]),
    ('weapon_shotgun_breacher_bolt', 'weapon_shotgun_breacher', [-8.0, 14.2, -5.5], [0, 736]),
    ('weapon_grenade_launcher_mag', 'weapon_grenade_launcher', [-8.0, 14.0, -6.8], [0, 736]),
    ('weapon_recoilless_rifle_mag', 'weapon_recoilless_rifle', [-8.0, 14.2, 9.0], [0, 736]),
    ('weapon_recoilless_rifle_bolt', 'weapon_recoilless_rifle', [-9.8, 14.2, 9.2], [0, 736]),
    ('weapon_atgm_guided_mag', 'weapon_atgm_guided', [-8.0, 14.2, 5.5], [0, 736]),
    ('weapon_flamethrower_mag', 'weapon_flamethrower', [-8.0, 10.0, -11.0], [0, 736]),
    ('weapon_antitank_rifle_mag', 'weapon_antitank_rifle', [-8.0, 14.0, -3.8], [0, 736]),
    ('weapon_antitank_rifle_bolt', 'weapon_antitank_rifle', [-8.0, 14.0, -0.5], [0, 736]),
    ('weapon_pile_bunker_mag', 'weapon_pile_bunker', [-8.0, 16.4, -5.5], [0, 736]),
    ('weapon_pile_bunker_bolt', 'weapon_pile_bunker', [-8.0, 14.0, -16.0], [0, 736]),
    ('weapon_smoke_launcher_mag', 'weapon_smoke_launcher', [-9.0, 14.5, -10.5], [0, 736]),
    # mobility equipment (tools/armor_sets/mobility.py): roller dash pods (unit pivot = heel hinge, wheel pivot = axle)
    ('roller_left_unit', 'left_foot', [4.5, 2.4, 4.6], [520, 524]),
    ('roller_left_wheel', 'roller_left_unit', [4.5, 1.4, 6.2], [520, 524]),
    ('roller_right_unit', 'right_foot', [-4.5, 2.4, 4.6], [520, 524]),
    ('roller_right_wheel', 'roller_right_unit', [-4.5, 1.4, 6.2], [520, 524]),
    # hydro-jet pack; fan pivots sit on the duct axes
    ('backpack_hydrojet', 'torso', [0, 24, 8], [520, 524]),
    ('hydrojet_left_fan', 'backpack_hydrojet', [8.2, 18.5, 12.0], [520, 524]),
    ('hydrojet_right_fan', 'backpack_hydrojet', [-8.2, 18.5, 12.0], [520, 524]),
]

C = {}      # bone -> [box]
MAT = {}    # frame bone -> [material] (parallel to C[bone]); armor and weapons have no entry


def add(bone, *boxes):
    C.setdefault(bone, []).extend(boxes)


def F(bone, mat, *boxes):
    """Frame cube(s) with a paint material (see generate_high_fidelity_textures.FRAME_MATERIALS)."""
    C.setdefault(bone, []).extend(boxes)
    MAT.setdefault(bone, []).extend([mat] * len(boxes))


def FS(bone, mat, *boxes):
    F(bone, mat, *sym(*boxes))


def seg(x0, x1, p0, p1, d, zoff=0.0, t0=0.0, t1=None):
    """Box from x0..x1 laid along the sagittal segment p0 -> p1 ((y, z) points), depth d, offset zoff across the
    segment (+ = behind), covering distances t0..t1 from p0. Rotates about p0, so a box authored on the bone whose
    pivot is p0 stays glued to that joint."""
    dy, dz = p1[0] - p0[0], p1[1] - p0[1]
    L = math.hypot(dy, dz)
    t1 = L if t1 is None else t1
    rx = math.degrees(math.atan2(-dz, -dy))
    return (x0, p0[0] - t1, p0[1] + zoff - d / 2, x1 - x0, t1 - t0, d, 0.0, p0[0], p0[1], rx, 0.0, 0.0)


# ==================== FRAME: PELVIS ====================
P = "pelvis"
F(P, "steel", (-2.8, 11.6, -2.2, 5.6, 3.0, 4.8))                     # final-drive gearbox under the cockpit tub
F(P, "dark", (-3.0, 11.2, -2.6, 6.0, 0.4, 5.6))                      # skid plate
F(P, "steel", (-2.4, 12.2, 2.6, 4.8, 2.4, 4.2))                      # rear cradle carrying the power pack
F(P, "hazard", (-1.6, 12.2, -3.0, 3.2, 1.6, 0.8))                    # front tow eye / bump stop
FS(P, "dark", (2.8, 12.0, -1.8, 0.3, 2.2, 4.0))                      # gearbox cooling ribs
FS(P, "steel", (2.8, 13.0, -1.4, 0.8, 3.0, 2.8))                     # hip brackets
FS(P, "steel", *disc_x(6.3, 17.0, 0.0, 1.4, 0.5))                    # outboard hip bearing caps
FS(P, "chrome", *disc_x(6.8, 17.0, 0.0, 0.5, 0.3))                   # hip axle nut

W = "pelvis_wheel"   # alternator drum slung under the power pack (bone kept for compatibility, not animated)
F(W, "steel", *disc_x(-1.6, 13.0, 4.6, 1.4, 3.2))
F(W, "dark", *disc_x(-1.7, 13.0, 4.6, 0.6, 3.4))
F(W, "rubber", (-0.4, 12.2, 3.0, 0.8, 0.5, 2.0))                     # drive belt

# ==================== FRAME: TORSO (open cockpit tub, collar, roll hoop, power pack) ====================
T = "torso"
F(T, "steel", (-3.2, 14.6, -3.3, 6.4, 0.6, 9.3))                     # floor pan
FS(T, "paint", (3.3, 14.6, -3.3, 0.7, 7.0, 9.3))                     # tub side walls (pilot climbs in over these)
FS(T, "dark", (3.2, 21.4, -3.5, 1.0, 0.5, 9.7))                      # welded top rail
FS(T, "steel", *[(4.0, 15.2, z, 0.3, 6.0, 0.5) for z in (-2.4, 0.6, 3.6)])   # wall stiffeners
FS(T, "hazard", (4.0, 15.2, -3.2, 0.35, 1.2, 0.8))                   # step plate
F(T, "paint", (-3.2, 14.6, -3.7, 6.4, 4.2, 0.4))                     # foot well front plate
F(T, "dark", rot_box(-3.0, 18.8, -3.7, 6.0, 1.6, 1.2, 0, 18.8, -3.1, 20, 0, 0))   # instrument dash
F(T, "glass", (-1.8, 19.4, -3.95, 1.0, 0.7, 0.2), (0.8, 19.4, -3.95, 1.0, 0.7, 0.2))  # gauges
FS(T, "dark", (2.2, 19.6, -2.9, 0.4, 2.6, 0.4))                      # control sticks
FS(T, "rubber", (2.1, 22.0, -3.0, 0.6, 0.8, 0.6))                    # stick grips
F(T, "paint", (-3.6, 14.6, 6.0, 7.2, 11.6, 0.8))                     # rear bulkhead behind the seat (below the head sweep)
FS(T, "steel", (3.6, 14.6, 5.4, 0.9, 14.6, 1.4))                     # rear uprights
FS(T, "steel", (4.4, 21.4, -3.4, 0.9, 7.4, 1.0))                     # front uprights
FS(T, "paint", (4.5, 28.6, -3.4, 1.2, 1.8, 13.4))                    # shoulder collar side beams
F(T, "paint", (-5.7, 28.6, 8.6, 11.4, 1.8, 1.4))                     # collar back beam (backpacks bolt to its rear)
FS(T, "dark", (4.3, 30.4, -3.0, 1.6, 0.4, 12.8))                     # collar cap strip
FS(T, "paint", (4.6, 28.6, -2.2, 1.6, 4.6, 3.4))                     # shoulder towers
FS(T, "steel", *disc_x(5.6, 31.0, -0.5, 2.2, 1.8))                   # shoulder bearing housings
FS(T, "dark", (5.0, 33.0, -2.4, 1.2, 0.6, 3.8))                      # tower top plates
# roll hoop over the pilot
FS(T, "steel", (3.9, 30.4, 8.8, 0.7, 5.0, 0.7), (3.9, 30.4, -2.6, 0.7, 5.0, 0.7), (3.9, 35.4, -2.6, 0.7, 0.7, 12.1))
F(T, "steel", (-4.6, 35.4, 8.8, 9.2, 0.7, 0.7), (-4.6, 35.4, -2.6, 9.2, 0.7, 0.7))
FS(T, "dark", (2.0, 34.5, -2.9, 1.4, 0.9, 0.9))                      # work lamp housings
FS(T, "lamp", (2.1, 34.6, -3.0, 1.2, 0.7, 0.1))
F(T, "dark", (4.0, 36.1, 9.1, 0.2, 5.0, 0.2))                        # whip antenna
FS(T, "lamp", (5.2, 30.4, 9.6, 0.5, 0.5, 0.5))                       # amber rear markers
# cable runs: power pack -> collar -> shoulder, with a sagging loop over the shoulder joint
FS(T, "rubber", (5.6, 21.6, 6.4, 0.5, 7.0, 0.5), (5.7, 29.0, 1.2, 0.5, 0.5, 5.6),
   rot_box(6.0, 28.2, -0.2, 0.5, 0.5, 1.6, 6.25, 28.45, 0.6, -25, 0, 0),
   rot_box(6.0, 28.0, -1.7, 0.5, 0.5, 1.6, 6.25, 28.25, -0.9, 20, 0, 0))
# power pack (diesel-electric unit) and exhaust
F(T, "paint", (-3.8, 14.8, 6.8, 7.6, 6.2, 5.2))
F(T, "dark", *[(-4.0, 15.4 + i * 1.1, 7.4, 8.0, 0.4, 4.2) for i in range(5)])   # cooling fins
F(T, "dark", (-3.2, 15.4, 12.0, 6.4, 5.0, 0.4))                      # radiator
F(T, "steel", *[(-3.0, 15.8 + i * 0.9, 12.4, 6.0, 0.3, 0.2) for i in range(5)])  # radiator guard slats
F(T, "steel", (-3.6, 21.0, 7.0, 7.2, 0.4, 4.8))                      # top deck
F(T, "hazard", (-2.0, 18.0, 12.45, 1.2, 1.2, 0.2))                   # fuel cut-off handle
FS(T, "exhaust", (3.8, 17.0, 10.2, 1.1, 1.0, 1.0), (4.9, 17.0, 10.2, 1.0, 14.0, 1.0))   # exhaust stacks
FS(T, "paint", (5.9, 22.0, 10.0, 0.3, 7.0, 1.4))                     # perforated heat shields
FS(T, "dark", (4.75, 31.0, 10.05, 1.3, 0.4, 1.3))                    # rain caps
FS(T, "steel", (4.9, 28.0, 9.8, 1.0, 0.5, 0.6))                      # stack brackets to the collar

# ==================== FRAME: PILOT SEAT (counter-rotated with the pilot by ExoframeModel) ====================
S_ = "upper_back_seat"
F(S_, "seat", (-2.4, 19.6, 1.2, 4.8, 0.8, 4.6), (-2.4, 20.4, 5.5, 4.8, 7.0, 0.6), (-1.6, 27.8, 6.6, 3.2, 2.6, 0.5))
FS(S_, "seat", (2.2, 20.4, 3.6, 0.5, 4.0, 2.4))                      # side bolsters
FS(S_, "harness", (1.2, 22.0, 5.35, 0.5, 5.2, 0.15))                 # harness straps
FS(S_, "steel", (2.5, 19.2, 1.0, 0.3, 0.4, 5.2))                     # seat rails

# ==================== FRAME: ARMS (left; right is mirrored) ====================
ARM = {
    "left_arm": [
        ("steel", disc_x(7.2, 31.0, -0.5, 2.3, 3.4)),                # shoulder actuator drum
        ("dark", disc_x(10.6, 31.0, -0.5, 1.6, 0.5)),                # drum end cap
        ("chrome", disc_x(11.1, 31.0, -0.5, 0.6, 0.3)),
        ("paint", [(7.9, 25.4, -1.7, 2.2, 4.0, 2.4)]),               # upper arm beam
        ("paint", [(10.1, 25.8, -1.5, 0.4, 3.2, 2.0)]),              # bolted outer slab
        ("dark", [(7.5, 25.8, -1.5, 0.4, 3.2, 2.0)]),
        ("steel", [(8.5, 25.6, -2.9, 1.0, 4.0, 1.0)]),               # elbow ram sleeve
        ("dark", [(8.3, 29.4, -3.0, 1.4, 0.8, 1.2)]),                # ram clevis
        ("rubber", [(8.8, 25.0, 0.7, 0.5, 5.0, 0.5)]),               # hydraulic line
        ("steel", [(7.5, 23.4, -1.8, 0.5, 2.6, 2.6), (10.0, 23.4, -1.8, 0.5, 2.6, 2.6)]),   # elbow fork
    ],
    "left_forearm": [
        ("dark", disc_x(8.0, 24.6, -0.5, 1.5, 2.0)),                 # elbow hub
        ("paint", [(7.4, 17.6, -2.3, 3.2, 5.8, 3.8)]),               # heavy forearm box
        ("paint", [(7.7, 18.2, -2.7, 2.6, 4.8, 0.4)]),               # bolted front slab
        ("chrome", [(8.75, 22.5, -2.65, 0.5, 3.3, 0.5)]),            # elbow ram rod (slides in the upper-arm sleeve)
        ("steel", [(10.6, 18.4, -1.8, 0.4, 4.2, 2.8)]),              # outer rib
        ("rubber", [(7.0, 18.0, 0.6, 0.4, 5.0, 0.5)]),               # hose
        ("dark", [(7.6, 16.8, -2.0, 2.8, 0.8, 3.2)]),                # wrist cuff
        ("hazard", [(10.62, 22.6, -1.6, 0.3, 0.6, 2.4)]),
    ],
    "left_hand": [
        ("dark", disc_x(8.2, 16.4, -0.5, 1.0, 1.6)),                 # wrist knuckle
        ("steel", [(7.7, 13.2, -2.0, 2.6, 2.6, 3.0)]),               # palm block
        ("paint", [(10.3, 13.4, -1.8, 0.4, 2.2, 2.6)]),              # back-of-hand plate
        ("dark", [(8.1, 11.6, z, 1.8, 1.6, 0.85) for z in (-1.9, -0.9, 0.1)]),   # proximal finger segments
        ("steel", [(7.9, 10.3, z, 1.6, 1.4, 0.85) for z in (-1.9, -0.9, 0.1)]),  # distal finger segments
        ("dark", [(7.1, 12.2, -1.6, 0.6, 2.4, 1.0)]),                # thumb
        ("steel", [(7.0, 11.4, -1.6, 0.6, 1.0, 1.0)]),
    ],
}

# ==================== FRAME: LEGS (left; plantigrade, right is mirrored) ====================
HIP, KNEE, ANKLE = (17.0, 0.0), (9.0, -2.8), (2.0, 2.2)
LEG = {
    "left_thigh": [
        ("dark", disc_x(3.4, 17.0, 0.0, 2.0, 2.8)),                  # hip hub
        ("paint", [seg(3.5, 5.8, HIP, KNEE, 3.2, 0.0, 0.8, 7.6)]),   # thigh beam
        ("paint", [seg(3.4, 5.8, HIP, KNEE, 0.5, -1.55, 1.6, 6.6)]),  # front slab
        ("paint", [seg(5.6, 6.1, HIP, KNEE, 2.4, 0.0, 1.2, 6.6)]),   # outer bolt-on slab
        ("dark", [seg(3.3, 3.6, HIP, KNEE, 2.0, 0.0, 1.2, 6.6)]),
        ("steel", [seg(4.1, 5.1, HIP, KNEE, 1.0, 1.9, 0.8, 5.2)]),   # knee ram sleeve (behind the thigh)
        ("chrome", [seg(4.35, 4.85, HIP, KNEE, 0.5, 1.9, 5.0, 7.8)]),  # ram rod
        ("rubber", [seg(3.3, 3.7, HIP, KNEE, 0.4, 1.3, 0.5, 7.0)]),  # hydraulic hose
    ],
    "left_shin": [
        ("dark", disc_x(3.3, 9.0, -2.8, 2.0, 3.0)),                  # knee hub
        ("steel", disc_x(6.3, 9.0, -2.8, 1.2, 0.3)),
        ("paint", [seg(3.5, 5.7, KNEE, ANKLE, 2.8, 0.0, 0.4, 7.9)]),  # thick shin
        ("paint", [seg(3.4, 5.8, KNEE, ANKLE, 1.0, -2.0, -1.4, 1.6)]),  # knee cap
        ("steel", [seg(4.1, 5.1, KNEE, ANKLE, 1.0, -1.9, 1.8, 5.0)]),  # ankle ram sleeve (front of the shin)
        ("chrome", [seg(4.35, 4.85, KNEE, ANKLE, 0.5, -1.9, 4.8, 7.4)]),
        ("dark", [seg(3.7, 5.5, KNEE, ANKLE, 0.5, 1.6, 1.0, 6.5)]),  # calf plate
        ("rubber", [seg(5.7, 6.1, KNEE, ANKLE, 0.4, 0.8, 0.5, 7.2)]),
        ("hazard", [seg(3.45, 5.75, KNEE, ANKLE, 0.2, -2.55, -0.9, 0.0)]),
    ],
    "left_knee_wheel": [                                             # outboard knee roller
        ("rubber", disc_x(6.6, 9.0, -2.8, 1.5, 0.8)),
        ("steel", disc_x(6.55, 9.0, -2.8, 0.7, 0.9)),
    ],
    "left_foot": [
        ("dark", disc_x(3.3, 2.0, 2.2, 1.5, 2.6)),                   # ankle hub
        ("rubber", [(2.1, 0.0, -6.6, 4.8, 0.9, 11.3)]),              # sole
        ("paint", [(2.4, 0.9, -5.4, 4.2, 1.4, 9.6)]),                # foot block
        ("paint", [rot_box(2.5, 0.4, -6.9, 4.0, 1.6, 0.5, 4.5, 0.4, -6.6, 30, 0, 0)]),   # raked toe plate
        ("hazard", [(2.5, 2.3, -5.4, 4.0, 0.2, 1.2)]),
        ("steel", [(2.6, 0.9, 3.4, 3.8, 1.6, 1.4)]),                 # heel block
        ("steel", [(2.2, 0.9, 0.4, 0.4, 2.6, 3.2), (6.4, 0.9, 0.4, 0.4, 2.6, 3.2)]),   # ankle yoke plates
        ("dark", [(6.9, 0.1, z, 0.2, 0.6, 0.8) for z in (-5.0, -2.0, 1.0)]),
        ("dark", [(1.9, 0.1, z, 0.2, 0.6, 0.8) for z in (-5.0, -2.0, 1.0)]),
    ],
}
for table in (ARM, LEG):
    for left, parts in table.items():
        right = left.replace("left", "right")
        for mat, boxes in parts:
            F(left, mat, *boxes)
            F(right, mat, *[mx(b) for b in boxes])
FRAME_BONES = list(MAT)

# ==================== ARMOR SETS (tools/armor_sets/<set_id>.py) ====================
BONE_NAMES = [b[0] for b in BONES]
SETS = load_all()
OWNER = {}
for mod in SETS:
    for bone, boxes in mod.build(A).items():
        assert bone in BONE_NAMES, f"{mod.SET_ID} builds unknown bone {bone}"
        assert bone not in OWNER, f"{bone} built by both {OWNER[bone]} and {mod.SET_ID}"
        assert bone not in MAT, f"{mod.SET_ID} writes into frame bone {bone}"
        OWNER[bone] = mod.SET_ID
        C[bone] = list(boxes)


# ==================== WEAPONS & TOOLS (mount at right_hand_weapon_mount) ====================
# OBSOLETE (2019) field-built style: oversized but believable infantry weapons. Every weapon cube carries a paint
# material (WMAT, written to tools/weapon_materials.json) that scratch/build_weapon_textures_and_uvs.py paints.
# Gun axis: x = X (-8), muzzle toward -z. Grip / support points are the ExoframeArmIK.Hold numbers; keep them inside
# the pistol grip and the fore-end, and keep the muzzles near their old z so the projectile offsets still line up.
X = -8.0
WMAT = {}   # weapon bone -> [material] parallel to C[bone]


def Wp(bone, mat, *boxes):
    C.setdefault(bone, []).extend(boxes)
    WMAT.setdefault(bone, []).extend([mat] * len(boxes))


def K(w, y0, y1, z0, z1, dx=0.0):
    """Box centred on the gun axis (+ dx): width w, y0..y1, z0..z1."""
    return (X + dx - w / 2, y0, z0, w, y1 - y0, z1 - z0)


def KX(x0, x1, y0, y1, z0, z1):
    """Box by offsets from the gun axis."""
    return (X + x0, y0, z0, x1 - x0, y1 - y0, z1 - z0)


def tz(cy, z0, z1, r, dx=0.0):
    """Smooth 8-sided rotated cylindrical tube along Z (4 strips at 45 deg)."""
    cx = X + dx
    strip = round(2.0 * r * math.tan(math.pi / 8.0), 3)
    d = z1 - z0
    return [rot_box(cx - strip / 2, cy - r, z0, strip, 2.0 * r, d, cx, cy, z0, 0, 0, k * 45) for k in range(4)]


def drum_x(x0, x1, cy, cz, r):
    """Smooth 12-sided rotated drum cylinder along X (6 strips at 30 deg)."""
    w = x1 - x0
    strip = round(2.0 * r * math.tan(math.pi / 12.0), 3)
    return [rot_box(x0, cy - r, cz - strip / 2, w, 2.0 * r, strip, x0 + w / 2, cy, cz, k * 30, 0, 0) for k in range(6)]


def grip(ytop, ztop, ybot, zbot, w=1.25, d=1.7, n=4):
    """Smooth angled ergonomic pistol grip with backstrap flare (no stair-stepping)."""
    dy = ytop - ybot
    dz = zbot - ztop
    length = math.hypot(dy, dz)
    angle = -math.degrees(math.atan2(dz, dy))
    return [
        rot_box(X - w / 2, ytop - length, ztop - d / 2, w, length, d, X, ytop, ztop, angle, 0, 0),
        rot_box(X - (w + 0.2) / 2, ytop - length - 0.35, ztop - (d + 0.3) / 2, w + 0.2, 0.45, d + 0.3, X, ytop, ztop, angle, 0, 0),
    ]


def strut(w, y0, z0, y1, z1, thick, dx=0.0):
    """Angled structural strut connecting (y0, z0) to (y1, z1) in the Y-Z plane."""
    dy, dz = y1 - y0, z1 - z0
    length = math.hypot(dy, dz)
    angle = math.degrees(math.atan2(dy, dz))
    return rot_box(X + dx - w / 2, y0 - thick / 2, z0, w, thick, length, X + dx, y0, z0, -angle, 0, 0)


def pic_rail(y0, z0, z1, w=1.4, dx=0.0):
    """Tactical Picatinny rail spine with machined cross-slots."""
    return [K(w, y0, y0 + 0.35, z0, z1, dx), K(w + 0.2, y0 + 0.35, y0 + 0.55, z0, z1, dx)]


def peq_laser(dx, cy, z0):
    """Compact side-mounted PEQ-15 tactical laser/illuminator module."""
    return [
        ("polymer", K(1.0, cy - 0.55, cy + 0.55, z0 - 2.6, z0, dx)),
        ("gunmetal", K(1.1, cy - 0.35, cy + 0.35, z0 - 2.2, z0 - 0.4, dx)),
        ("lens_g", K(0.35, cy - 0.2, cy + 0.2, z0 - 2.7, z0 - 2.6, dx - 0.18 if dx < 0 else dx + 0.18)),
    ]


def guard(y_bot, z_front, z_back, y_top):
    """Trigger guard loop + curved trigger blade."""
    return [K(0.45, y_bot, y_bot + 0.32, z_front, z_back), K(0.45, y_bot, y_top, z_front - 0.3, z_front),
            rot_box(X - 0.15, y_bot + 0.5, (z_front + z_back) / 2 - 0.15, 0.3, y_top - y_bot - 0.5, 0.3,
                    X, y_top, (z_front + z_back) / 2, 16, 0, 0)]


# 1. Type-20 20mm Tactical Assault Carbine: chamfered AK-12/SCAR hybrid, M-LOK handguard, holo+magnifier, PEQ laser, curved mag & bolt
g = "weapon_assault_rifle"
Wp(g, "gunmetal", K(2.2, 12.5, 15.1, -6.6, 0.9))                                      # lower/main receiver
Wp(g, "gunmetal", K(1.85, 15.1, 15.75, -6.2, 0.7))                                    # beveled upper dust cover
Wp(g, "steel", *[K(1.95, 15.45, 15.8, z, z + 0.28) for z in (-5.4, -3.4, -1.4)])      # receiver stiffening ribs
Wp(g, "rail", *pic_rail(15.7, -14.2, 0.4, 1.35))                                      # monolithic top Picatinny rail
Wp(g, "gunmetal", KX(-1.35, -1.1, 13.7, 14.6, -2.5, -1.6))                            # brass deflector wedge
Wp(g, "steel", KX(-1.28, -1.1, 12.9, 13.3, -2.8, -0.8))                               # fire selector lever
Wp(g, "steel", *guard(10.9, -4.1, -1.5, 12.5))
Wp(g, "polymer", *grip(12.5, -1.6, 9.1, -0.3))                                        # ergonomic angled pistol grip
Wp(g, "gunmetal", K(2.05, 11.6, 12.5, -6.5, -3.7))                                    # flared magwell
Wp(g, "wood", K(2.35, 12.6, 14.6, -14.8, -6.6))                                       # tactile lower handguard
Wp(g, "polymer", K(1.95, 14.6, 15.5, -14.4, -6.6))                                    # ventilated upper handguard
Wp(g, "gunmetal", *[K(2.48, 13.2, 13.65, z, z + 0.9) for z in (-13.8, -12.0, -10.2, -8.4)])  # M-LOK vent slots
Wp(g, "steel", K(2.55, 12.4, 15.1, -15.1, -14.5), K(2.55, 12.4, 15.1, -7.0, -6.5))    # handguard collars
Wp(g, "polymer", rot_box(X - 0.55, 10.6, -12.8, 1.1, 2.2, 1.1, X, 12.6, -12.2, 22, 0, 0))  # angled foregrip
for pm, pb in peq_laser(-1.55, 13.9, -11.4):
    Wp(g, pm, pb)
Wp(g, "gunmetal", K(0.85, 14.8, 15.6, -16.8, -14.4))                                  # gas tube
Wp(g, "gunmetal", K(1.35, 13.0, 16.0, -17.6, -15.7))                                  # low-profile gas block
Wp(g, "steel", K(0.3, 16.0, 17.2, -17.1, -16.7))                                      # front sight post
Wp(g, "steel", KX(-0.75, -0.45, 16.0, 17.1, -17.3, -16.4), KX(0.45, 0.75, 16.0, 17.1, -17.3, -16.4))
Wp(g, "blued", *tz(14.0, -24.2, -14.8, 0.58))                                         # 8-sided heavy barrel
Wp(g, "heat", *tz(14.0, -27.5, -24.2, 0.98))                                          # 3-port tactical compensator
Wp(g, "gunmetal", K(2.45, 13.65, 14.35, -26.7, -26.1), K(2.45, 13.65, 14.35, -25.3, -24.7))
Wp(g, "gunmetal", K(1.65, 12.8, 15.1, 0.9, 1.9))                                      # folding stock hinge
Wp(g, "gunmetal", K(0.85, 14.1, 14.95, 1.9, 7.6))                                     # stock upper strut
Wp(g, "gunmetal", strut(0.85, 13.1, 2.0, 11.0, 7.4, 0.85))                            # smooth angled lower stock strut
Wp(g, "rubber", K(1.85, 10.4, 15.2, 7.4, 8.4))                                        # ribbed recoil buttpad
Wp(g, "polymer", K(1.45, 14.9, 15.75, 2.8, 6.6))                                      # adjustable cheek riser
# EOTech-style Holographic Optic + Side Flip Magnifier
Wp(g, "optic", K(1.65, 16.25, 17.65, -5.8, -2.8))                                     # holo shroud
Wp(g, "gunmetal", K(1.8, 16.25, 16.6, -6.0, -2.6))                                    # quick-detach mount
Wp(g, "lens", K(1.15, 16.55, 17.4, -5.88, -5.78))                                     # front holographic glass
Wp(g, "lens_g", K(1.05, 16.6, 17.35, -2.82, -2.72))                                   # rear reticle glass
Wp(g, "optic", *tz(16.95, -2.2, -0.1, 0.62))                                          # 3x inline magnifier
# Articulated Magazine & Bolt sub-bones
gm = "weapon_assault_rifle_mag"
Wp(gm, "mag", rot_box(X - 0.82, 9.0, -6.3, 1.64, 3.1, 2.45, X, 11.9, -5.1, 10, 0, 0))   # upper curved mag
Wp(gm, "mag", rot_box(X - 0.82, 6.2, -7.15, 1.64, 3.0, 2.45, X, 9.0, -5.9, 22, 0, 0))   # lower curved banana mag
Wp(gm, "brass", KX(-0.88, -0.82, 7.6, 10.8, -6.6, -5.6))                                # side ammo witness window
Wp(gm, "polymer", rot_box(X - 0.96, 5.75, -7.35, 1.92, 0.55, 2.75, X, 9.0, -5.9, 22, 0, 0))  # ranger baseplate
gb = "weapon_assault_rifle_bolt"
Wp(gb, "steel", KX(-1.25, -1.05, 13.75, 14.55, -5.2, -2.7))                             # reciprocating bolt carrier
Wp(gb, "steel", KX(-2.15, -1.15, 14.25, 14.75, -5.7, -5.0))                             # charging handle

# 2. USMC 20mm Anti-Materiel Rifle: Barrett M107/M200 heavy AMR, fluted 8-sided barrel, arrowhead brake, big scope, articulated mag & bolt
g = "weapon_sniper_amr"
Wp(g, "gunmetal", K(2.45, 13.0, 15.6, -10.8, 2.0))                                    # chamfered upper receiver
Wp(g, "paint", K(2.2, 11.6, 13.0, -9.2, 1.0))                                         # lower receiver
Wp(g, "rail", *pic_rail(15.6, -18.5, 1.7, 1.6))                                       # full-length top rail
Wp(g, "gunmetal", K(1.85, 16.1, 17.6, -8.8, -7.8), K(1.85, 16.1, 17.6, -2.6, -1.6))   # heavy cantilever scope rings
Wp(g, "optic", *tz(18.0, -9.4, -0.4, 0.72))                                           # 8-sided scope main tube
Wp(g, "optic", *tz(18.0, -13.4, -9.4, 1.15))                                          # 8-sided objective bell + sunshade
Wp(g, "lens", K(1.6, 17.25, 18.75, -13.5, -13.4))                                     # anti-glare sapphire lens
Wp(g, "optic", *tz(18.0, -0.4, 1.5, 0.92))                                            # eyepiece bell
Wp(g, "rubber", *tz(18.0, 1.5, 2.2, 0.88))                                            # rubber eye relief cup
Wp(g, "steel", K(0.85, 18.6, 19.5, -5.7, -4.7), KX(-1.6, -0.65, 17.6, 18.4, -5.7, -4.7))  # elevation & windage turrets
Wp(g, "blued", *tz(14.3, -34.2, -10.8, 0.78))                                         # fluted 20mm heavy barrel
Wp(g, "paint", K(2.65, 12.6, 15.6, -22.5, -10.8))                                     # heavy handguard shroud
Wp(g, "gunmetal", *[K(2.78, 13.45, 14.75, z, z + 0.75) for z in (-21.0, -19.0, -17.0, -15.0, -13.0)])
for pm, pb in peq_laser(-1.75, 14.1, -18.5):
    Wp(g, pm, pb)
Wp(g, "heat", K(2.9, 13.0, 15.6, -38.4, -34.2))                                       # iconic twin-chamber arrowhead brake
Wp(g, "gunmetal", *[K(3.35, 13.4, 15.2, z, z + 0.55) for z in (-37.6, -36.2, -34.8)])
Wp(g, "steel", KX(-0.25, 0.25, 15.6, 16.9, -21.2, -20.6), KX(-0.25, 0.25, 15.6, 16.9, -17.6, -17.0))
Wp(g, "rubber", K(0.65, 16.9, 17.4, -21.5, -16.8))                                    # folding carry handle
Wp(g, "gunmetal", K(1.7, 11.5, 12.6, -21.4, -19.8))                                   # heavy bipod yoke
Wp(g, "steel", KX(-1.1, -0.45, 10.9, 11.55, -32.2, -20.2), KX(0.45, 1.1, 10.9, 11.55, -32.2, -20.2))
Wp(g, "rubber", KX(-1.2, -0.35, 10.5, 11.6, -32.9, -32.0), KX(0.35, 1.2, 10.5, 11.6, -32.9, -32.0))
Wp(g, "steel", *guard(10.3, -3.9, -1.6, 11.6))
Wp(g, "polymer", *grip(11.8, -2.5, 8.7, -1.3))
Wp(g, "paint", K(1.65, 13.8, 15.2, 2.0, 8.6), K(1.65, 10.8, 12.2, 4.0, 8.6), strut(1.4, 12.2, 2.2, 10.8, 4.2, 1.2))
Wp(g, "rubber", K(2.25, 9.8, 15.6, 8.6, 9.5))                                         # hydraulic recoil buttpad
Wp(g, "polymer", K(1.5, 15.2, 16.1, 2.8, 7.2))                                        # cheek rest
Wp(g, "steel", K(0.6, 7.6, 10.8, 6.6, 7.2))                                           # rear monopod
Wp(g, "rubber", K(1.25, 7.1, 7.6, 6.2, 7.6))
gm = "weapon_sniper_amr_mag"
Wp(gm, "ammo_can", K(1.95, 7.5, 11.6, -7.7, -4.1))                                    # 5-round 20mm steel box magazine
Wp(gm, "brass", KX(-1.02, -0.96, 8.2, 11.0, -6.9, -5.0))                              # cartridge witness slot
Wp(gm, "gunmetal", K(2.2, 7.0, 7.5, -7.9, -3.9))                                      # heavy steel floorplate
gb = "weapon_sniper_amr_bolt"
Wp(gb, "steel", KX(-1.35, -1.15, 13.8, 14.6, -3.2, -0.4))                             # bolt carrier
Wp(gb, "steel", KX(-2.35, -1.25, 14.0, 14.6, -1.0, -0.3), KX(-2.85, -2.2, 13.5, 14.75, -1.2, -0.1))  # oversized bolt handle

# 3. 12.7mm Heavy Squad Machine Gun: hinged top feed cover (flips open!), 200-round ammo box + brass belt, Elcan optic, heat shroud
g = "weapon_machine_gun"
Wp(g, "gunmetal", K(2.45, 11.6, 14.8, -11.2, 0.5))                                    # welded heavy receiver
Wp(g, "gunmetal", KX(1.2, 2.5, 13.0, 14.6, -6.8, -3.4))                               # side feed tray
Wp(g, "perforated", *tz(13.5, -24.2, -11.2, 1.12))                                    # 8-sided perforated barrel shroud
Wp(g, "steel", *[K(2.35, 12.3, 14.7, z, z + 0.55) for z in (-22.8, -19.6, -16.4, -13.2)])
Wp(g, "blued", *tz(13.5, -28.8, -24.2, 0.62))                                         # quick-change heavy barrel
Wp(g, "heat", *tz(13.5, -31.0, -28.8, 0.98))                                          # flared conical flash hider
Wp(g, "steel", K(0.32, 14.6, 16.1, -23.6, -23.1))                                     # hooded front sight
Wp(g, "steel", KX(-0.3, 0.3, 14.6, 16.3, -17.2, -16.6), KX(-0.3, 0.3, 14.6, 16.3, -12.6, -12.0))
Wp(g, "polymer", K(0.65, 16.3, 16.9, -17.4, -11.8))                                   # barrel-change carry handle
Wp(g, "gunmetal", K(1.5, 11.6, 12.4, -23.8, -22.5))                                   # bipod yoke
Wp(g, "steel", KX(-1.0, -0.35, 10.9, 11.6, -23.2, -13.0), KX(0.35, 1.0, 10.9, 11.6, -23.2, -13.0))
Wp(g, "polymer", *grip(11.6, -2.7, 8.2, -1.5))
Wp(g, "steel", *guard(9.6, -5.0, -2.8, 11.6))
Wp(g, "polymer", K(1.85, 11.2, 14.1, 0.5, 6.5))                                       # heavy hydraulic stock
Wp(g, "rubber", K(2.1, 10.0, 14.5, 6.5, 7.5))
Wp(g, "steel", KX(-2.3, -1.25, 12.6, 13.25, -9.8, -9.1))                              # side charging handle
Wp(g, "fabric", KX(-1.35, -1.2, 11.8, 12.6, -10.8, 0.0))                              # tactical sling
# Articulated Hinged Top Feed Cover (flips up 65 deg during reload!)
gb = "weapon_machine_gun_bolt"
Wp(gb, "gunmetal", K(2.25, 14.8, 15.65, -7.6, -0.8))                                  # hinged top feed cover
Wp(gb, "rail", *pic_rail(15.6, -7.2, -1.2, 1.35))                                     # feed cover rail
Wp(gb, "optic", *tz(16.65, -6.2, -2.6, 0.65))                                         # Elcan squad optic
Wp(gb, "lens", K(1.0, 16.15, 17.15, -6.28, -6.18))
Wp(gb, "steel", K(0.85, 15.2, 15.85, -1.5, -0.7))                                     # rear cover release latch
# Articulated 200-Round Ammo Box + Draped Brass Belt
gm = "weapon_machine_gun_mag"
Wp(gm, "ammo_can", KX(2.5, 6.1, 7.3, 12.2, -8.9, -2.3))                               # 200-round drum/box
Wp(gm, "paint", KX(2.4, 6.2, 12.2, 12.65, -9.1, -2.1))                                # ammo box lid
Wp(gm, "steel", KX(3.6, 5.0, 12.65, 13.1, -6.2, -5.0))                                # carry handle
Wp(gm, "brass", *[KX(2.2, 3.3, 12.6, 14.3, z, z + 0.42) for z in (-6.2, -5.6, -5.0, -4.4, -3.8)])
Wp(gm, "copper", *[KX(3.3, 3.75, 12.9, 14.0, z + 0.05, z + 0.35) for z in (-6.2, -5.6, -5.0, -4.4, -3.8)])

# 4. M134 6-Barrel Rotary Gatling Minigun: TRUE 6-barrel rotating cluster + electric motor + flex chute + clip-on ammo pack
g = "weapon_minigun_m134"
Wp(g, "gunmetal", *tz(13.4, -7.2, -2.4, 1.85))                                        # 8-sided rotor housing
Wp(g, "steel", *tz(13.4, -8.1, -7.2, 1.65))                                           # front rotor face plate
Wp(g, "paint", K(2.45, 12.5, 15.1, -2.4, 2.7))                                        # electric drive motor
Wp(g, "hazard", K(2.58, 12.45, 15.15, -2.4, -1.9))                                    # high-voltage warning band
Wp(g, "gunmetal", *[K(2.68, 12.75, 14.85, z, z + 0.28) for z in (-1.4, -0.4, 0.6, 1.6)])
Wp(g, "steel", *tz(13.8, 2.7, 3.3, 1.05))                                             # motor end cap
Wp(g, "steel", KX(-0.3, 0.3, 15.2, 16.5, -4.5, -3.9), KX(-0.3, 0.3, 15.2, 16.5, 0.0, 0.6))
Wp(g, "rubber", K(0.75, 15.7, 16.5, -4.8, 0.9))                                       # chainsaw top bar grip
Wp(g, "polymer", *grip(12.6, -1.6, 9.3, -0.4))
Wp(g, "steel", K(0.32, 11.4, 12.6, -3.0, -2.7))                                       # rotary trigger paddle
Wp(g, "gunmetal", KX(1.6, 3.0, 12.2, 13.8, -6.5, -3.2))                               # feeder/delinker
Wp(g, "gunmetal", KX(1.9, 3.15, 12.4, 13.45, -3.2, 0.5))                              # armored flex chute
Wp(g, "steel", *[KX(1.8, 3.25, 12.3, 13.55, z, z + 0.22) for z in (-2.4, -1.4, -0.4)])
Wp(g, "rubber", KX(-1.65, -1.2, 12.8, 13.4, -2.2, 3.1))                               # power conduit
# Articulated 6-Barrel Spinning Gatling Cluster! (spins around Z when firing!)
gb = "weapon_minigun_m134_bolt"
for bi in range(6):
    ang = bi * math.pi / 3.0
    bx, by = 0.92 * math.cos(ang), 0.92 * math.sin(ang)
    Wp(gb, "blued", K(0.56, 13.4 + by - 0.28, 13.4 + by + 0.28, -27.2, -8.1, bx))
    Wp(gb, "heat", K(0.66, 13.4 + by - 0.33, 13.4 + by + 0.33, -27.9, -27.2, bx))     # heat-blued muzzles
Wp(gb, "steel", *tz(13.4, -14.5, -13.9, 1.4), *tz(13.4, -20.8, -20.2, 1.4), *tz(13.4, -26.8, -26.2, 1.42))
# Articulated Clip-on 7.62mm Ammo Pack
gm = "weapon_minigun_m134_mag"
Wp(gm, "ammo_can", KX(1.8, 5.1, 8.3, 12.4, -1.1, 5.1))
Wp(gm, "paint", KX(1.7, 5.2, 12.4, 12.85, -1.3, 5.3))
Wp(gm, "brass", KX(2.2, 3.1, 12.4, 12.65, -0.2, 0.7))

# 5. AT-4 Quad Rocket Pod: beveled armored quad launcher + offset thermal sight + rear 4-rocket cassette mag
g = "weapon_rocket_launcher"
Wp(g, "paint", KX(-3.3, 3.3, 10.9, 17.5, -14.2, 2.0))                                 # main armored housing
Wp(g, "gunmetal", KX(-3.55, 3.55, 10.7, 17.7, -14.8, -14.1), KX(-3.55, 3.55, 10.7, 17.7, 1.9, 2.5))
Wp(g, "gunmetal", *[KX(-3.55, 3.55, 10.7, 17.7, z, z + 0.6) for z in (-9.2, -3.2)])
for dx in (-1.6, 1.6):
    for cy in (12.6, 15.8):
        Wp(g, "polymer", *tz(cy, -15.0, -14.6, 1.18, dx))                             # 8-sided launch tube mouths
        Wp(g, "warhead", *tz(cy, -15.25, -15.0, 0.68, dx))                            # seated rocket warheads
Wp(g, "rail", *pic_rail(10.2, -10.4, 0.2, 1.4))
Wp(g, "polymer", *grip(10.2, -3.6, 7.2, -2.5))
Wp(g, "polymer", rot_box(X - 0.6, 7.6, -6.2, 1.2, 2.6, 1.3, X, 10.2, -5.5, 14, 0, 0)) # angled foregrip
Wp(g, "steel", K(0.32, 9.0, 10.2, -4.5, -4.2))
Wp(g, "optic", KX(-4.75, -3.3, 14.5, 16.7, -10.2, -5.8))                              # thermal targeting unit
Wp(g, "lens_g", KX(-4.65, -3.4, 14.8, 16.4, -10.32, -10.2))
Wp(g, "steel", K(0.65, 17.5, 18.4, -8.8, -2.2))                                       # heavy carry handle
Wp(g, "rubber", K(2.1, 10.6, 13.6, 2.5, 3.5))                                         # shoulder recoil cushion
gm = "weapon_rocket_launcher_mag"
Wp(gm, "ammo_can", KX(-3.1, 3.1, 11.1, 17.3, 2.5, 3.4))                               # rear reloadable rocket cassette
for dx in (-1.6, 1.6):
    for cy in (12.6, 15.8):
        Wp(gm, "hazard", K(2.1, cy - 1.0, cy + 1.0, 3.4, 3.7, dx))                    # rear blast exhaust caps

# 6. RPG-7VR Pattern Launcher: 8-sided blued tube, walnut heat shield, flared venturi, PGO-7 sight, reloadable PG-7VR warhead!
g = "weapon_rpg7_heavy"
Wp(g, "blued", *tz(14.0, -12.0, 10.0, 1.02))                                          # 8-sided launch tube
Wp(g, "wood", *tz(14.0, -7.2, -1.4, 1.38))                                            # oiled walnut heat guard
Wp(g, "steel", *tz(14.0, -7.5, -7.2, 1.42), *tz(14.0, -1.4, -1.1, 1.42))              # heat guard retaining bands
Wp(g, "gunmetal", K(1.05, 12.6, 13.0, -5.2, 2.0))                                     # lower grip rail
Wp(g, "polymer", *grip(12.6, -4.4, 9.9, -3.5, 1.2, 1.55))                             # front angled grip
Wp(g, "polymer", *grip(12.9, 0.2, 9.5, 1.4))                                          # trigger grip
Wp(g, "steel", K(0.32, 11.6, 12.6, -0.6, -0.3))
Wp(g, "heat", *tz(14.0, 10.0, 11.6, 1.42))                                            # scorched venturi choke
Wp(g, "gunmetal", *tz(14.0, 11.6, 13.2, 1.85))                                        # flared exhaust cone
Wp(g, "optic", KX(1.0, 2.5, 14.6, 16.7, -3.8, 0.7))                                   # PGO-7 optical sight
Wp(g, "rubber", KX(1.2, 2.3, 15.0, 16.3, 0.7, 1.7))
Wp(g, "lens", KX(1.1, 2.4, 14.8, 16.5, -3.92, -3.8))
Wp(g, "steel", K(0.3, 15.0, 16.1, -9.2, -8.8), K(0.6, 15.0, 15.9, -1.0, -0.6))
Wp(g, "fabric", KX(-1.18, -1.0, 12.6, 13.4, -10.2, 8.2))
# Articulated Reloadable PG-7VR Tandem Warhead!
gm = "weapon_rpg7_heavy_mag"
Wp(gm, "gunmetal", *tz(14.0, -14.6, -11.6, 0.72))                                     # booster neck
Wp(gm, "warhead", *tz(14.0, -20.6, -14.6, 2.35))                                      # main HEAT warhead body
Wp(gm, "hazard", *tz(14.0, -17.3, -16.6, 2.42))                                       # yellow fuze stencil band
Wp(gm, "warhead", *tz(14.0, -22.6, -20.6, 1.62), *tz(14.0, -24.2, -22.6, 0.92))       # tapered ogive
Wp(gm, "steel", *tz(14.0, -26.2, -24.2, 0.36))                                        # piezo standoff probe

# 7. Mining Drill
g = "tool_mining_drill"
add(g, (X - 2.6, 10.6, -10.0, 5.2, 6.2, 8.0),
    *[(X - 2.8, 10.4, z, 5.6, 6.6, 0.4) for z in (-9.4, -8.2, -7.0, -5.8, -4.6, -3.4)],
    (X - 1.8, 16.8, -9.0, 3.6, 0.6, 6.0),
    (X - 1.2, 9.6, -6.0, 2.4, 1.0, 3.0),
    (X - 0.6, 8.0, -4.0, 1.2, 2.4, 1.6),
    (X + 2.6, 12.0, -8.0, 0.6, 3.0, 4.0),
    *disc_z(X, 13.7, -11.0, 2.6, 1.0),
    *disc_z(X, 13.7, -12.0, 2.0, 0.6))
for i, (rad, ln) in enumerate([(2.2, 3.0), (1.7, 3.0), (1.2, 3.0), (0.75, 2.6), (0.35, 2.4)]):
    z0 = -12.0 - 3.0 * (i + 1) + (3.0 - ln)
    add(g, (X - rad, 13.7 - rad, z0, 2 * rad, 2 * rad, ln))
    for k, (dx, dy) in enumerate([(1, 0), (0, 1), (-1, 0), (0, -1)]):
        f = 0.35
        add(g, (X + dx * rad - f / 2, 13.7 + dy * rad - f / 2, z0 + ln * k / 4, f, f, ln / 4 + 0.3))
add(g, (X - 0.15, 13.55, -28.6, 0.3, 0.3, 1.2))

# 8. Forestry Chainsaw
g = "tool_chainsaw"
add(g, (X - 2.2, 10.4, -9.0, 4.4, 6.2, 7.0),
    *[(X - 2.4, 11.0 + 1.0 * i, -8.6, 4.8, 0.3, 4.0) for i in range(5)],
    (X - 1.6, 16.6, -8.0, 3.2, 1.0, 4.0),
    (X - 0.4, 17.6, -9.0, 0.8, 1.6, 0.6), (X - 0.4, 18.6, -9.0, 0.8, 0.6, 6.0),
    (X + 2.2, 11.4, -7.6, 1.0, 2.0, 3.0),
    (X - 0.6, 8.6, -4.0, 1.2, 2.0, 1.6),
    (X - 1.2, 12.6, -11.0, 2.4, 2.4, 2.0),
    (X - 0.3, 10.4, -29.0, 0.6, 7.0, 18.4),
    *disc_x(X - 0.3, 13.9, -29.0, 3.5, 0.6),
    (X - 1.6, 9.8, -11.0, 3.2, 1.0, 0.6))
for z in range(-29, -10, 1):
    add(g, (X - 0.45, 17.4, z, 0.9, 0.4, 0.5), (X - 0.45, 10.0, z, 0.9, 0.4, 0.5))

# 9. 7.62mm Marksman DMR Battle Rifle: HK417/G28 precision DMR, quad-rail, LPVO scope, angled grip, straight mag & HK charging bolt
g = "weapon_battle_rifle"
Wp(g, "gunmetal", K(2.05, 12.6, 15.25, -6.2, 1.0))                                    # precision billet upper
Wp(g, "gunmetal", K(1.05, 14.8, 15.65, -13.0, -6.2))                                  # cocking tube
Wp(g, "polymer", K(1.85, 11.6, 12.6, -4.4, 0.7))                                      # lower trigger group
Wp(g, "rail", *pic_rail(15.25, -14.2, 0.6, 1.35))                                     # full-length DMR top rail
Wp(g, "polymer", K(2.25, 12.6, 14.85, -14.4, -6.2))                                   # free-float vented handguard
Wp(g, "gunmetal", *[K(2.38, 13.15, 13.6, z, z + 0.95) for z in (-13.2, -11.5, -9.8, -8.1)])
Wp(g, "polymer", rot_box(X - 0.55, 10.7, -11.8, 1.1, 2.1, 1.0, X, 12.6, -11.3, 18, 0, 0))  # stubby vertical foregrip
for pm, pb in peq_laser(-1.55, 13.8, -11.0):
    Wp(g, pm, pb)
Wp(g, "blued", *tz(14.0, -25.4, -14.4, 0.54))                                         # heavy match barrel
Wp(g, "gunmetal", K(0.95, 14.6, 16.25, -15.8, -14.6))                                 # flip-up front sight
Wp(g, "heat", *tz(14.0, -27.6, -25.4, 0.8))                                           # 3-prong tactical flash hider
Wp(g, "gunmetal", K(1.75, 13.85, 14.15, -27.2, -25.8))
Wp(g, "steel", *guard(10.9, -3.9, -1.6, 11.6))
Wp(g, "polymer", *grip(12.4, -1.6, 9.1, -0.3))
Wp(g, "polymer", K(1.65, 12.4, 15.05, 1.0, 4.0), K(1.85, 11.0, 15.25, 4.0, 7.3))      # precision sniper stock
Wp(g, "polymer", K(1.4, 15.25, 15.9, 3.2, 6.6))                                       # cheek riser
Wp(g, "rubber", K(2.05, 10.6, 15.45, 7.3, 7.95))
Wp(g, "gunmetal", K(1.25, 15.65, 16.3, -5.2, -1.4))                                   # cantilever scope mount
Wp(g, "optic", *tz(16.95, -6.8, 0.2, 0.62))                                           # LPVO variable scope
Wp(g, "optic", *tz(16.95, -8.4, -6.8, 0.88))                                          # front bell
Wp(g, "rubber", *tz(16.95, 0.2, 1.25, 0.78))
Wp(g, "lens", K(1.25, 16.3, 17.6, -8.52, -8.4))
Wp(g, "steel", K(0.65, 17.55, 18.2, -3.5, -2.7))
gm = "weapon_battle_rifle_mag"
Wp(gm, "mag", K(1.65, 7.3, 12.5, -6.3, -3.95))                                        # ribbed 20-round DMR mag
Wp(gm, "brass", KX(-0.88, -0.82, 8.2, 11.4, -5.8, -4.6))                              # witness window
Wp(gm, "gunmetal", K(1.85, 6.85, 7.3, -6.5, -3.75))                                   # ranger baseplate
gb = "weapon_battle_rifle_bolt"
Wp(gb, "steel", KX(-1.75, -0.55, 15.0, 15.45, -11.6, -10.9))                          # forward HK slap charging handle

# 10. 30mm Hand-Held Autocannon: armored mech bushmaster, 12-sided side drum, twin chrome recoil pistons, triple-baffle brake
g = "weapon_autocannon_30mm"
Wp(g, "paint", K(3.05, 11.6, 15.65, -12.2, 1.2))                                      # armored cannon receiver
Wp(g, "gunmetal", K(3.25, 15.65, 16.1, -11.8, 0.8))                                   # top armor deck
Wp(g, "steel", *[K(0.42, 16.1, 16.35, z, z + 0.42, dx) for z in (-10.2, -6.0, -1.8) for dx in (-1.25, 1.25)])
Wp(g, "blued", *tz(13.8, -30.4, -12.2, 0.94))                                         # 8-sided 30mm cannon barrel
Wp(g, "gunmetal", K(2.65, 12.5, 16.5, -16.2, -15.5), K(2.65, 12.5, 16.5, -20.8, -20.1))  # barrel cradle clamps
Wp(g, "heat", K(2.9, 12.5, 15.1, -35.6, -30.4))                                       # heavy triple-baffle brake
Wp(g, "gunmetal", *[K(3.55, 13.15, 14.45, z, z + 0.62) for z in (-34.8, -33.2, -31.6)])
Wp(g, "polymer", *grip(11.6, -2.8, 8.4, -1.7))
Wp(g, "steel", K(0.32, 10.6, 11.6, -4.0, -3.7))
Wp(g, "gunmetal", K(2.25, 11.0, 15.05, 1.2, 3.7))                                     # pneumatic buffer stock
Wp(g, "rubber", K(2.65, 10.6, 15.45, 3.7, 4.55))
Wp(g, "gunmetal", KX(-2.25, -1.5, 11.6, 13.1, -8.2, -4.8))                            # spent casing ejection chute
Wp(g, "optic", K(1.15, 16.1, 17.4, -5.4, -2.8))                                       # reflex fire-control sight
Wp(g, "lens", K(0.9, 16.3, 17.2, -5.52, -5.4))
gm = "weapon_autocannon_30mm_mag"
Wp(gm, "ammo_can", *drum_x(X + 1.5, X + 3.6, 12.6, -6.0, 2.7))                        # smooth 12-sided 30mm side drum
Wp(gm, "hazard", KX(3.55, 3.7, 12.2, 13.0, -8.4, -3.6))                               # drum caution stripe
Wp(gm, "steel", *drum_x(X + 3.6, X + 4.05, 12.6, -6.0, 1.15))                         # central winding hub
gb = "weapon_autocannon_30mm_bolt"
Wp(gb, "chrome", *tz(15.65, -20.2, -12.2, 0.46, -0.75), *tz(15.65, -20.2, -12.2, 0.46, 0.75))  # reciprocating recoil pistons
Wp(gb, "steel", KX(-2.4, -1.5, 14.3, 14.9, -9.8, -9.0))                               # side cocking lever

# 11. 8-Gauge Breaching Shotgun: Origin-12/AA-12 combat breacher, 12-sided 20-rd drum, side-saddle shells, breaching teeth
g = "weapon_shotgun_breacher"
Wp(g, "paint", K(2.25, 12.4, 15.45, -9.2, 0.8))                                       # heavy boxy receiver
Wp(g, "gunmetal", K(0.65, 15.45, 16.7, -8.2, -7.5), K(0.65, 15.45, 16.7, -1.4, -0.7))
Wp(g, "gunmetal", K(1.05, 16.7, 17.3, -8.6, -0.3))                                    # tactical carry handle
Wp(g, "rail", *pic_rail(17.25, -8.2, -0.8, 0.95))
Wp(g, "optic", K(1.15, 17.7, 18.65, -5.8, -3.4))                                      # micro reflex sight
Wp(g, "lens_g", K(0.85, 17.88, 18.5, -5.9, -5.8))
Wp(g, "polymer", K(2.45, 12.6, 15.05, -15.2, -9.2))                                   # vented fore-end
Wp(g, "gunmetal", *[K(2.58, 13.4, 13.85, z, z + 1.05) for z in (-14.2, -12.5, -10.8)])
Wp(g, "blued", *tz(14.0, -22.2, -15.2, 0.78))                                         # 8-gauge wide-bore barrel
Wp(g, "heat", K(2.3, 12.6, 15.4, -23.6, -22.2))                                       # standoff breaching muzzle
Wp(g, "steel", *[K(0.52, y0, y0 + 0.62, -24.7, -23.6, dx) for dx in (-0.88, 0.88) for y0 in (12.4, 15.0)])
Wp(g, "shells", *[KX(1.12, 1.55, 13.0, 14.65, z, z + 0.62) for z in (-14.5, -13.65, -12.8, -11.95, -11.1)])
Wp(g, "steel", *guard(10.9, -2.6, -1.6, 12.4))
Wp(g, "polymer", *grip(12.4, -1.6, 9.1, -0.4))
Wp(g, "polymer", K(1.85, 12.6, 15.45, 0.8, 6.8))
Wp(g, "rubber", K(2.05, 11.6, 15.85, 6.8, 7.65))
gm = "weapon_shotgun_breacher_mag"
Wp(gm, "mag", *drum_x(X - 1.45, X + 1.45, 9.0, -5.6, 3.05))                           # smooth 12-sided 20-rd shotgun drum!
Wp(gm, "steel", *drum_x(X + 1.45, X + 1.8, 9.0, -5.6, 1.05))                          # drum hub
Wp(gm, "shells", KX(-1.52, -1.45, 7.5, 10.5, -6.2, -5.0))                             # red shell drum window
gb = "weapon_shotgun_breacher_bolt"
Wp(gb, "steel", KX(-2.05, -1.1, 14.0, 14.55, -6.2, -5.4))                             # reciprocating charging handle

# 12. 40mm Six-Shot Revolving Grenade Launcher: Milkor MGL-140 with spinning 6-chamber cylinder!
g = "weapon_grenade_launcher"
Wp(g, "gunmetal", K(1.45, 16.6, 17.25, -12.2, -0.9))                                  # top bridge strap
Wp(g, "rail", *pic_rail(17.2, -11.8, -1.4, 1.25))
Wp(g, "gunmetal", K(1.85, 11.4, 17.0, -2.6, -0.9), K(1.85, 11.4, 17.0, -12.8, -11.2))
Wp(g, "paint", *tz(15.7, -21.2, -12.8, 1.08))                                         # 8-sided 40mm rifled barrel
Wp(g, "gunmetal", K(2.65, 14.0, 17.25, -16.2, -15.0))
Wp(g, "heat", *tz(15.7, -21.9, -21.2, 1.24))                                          # muzzle crown
Wp(g, "polymer", rot_box(X - 0.65, 11.7, -17.2, 1.3, 2.8, 1.35, X, 14.4, -16.5, 12, 0, 0))  # tactical vertical foregrip
Wp(g, "polymer", *grip(11.6, -1.9, 8.5, -0.8))
Wp(g, "steel", *guard(10.4, -3.4, -1.8, 11.4))
Wp(g, "gunmetal", K(1.2, 13.8, 14.6, -1.0, 5.6), strut(0.85, 11.4, -0.8, 11.2, 5.6, 0.7))
Wp(g, "rubber", K(1.85, 10.6, 15.0, 5.6, 6.45))
Wp(g, "optic", KX(-2.1, -1.0, 16.4, 18.1, -9.2, -6.8))                                # quadrant reflex sight
Wp(g, "lens_g", KX(-2.0, -1.1, 16.7, 17.9, -9.32, -9.2))
# Articulated Revolving 6-Chamber 40mm Cylinder!
gm = "weapon_grenade_launcher_mag"
for k in range(6):
    a = math.pi / 2 + k * math.pi / 3
    dx, cy = 1.72 * math.cos(a), 14.0 + 1.72 * math.sin(a)
    Wp(gm, "paint", *tz(cy, -11.1, -2.8, 0.72, dx))                                   # 8-sided grenade chamber
    Wp(gm, "brass", K(0.95, cy - 0.48, cy + 0.48, -2.8, -2.55, dx))                   # brass 40mm case head
Wp(gm, "steel", *tz(14.0, -11.5, -2.4, 0.52))                                         # central cylinder spindle

# 13. 84mm Carl Gustaf Recoilless Rifle: smooth 8-sided tube, swinging rear venturi breech (_bolt) + 84mm brass HEAT shell (_mag)
g = "weapon_recoilless_rifle"
Wp(g, "paint", *tz(14.2, -22.2, 9.0, 1.42))                                           # 8-sided launch tube
Wp(g, "gunmetal", *[b for z in (-21.5, -14.0, -6.0, 2.0) for b in tz(14.2, z, z + 0.65, 1.58)])
Wp(g, "gunmetal", *tz(14.2, -23.2, -22.2, 1.68))                                      # muzzle flare ring
Wp(g, "fabric", K(1.65, 11.0, 12.8, 2.0, 7.0))                                        # padded shoulder saddle
Wp(g, "gunmetal", K(1.2, 12.8, 13.2, -4.2, 1.6))
Wp(g, "polymer", *grip(12.8, 0.1, 9.5, 1.1, 1.2, 1.65))
Wp(g, "polymer", *grip(12.8, -3.2, 9.9, -2.4, 1.2, 1.55))
Wp(g, "gunmetal", KX(-2.05, -1.2, 13.8, 14.8, -6.2, -2.0))                            # sight bracket
Wp(g, "optic", KX(-3.45, -2.0, 13.6, 15.5, -7.2, -1.6))
Wp(g, "lens", KX(-3.35, -2.1, 13.8, 15.3, -7.32, -7.2))
Wp(g, "rubber", KX(-3.25, -2.2, 13.8, 15.3, -1.6, -0.8))
Wp(g, "gunmetal", K(0.6, 15.6, 16.65, -12.0, -11.4), K(0.6, 15.6, 16.65, -8.6, -8.0))
Wp(g, "polymer", K(0.65, 16.65, 17.1, -12.3, -8.0))
# Articulated Hinged Rear Venturi Breech (swings open 70 deg during reload!)
gb = "weapon_recoilless_rifle_bolt"
Wp(gb, "gunmetal", *tz(14.2, 9.0, 11.0, 1.82))                                        # breech locking ring
Wp(gb, "heat", *tz(14.2, 11.0, 12.8, 1.55))                                           # venturi exhaust cone
Wp(gb, "steel", KX(1.6, 2.45, 13.6, 15.0, 9.4, 10.6), KX(-2.25, -1.6, 13.6, 14.8, 9.4, 10.6))
# Articulated 84mm Brass HEAT Shell (slides into open breech during reload!)
gm = "weapon_recoilless_rifle_mag"
Wp(gm, "brass", *tz(14.2, 3.2, 8.8, 1.05))                                            # 84mm cartridge case
Wp(gm, "warhead", *tz(14.2, 0.8, 3.2, 0.95))                                          # HEAT warhead inside breech

# 14. Guided ATGM (Javelin-style): 8-sided canister + CLU with dual lenses + reloadable rear missile canister
g = "weapon_atgm_guided"
Wp(g, "paint", *tz(14.2, -18.2, 5.2, 2.32))                                           # 8-sided launch canister
Wp(g, "gunmetal", *tz(14.2, -18.8, -18.2, 2.52))                                      # front bumper ring
Wp(g, "rubber", K(3.1, 12.7, 15.7, -19.05, -18.8))                                    # front impact cap
Wp(g, "fabric", *[b for z in (-12.0, -4.0, 2.0) for b in tz(14.2, z, z + 0.52, 2.48)])
Wp(g, "paint", KX(-5.1, -2.3, 11.6, 15.7, -6.8, -0.4))                                # Command Launch Unit (CLU)
Wp(g, "lens", KX(-4.7, -3.85, 13.4, 14.9, -6.92, -6.8))                               # daylight optic
Wp(g, "lens_g", KX(-3.45, -2.6, 13.4, 14.9, -6.92, -6.8))                             # FLIR thermal seeker
Wp(g, "rubber", KX(-4.9, -2.5, 12.4, 15.3, -0.4, 0.65))                               # eyepiece hood
Wp(g, "steel", KX(-4.65, -2.7, 15.7, 16.3, -5.2, -2.0))
Wp(g, "gunmetal", KX(-4.65, -2.7, 11.0, 11.6, -5.2, -1.0))                            # CLU battery
Wp(g, "gunmetal", K(1.25, 11.6, 11.95, -5.0, 0.0))
Wp(g, "polymer", *grip(11.6, -2.4, 8.6, -1.4, 1.2, 1.65))
Wp(g, "polymer", rot_box(X - 0.55, 9.0, -4.6, 1.1, 2.6, 1.2, X, 11.6, -4.0, 14, 0, 0))
gm = "weapon_atgm_guided_mag"
Wp(gm, "gunmetal", *tz(14.2, 5.2, 6.7, 2.5))                                          # rear canister cap & battery pack
Wp(gm, "hazard", *tz(14.2, 5.4, 5.9, 2.56))
Wp(gm, "rubber", K(3.1, 12.7, 15.7, 6.7, 7.0))

# 15. Heavy Napalm Flamethrower: valve block, perforated shroud, pilot flame + detachable twin crimson fuel tanks!
g = "weapon_flamethrower"
Wp(g, "gunmetal", K(2.05, 11.8, 14.65, -8.2, 0.8))                                    # pressurized valve manifold
Wp(g, "steel", *tz(13.8, -24.2, -8.2, 0.58))                                          # fuel wand
Wp(g, "perforated", *tz(13.8, -20.2, -10.0, 1.05))                                    # 8-sided perforated heat shroud
Wp(g, "heat", *tz(13.8, -26.2, -24.2, 0.88))                                          # scorched flame nozzle
Wp(g, "gunmetal", K(1.05, 12.0, 12.95, -25.2, -22.6))                                 # piezo igniter
Wp(g, "ember", K(0.42, 12.1, 12.65, -25.8, -25.2))                                    # glowing amber pilot flame
Wp(g, "lens", K(0.85, 11.2, 12.05, -12.0, -11.2, 1.3))                                # pressure gauge
Wp(g, "rubber", KX(1.4, 2.0, 10.0, 12.4, -6.0, -5.4), KX(1.0, 2.0, 12.4, 13.0, -6.0, -3.6))
Wp(g, "polymer", *grip(11.8, -2.2, 8.7, -1.2))
Wp(g, "steel", K(0.32, 10.8, 11.8, -3.6, -3.3))
Wp(g, "gunmetal", K(1.45, 12.4, 14.25, 0.8, 4.7))
Wp(g, "rubber", K(1.85, 11.6, 14.85, 4.7, 5.5))
# Articulated Twin Napalm Fuel Canisters (drop out & swap on reload!)
gm = "weapon_flamethrower_mag"
Wp(gm, "fuel", *tz(10.0, -16.2, -6.0, 1.24, -1.32), *tz(10.0, -16.2, -6.0, 1.24, 1.32))
Wp(gm, "steel", *tz(10.0, -16.8, -16.2, 0.92, -1.32), *tz(10.0, -16.8, -16.2, 0.92, 1.32))
Wp(gm, "fabric", K(5.3, 8.6, 11.4, -14.2, -13.6), K(5.3, 8.6, 11.4, -8.2, -7.6))
Wp(gm, "hazard", K(5.2, 8.7, 11.3, -11.1, -10.6))

# 16. Vibro-Blade: tactical mech high-frequency cleaver with beveled edge & glowing resonator core
g = "weapon_vibro_blade"
Wp(g, "fabric", K(1.05, 11.4, 12.6, -2.6, 0.8))
Wp(g, "steel", K(1.45, 11.2, 12.8, 0.8, 1.65))
Wp(g, "gunmetal", K(2.5, 10.5, 14.3, -3.5, -2.6))
Wp(g, "paint", K(1.65, 11.6, 14.45, -7.2, -3.5))
Wp(g, "gunmetal", *[K(1.78, 13.4, 13.72, z, z + 0.3) for z in (-6.6, -5.7, -4.8, -3.9)])
Wp(g, "glow", KX(-0.9, -0.82, 12.2, 12.85, -5.9, -4.6))
Wp(g, "steel", K(0.52, 11.0, 14.6, -29.2, -7.2))
Wp(g, "blade_edge", K(0.32, 10.35, 11.0, -29.2, -7.2))
Wp(g, "gunmetal", K(0.84, 14.6, 15.25, -27.2, -7.2))
Wp(g, "steel", K(0.52, 11.0, 13.4, -30.6, -29.2), K(0.52, 11.0, 12.2, -31.8, -30.6))
Wp(g, "blade_edge", K(0.32, 10.35, 11.0, -31.6, -29.2))
Wp(g, "gunmetal", *[K(0.62, 15.25, 15.68, z, z + 0.5) for z in (-14.2, -13.0, -11.8, -10.6, -9.4)])
Wp(g, "glow", K(0.58, 13.38, 13.64, -26.2, -7.4))

# 17. 20mm Bolt-Action Anti-Tank Rifle: rotating+sliding bolt-action (_bolt) & 20mm brass shell (_mag)!
g = "weapon_antitank_rifle"
Wp(g, "gunmetal", *tz(14.0, -8.2, 1.0, 1.12))                                         # 8-sided steel receiver
Wp(g, "blued", *tz(14.0, -14.2, -8.2, 0.82), *tz(14.0, -38.4, -14.2, 0.58))           # ultra-long stepped barrel
Wp(g, "heat", K(2.5, 13.0, 15.0, -42.0, -38.4))                                       # heavy side-venting brake
Wp(g, "gunmetal", K(3.05, 13.4, 14.6, -41.4, -40.8), K(3.05, 13.4, 14.6, -39.9, -39.3))
Wp(g, "wood", K(1.85, 12.2, 13.8, -12.2, -6.0))
Wp(g, "wood", K(1.65, 11.6, 13.2, -6.0, 1.0))
Wp(g, "wood", *grip(12.0, -2.6, 8.9, -1.2))
Wp(g, "steel", *guard(10.6, -4.0, -1.8, 11.6))
Wp(g, "steel", *tz(13.8, 1.0, 5.1, 0.62))                                             # buffer tube
Wp(g, "steel", *[K(1.45, 13.1, 14.5, z, z + 0.32) for z in (1.6, 2.4, 3.2, 4.0)])     # recoil buffer spring
Wp(g, "rubber", K(1.85, 10.6, 15.6, 5.1, 6.3))
Wp(g, "fabric", K(1.25, 14.2, 15.45, 1.6, 4.7))
Wp(g, "gunmetal", K(0.52, 15.0, 16.25, -13.6, -13.0), K(0.52, 15.0, 16.25, -10.4, -9.8))
Wp(g, "wood", K(0.65, 16.25, 16.85, -14.1, -9.4))
Wp(g, "gunmetal", KX(-1.85, -1.0, 14.2, 15.4, -6.2, -2.0))                            # offset scope mount
Wp(g, "optic", *tz(15.8, -7.2, -0.4, 0.58, -1.9))
Wp(g, "optic", *tz(15.8, -8.8, -7.2, 0.84, -1.9))
Wp(g, "lens", KX(-2.55, -1.25, 15.2, 16.45, -8.92, -8.8))
Wp(g, "rubber", *tz(15.8, -0.4, 0.65, 0.72, -1.9))
Wp(g, "gunmetal", K(1.45, 12.6, 13.4, -21.2, -20.0))
Wp(g, "steel", KX(-1.05, -0.5, 8.0, 12.6, -21.1, -20.4), KX(0.5, 1.05, 8.0, 12.6, -21.1, -20.4))
Wp(g, "rubber", KX(-1.45, -0.2, 7.6, 8.0, -21.5, -20.0), KX(0.2, 1.45, 7.6, 8.0, -21.5, -20.0))
# Articulated Rotating + Sliding Bolt Action & 20mm Brass Round!
gb = "weapon_antitank_rifle_bolt"
Wp(gb, "steel", *tz(14.0, -2.6, 0.4, 0.62))                                           # bolt body
Wp(gb, "steel", KX(-2.5, -1.0, 14.0, 14.6, -0.7, -0.1))                               # bolt lever
Wp(gb, "wood", KX(-2.95, -2.3, 13.4, 14.65, -0.9, 0.1))                               # wooden bolt knob
gm = "weapon_antitank_rifle_mag"
Wp(gm, "brass", *tz(14.0, -5.2, -2.4, 0.55))                                          # massive 20mm brass casing
Wp(gm, "copper", *tz(14.0, -6.2, -5.2, 0.44))                                         # AP copper projectile tip

# 18. Hydraulic Pile Bunker: reciprocating chrome stake (_bolt) + reloadable top drive charge cassette (_mag)!
g = "weapon_pile_bunker"
Wp(g, "rubber", K(1.05, 10.8, 13.0, -1.6, -0.4))
Wp(g, "paint", K(3.25, 12.2, 15.85, -15.2, -2.4))
Wp(g, "hazard", K(3.38, 12.1, 15.95, -15.2, -14.5))
Wp(g, "gunmetal", *[K(3.38, 13.0, 13.32, z, z + 0.32) for z in (-12.2, -10.6, -9.0)])
Wp(g, "gunmetal", *tz(14.0, -16.4, -15.2, 1.65))
Wp(g, "chrome", KX(-2.45, -1.6, 12.4, 13.4, -14.2, -3.0), KX(1.6, 2.45, 12.4, 13.4, -14.2, -3.0))
Wp(g, "steel", KX(-1.45, -0.9, 12.4, 13.0, -1.0, 4.0), KX(0.9, 1.45, 12.4, 13.0, -1.0, 4.0))
Wp(g, "paint", K(3.05, 11.6, 15.05, 4.0, 5.65))
Wp(g, "fabric", K(3.15, 12.0, 14.65, 4.4, 5.25))
gb = "weapon_pile_bunker_bolt"
Wp(gb, "chrome", *tz(14.0, -23.4, -16.0, 0.78))                                       # thrusting chrome armor-piercing stake!
Wp(gb, "heat", K(1.05, 13.48, 14.52, -24.6, -23.4), K(0.52, 13.74, 14.26, -25.5, -24.6))
gm = "weapon_pile_bunker_mag"
Wp(gm, "gunmetal", K(2.05, 15.85, 17.1, -8.2, -3.0))                                  # top charge cassette
Wp(gm, "brass", *[KX(1.0, 1.35, 16.0, 16.95, z, z + 0.82) for z in (-7.7, -6.5, -5.3, -4.1)])

# 19. 66mm Quad Tactical Smoke Discharger: 4 8-sided tubes + reloadable front smoke canister pack (_mag)
g = "weapon_smoke_launcher"
Wp(g, "gunmetal", K(3.45, 11.4, 12.2, -12.0, -1.8, -0.8))
for dx in (-2.2, 0.2):
    for cy in (13.4, 15.6):
        Wp(g, "paint", *tz(cy, -12.6, -2.8, 1.08, dx))
Wp(g, "gunmetal", KX(-3.55, 1.55, 12.2, 16.85, -10.6, -10.0), KX(-3.55, 1.55, 12.2, 16.85, -5.4, -4.8))
Wp(g, "gunmetal", KX(-3.45, 1.45, 12.2, 16.85, -2.8, -1.8))
Wp(g, "rubber", KX(1.0, 1.45, 11.8, 12.6, -2.6, 1.0))
Wp(g, "polymer", *grip(11.4, -1.9, 8.6, -0.8))
Wp(g, "steel", *guard(10.4, -3.4, -1.8, 11.4))
Wp(g, "polymer", rot_box(X - 0.6, 8.8, -12.6, 1.2, 2.6, 1.2, X, 11.4, -12.0, 12, 0, 0))
Wp(g, "polymer", K(2.05, 11.8, 14.45, -1.8, 3.6))
Wp(g, "rubber", K(2.25, 11.2, 14.85, 3.6, 4.45))
Wp(g, "optic", KX(-4.25, -3.3, 14.0, 15.65, -9.0, -7.0))
Wp(g, "lens_g", KX(-4.15, -3.4, 14.2, 15.45, -9.12, -9.0))
Wp(g, "hazard", KX(-3.55, 1.55, 12.2, 12.55, -12.0, -11.2))
gm = "weapon_smoke_launcher_mag"
for dx in (-2.2, 0.2):
    for cy in (13.4, 15.6):
        Wp(gm, "smoke", *tz(cy, -13.2, -12.2, 0.72, dx))                              # 4 reloadable smoke canisters

Wp("weapon_riot_shield", "shield_plate",
   (4.5, 9.0, -6.5, 6.0, 20.0, 0.8),   # Center shield body
   (10.5, 9.0, -5.7, 1.8, 20.0, 1.2),  # Left curved wing
   (2.7, 9.0, -5.7, 1.8, 20.0, 1.2))   # Right curved wing
Wp("weapon_riot_shield", "shield_glass", (5.5, 23.0, -6.7, 4.0, 2.0, 0.4))   # viewport
Wp("weapon_riot_shield", "steel", (2.5, 29.0, -6.5, 10.0, 0.8, 2.0), (2.5, 8.2, -6.5, 10.0, 0.8, 2.0))   # strike rims
Wp("weapon_riot_shield", "gunmetal", (6.0, 16.5, -4.5, 2.0, 2.0, 4.0))       # forearm clamp

Wp("weapon_stun_baton", "rubber", (X - 0.5, 11.0, -3.0, 1.0, 5.0, 1.0))      # grip
Wp("weapon_stun_baton", "gunmetal", (X - 1.0, 16.0, -3.5, 2.0, 0.6, 2.0))    # guard disc
Wp("weapon_stun_baton", "polymer", (X - 0.4, 16.6, -2.9, 0.8, 16.0, 0.8))    # shaft
Wp("weapon_stun_baton", "stun", (X - 0.6, 32.6, -3.1, 1.2, 3.0, 1.2))        # electrode tip
Wp("weapon_stun_baton", "steel", *[(X - 0.6, y, -3.1, 1.2, 0.5, 1.2) for y in (20.0, 24.0, 28.0)])   # arc rings

Wp("weapon_fishing_rod", "gunmetal", (X - 0.8, 12.0, -3.0, 1.6, 4.0, 1.6))
Wp("weapon_fishing_rod", "steel", *ring_x(X - 1.2, 14.0, -4.5, 1.8, 2.4))
Wp("weapon_fishing_rod", "graphite", (X - 0.5, 16.0, -4.0, 1.0, 12.0, 1.0), (X - 0.4, 28.0, -4.0, 0.8, 12.0, 0.8),
   (X - 0.3, 40.0, -4.0, 0.6, 12.0, 0.6))
Wp("weapon_fishing_rod", "chrome", *[(X - 0.3, y, -4.8, 0.6, 0.6, 0.8) for y in (22.0, 34.0, 46.0, 51.5)])
Wp("weapon_fishing_rod", "fuel", (X - 0.5, 48.0, -6.0, 1.0, 1.6, 1.0))      # bobber

# the riot shield hangs off left_hand, authored around the pre-Phase-1 wrist (x 7, y 17.6)
C["weapon_riot_shield"] = shift(C["weapon_riot_shield"], (2.0, -1.0, 0.0))
for _b, _m in WMAT.items():
    assert len(_m) == len(C[_b]), f"material list out of step for {_b}"

# ==================== RIDER ENVELOPE & CLEARANCE CHECKS ====================
def overlaps(a, b, eps=0.05):
    return all(a[i] + eps < b[i] + b[i + 3] and b[i] + eps < a[i] + a[i + 3] for i in range(3))


def aabb(b):
    """World AABB of a (possibly rotated) box."""
    if len(b) < 12:
        return b[:6]
    x, y, z, sx, sy, sz, px, py, pz, rx, ry, rz = b
    rx, ry, rz = map(math.radians, (rx, ry, rz))
    cx, snx, cy, sny, cz, snz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
    pts = []
    for dx in (0, sx):
        for dy in (0, sy):
            for dz in (0, sz):
                v = (x + dx - px, y + dy - py, z + dz - pz)
                v = (v[0], v[1] * cx - v[2] * snx, v[1] * snx + v[2] * cx)
                v = (v[0] * cy + v[2] * sny, v[1], -v[0] * sny + v[2] * cy)
                v = (v[0] * cz - v[1] * snz, v[0] * snz + v[1] * cz, v[2])
                pts.append((v[0] + px, v[1] + py, v[2] + pz))
    lo = [min(p[i] for p in pts) for i in range(3)]
    hi = [max(p[i] for p in pts) for i in range(3)]
    return (*lo, *(hi[i] - lo[i] for i in range(3)))


HEAD_GROUP = tuple(n for n in BONE_NAMES if n == "head" or n.startswith("armor_head"))
CANOPIES = tuple(n for n in BONE_NAMES if n.startswith("canopy_"))
POSED = ("arm", "forearm", "hand", "weapon", "tool", "rifle")
FULL_RIDER = [RIDER[0]] + head_pitch_boxes() + RIDER[2:]
CLEARANCE_REQ = 1.0
INFLATED_RIDER = [(r[0] - CLEARANCE_REQ, r[1] - CLEARANCE_REQ, r[2] - CLEARANCE_REQ,
                   r[3] + 2 * CLEARANCE_REQ, r[4] + 2 * CLEARANCE_REQ, r[5] + 2 * CLEARANCE_REQ) for r in FULL_RIDER]
crouch_drop = SEAT_DROP / MODEL_SCALE
lowered = lambda boxes, dy: [(b[0], b[1] + dy, b[2], b[3], b[4], b[5]) for b in boxes]

# 1. canopies keep >= 1 px around the pilot (head swept +-30 deg), standing and crouched
for dy in (0.0, crouch_drop):
    inf = lowered(INFLATED_RIDER, dy)
    bad = [(n, b) for n in CANOPIES for b in C[n] if any(overlaps(lowered([aabb(b)], dy)[0], r, eps=0.001) for r in inf)]
    assert not bad, f"canopy clearance < 1 px (dy {dy}): " + ", ".join(f"{n}{tuple(round(v, 1) for v in b[:6])}" for n, b in bad[:12])

# 2. nothing static (frame or armor) clips the seated pilot, standing or crouched
for dy in (0.0, crouch_drop):
    rider = lowered(RIDER, dy)
    bad = [(n, b) for n, cubes in C.items() if not any(k in n for k in POSED) and n != "upper_back_seat" and n not in CANOPIES
           for b in cubes if any(overlaps(lowered([aabb(b)], dy)[0], r) for r in rider)]
    assert not bad, f"frame clashes (dy {dy}): " + ", ".join(f"{n}{tuple(round(v, 1) for v in b[:6])}" for n, b in bad[:12])

# 3. the frame (roll hoop, collar, lamps) also clears the pilot's head pitched +-30 deg
pitched = head_pitch_boxes()
bad = [(n, b) for n in FRAME_BONES if n != "upper_back_seat" and not any(k in n for k in POSED)
       for b in C[n] if any(overlaps(aabb(b), r) for r in pitched)]
assert not bad, "frame clips the pitched pilot head: " + ", ".join(f"{n}{tuple(round(v, 1) for v in b[:6])}" for n, b in bad[:12])

# 4. canopy rear cover >= 95 % standing, crouched and in every clip
torso_box, head_box = RIDER[0], RIDER[1]
x0, x1 = torso_box[0], torso_box[0] + torso_box[3]
y0, y1 = torso_box[1], head_box[1] + head_box[4]
zback = max(torso_box[2] + torso_box[5], head_box[2] + head_box[5])


def rear_cover(cubes, dy=0.0, n=40):
    hit = sum(any(c[0] <= x0 + (i + .5) * (x1 - x0) / n <= c[0] + c[3] and
                  c[1] <= y0 + dy + (j + .5) * (y1 - y0) / n <= c[1] + c[4] and
                  c[2] >= zback - 0.2 for c in cubes)
              for i in range(n) for j in range(n))
    return hit / (n * n)


anim_json_path = os.path.join(HERE, "../src/main/resources/assets/obsolete/animations/exoframe.animation.json")
clips = json.load(open(anim_json_path)).get("animations", {}) if os.path.exists(anim_json_path) else {}
for name in CANOPIES:
    for label, dy in [("bind", 0.0), ("crouch", crouch_drop)] + [(c, crouch_drop if "crouch" in c else 0.0) for c in clips if "death" not in c]:
        cov = rear_cover(lowered(C[name], dy), dy=dy)
        assert cov >= 0.95, f"{name} rear cover < 95% in {label}: {cov:.1%}"

AIM_HOLDS = {
    "weapon_assault_rifle": ((-8, 11.9, -1.1), (-5.6, 27.5, -6.8), 0.04, 1.0),
    "weapon_sniper_amr": ((-8, 11.7, -2.3), (-5.6, 27.5, -6.8), 0.04, 1.0),
    "weapon_machine_gun": ((-8, 10.8, -2.4), (-6.0, 22.5, -7.6), 0.04, 1.0),
    "weapon_minigun_m134": ((-8, 11.5, -1.1), (-6.8, 23.0, -7.6), 0.04, 0.6),
    "weapon_rocket_launcher": ((-8, 9.4, -3.2), (-7.6, 28.0, -7.0), 0.02, 1.0),
    "weapon_rpg7_heavy": ((-8, 10.9, 0.7), (-5.8, 27.5, -7.0), 0.04, 1.0),
    # 8 New Weapons
    "weapon_battle_rifle": ((-8, 11.9, -1.1), (-5.6, 27.2, -7.2), 0.04, 1.0),
    "weapon_autocannon_30mm": ((-8, 10.8, -2.4), (-6.5, 23.5, -7.4), 0.03, 0.75),
    "weapon_shotgun_breacher": ((-8, 11.8, -1.2), (-5.8, 26.5, -7.2), 0.04, 1.0),
    "weapon_grenade_launcher": ((-8, 11.2, -1.5), (-6.2, 25.0, -7.3), 0.03, 0.85),
    "weapon_recoilless_rifle": ((-8, 11.0, 0.5), (-5.8, 27.0, -7.2), 0.04, 0.85),
    "weapon_atgm_guided": ((-8, 10.0, -2.0), (-7.0, 27.5, -7.3), 0.02, 0.80),
    "weapon_flamethrower": ((-8, 11.0, -1.8), (-6.4, 24.0, -7.4), 0.03, 0.75),
    "weapon_vibro_blade": ((-8, 12.0, -1.0), (-5.5, 24.0, -7.0), 0.02, 0.50),
    "weapon_stun_baton": ((-8, 12.0, -1.0), (-5.5, 24.0, -7.0), 0.02, 0.50),
    "weapon_fishing_rod": ((-8, 12.0, -1.0), (-5.5, 25.0, -7.0), 0.02, 0.50),
    # new field weapons reuse existing holds (SNIPER, VIBRO_BLADE, GRENADE_LAUNCHER)
    "weapon_antitank_rifle": ((-8, 11.7, -2.3), (-5.6, 27.5, -6.8), 0.04, 1.0),
    "weapon_pile_bunker": ((-8, 12.0, -1.0), (-5.5, 24.0, -7.0), 0.02, 0.50),
    "weapon_smoke_launcher": ((-8, 11.2, -1.5), (-6.2, 25.0, -7.3), 0.03, 0.85),
}

gun_head_clashes = []
for w_name, (grip, fist, yaw, pshare) in AIM_HOLDS.items():
    w_cubes = list(C.get(w_name, [])) + list(C.get(w_name + "_mag", [])) + list(C.get(w_name + "_bolt", []))
    cos_y, sin_y = math.cos(yaw), math.sin(yaw)
    grip_r = (-grip[0], grip[1], grip[2])
    fist_r = (-fist[0], fist[1], fist[2])
    for raw_c in w_cubes:
        c = aabb(raw_c)
        pts = []
        for dx in (0, c[3]):
            for dy in (0, c[4]):
                for dz in (0, c[5]):
                    px, py, pz = c[0] + dx, c[1] + dy, c[2] + dz
                    rx, ry, rz = -px - grip_r[0], py - grip_r[1], pz - grip_r[2]
                    rx2 = cos_y * rx + sin_y * rz
                    rz2 = -sin_y * rx + cos_y * rz
                    pts.append((-rx2 - fist_r[0], ry + fist_r[1], rz2 + fist_r[2]))
        gb = (min(p[0] for p in pts), max(p[0] for p in pts),
              min(p[1] for p in pts), max(p[1] for p in pts),
              min(p[2] for p in pts), max(p[2] for p in pts))
        for hb in HEAD_GROUP:
            for hc in C.get(hb, []):
                x2, y2, z2, sx, sy, sz = hc[:6]
                if not (gb[1] <= x2 or gb[0] >= x2 + sx or
                        gb[3] <= y2 or gb[2] >= y2 + sy or
                        gb[5] <= z2 or gb[4] >= z2 + sz):
                    gun_head_clashes.append((w_name, hb, c, hc))
assert not gun_head_clashes, "aimed gun clips head armor: " + ", ".join(f"{w} vs {hb}" for w, hb, _, _ in gun_head_clashes[:6])

# ==================== UV PACKING ====================
class GuillotinePacker:
    def __init__(self, rects):
        self.free_rects = list(rects)

    def pack(self, w, h):
        best, best_s, best_l = -1, 1e9, 1e9
        for i, (rx, ry, rw, rh) in enumerate(self.free_rects):
            if w <= rw and h <= rh:
                s, l = min(rw - w, rh - h), max(rw - w, rh - h)
                if s < best_s or (s == best_s and l < best_l):
                    best, best_s, best_l = i, s, l
        if best == -1:
            return None
        rx, ry, rw, rh = self.free_rects.pop(best)
        if rw - w > rh - h:
            r1, r2 = (rx + w, ry, rw - w, h), (rx, ry + h, rw, rh - h)
        else:
            r1, r2 = (rx + w, ry, rw - w, rh), (rx, ry + h, w, rh - h)
        self.free_rects += [r for r in (r1, r2) if r[2] > 0 and r[3] > 0]
        return (rx, ry, w, h)


# Frame atlas: the old inner-frame block plus the free band right of the ordnance strip.
FRAME_RECTS = [(0, 0, 200, 240), (512, 340, 512, 180)]
REGIONS = [(m.UV_REGION[0], list(getattr(m, "PACKED_BONES", None) or [b for b in m.build(A)]), m.UV_REGION[1])
           for m in SETS if m.UV_REGION]
REGIONS.append(("Frame", FRAME_BONES, FRAME_RECTS))
REGIONS.append(("RoleWeapons", ["weapon_riot_shield", "weapon_stun_baton", "weapon_fishing_rod"], [(0, 840, 600, 180)]))

packed_cube_uvs, packed_manifest = {}, []
for fac_name, bone_list, free_rects in REGIONS:
    packer = GuillotinePacker(free_rects)
    todo = []
    for b_name in bone_list:
        for idx, c in enumerate(C.get(b_name, [])):
            sx, sy, sz = [math.ceil(max(v, 0.1)) for v in c[3:6]]
            todo.append((b_name, idx, c, 2 * (sz + sx), sz + sy, sx, sy, sz))
    todo.sort(key=lambda t: max(t[3], t[4]), reverse=True)
    for b_name, idx, c, w, h, sx, sy, sz in todo:
        res = packer.pack(w, h)
        assert res is not None, f"Failed to pack cube {idx} of bone {b_name} into {fac_name} UV space"
        u, v = res[0], res[1]
        packed_cube_uvs[(b_name, idx)] = [u, v]
        entry = {"faction": fac_name, "bone": b_name, "cube_index": idx,
                 "origin": [round(val, 3) for val in c[:3]], "size": [round(max(val, 0.1), 3) for val in c[3:6]],
                 "uv": [u, v], "w_uv": w, "h_uv": h,
                 "faces": {"top": [u + sz, v, u + sz + sx, v + sz], "bottom": [u + sz + sx, v, u + 2 * sz + sx, v + sz],
                           "east": [u, v + sz, u + sz, v + sz + sy], "north": [u + sz, v + sz, u + sz + sx, v + sz + sy],
                           "west": [u + sz + sx, v + sz, u + 2 * sz + sx, v + sz + sy],
                           "south": [u + 2 * sz + sx, v + sz, u + 2 * (sz + sx), v + sz + sy]}}
        if fac_name == "Frame":
            entry["material"] = MAT[b_name][idx]
        packed_manifest.append(entry)

with open(os.path.join(HERE, "weapon_materials.json"), "w", encoding="utf-8") as f:   # read by the weapon painter
    json.dump(WMAT, f, indent=1)
with open(os.path.join(HERE, "packed_armor_uvs.json"), "w", encoding="utf-8") as f:
    json.dump(packed_manifest, f, indent=2)


def cube(b, uv):
    out = {"origin": [round(v, 3) for v in b[:3]], "size": [round(max(v, 0.1), 3) for v in b[3:6]]}
    if len(b) >= 12:
        out["pivot"] = [round(v, 3) for v in b[6:9]]
        out["rotation"] = [round(v, 3) for v in b[9:12]]
    out["uv"] = uv
    return out


bones = []
for name, parent, pivot, default_uv in BONES:
    bone = {"name": name}
    if parent:
        bone["parent"] = parent
    bone["pivot"] = pivot
    if name in C:
        bone["cubes"] = [cube(b, packed_cube_uvs.get((name, i), default_uv)) for i, b in enumerate(C[name])]
    bones.append(bone)

# ==================== VALIDATION ====================
with open(os.path.join(HERE, "baseline_bones.json"), "r", encoding="utf-8") as f:
    baseline_data = json.load(f)
bone_map = {b["name"]: b for b in bones}
for b_name, b_parent, b_pivot in (item[:3] for item in baseline_data):
    assert b_name in bone_map, f"Baseline bone missing: {b_name}"
    assert bone_map[b_name].get("parent") == b_parent, f"Parent mismatch for {b_name}"
    assert bone_map[b_name].get("pivot") == b_pivot, f"Pivot mismatch for {b_name}: {bone_map[b_name]['pivot']} vs {b_pivot}"
assert len(bone_map) == len(bones), "duplicate bone names"

TW = TH = 1024
for b in bones:
    for c in b.get("cubes", []):
        raw = c["size"]
        assert min(raw) >= 0.1, f"zero-size cube in {b['name']}: {raw}"
        sx, sy, sz = (math.ceil(v) for v in raw)
        u, v = c["uv"]
        assert 0 <= u and u + 2 * (sx + sz) <= TW and 0 <= v and v + sz + sy <= TH, f"UV out of bounds in {b['name']}: {c['uv']} {raw}"
for name, cubes in C.items():
    for b in cubes:
        assert min(b[3:6]) > 0.0, f"degenerate authored cube in {name}: {b}"

# every bone the Java code or the animations name must exist
import re  # noqa: E402
JAVA = os.path.join(HERE, "../src/main/java/com/obsolete")
java_refs = set()
for rel in ("client/model/ExoframeModel.java", "client/model/ExoframeArmIK.java", "registry/ExoframeVariantRegistry.java",
            "client/debug/ClientAutoTest.java", "client/renderer/ExoframeRenderer.java", "client/renderer/ExoframeRiderPose.java"):
    src = open(os.path.join(JAVA, rel), encoding="utf-8").read()
    for call in re.findall(r"List\.of\(([^)]*)\)", src):
        java_refs |= set(re.findall(r'"([a-z0-9_]+)"', call))
    java_refs |= set(re.findall(r'(?:bone|apply|getBone|setHidden|BONES\.add|_BONES\.add)\(\s*"([a-z0-9_]+)"', src))
    java_refs |= set(re.findall(r'registerWeapon\([^,]+,\s*"([a-z0-9_]+)"', src))
KNOWN_MISSING = {"tool_cultivator_plow"}   # registered weapon with no model yet (pre-existing; setHidden is null-safe)
missing = sorted(r for r in java_refs - set(bone_map) - KNOWN_MISSING if not r.endswith("_"))   # "x_" + id is a prefix
assert not missing, f"bones referenced in Java but missing from the geo: {missing}"
anim_refs = {bn for clip in clips.values() for bn in clip.get("bones", {})}
assert not (anim_refs - set(bone_map)), f"animated bones missing: {sorted(anim_refs - set(bone_map))}"

geo = {"format_version": "1.12.0",
       "minecraft:geometry": [{"description": {"identifier": "geometry.exoframe", "texture_width": TW, "texture_height": TH,
                                               "visible_bounds_width": 4.5, "visible_bounds_height": 4.8,
                                               "visible_bounds_offset": [0, 1.5, 0]}, "bones": bones}]}
with open(OUT, "w", encoding="utf-8") as f:
    json.dump(geo, f, indent=2)
json.load(open(OUT))   # round-trip parse

frame_cubes = sum(len(C[n]) for n in FRAME_BONES)
print(f"Verified {len(baseline_data)} baseline bones, {len(java_refs)} Java bone refs, {len(anim_refs)} animated bones.")
print(f"Generated {sum(len(v) for v in C.values())} cubes ({frame_cubes} frame) across {len(bones)} bones into {OUT} "
      f"(packed {len(packed_manifest)} cubes)")
