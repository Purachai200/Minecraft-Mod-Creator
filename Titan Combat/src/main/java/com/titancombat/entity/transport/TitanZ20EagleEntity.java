package com.titancombat.entity.transport;

import com.titancombat.util.InputHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Harbin Z-20 "Divine Eagle" 10-Ton Tactical Transport Helicopter:
 * China's PLA modern utility and tactical assault transport featuring a 5-blade composite rotor,
 * fly-by-wire flight control, chin electro-optical turret, side sliding cabin doors,
 * and a ventral sling rig for Exoframes and Titans.
 */
public class TitanZ20EagleEntity extends BaseTransportVehicleEntity {
    // Flight Deck Left Pilot Seat (+Z forward): model z=-60 -> z=+60/16
    private static final Vec3 PILOT_OFFSET = new Vec3(7.0D / 16.0D, 20.0D / 16.0D - 0.5D, 60.0D / 16.0D);
    // Ventral Sling Winch Position
    private static final Vec3 SLING_CARGO_OFFSET = new Vec3(0.0D, -6.5D, 0.0D);

    // Troop Seats inside passenger cabin
    private static final Vec3[] TROOP_SEATS = {
            new Vec3(-9.0D / 16.0D, 14.0D / 16.0D - 0.5D, 15.0D / 16.0D),
            new Vec3(9.0D / 16.0D, 14.0D / 16.0D - 0.5D, 15.0D / 16.0D),
            new Vec3(-9.0D / 16.0D, 14.0D / 16.0D - 0.5D, -15.0D / 16.0D),
            new Vec3(9.0D / 16.0D, 14.0D / 16.0D - 0.5D, -15.0D / 16.0D),
    };

    public TitanZ20EagleEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setNoGravity(false);
    }

    @Override
    protected boolean slingsCargo() {
        return true;
    }

    @Override
    protected boolean shouldTitanKneel() {
        return false;
    }

    public static AttributeSupplier.Builder createZ20Attributes() {
        return createTransportAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.48D)
                .add(Attributes.FLYING_SPEED, 0.94D)
                .add(Attributes.ARMOR, 22.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 12.0D);
    }

    @Override
    public float getHullPitch() {
        return flightPitch();
    }

    @Override
    public float getHullRoll() {
        return flightRoll();
    }

    @Override
    protected double getHullPivotY() {
        return 1.5D;
    }

    @Override
    protected Vec3 getDriverSeatOffset() {
        return PILOT_OFFSET;
    }

    @Override
    protected Vec3 getTitanCargoOffset(int slotIndex) {
        return SLING_CARGO_OFFSET;
    }

    @Override
    public int getPlayerSeatCapacity() {
        return 5; // 1 pilot + 4 troops
    }

    @Override
    protected boolean canAddPassenger(net.minecraft.world.entity.Entity passenger) {
        if (com.titancombat.util.CrossModCargoHelper.isCargoEligible(passenger)) {
            return !hasCargo();
        }
        int count = 0;
        for (var p : this.getPassengers()) {
            if (p instanceof Player) count++;
        }
        return count < getPlayerSeatCapacity();
    }

    @Override
    public boolean isAircraft() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.isNoGravity() && this.getControllingPassenger() == null && !this.onGround() && !this.isInWater()) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x * 0.90D, Math.max(-0.25D, motion.y - 0.04D), motion.z * 0.90D);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.resetFallDistance();
        }

        // 5-blade composite rotor downwash
        if (this.level().isClientSide && !this.onGround() && this.getControllingPassenger() != null) {
            if (this.tickCount % 2 == 0) {
                Vec3 pos = this.position();
                for (int i = 0; i < 2; i++) {
                    double ox = (this.random.nextDouble() - 0.5D) * 4.2D;
                    double oz = (this.random.nextDouble() - 0.5D) * 4.2D;
                    this.level().addParticle(ParticleTypes.CLOUD, pos.x + ox, pos.y - 0.5D, pos.z + oz, 0, -0.42D, 0);
                }
            }
        }
    }

    @Override
    protected void travelTransport(LivingEntity driver, Vec3 travelVector) {
        float forwardInput = driver.zza;
        float strafeInput  = driver.xxa;
        boolean spaceHeld  = InputHelper.isJumping(driver);
        boolean shiftHeld  = TitanSkyCraneDroneEntity.clientDescendHeld;

        if (Math.abs(strafeInput) > 0.01F) {
            this.yawDelta = -strafeInput * 1.9F;
        } else {
            this.yawDelta = 0.0F;
        }
        this.setYRot(this.getYRot() + this.yawDelta);

        double vertSpeed = 0.0D;
        if (spaceHeld) {
            vertSpeed = 0.38D;
        } else if (shiftHeld) {
            vertSpeed = -0.32D;
        } else if (!this.onGround()) {
            vertSpeed = 0.01D;
        }

        float targetSpeed = forwardInput * 0.98F;
        this.currentSpeed = approach(this.currentSpeed, targetSpeed, 0.04F);

        float yawRad = this.getYRot() * ((float) Math.PI / 180.0F);
        double fwdX = -Math.sin(yawRad) * this.currentSpeed;
        double fwdZ =  Math.cos(yawRad) * this.currentSpeed;

        this.setDeltaMovement(fwdX, vertSpeed, fwdZ);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.resetFallDistance();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "rotors", 2, event -> {
            if (this.getControllingPassenger() != null || !this.onGround()) {
                return event.setAndContinue(RawAnimation.begin().thenLoop("animation.z20_eagle.fly"));
            }
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.z20_eagle.idle"));
        }));
    }
}
