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
 * Mil Mi-24 Hind Assault Gunship & Troop Carrier:
 * The legendary "Flying Tank" featuring heavy titanium bathtub cockpit,
 * stub wings with weapon pylons, troop passenger bay, and high-speed assault flight.
 */
public class TitanMi24HindEntity extends BaseTransportVehicleEntity {
    // Aft Pilot Cockpit Seat (+Z forward): model z=-68 -> z=+68/16
    private static final Vec3 PILOT_OFFSET = new Vec3(0.0D, 28.0D / 16.0D - 0.5D, 68.0D / 16.0D);
    // Ventral Sling Hook for heavy cargo
    private static final Vec3 SLING_CARGO_OFFSET = new Vec3(0.0D, -6.5D, 0.0D);

    // Troop Seats in the central passenger cabin
    private static final Vec3[] TROOP_SEATS = {
            new Vec3(-8.0D / 16.0D, 16.0D / 16.0D - 0.5D, 10.0D / 16.0D),
            new Vec3(8.0D / 16.0D, 16.0D / 16.0D - 0.5D, 10.0D / 16.0D),
            new Vec3(-8.0D / 16.0D, 16.0D / 16.0D - 0.5D, -15.0D / 16.0D),
            new Vec3(8.0D / 16.0D, 16.0D / 16.0D - 0.5D, -15.0D / 16.0D),
    };

    public TitanMi24HindEntity(EntityType<? extends PathfinderMob> type, Level level) {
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

    public static AttributeSupplier.Builder createMi24Attributes() {
        return createTransportAttributes()
                .add(Attributes.MAX_HEALTH, 1400.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.50D)
                .add(Attributes.FLYING_SPEED, 0.98D)
                .add(Attributes.ARMOR, 26.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 16.0D);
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
        return 1.7D;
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

        // High-speed rotor wash
        if (this.level().isClientSide && !this.onGround() && this.getControllingPassenger() != null) {
            if (this.tickCount % 2 == 0) {
                Vec3 pos = this.position();
                for (int i = 0; i < 2; i++) {
                    double ox = (this.random.nextDouble() - 0.5D) * 5.0D;
                    double oz = (this.random.nextDouble() - 0.5D) * 5.0D;
                    this.level().addParticle(ParticleTypes.CLOUD, pos.x + ox, pos.y - 0.5D, pos.z + oz, 0, -0.5D, 0);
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
            this.yawDelta = -strafeInput * 2.0F;
        } else {
            this.yawDelta = 0.0F;
        }
        this.setYRot(this.getYRot() + this.yawDelta);

        double vertSpeed = 0.0D;
        if (spaceHeld) {
            vertSpeed = 0.40D;
        } else if (shiftHeld) {
            vertSpeed = -0.34D;
        } else if (!this.onGround()) {
            vertSpeed = 0.01D;
        }

        float targetSpeed = forwardInput * 1.05F; // Fast assault gunship
        this.currentSpeed = approach(this.currentSpeed, targetSpeed, 0.045F);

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
                return event.setAndContinue(RawAnimation.begin().thenLoop("animation.mi24_hind.fly"));
            }
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.mi24_hind.idle"));
        }));
    }
}
