package com.obsolete.client.model;

import com.obsolete.entity.ExoframeEntity;
import com.obsolete.item.*;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;

import java.util.function.Function;

/**
 * Weapon handling for the exoframe: each hold is "where the right fist is + where the gun points".
 * The right arm is IK'd to the fist target, the mount is rotated so the gun points exactly along the
 * hold direction and translated so the weapon's grip sits inside the fist, then the left arm is IK'd
 * onto the weapon's support point. All maths is in GeckoLib render space (geo JSON x negated,
 * bone rotation = Rz*Ry*Rx, bone position translates by (-posX, posY, posZ)).
 *
 * Hold numbers are checked by tools/verify_weapon_holds.py against arm reach (upper 6.4px + forearm/fist 12.6px) over the full
 * look-pitch range, and fists sit in front of the chest armour (z <= -6.8) so nothing clips.
 */
public final class ExoframeArmIK {

    /** Fist centre in the hand bones' rest frame, geo JSON coords (left hand is the mirror). */
    private static final Vector3f RIGHT_FIST = new Vector3f(-8.5F, 12.0F, -0.4F);

    public enum Hold {
        //               grip (JSON)           support (JSON)      rest fist (JSON)        yaw   pitch | aim fist (JSON)     yaw   pitch share
        RIFLE(       v(-8, 11.9F, -1.1F), v(-8, 13.6F, -5.5F),  v(-1.5F, 21.5F, -7.2F), 0.7F,  -0.4F,  v(-5.6F, 27.5F, -6.8F), 0.04F, 1F),
        SNIPER(      v(-8, 11.7F, -2.3F), v(-8, 13.4F, -6.5F), v(-1.5F, 21F, -7.2F),   0.75F, -0.45F, v(-5.6F, 27.5F, -6.8F), 0.04F, 1F),
        MACHINE_GUN( v(-8, 10.8F, -2.4F), v(-8, 13.6F, -3.6F), v(-3F, 21.5F, -7.5F),   0.45F, -0.05F, v(-6.0F, 22.5F, -7.6F), 0.04F, 1F),
        MINIGUN(     v(-8, 11.5F, -1.1F), v(-8, 15.0F, -1.9F), v(-3F, 21.5F, -7.5F),   0.3F,  -0.05F, v(-6.8F, 23.0F, -7.6F), 0.04F, 0.6F),
        POD_LAUNCHER(v(-8, 9.4F, -3.2F),  v(-8, 10.6F, -5.5F), v(-4.5F, 21F, -7.5F),   0.4F,  -0.3F,  v(-7.6F, 28.0F, -7.0F), 0.02F, 1F),
        RPG(         v(-8, 10.9F, 0.7F),  v(-8, 10.9F, -4.0F), v(-2.5F, 21.5F, -7.2F), 0.65F, -0.3F,  v(-5.8F, 27.5F, -7.0F), 0.04F, 1F),
        TOOL_DRILL(  v(-8, 9.2F, -3.2F),  v(-8, 17.4F, -6F),    v(-4F, 18F, -7.5F),     0.25F, -0.4F,  v(-4.5F, 21F, -7.5F),   0.03F, 0.5F),
        TOOL_SAW(    v(-8, 9.6F, -3.2F),  v(-8, 18.9F, -6F),    v(-4F, 18F, -7.5F),     0.25F, -0.4F,  v(-4.5F, 21F, -7.5F),   0.03F, 0.5F),
        BATTLE_RIFLE(v(-8, 11.9F, -1.1F), v(-8, 13.2F, -4.5F), v(-1.8F, 21.5F, -7.2F), 0.65F, -0.35F, v(-5.6F, 27.2F, -7.2F), 0.04F, 1.0F),
        AUTOCANNON_30MM(v(-8, 10.8F, -2.4F), v(-8, 12.0F, -3.2F), v(-3.2F, 21.5F, -7.5F), 0.42F, -0.05F, v(-6.5F, 23.5F, -7.4F), 0.03F, 0.75F),
        SHOTGUN_BREACHER(v(-8, 11.8F, -1.2F), v(-8, 13.0F, -4.4F), v(-2.0F, 21.5F, -7.2F), 0.60F, -0.30F, v(-5.8F, 26.5F, -7.2F), 0.04F, 1.0F),
        GRENADE_LAUNCHER(v(-8, 11.2F, -1.5F), v(-8, 12.6F, -3.8F), v(-2.8F, 21.5F, -7.3F), 0.45F, -0.20F, v(-6.2F, 25.0F, -7.3F), 0.03F, 0.85F),
        RECOILLESS_RIFLE(v(-8, 11.0F, 0.5F), v(-8, 11.8F, -2.8F), v(-2.5F, 21.5F, -7.2F), 0.60F, -0.25F, v(-5.8F, 27.0F, -7.2F), 0.04F, 0.85F),
        ATGM_GUIDED( v(-8, 10.0F, -2.0F), v(-8, 11.2F, -3.8F), v(-4.0F, 21.0F, -7.5F), 0.35F, -0.20F, v(-7.0F, 27.5F, -7.3F), 0.02F, 0.80F),
        FLAMETHROWER(v(-8, 11.0F, -1.8F), v(-8, 12.2F, -3.0F), v(-3.0F, 21.0F, -7.4F), 0.45F, -0.15F, v(-6.4F, 24.0F, -7.4F), 0.03F, 0.75F),
        VIBRO_BLADE( v(-8, 12.0F, -1.0F), v(-8, 12.0F, -1.0F), v(-4.5F, 18.0F, -7.0F), 0.20F, -0.40F, v(-5.5F, 24.0F, -7.0F), 0.02F, 0.50F),
        STUN_BATON(  v(-8, 12.0F, -1.0F), v(-8, 12.0F, -1.0F), v(-4.5F, 18.0F, -7.0F), 0.20F, -0.40F, v(-5.5F, 24.0F, -7.0F), 0.02F, 0.50F),
        FISHING_ROD( v(-8, 12.0F, -1.0F), v(-8, 12.0F, -1.0F), v(-4.5F, 20.0F, -7.0F), 0.20F, -0.30F, v(-5.5F, 25.0F, -7.0F), 0.02F, 0.50F);

        public final Vector3f grip, support, restFist, aimFist;
        public final float restYaw, restPitch, aimYaw, pitchShare;

        Hold(Vector3f grip, Vector3f support, Vector3f restFist, float restYaw, float restPitch,
             Vector3f aimFist, float aimYaw, float pitchShare) {
            this.grip = render(grip);
            this.support = render(support);
            this.restFist = render(restFist);
            this.aimFist = render(aimFist);
            this.restYaw = restYaw;
            this.restPitch = restPitch;
            this.aimYaw = aimYaw;
            this.pitchShare = pitchShare;
        }

        public static Hold of(Item item) {
            return com.obsolete.registry.ExoframeVariantRegistry.getHoldForWeapon(item);
        }
    }

    private ExoframeArmIK() {
    }

    public static void clearMount(CoreGeoBone mount) {
        if (mount == null) return;
        mount.setRotX(0);
        mount.setRotY(0);
        mount.setRotZ(0);
        mount.setPosX(0);
        mount.setPosY(0);
        mount.setPosZ(0);
    }

    public static void poseShield(Function<String, CoreGeoBone> bones) {
        CoreGeoBone lArm = bones.apply("left_arm"), lFore = bones.apply("left_forearm"), lHand = bones.apply("left_hand");
        if (lArm == null || lFore == null || lHand == null) return;
        Vector3f rFist = render(RIGHT_FIST);
        Vector3f shieldTarget = render(new Vector3f(5.5F, 20.0F, -7.0F));
        solveArm(lArm, lFore, new Vector3f(-rFist.x, rFist.y, rFist.z), shieldTarget);
        zero(lHand);
    }

    public static void poseUnarmedPunch(Function<String, CoreGeoBone> bones, ExoframeEntity exo, float partialTick) {
        CoreGeoBone rArm = bones.apply("right_arm"), rFore = bones.apply("right_forearm"), rHand = bones.apply("right_hand");
        CoreGeoBone lArm = bones.apply("left_arm"), lFore = bones.apply("left_forearm"), lHand = bones.apply("left_hand");
        if (rArm == null || rFore == null || rHand == null || lArm == null || lFore == null || lHand == null) return;

        Vector3f rFist = render(RIGHT_FIST);
        float progress = Mth.clamp((exo.clientMeleeTicks + partialTick) / 12.0F, 0.0F, 1.0F);

        float rightZ = progress < 0.28F ? Mth.lerp(progress / 0.28F, 0.0F, 4.0F)
                : (progress < 0.65F ? Mth.lerp((progress - 0.28F) / 0.37F, 4.0F, -14.0F)
                : Mth.lerp((progress - 0.65F) / 0.35F, -14.0F, 0.0F));
        float leftZ = progress < 0.28F ? Mth.lerp(progress / 0.28F, 0.0F, -2.0F)
                : (progress < 0.65F ? Mth.lerp((progress - 0.28F) / 0.37F, -2.0F, 5.0F)
                : Mth.lerp((progress - 0.65F) / 0.35F, 5.0F, 0.0F));

        solveArm(rArm, rFore, rFist, render(new Vector3f(-6.0F, 18.0F, rightZ)));
        solveArm(lArm, lFore, new Vector3f(-rFist.x, rFist.y, rFist.z), render(new Vector3f(6.0F, 18.0F, leftZ)));
        zero(rHand);
        zero(lHand);
    }

    public static void pose(Function<String, CoreGeoBone> bones, ExoframeEntity exo, Item item, String weaponBone,
                            float partialTick, float moveAmount, float lookPitch, float recoilKick, boolean firing, boolean emoting) {
        CoreGeoBone rArm = bones.apply("right_arm"), rFore = bones.apply("right_forearm"), rHand = bones.apply("right_hand");
        CoreGeoBone mount = bones.apply("right_hand_weapon_mount");
        CoreGeoBone lArm = bones.apply("left_arm"), lFore = bones.apply("left_forearm"), lHand = bones.apply("left_hand");
        if (rArm == null || rFore == null || rHand == null || mount == null || lArm == null || lFore == null || lHand == null) return;

        Hold hold = Hold.of(item);

        // Ease in/out of the shouldered aim instead of snapping (~4 ticks).
        float age = exo.tickCount + partialTick;
        boolean reloading = exo.isWeaponReloading() && weaponBone != null;
        float target = (!reloading && (exo.isAiming() || firing)) ? 1F : 0F;
        exo.clientAimBlend += (target - exo.clientAimBlend) * Mth.clamp((age - exo.clientAimAge) * 0.3F, 0F, 1F);
        exo.clientAimAge = age;
        float aim = exo.clientAimBlend * exo.clientAimBlend * (3F - 2F * exo.clientAimBlend);

        float aimPitch = lookPitch * hold.pitchShare;
        float pitch = Mth.lerp(aim, hold.restPitch, aimPitch) + recoilKick * aim;
        float yaw = Mth.lerp(aim, hold.restYaw, hold.aimYaw);
        float roll = 0.0F;

        // Aimed guns pivot about their middle so the support hand stays in reach when looking up/down.
        Vector3f mid = new Vector3f(hold.support).sub(hold.grip).mul(0.5F);
        Vector3f aimFist = new Vector3f(hold.aimFist)
                .add(gunRot(hold.aimYaw, 0).transform(new Vector3f(mid)))
                .sub(gunRot(hold.aimYaw, aimPitch).transform(new Vector3f(mid)));
        Vector3f fist = new Vector3f(hold.restFist).lerp(aimFist, aim);
        fist.y += Mth.sin(age * 0.6F) * 0.35F * Mth.clamp(moveAmount, 0F, 1F) * (1F - 0.5F * aim)  // gait bob
                + Mth.sin(age * 0.08F) * 0.12F;                                                    // breathing
        fist.z += recoilKick * 8F * aim;                                                           // recoil into the shoulder

        // ---- Multi-stage tactical reload posture (visible in both 1st-person and 3rd-person) ----
        float rt = 0.0F;
        Vector3f reloadLeftLocal = null; // weapon-local (JSON) left-hand target during reload
        if (reloading) {
            int max = Math.max(1, exo.getReloadMax());
            rt = Mth.clamp((exo.clientReloadTicks + partialTick) / max, 0.0F, 1.0F);
            float env = smoothEnvelope(rt, 0.14F, 0.86F);

            // Micro impulse jolts when seating the fresh magazine (~0.62) and releasing the bolt (~0.82)
            float slapJolt = pulse(rt, 0.60F, 0.68F) * 0.07F;
            float boltJolt = pulse(rt, 0.80F, 0.88F) * 0.05F;

            // Cant weapon inward & lift cleanly into 1st-person cockpit view so magwell/bolt/cover are front-and-center
            Vector3f reloadFist = render(new Vector3f(-3.4F, 29.2F, -10.5F));
            fist.lerp(reloadFist, env);
            fist.y += (slapJolt - boltJolt) * 4.5F;
            yaw = Mth.lerp(env, yaw, 0.62F);
            pitch = Mth.lerp(env, pitch, 0.30F) + slapJolt - boltJolt * 0.5F;
            roll = Mth.lerp(env, 0.0F, -0.55F); // cant inward so left hand accesses magwell/charging handle

            reloadLeftLocal = animateWeaponReload(bones, weaponBone, rt, hold);
        } else if (weaponBone != null) {
            animateWeaponLive(bones, exo, weaponBone, partialTick, recoilKick);
        }

        boolean isMelee = exo.isMechMeleeing() && !reloading;
        boolean isBlade = (hold == Hold.VIBRO_BLADE || hold == Hold.STUN_BATON);
        float mProgress = Mth.clamp((exo.clientMeleeTicks + partialTick) / 10.0F, 0.0F, 1.0F);

        if (isBlade && isMelee) {
            // High-velocity cleave / slash arc for melee blade
            if (mProgress < 0.28F) {
                float w = mProgress / 0.28F;
                fist = new Vector3f(hold.restFist).lerp(render(new Vector3f(-9.0F, 22.0F, 3.0F)), w);
                pitch = Mth.lerp(w, hold.restPitch, -0.65F);
                yaw = Mth.lerp(w, hold.restYaw, 0.45F);
            } else if (mProgress < 0.65F) {
                float s = (mProgress - 0.28F) / 0.37F;
                fist = render(new Vector3f(-9.0F, 22.0F, 3.0F)).lerp(render(new Vector3f(-3.5F, 11.0F, -12.0F)), s);
                pitch = Mth.lerp(s, -0.65F, 0.75F);
                yaw = Mth.lerp(s, 0.45F, -0.75F);
            } else {
                float r = (mProgress - 0.65F) / 0.35F;
                fist = render(new Vector3f(-3.5F, 11.0F, -12.0F)).lerp(new Vector3f(hold.restFist), r);
                pitch = Mth.lerp(r, 0.75F, hold.restPitch);
                yaw = Mth.lerp(r, -0.75F, hold.restYaw);
            }
        }

        // ---- right arm onto the fist target ----
        Vector3f rFist = render(RIGHT_FIST);
        solveArm(rArm, rFore, rFist, fist);
        zero(rHand);

        // ---- weapon: exact aim direction, grip seated in the fist ----
        Matrix3f gun = gunRot(yaw, pitch, roll);
        Matrix3f wrist = rot(rArm).mul(rot(rFore)).mul(rot(rHand));
        Matrix3f local = new Matrix3f(wrist).transpose().mul(gun);
        Vector3f euler = local.getEulerAnglesZYX(new Vector3f());
        mount.setRotX(euler.x);
        mount.setRotY(euler.y);
        mount.setRotZ(euler.z);
        Vector3f pivot = pivot(mount);
        Vector3f placed = local.transform(new Vector3f(hold.grip).sub(pivot)).add(pivot);
        Vector3f offset = new Vector3f(rFist).sub(placed);
        mount.setPosX(-offset.x);
        mount.setPosY(offset.y);
        mount.setPosZ(offset.z);

        // ---- left hand onto the support point (or reload interaction point!) ----
        if (emoting) return;
        if (exo.hasShieldEquipped()) {
            // Detach left hand from two-handed gun aim; hold riot shield forward in protective stance
            Vector3f shieldTarget = render(new Vector3f(5.5F, 20.0F, -7.0F));
            solveArm(lArm, lFore, new Vector3f(-rFist.x, rFist.y, rFist.z), shieldTarget);
            zero(lHand);
            return;
        }
        if (reloadLeftLocal != null) {
            Vector3f realFist = fk(rArm, rFore, rFist);
            Vector3f targetLeft = gun.transform(render(reloadLeftLocal).sub(hold.grip)).add(realFist);
            solveArm(lArm, lFore, new Vector3f(-rFist.x, rFist.y, rFist.z), targetLeft);
            zero(lHand);
            return;
        }
        if (isMelee && !isBlade) {
            // Devastating Left Power-Fist punch smash while holding weapon in right hand
            float pZ;
            if (mProgress < 0.25F) {
                pZ = Mth.lerp(mProgress / 0.25F, 0.0F, 4.0F); // coil back
            } else if (mProgress < 0.62F) {
                pZ = Mth.lerp((mProgress - 0.25F) / 0.37F, 4.0F, -14.5F); // explosive forward extension!
            } else {
                pZ = Mth.lerp((mProgress - 0.62F) / 0.38F, -14.5F, 0.0F); // retract
            }
            Vector3f leftPunchTarget = render(new Vector3f(5.5F, 18.0F, pZ));
            solveArm(lArm, lFore, new Vector3f(-rFist.x, rFist.y, rFist.z), leftPunchTarget);
            zero(lHand);
            return;
        }
        if (isBlade) {
            // Left arm holds tactical combat guard stance during blade cleave
            Vector3f guardTarget = render(new Vector3f(5.0F, 16.0F, -5.0F));
            solveArm(lArm, lFore, new Vector3f(-rFist.x, rFist.y, rFist.z), guardTarget);
            zero(lHand);
            return;
        }
        Vector3f realFist = fk(rArm, rFore, rFist);
        Vector3f support = gun.transform(new Vector3f(hold.support).sub(hold.grip)).add(realFist);
        solveArm(lArm, lFore, new Vector3f(-rFist.x, rFist.y, rFist.z), support);
        zero(lHand);
    }

    /**
     * Drives articulated weapon child bones (_mag & _bolt) during multi-stage reload and returns
     * the weapon-local (JSON coords) target point for the Exoframe's left hand to grab.
     */
    private static Vector3f animateWeaponReload(Function<String, CoreGeoBone> bones, String wBone, float t, Hold hold) {
        CoreGeoBone mag = bones.apply(wBone + "_mag");
        CoreGeoBone bolt = bones.apply(wBone + "_bolt");
        resetBone(mag);
        resetBone(bolt);

        Vector3f suppJson = new Vector3f(-hold.support.x, hold.support.y, hold.support.z);

        // 1. Belt-Fed Machine Gun: flip top feed cover 65 deg open, swap 200-rd side ammo box, slam cover shut
        if ("weapon_machine_gun".equals(wBone)) {
            float coverOpen = smoothEnvelope(t, 0.16F, 0.78F);
            if (bolt != null) bolt.setRotX(-1.12F * coverOpen);
            float boxDrop = magDropCurve(t, 0.24F, 0.44F, 0.50F, 0.68F);
            if (mag != null) {
                mag.setPosY(-7.0F * boxDrop);
                mag.setPosX(2.5F * boxDrop);
                mag.setRotZ(-0.28F * boxDrop);
            }
            if (t < 0.22F) {
                return lerpVec(suppJson, v(-7.5F, 16.0F, -2.5F), smoothStep(t / 0.22F)); // reach cover latch
            } else if (t < 0.70F) {
                return v(-4.0F + 2.5F * boxDrop, 10.5F - 6.5F * boxDrop, -5.6F);         // swap side ammo box
            } else if (t < 0.88F) {
                float slam = smoothStep((t - 0.70F) / 0.18F);
                return v(-7.5F, Mth.lerp(slam, 19.5F, 15.6F), -3.0F);                    // slam feed cover shut
            }
            return lerpVec(v(-7.5F, 15.6F, -3.0F), suppJson, smoothStep((t - 0.88F) / 0.12F));
        }

        // 2. 40mm Revolving Grenade Launcher: swing cylinder out to the left, spin while loading, snap shut
        if ("weapon_grenade_launcher".equals(wBone)) {
            float swing = smoothEnvelope(t, 0.14F, 0.82F);
            if (mag != null) {
                mag.setPosX(3.8F * swing);
                mag.setPosY(-1.2F * swing);
                mag.setRotZ(t * 12.56F * swing); // spin 6-chamber cylinder while loading!
            }
            Vector3f cylPt = v(-4.5F, 13.0F, -6.5F);
            if (t < 0.18F) return lerpVec(suppJson, cylPt, smoothStep(t / 0.18F));
            if (t < 0.78F) {
                float bob = Mth.sin((t - 0.18F) * 28.0F) * 1.4F;
                return v(-4.5F, 12.0F - Math.abs(bob), -6.2F + bob * 0.6F);              // thumb-loading 40mm shells
            }
            return lerpVec(cylPt, suppJson, smoothStep((t - 0.78F) / 0.22F));
        }

        // 3. RPG-7VR Tandem Warhead: pull/slide fresh warhead into the front launch tube
        if ("weapon_rpg7_heavy".equals(wBone)) {
            float slide = magDropCurve(t, 0.12F, 0.36F, 0.44F, 0.78F);
            if (mag != null) {
                mag.setPosZ(-10.5F * slide);
                mag.setPosY(-3.2F * slide);
            }
            Vector3f muzzle = v(-7.0F, 13.5F, -14.5F);
            if (t < 0.15F) return lerpVec(suppJson, muzzle, smoothStep(t / 0.15F));
            if (t < 0.80F) return v(-7.0F, 13.5F - 2.6F * slide, -13.0F - 5.5F * slide);
            return lerpVec(muzzle, suppJson, smoothStep((t - 0.80F) / 0.20F));
        }

        // 4. 84mm Carl Gustaf Recoilless Rifle: swing rear venturi breech open 70 deg, slide brass HEAT shell in, lock!
        if ("weapon_recoilless_rifle".equals(wBone)) {
            float open = smoothEnvelope(t, 0.16F, 0.80F);
            if (bolt != null) bolt.setRotY(1.22F * open);
            float shellSlide = magDropCurve(t, 0.20F, 0.42F, 0.46F, 0.72F);
            if (mag != null) {
                mag.setPosZ(9.5F * shellSlide);
                mag.setPosY(-2.0F * shellSlide);
            }
            Vector3f breechPt = v(-6.0F, 13.5F, 5.5F);
            if (t < 0.20F) return lerpVec(suppJson, breechPt, smoothStep(t / 0.20F));
            if (t < 0.78F) return v(-6.0F, 13.5F - 1.8F * shellSlide, 3.0F + 4.0F * shellSlide);
            return lerpVec(breechPt, suppJson, smoothStep((t - 0.78F) / 0.22F));
        }

        // 5. 20mm Bolt-Action Anti-Tank Rifle: lift bolt 55 deg, pull back, drop 20mm brass round in, push & lock!
        if ("weapon_antitank_rifle".equals(wBone)) {
            float lift = smoothEnvelope(t, 0.12F, 0.84F);
            float pullBack = smoothEnvelope(t, 0.22F, 0.72F);
            if (bolt != null) {
                bolt.setRotZ(-0.96F * lift);
                bolt.setPosZ(3.4F * pullBack);
            }
            float roundDrop = magDropCurve(t, 0.28F, 0.46F, 0.50F, 0.68F);
            if (mag != null) {
                mag.setPosY(5.0F * roundDrop);
                mag.setPosX(2.2F * roundDrop);
            }
            Vector3f boltPt = v(-6.5F, 14.2F, -1.2F + 3.2F * pullBack);
            if (t < 0.16F) return lerpVec(suppJson, boltPt, smoothStep(t / 0.16F));
            if (t < 0.48F) return boltPt;
            if (t < 0.70F) return v(-6.5F + 1.8F * roundDrop, 14.5F + 3.5F * roundDrop, -3.8F);
            if (t < 0.86F) return boltPt;
            return lerpVec(boltPt, suppJson, smoothStep((t - 0.86F) / 0.14F));
        }

        // 6. Heavy Flamethrower: drop spent twin crimson fuel tanks, lock fresh pressurized canisters
        if ("weapon_flamethrower".equals(wBone)) {
            float drop = magDropCurve(t, 0.16F, 0.40F, 0.46F, 0.74F);
            if (mag != null) {
                mag.setPosY(-7.5F * drop);
                mag.setRotX(0.24F * drop);
            }
            Vector3f tankPt = v(-6.8F, 9.8F - 6.5F * drop, -10.5F);
            if (t < 0.16F) return lerpVec(suppJson, tankPt, smoothStep(t / 0.16F));
            if (t < 0.78F) return tankPt;
            return lerpVec(tankPt, suppJson, smoothStep((t - 0.78F) / 0.22F));
        }

        // 7. Rear/Front Cassette Launchers (Quad Rocket Pod, ATGM, Smoke Launcher, Pile Bunker)
        if ("weapon_rocket_launcher".equals(wBone) || "weapon_atgm_guided".equals(wBone)
                || "weapon_smoke_launcher".equals(wBone) || "weapon_pile_bunker".equals(wBone)) {
            float swap = magDropCurve(t, 0.16F, 0.42F, 0.48F, 0.76F);
            boolean frontPack = "weapon_smoke_launcher".equals(wBone);
            boolean topPack = "weapon_pile_bunker".equals(wBone);
            if (mag != null) {
                if (topPack) {
                    mag.setPosY(5.5F * swap);
                    mag.setPosX(2.5F * swap);
                } else {
                    mag.setPosZ((frontPack ? -6.5F : 6.5F) * swap);
                    mag.setPosY(-3.0F * swap);
                }
            }
            Vector3f pt = topPack ? v(-6.5F, 16.4F + 3.5F * swap, -5.5F)
                    : v(-6.5F, 12.8F - 2.5F * swap, frontPack ? (-10.5F - 3.5F * swap) : (-1.5F + 3.0F * swap));
            if (t < 0.16F) return lerpVec(suppJson, pt, smoothStep(t / 0.16F));
            if (t < 0.80F) return pt;
            return lerpVec(pt, suppJson, smoothStep((t - 0.80F) / 0.20F));
        }

        // 8. Default Tactical Magazine / Drum Swap + Charging Handle Rack
        //    (Assault Rifle, Battle Rifle, Sniper AMR, Breacher Shotgun, 30mm Autocannon, Minigun)
        float drop = magDropCurve(t, 0.16F, 0.40F, 0.46F, 0.66F);
        boolean sideDrum = "weapon_autocannon_30mm".equals(wBone) || "weapon_minigun_m134".equals(wBone);
        if (mag != null) {
            mag.setPosY(-8.2F * drop);
            mag.setPosX((sideDrum ? 3.5F : 1.8F) * drop);
            mag.setRotX(0.32F * drop);
            if (sideDrum) mag.setRotZ(-0.25F * drop);
        }
        // Charging handle / bolt rack at 0.70..0.88!
        float boltPull = pulse(t, 0.72F, 0.86F);
        if (bolt != null) {
            if ("weapon_minigun_m134".equals(wBone)) {
                bolt.setRotZ(boltPull * 1.4F); // test-spin barrel cluster on reload finish
            } else {
                bolt.setPosZ(2.8F * boltPull);
            }
        }
        Vector3f magHand = sideDrum
                ? v(-5.0F + 2.5F * drop, 11.2F - 6.8F * drop, -5.2F)
                : v(-7.4F + 1.4F * drop, 9.8F - 6.8F * drop, -5.6F);
        Vector3f boltHand = v(-6.8F, 14.5F, -5.4F + 2.6F * boltPull);
        if (t < 0.16F) {
            return lerpVec(suppJson, magHand, smoothStep(t / 0.16F));
        } else if (t < 0.68F) {
            return magHand;
        } else if (t < 0.74F) {
            return lerpVec(magHand, boltHand, smoothStep((t - 0.68F) / 0.06F));
        } else if (t < 0.88F) {
            return boltHand;
        }
        return lerpVec(boltHand, suppJson, smoothStep((t - 0.88F) / 0.12F));
    }

    /** Live non-reload mechanical motion: bolt blowback, minigun 6-barrel spin, GL cylinder index, pile-bunker stake thrust. */
    private static void animateWeaponLive(Function<String, CoreGeoBone> bones, ExoframeEntity exo, String wBone,
                                          float partialTick, float recoilKick) {
        CoreGeoBone mag = bones.apply(wBone + "_mag");
        CoreGeoBone bolt = bones.apply(wBone + "_bolt");
        resetBone(mag);
        resetBone(bolt);

        if ("weapon_minigun_m134".equals(wBone) && bolt != null) {
            bolt.setRotZ(Mth.lerp(partialTick, exo.clientBarrelSpinO, exo.clientBarrelSpin));
            return;
        }
        if ("weapon_grenade_launcher".equals(wBone) && mag != null) {
            mag.setRotZ(Mth.lerp(partialTick, exo.clientCylinderAngleO, exo.clientCylinderAngle));
            return;
        }
        if ("weapon_pile_bunker".equals(wBone) && bolt != null) {
            float thrust = Mth.clamp(recoilKick / 0.21F, 0.0F, 1.0F);
            bolt.setPosZ(-6.8F * thrust);
            return;
        }
        if ("weapon_antitank_rifle".equals(wBone) && bolt != null) {
            float cycle = Mth.clamp(recoilKick / 0.21F, 0.0F, 1.0F);
            bolt.setRotZ(-0.75F * cycle);
            bolt.setPosZ(2.2F * cycle);
            return;
        }
        // Semi/full-auto blowback bolt reciprocation on every shot!
        if (bolt != null && recoilKick > 0.001F && !"weapon_machine_gun".equals(wBone) && !"weapon_recoilless_rifle".equals(wBone)) {
            float blowback = Mth.clamp(recoilKick / 0.21F, 0.0F, 1.0F);
            bolt.setPosZ(2.2F * blowback);
        }
    }

    private static void resetBone(CoreGeoBone b) {
        if (b == null) return;
        b.setPosX(0); b.setPosY(0); b.setPosZ(0);
        b.setRotX(0); b.setRotY(0); b.setRotZ(0);
    }

    private static float smoothStep(float x) {
        float c = Mth.clamp(x, 0.0F, 1.0F);
        return c * c * (3.0F - 2.0F * c);
    }

    private static float smoothEnvelope(float t, float inEnd, float outStart) {
        if (t < inEnd) return smoothStep(t / inEnd);
        if (t > outStart) return 1.0F - smoothStep((t - outStart) / Math.max(0.001F, 1.0F - outStart));
        return 1.0F;
    }

    /** 0 -> 1 (pull out) -> hold at 1 (swap at pouch) -> 0 (seat fresh mag). */
    private static float magDropCurve(float t, float outStart, float outEnd, float inStart, float inEnd) {
        if (t <= outStart || t >= inEnd) return 0.0F;
        if (t < outEnd) return smoothStep((t - outStart) / (outEnd - outStart));
        if (t < inStart) return 1.0F;
        return 1.0F - smoothStep((t - inStart) / (inEnd - inStart));
    }

    private static float pulse(float t, float start, float end) {
        if (t <= start || t >= end) return 0.0F;
        float mid = (start + end) * 0.5F;
        return t < mid ? smoothStep((t - start) / (mid - start)) : 1.0F - smoothStep((t - mid) / (end - mid));
    }

    private static Vector3f lerpVec(Vector3f a, Vector3f b, float t) {
        return new Vector3f(Mth.lerp(t, a.x, b.x), Mth.lerp(t, a.y, b.y), Mth.lerp(t, a.z, b.z));
    }

    /**
     * Two-bone IK: shoulder (arm pivot) -> elbow hinge (forearm pivot, rotX only, flexes forward) -> fist.
     * Sets arm rotX/rotY and forearm rotX so the fist reaches the target (clamped to arm reach).
     */
    static void solveArm(CoreGeoBone arm, CoreGeoBone fore, Vector3f fist, Vector3f target) {
        Vector3f s = pivot(arm), e = pivot(fore);
        Vector3f a = new Vector3f(e).sub(s), b = new Vector3f(fist).sub(e), w = new Vector3f(target).sub(s);
        float la = a.length(), lb = b.length();
        float d = Mth.clamp(w.length(), Math.abs(la - lb) + 0.05F, la + lb - 0.05F);

        // elbow: |a + Rx(phi) b| = d  ->  K + A cos(phi) + B sin(phi) = (d^2 - la^2 - lb^2) / 2
        float k = a.x * b.x, aa = a.y * b.y + a.z * b.z, bb = a.z * b.y - a.y * b.z;
        float r = (float) Math.hypot(aa, bb), psi = (float) Math.atan2(bb, aa);
        float acos = (float) Math.acos(Mth.clamp(((d * d - la * la - lb * lb) / 2F - k) / r, -1F, 1F));
        float p1 = Mth.wrapDegrees((psi + acos) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
        float p2 = Mth.wrapDegrees((psi - acos) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
        float phi = p1 >= 0 && (p2 < 0 || p1 < p2) ? p1 : Math.max(p2, 0F);

        // shoulder: Ry(beta) Rx(alpha) u = target direction; of the two solutions keep the lower elbow.
        Vector3f u = new Matrix3f().rotationX(phi).transform(new Vector3f(b)).add(a);
        Vector3f dir = new Vector3f(w).normalize(u.length());
        float ru = (float) Math.hypot(u.y, u.z), delta = (float) Math.atan2(u.z, u.y);
        float ac = (float) Math.acos(Mth.clamp(dir.y / ru, -1F, 1F));
        float bestX = 0, bestY = 0, bestElbow = Float.MAX_VALUE;
        for (float alpha : new float[]{ac - delta, -ac - delta}) {
            float uz = u.y * Mth.sin(alpha) + u.z * Mth.cos(alpha);
            float beta = (float) (Math.atan2(dir.x, dir.z) - Math.atan2(u.x, uz));
            float elbowY = new Matrix3f().rotationY(beta).rotateX(alpha).transform(new Vector3f(a)).y;
            if (elbowY < bestElbow) {
                bestElbow = elbowY;
                bestX = alpha;
                bestY = beta;
            }
        }
        arm.setRotX(bestX);
        arm.setRotY(bestY);
        arm.setRotZ(0);
        fore.setRotX(phi);
        fore.setRotY(0);
        fore.setRotZ(0);
    }

    /** Fist position after the arm chain (positions assumed zero on arm bones, as in every clip). */
    private static Vector3f fk(CoreGeoBone arm, CoreGeoBone fore, Vector3f fist) {
        Vector3f s = pivot(arm), e = pivot(fore);
        Vector3f p = rot(fore).transform(new Vector3f(fist).sub(e)).add(e);
        return rot(arm).transform(p.sub(s)).add(s);
    }

    private static Matrix3f gunRot(float yaw, float pitch) {
        return new Matrix3f().rotationY(yaw).rotateX(pitch);
    }

    private static Matrix3f gunRot(float yaw, float pitch, float roll) {
        return new Matrix3f().rotationY(yaw).rotateX(pitch).rotateZ(roll);
    }

    private static Matrix3f rot(CoreGeoBone b) {
        return new Matrix3f().rotationZ(b.getRotZ()).rotateY(b.getRotY()).rotateX(b.getRotX());
    }

    private static Vector3f pivot(CoreGeoBone b) {
        return new Vector3f(b.getPivotX(), b.getPivotY(), b.getPivotZ());
    }

    private static void zero(CoreGeoBone b) {
        b.setRotX(0);
        b.setRotY(0);
        b.setRotZ(0);
    }

    private static Vector3f v(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }

    private static Vector3f render(Vector3f json) {
        return new Vector3f(-json.x, json.y, json.z);
    }
}
