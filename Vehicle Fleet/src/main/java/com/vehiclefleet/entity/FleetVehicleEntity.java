package com.vehiclefleet.entity;

import com.vehiclefleet.FleetVehicles;
import com.vehiclefleet.VehicleFleetMod;
import com.vehiclefleet.compat.TitanCompat;
import com.vehiclefleet.net.FleetNet;
import com.vehiclefleet.physics.Collisions;
import com.vehiclefleet.physics.VehicleCollisionData;
import com.vehiclefleet.util.InputHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.*;

/**
 * Data-driven heavy transport vehicle entity for Vehicle Fleet.
 * Movement, physics, steering and seating architecture ported 1:1 from Titan Combat
 * (BaseTransportVehicleEntity, TitanChinookTransporterEntity, TitanTacticalTruckEntity, BaseShipEntity, TitanC130HerculesEntity).
 */
public class FleetVehicleEntity extends PathfinderMob implements GeoEntity {
    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(FleetVehicleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_OPEN = SynchedEntityData.defineId(FleetVehicleEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_LIGHTS = SynchedEntityData.defineId(FleetVehicleEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> DATA_SPEED = SynchedEntityData.defineId(FleetVehicleEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_CARGO = SynchedEntityData.defineId(FleetVehicleEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> DATA_SEATS = SynchedEntityData.defineId(FleetVehicleEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<CompoundTag> DATA_BLOCKS = SynchedEntityData.defineId(FleetVehicleEntity.class, EntityDataSerializers.COMPOUND_TAG);

    public static final int MAX_SHIP_BLOCKS = 768;
    public static final String[] LIVERY_SUFFIX = {"", "_thai", "_desert", "_arctic", "_blackops", "_un", "_redstar"};
    private static final String[] LIVERY_NAME = {
            "Standard Tactical", "Royal Thai Army", "Desert Expeditionary",
            "Arctic Snow", "Night Ops", "UN Peacekeeper", "Rebel Crimson"
    };
    private static final Map<String, AABB> HULL = new HashMap<>();

    public final FleetVehicles.Spec spec;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final Map<UUID, Integer> seatMap = new LinkedHashMap<>();
    private String parsedSeats = null;
    private Map<UUID, Integer> clientSeats = new HashMap<>();

    private boolean up, down;
    protected float currentSpeed = 0.0F;
    protected float yawDelta = 0.0F;
    private double vy = 0.0D;
    public float steer = 0.0F;
    public float visSpeed, visYawRate, visVy, wheelRot, wheelRotO;

    private final Set<Long> lightBlocks = new HashSet<>();
    private boolean collidersSpawned = false;
    private final List<DeckColliderEntity> deckColliders = new ArrayList<>();

    // blocks players built on the vehicle: vehicle-local cell -> state
    private final Map<Long, BlockState> shipBlocks = new HashMap<>();
    private CompoundTag parsedBlocks;
    private List<AABB> blockBoxes;

    public FleetVehicleEntity(EntityType<? extends PathfinderMob> type, Level level, FleetVehicles.Spec spec) {
        super(type, level);
        this.spec = spec;
        this.noCulling = true;
        this.blocksBuilding = true;
        this.setMaxUpStep(spec.isGround() ? 1.5F : 0.6F);
        this.setPersistenceRequired();

        double maxHp = getSpecMaxHealth(spec);
        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHp);
            this.setHealth((float) maxHp);
        }
        if (this.getAttribute(Attributes.ARMOR) != null) {
            this.getAttribute(Attributes.ARMOR).setBaseValue(getSpecArmor(spec));
        }
        if (this.getAttribute(Attributes.ARMOR_TOUGHNESS) != null) {
            this.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(getSpecArmorToughness(spec));
        }
    }

    public static AttributeSupplier.Builder createTransportAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 2500.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.40D)
                .add(Attributes.ARMOR, 26.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 16.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    public static AttributeSupplier.Builder createAttributesForSpec(FleetVehicles.Spec spec) {
        double maxHp = getSpecMaxHealth(spec);
        double armor = getSpecArmor(spec);
        double toughness = getSpecArmorToughness(spec);
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, maxHp)
                .add(Attributes.MOVEMENT_SPEED, 0.40D)
                .add(Attributes.ARMOR, armor)
                .add(Attributes.ARMOR_TOUGHNESS, toughness)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    public static double getSpecMaxHealth(FleetVehicles.Spec spec) {
        if (spec == null) return 1000.0D;
        if (spec.isShip()) {
            return switch (spec.id) {
                case "lpd_assault" -> 5000.0D; // 80m Amphibious Assault Ship
                case "frigate_ffg" -> 4500.0D; // Guided Missile Frigate
                case "corvette_stealth" -> 3500.0D; // Stealth Corvette
                case "coaster_freighter" -> 3000.0D; // Heavy Steel Cargo Ship
                case "opv_cutter" -> 2500.0D; // Offshore Patrol Vessel
                case "transport_sub" -> 2200.0D; // Pressure-Hull Submarine
                case "lcu_landing" -> 2000.0D; // Landing Craft Utility
                case "fac_patrol" -> 1600.0D; // Fast Attack Patrol Craft
                default -> 2500.0D;
            };
        } else if (spec.isAir()) {
            return switch (spec.id) {
                case "c17_airlifter" -> 2200.0D; // Strategic Heavy Airlifter
                case "mi26_halo" -> 1800.0D; // Giant Heavy Lift Helicopter
                case "mi24_hind" -> 1400.0D; // Armored Flying Tank Gunship
                case "mi17_hip" -> 1100.0D; // Heavy Tactical Transport
                case "uh60_blackhawk" -> 950.0D; // Utility Helicopter
                case "jas39_gripen" -> 850.0D; // Supersonic Fighter
                default -> 1200.0D;
            };
        } else { // Ground
            return switch (spec.id) {
                case "apc_8x8" -> 1300.0D; // Armoured Personnel Carrier
                case "mrap_4x4" -> 1100.0D; // Mine-Resistant Armored Patrol
                case "recovery_6x6" -> 1000.0D; // Heavy Armored Recovery
                case "ural_6x6" -> 900.0D; // Heavy Hauler
                case "humvee_m1165" -> 750.0D; // Up-Armoured Humvee
                case "technical_4x4" -> 600.0D; // Tactical Technical
                default -> 900.0D;
            };
        }
    }

    public static double getSpecArmor(FleetVehicles.Spec spec) {
        if (spec == null) return 24.0D;
        if (spec.isShip()) {
            return switch (spec.id) {
                case "lpd_assault", "frigate_ffg" -> 30.0D;
                case "corvette_stealth", "coaster_freighter" -> 28.0D;
                default -> 26.0D;
            };
        } else if (spec.isGround()) {
            return switch (spec.id) {
                case "apc_8x8", "mrap_4x4" -> 28.0D;
                case "recovery_6x6", "ural_6x6" -> 25.0D;
                default -> 22.0D;
            };
        } else { // Air
            return switch (spec.id) {
                case "mi24_hind" -> 26.0D; // Titanium cockpit tub
                case "c17_airlifter", "mi26_halo" -> 24.0D;
                default -> 20.0D;
            };
        }
    }

    public static double getSpecArmorToughness(FleetVehicles.Spec spec) {
        if (spec == null) return 12.0D;
        if (spec.isShip()) return 20.0D;
        if ("apc_8x8".equals(spec.id) || "mrap_4x4".equals(spec.id) || "mi24_hind".equals(spec.id)) return 16.0D;
        return 12.0D;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DATA_VARIANT, 0);
        entityData.define(DATA_OPEN, false);
        entityData.define(DATA_LIGHTS, true);
        entityData.define(DATA_SPEED, 0.0F);
        entityData.define(DATA_CARGO, false);
        entityData.define(DATA_SEATS, "");
        entityData.define(DATA_BLOCKS, new CompoundTag());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        double targetHp = getSpecMaxHealth(spec);
        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(targetHp);
            if (this.getHealth() <= 450.0F && targetHp > 450.0D) {
                this.setHealth((float) targetHp);
            }
        }
        if (this.getAttribute(Attributes.ARMOR) != null) {
            this.getAttribute(Attributes.ARMOR).setBaseValue(getSpecArmor(spec));
        }
        if (this.getAttribute(Attributes.ARMOR_TOUGHNESS) != null) {
            this.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(getSpecArmorToughness(spec));
        }
        entityData.set(DATA_VARIANT, t.getInt("Variant"));
        entityData.set(DATA_OPEN, t.getBoolean("Open"));
        entityData.set(DATA_LIGHTS, !t.contains("Lights") || t.getBoolean("Lights"));
        lightBlocks.clear();
        for (long l : t.getLongArray("LightBlocks")) lightBlocks.add(l);
        if (t.contains("ShipBlocks")) {
            decodeBlocks(t.getCompound("ShipBlocks"));
            entityData.set(DATA_BLOCKS, encodeBlocks());
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Variant", getVariant());
        t.putBoolean("Open", isOpen());
        t.putBoolean("Lights", entityData.get(DATA_LIGHTS));
        t.putLongArray("LightBlocks", lightBlocks.stream().mapToLong(Long::longValue).toArray());
        t.put("ShipBlocks", encodeBlocks());
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    // ------------------------------------------------------------------ state
    public int getVariant() { return entityData.get(DATA_VARIANT); }

    public boolean isOpen() { return entityData.get(DATA_OPEN); }

    public boolean hasCargo() { return entityData.get(DATA_CARGO); }

    public float getSpeedSynced() { return entityData.get(DATA_SPEED); }

    // ------------------------------------------------------------------ frames (local: +X left, +Y up, +Z nose)
    public Vec3 toWorld(Vec3 l) {
        double r = Math.toRadians(getYRot()), c = Math.cos(r), s = Math.sin(r);
        return new Vec3(getX() + l.x * c - l.z * s, getY() + l.y, getZ() + l.x * s + l.z * c);
    }

    public Vec3 toLocal(Vec3 w) {
        double r = Math.toRadians(getYRot()), c = Math.cos(r), s = Math.sin(r), dx = w.x - getX(), dz = w.z - getZ();
        return new Vec3(dx * c + dz * s, w.y - getY(), -dx * s + dz * c);
    }

    public Vec3 worldDeltaToLocal(Vec3 d) {
        double r = Math.toRadians(getYRot()), c = Math.cos(r), s = Math.sin(r);
        return new Vec3(d.x * c + d.z * s, d.y, -d.x * s + d.z * c);
    }

    public VehicleCollisionData collision() { return Collisions.get(spec.id); }

    public AABB hull() {
        return HULL.computeIfAbsent(spec.id, id -> {
            double x0 = 1e9, y0 = 1e9, z0 = 1e9, x1 = -1e9, y1 = -1e9, z1 = -1e9;
            for (AABB b : collision().getStaticBoxes()) {
                x0 = Math.min(x0, b.minX); y0 = Math.min(y0, b.minY); z0 = Math.min(z0, b.minZ);
                x1 = Math.max(x1, b.maxX); y1 = Math.max(y1, b.maxY); z1 = Math.max(z1, b.maxZ);
            }
            return x0 > x1 ? new AABB(-1, 0, -1, 1, 2, 1) : new AABB(x0, y0, z0, x1, y1, z1);
        });
    }

    public boolean inHull(Vec3 l) {
        AABB h = hull();
        return l.x >= h.minX - 0.4D && l.x <= h.maxX + 0.4D && l.z >= h.minZ - 0.4D && l.z <= h.maxZ + 0.4D && l.y >= h.minY - 0.4D && l.y <= h.maxY + 2.5D;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        double r = Math.max(Math.max(Math.abs(spec.length[0]), Math.abs(spec.length[1])), spec.half_width) / 16.0D + 6.0D;
        return getBoundingBox().inflate(r, 6.0D, r);
    }

    // ------------------------------------------------------------------ seats
    private int playerCount() {
        int n = 0;
        for (Entity e : getPassengers()) if (e instanceof Player) n++;
        return n;
    }

    private int cargoCount() {
        int n = 0;
        for (Entity e : getPassengers()) if (!(e instanceof Player)) n++;
        return n;
    }

    private int seatCount() { return Math.max(1, spec.seats.size()); }

    public int seatOf(Entity p) {
        Map<UUID, Integer> m = level().isClientSide ? parseClientSeats() : seatMap;
        Integer i = m.get(p.getUUID());
        if (i != null) return i;
        int idx = 0;
        for (Entity e : getPassengers()) { if (e == p) break; if (e instanceof LivingEntity) idx++; }
        return idx;
    }

    private Map<UUID, Integer> parseClientSeats() {
        String s = entityData.get(DATA_SEATS);
        if (!s.equals(parsedSeats)) {
            parsedSeats = s;
            Map<UUID, Integer> m = new HashMap<>();
            for (String part : s.split(";")) {
                String[] kv = part.split("=");
                if (kv.length == 2) {
                    try { m.put(UUID.fromString(kv[0]), Integer.parseInt(kv[1])); } catch (IllegalArgumentException ignored) { }
                }
            }
            clientSeats = m;
        }
        return clientSeats;
    }

    private void syncSeats() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<UUID, Integer> e : seatMap.entrySet()) sb.append(e.getKey()).append('=').append(e.getValue()).append(';');
        entityData.set(DATA_SEATS, sb.toString());
    }

    private boolean seatTaken(int idx, Entity except) {
        for (Entity e : getPassengers()) if (e != except && e instanceof Player && seatMap.getOrDefault(e.getUUID(), -1) == idx) return true;
        return false;
    }

    @Override
    protected void addPassenger(Entity p) {
        super.addPassenger(p);
        if (p instanceof LivingEntity living) {
            living.setYRot(this.getYRot());
            living.yRotO = this.getYRot();
            living.setYHeadRot(this.getYRot());
            living.yHeadRotO = this.getYRot();
            living.setYBodyRot(this.getYRot());
            living.yBodyRotO = this.getYRot();
            if (!level().isClientSide) {
                for (int i = 0; i < seatCount(); i++) if (!seatTaken(i, p)) { seatMap.put(p.getUUID(), i); break; }
                syncSeats();
            }
        }
    }

    @Override
    protected void removePassenger(Entity p) {
        super.removePassenger(p);
        p.fallDistance = 0.0F;
        if (!level().isClientSide) { seatMap.remove(p.getUUID()); syncSeats(); }
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity p) {
        if (spec.isShip() && !spec.seats.isEmpty()) {
            int idx = Math.min(seatOf(p), seatCount() - 1);
            FleetVehicles.Seat seat = spec.seats.get(idx);
            Vec3 l = FleetVehicles.local(seat.pos);
            // Dismount onto the ship's wheelhouse/deck behind the helm seat instead of dropping overboard into water
            Vec3 stepBack = new Vec3(l.x, l.y, l.z - 1.2D);
            return toWorld(stepBack);
        }
        double yawRad = Math.toRadians(getYRot());
        double sideOffset = Math.max(1.2D, spec.half_width / 16.0D + 0.6D);
        double dx = Math.cos(yawRad) * sideOffset;
        double dz = Math.sin(yawRad) * sideOffset;
        return new Vec3(getX() + dx, getY(), getZ() + dz);
    }

    @Override
    protected boolean canAddPassenger(Entity p) {
        if (p instanceof Player) return playerCount() < seatCount();
        if (p instanceof LivingEntity) return getPassengers().size() < seatCount() + spec.cargo.size();
        return TitanCompat.isCargo(p) && cargoCount() < spec.cargo.size();
    }

    @Override
    public LivingEntity getControllingPassenger() {
        for (Entity e : getPassengers()) if (e instanceof Player p && seatOf(p) == 0) return p;
        return null;
    }

    @Override
    public boolean isControlledByLocalInstance() {
        Entity controller = getControllingPassenger();
        return controller instanceof Player player ? player.isLocalPlayer() : !level().isClientSide;
    }

    @Override
    public double getPassengersRidingOffset() {
        if (!spec.seats.isEmpty()) {
            return spec.seats.get(0).pos[1] / 16.0D - 0.65D;
        }
        return 0.4D;
    }

    public float getHullPitch() {
        if (isPlane()) {
            return -Mth.clamp(this.visSpeed * 0.16F, -0.10F, 0.18F);
        }
        if (spec.isAir()) {
            return Mth.clamp(this.visSpeed * 0.16F, -0.10F, 0.18F);
        }
        if (spec.isShip()) {
            return Mth.clamp(this.visSpeed * 0.04F, -0.03F, 0.05F);
        }
        return 0.0F;
    }

    public float getHullRoll() {
        if (isPlane()) {
            return 1.8F * Mth.clamp(this.visYawRate * Mth.DEG_TO_RAD * this.visSpeed * 6.0F, -0.12F, 0.12F);
        }
        if (spec.isAir()) {
            // Helicopter: bank into turn (positive yaw rate = right turn = roll right)
            float yawRateRad = this.visYawRate * Mth.DEG_TO_RAD;
            float bank = -yawRateRad * (1.2F + Math.abs(this.visSpeed) * 3.0F);
            return Mth.clamp(bank, -0.18F, 0.18F);
        }
        if (spec.isShip()) {
            return -Mth.clamp(this.visYawRate * Mth.DEG_TO_RAD * this.visSpeed * 4.0F, -0.08F, 0.08F);
        }
        // Ground vehicle: lean naturally with the turn
        return -Mth.clamp(this.visYawRate * Mth.DEG_TO_RAD * this.visSpeed * 4.0F, -0.08F, 0.08F);
    }

    public boolean isPlane() { return spec.plane; }

    public double getHullPivotY() {
        return spec.isAir() ? 1.5D : (spec.isShip() ? 1.0D : 0.8D);
    }

    // ------------------------------------------------------------------ Titan Combat Seating Architecture
    /** Local seat position (+X left, +Y up, +Z forward) for passenger. */
    public Vec3 seatOffset(Entity passenger) {
        if (passenger instanceof LivingEntity living) {
            int idx = Math.min(seatOf(living), seatCount() - 1);
            if (spec.seats.isEmpty()) return new Vec3(0, 0.0D, 0);
            FleetVehicles.Seat seat = spec.seats.get(idx);
            Vec3 l = FleetVehicles.local(seat.pos);
            // Seat cushion depression offset: pelvis sits on the cushion inside the cockpit
            double yOff = spec.isShip() ? -0.25D : -0.65D;
            return new Vec3(l.x, l.y + yOff, l.z);
        } else {
            int idx = 0;
            for (Entity e : getPassengers()) { if (e == passenger) break; if (!(e instanceof LivingEntity)) idx++; }
            FleetVehicles.Cargo c = spec.cargo.get(Math.min(idx, Math.max(0, spec.cargo.size() - 1)));
            Vec3 l = FleetVehicles.local(c.pos);
            if (spec.isAir() && c.name.contains("hang")) l = new Vec3(l.x, -passenger.getBbHeight() - 0.6D, l.z);
            return l;
        }
    }

    /** Where a passenger sits in the world: tilted with the hull, turned to the heading (Titan Combat 1:1). */
    public Vec3 seatWorldPos(Entity passenger) {
        Vec3 o = seatOffset(passenger);
        float pitch = getHullPitch(), roll = getHullRoll();
        if (pitch != 0.0F || roll != 0.0F) {
            double h = o.y - getHullPivotY();
            double cp = Math.cos(pitch), sp = Math.sin(pitch);
            double y = h * cp - o.z * sp, z = o.z * cp + h * sp;
            double cr = Math.cos(roll), sr = Math.sin(roll);
            o = new Vec3(o.x * cr + y * sr, getHullPivotY() + y * cr - o.x * sr, z);
        }
        // Standard Minecraft entity local-to-world rotation:
        // localOffset: +X = Left, +Y = Up, +Z = Forward
        // Forward unit vector = (-sin(yaw), cos(yaw)), Left unit vector = (cos(yaw), sin(yaw))
        float yawRad = this.getYRot() * ((float) Math.PI / 180.0F);
        double cos = Math.cos(yawRad);
        double sin = Math.sin(yawRad);
        return new Vec3(this.getX() + (o.x * cos - o.z * sin), this.getY() + o.y, this.getZ() + (o.x * sin + o.z * cos));
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        if (!this.hasPassenger(passenger)) return;

        Vec3 seat = seatWorldPos(passenger);
        moveFunction.accept(passenger, seat.x, seat.y, seat.z);

        if (passenger instanceof Player player) {
            if (this.getPassengers().indexOf(player) == 0) {
                // Keep the driver torso facing forward into the steering helm without fighting mouse look
                player.yBodyRot = this.getYRot();
            }
        } else if (passenger instanceof LivingEntity living) {
            living.setYRot(this.getYRot());
            living.yRotO = this.getYRot();
            living.yBodyRot = this.getYRot();
            living.yHeadRot = this.getYRot();
            living.setDeltaMovement(Vec3.ZERO);
            living.fallDistance = 0.0F;
        }
    }

    // ------------------------------------------------------------------ Machine characteristics (No creature sounds/fall damage)
    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_DAMAGE;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return SoundEvents.GENERIC_EXPLODE;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canBeLeashed(Player player) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canCollideWith(Entity other) {
        if (this.hasPassenger(other)) return false;
        if (other instanceof DeckColliderEntity tile && tile.getParent() == this) return false;
        return super.canCollideWith(other);
    }

    // ------------------------------------------------------------------ interaction
    @Override
    public InteractionResult mobInteract(Player p, InteractionHand hand) {
        ItemStack held = p.getItemInHand(hand);

        // 1. Camouflage Spray: cycle variants
        if (held.is(VehicleFleetMod.CAMO_SPRAY.get())) {
            if (!level().isClientSide) {
                int next = (getVariant() + 1) % LIVERY_SUFFIX.length;
                entityData.set(DATA_VARIANT, next);
                p.displayClientMessage(Component.literal("§6[Vehicle Fleet] §eCamo applied: §b" + LIVERY_NAME[next] + " §7(" + (next + 1) + "/" + LIVERY_SUFFIX.length + ")"), true);
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0F, 1.2F);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        // 2. Dyes: direct painting
        if (held.getItem() instanceof DyeItem dye) {
            DyeColor color = dye.getDyeColor();
            int variant = switch (color) {
                case GREEN, LIME -> 1;
                case YELLOW, ORANGE, BROWN -> 2;
                case WHITE, LIGHT_GRAY -> 3;
                case BLACK, GRAY -> 4;
                case LIGHT_BLUE, BLUE, CYAN -> 5;
                case RED, PURPLE, MAGENTA, PINK -> 6;
                default -> 0;
            };
            if (!level().isClientSide) {
                entityData.set(DATA_VARIANT, variant);
                if (!p.getAbilities().instabuild) held.shrink(1);
                p.displayClientMessage(Component.literal("§6[Vehicle Fleet] §aRepainted to: §b" + LIVERY_NAME[variant]), true);
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        // 3. Repair Vehicle Hull with Raw Materials or Wrench
        if (held.is(Items.NETHERITE_INGOT) || held.is(Items.IRON_BLOCK) || held.is(Items.IRON_INGOT) || isWrench(held)) {
            if (this.getHealth() < this.getMaxHealth()) {
                if (!level().isClientSide) {
                    float healAmount = held.is(Items.NETHERITE_INGOT) ? 2000.0F
                            : (held.is(Items.IRON_BLOCK) ? 500.0F
                            : (held.is(Items.IRON_INGOT) ? 50.0F : 200.0F));
                    this.heal(healAmount);
                    if (isWrench(held)) {
                        held.hurtAndBreak(1, p, pl -> pl.broadcastBreakEvent(hand));
                    } else if (!p.getAbilities().instabuild) {
                        held.shrink(1);
                    }
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 1.0F, 1.2F);
                    level().playSound(null, getX(), getY(), getZ(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 1.2F, 1.0F);
                    p.displayClientMessage(Component.literal("§a[Vehicle Fleet] §eHull Repaired: §f" + (int)getHealth() + "§7/§f" + (int)getMaxHealth() + " HP (+ " + (int)healAmount + " HP)"), true);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
        }

        // 4. Try deploying cargo or block
        if (!held.isEmpty()) {
            Vec3 eye = p.getEyePosition();
            Vec3 look = p.getViewVector(1.0F);
            Vec3 end = eye.add(look.scale(7.0D));

            ClipContext blockClip = new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p);
            BlockHitResult bhr = level().clip(blockClip);
            if (bhr.getType() == HitResult.Type.BLOCK) {
                BlockPos bpos = bhr.getBlockPos();
                BlockState bstate = level().getBlockState(bpos);
                if (!bstate.isAir()) {
                    InteractionResult bres = bstate.use(level(), p, hand, bhr);
                    if (bres.consumesAction()) return bres;
                }
            }

            Vec3 deployPos = null;
            for (DeckColliderEntity dce : deckColliders) {
                if (dce.isAlive()) {
                    AABB box = dce.getBoundingBox();
                    java.util.Optional<Vec3> clip = box.clip(eye, end);
                    if (clip.isPresent()) {
                        deployPos = new Vec3(clip.get().x, box.maxY, clip.get().z);
                        break;
                    }
                }
            }
            if (deployPos == null && p.getY() >= getY() + 0.5D) deployPos = new Vec3(p.getX(), p.getY(), p.getZ());
            if (deployPos == null) {
                AABB box = getBoundingBox();
                java.util.Optional<Vec3> clip = box.clip(eye, end);
                deployPos = clip.orElseGet(() -> new Vec3(getX(), box.maxY, getZ()));
            }

            ResourceLocation heldKey = ForgeRegistries.ITEMS.getKey(held.getItem());
            String heldPath = heldKey != null ? heldKey.getPath() : "";
            boolean isCrowbar = held.is(ItemTags.create(new ResourceLocation("forge", "tools/crowbar")))
                    || heldPath.contains("crowbar") || heldPath.contains("wrench");
            if (isCrowbar && deployPos != null) {
                BlockPos nearPos = BlockPos.containing(deployPos.x, deployPos.y + 0.5D, deployPos.z);
                for (BlockPos check : BlockPos.betweenClosed(nearPos.offset(-1, -1, -1), nearPos.offset(1, 1, 1))) {
                    BlockState bs = level().getBlockState(check);
                    if (bs.getBlock().getClass().getSimpleName().contains("ContainerBlock")) {
                        InteractionResult res = bs.use(level(), p, hand, new BlockHitResult(deployPos, Direction.UP, check, false));
                        if (res.consumesAction()) return res;
                    }
                }
            }

            InteractionResult cargoRes = DeckColliderEntity.tryDeployCargo(this, p, hand, deployPos);
            if (cargoRes.consumesAction()) return cargoRes;

            if (isWrench(held) && !p.isShiftKeyDown()) {
                if (!level().isClientSide) {
                    p.displayClientMessage(Component.literal("§a[Vehicle Fleet] §2Vehicle hull is at 100% integrity! §7(Shift+LClick with tool to pack)"), true);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
        }

        // 4. Shift + Right Click empty hand: Release cargo
        if (held.isEmpty() && p.isShiftKeyDown() && hasCargo()) {
            if (!level().isClientSide) releaseCargo();
            return InteractionResult.sidedSuccess(level().isClientSide);
        }

        // 5. Right Click empty hand: Board as driver/passenger
        if (held.isEmpty() && !p.isPassenger()) {
            if (canAddPassenger(p)) {
                if (!level().isClientSide) {
                    p.startRiding(this);
                    level().playSound(null, blockPosition(), SoundEvents.IRON_DOOR_OPEN, SoundSource.PLAYERS, 1.2F, 1.0F);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            } else if (!level().isClientSide) {
                p.displayClientMessage(Component.translatable("message.vehiclefleet.no_seat"), true);
            }
        }
        return super.mobInteract(p, hand);
    }

    private static boolean isWrench(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return id.contains("wrench") || id.contains("crowbar") || id.contains("tool") || stack.is(ItemTags.PICKAXES);
    }

    public static boolean isBulletOrProjectile(DamageSource src) {
        if (src.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)) {
            return true;
        }
        String msgId = src.getMsgId();
        if (msgId != null) {
            String lower = msgId.toLowerCase(java.util.Locale.ROOT);
            if (lower.contains("bullet") || lower.contains("gun") || lower.contains("tacz")
                    || lower.contains("shot") || lower.contains("firearm") || lower.contains("ammo")
                    || lower.contains("projectile")) {
                return true;
            }
        }
        Entity direct = src.getDirectEntity();
        if (direct != null) {
            if (direct instanceof net.minecraft.world.entity.projectile.Projectile) {
                return true;
            }
            String className = direct.getClass().getName().toLowerCase(java.util.Locale.ROOT);
            if (className.contains("bullet") || className.contains("projectile")
                    || className.contains("ammo") || className.contains("kinetic")
                    || className.contains("tacz") || className.contains("shot")) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide || isRemoved()) return false;

        // 1. Dismantle/Pickup: Direct melee interaction ONLY (empty hand or wrench while sneaking, or creative punch)
        // Projectiles and bullets from guns (e.g. TACZ) NEVER trigger instant dismantle!
        if (src.getEntity() instanceof Player pl && src.getDirectEntity() == pl && !isBulletOrProjectile(src)) {
            boolean isWrenchOrEmpty = pl.getMainHandItem().isEmpty() || isWrench(pl.getMainHandItem());
            if ((pl.isCreative() && pl.getMainHandItem().isEmpty()) || (pl.isShiftKeyDown() && isWrenchOrEmpty)) {
                if (!pl.isCreative()) spawnAtLocation(new ItemStack(VehicleFleetMod.VEHICLE_ITEMS.get(spec.id).get()));
                for (BlockState st : shipBlocks.values()) spawnAtLocation(new ItemStack(st.getBlock()));
                discard();
                return true;
            }
        }

        // 2. Military Ballistic Armor: Heavy resistance against TACZ bullets & projectiles
        float modifiedAmount = amount;
        if (isBulletOrProjectile(src)) {
            float bulletMultiplier;
            if (spec.isShip()) {
                // Naval steel armor (15mm-50mm): Small-arms bullets ricochet or flatten (97-98% reduction)
                bulletMultiplier = (spec.tier >= 3) ? 0.02F : 0.04F;
            } else if (spec.isAir()) {
                // Aircraft / gunship armor (Mi-24 Hind titanium tub, C-17 reinforced skin, 85-88% reduction)
                bulletMultiplier = ("mi24_hind".equals(spec.id) || spec.tier >= 3) ? 0.12F : 0.18F;
            } else {
                // Armored ground combat vehicles (STANAG Level 2-4 plating, 85-92% reduction)
                bulletMultiplier = ("apc_8x8".equals(spec.id) || "mrap_4x4".equals(spec.id)) ? 0.08F : 0.15F;
            }
            modifiedAmount *= bulletMultiplier;
        } else if (src.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION)) {
            // Blast mitigation: Warship bulkheads and V-shaped armored hulls absorb shockwaves
            if (spec.isShip()) {
                modifiedAmount *= (spec.tier >= 3) ? 0.35F : 0.50F;
            } else if ("apc_8x8".equals(spec.id) || "mrap_4x4".equals(spec.id)) {
                modifiedAmount *= 0.40F;
            }
        }

        // 3. Environmental immunities: Vehicles don't drown, take fall damage, or suffocate in blocks
        if (src.is(net.minecraft.tags.DamageTypeTags.IS_FALL) || src.is(net.minecraft.tags.DamageTypeTags.IS_DROWNING)
                || src.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)) {
            return false;
        }

        // 4. Apply damage through LivingEntity damage pipeline
        boolean wasHurt = super.hurt(src, modifiedAmount);
        if (wasHurt && isBulletOrProjectile(src) && tickCount % 3 == 0) {
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.5F, 1.9F);
        }
        return wasHurt;
    }

    @Override
    public void die(DamageSource src) {
        if (!level().isClientSide) {
            level().explode(this, getX(), getY() + 1.0D, getZ(), spec.isShip() ? 3.5F : 2.0F, Level.ExplosionInteraction.NONE);
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.NEUTRAL, 2.0F, 0.7F);
            // Drop ship blocks if any
            for (BlockState st : shipBlocks.values()) {
                spawnAtLocation(new ItemStack(st.getBlock()));
            }
        }
        super.die(src);
    }

    @Override
    public boolean isPickable() { return !isRemoved(); }

    public void setInput(Player p, byte flags) {
        if (p == getControllingPassenger()) { up = (flags & 1) != 0; down = (flags & 2) != 0; }
    }

    public static void handleAction(ServerPlayer p, int id) {
        FleetVehicleEntity v = p.getVehicle() instanceof FleetVehicleEntity f ? f : null;
        if (v == null) {
            for (FleetVehicleEntity f : p.level().getEntitiesOfClass(FleetVehicleEntity.class, p.getBoundingBox().inflate(200.0D))) {
                if (f.inHull(f.toLocal(p.position()))) { v = f; break; }
            }
        }
        if (v == null) return;
        switch (id) {
            case FleetNet.ACT_SEAT -> v.switchSeat(p);
            case FleetNet.ACT_OPEN -> {
                if (Math.abs(v.currentSpeed) < 0.05F && (!v.spec.isAir() || v.onGround() || v.spec.clips.open != null && v.getControllingPassenger() == null)) {
                    v.entityData.set(DATA_OPEN, !v.isOpen());
                }
            }
            case FleetNet.ACT_LIGHTS -> {
                boolean on = !v.entityData.get(DATA_LIGHTS);
                v.entityData.set(DATA_LIGHTS, on);
                p.displayClientMessage(Component.translatable(on ? "message.vehiclefleet.lights_on" : "message.vehiclefleet.lights_off"), true);
            }
            case FleetNet.ACT_RELEASE -> v.releaseCargo();
            case FleetNet.ACT_HORN -> v.honkHorn(p);
            default -> {}
        }
    }

    private void honkHorn(ServerPlayer p) {
        net.minecraft.sounds.SoundEvent sound = spec.isShip() ? com.vehiclefleet.sound.FleetSounds.HORN_SHIP.get() : com.vehiclefleet.sound.FleetSounds.HORN_TRUCK.get();
        level().playSound(null, getX(), getY(), getZ(), sound, SoundSource.PLAYERS, 2.5F, 1.0F);
    }

    public void setPlayerSeat(LivingEntity p, int idx) {
        if (p.getVehicle() == this && idx >= 0 && idx < seatCount()) {
            if (!level().isClientSide) {
                seatMap.put(p.getUUID(), idx);
                syncSeats();
            }
        }
    }

    private void switchSeat(ServerPlayer p) {
        if (p.getVehicle() != this) {
            if (canAddPassenger(p)) p.startRiding(this);
            else p.displayClientMessage(Component.translatable("message.vehiclefleet.no_seat"), true);
            return;
        }
        int n = seatCount(), cur = seatOf(p);
        for (int i = 1; i < n; i++) {
            int idx = (cur + i) % n;
            if (!seatTaken(idx, p)) {
                seatMap.put(p.getUUID(), idx);
                syncSeats();
                p.displayClientMessage(Component.translatable("message.vehiclefleet.seat", idx + 1, n), true);
                return;
            }
        }
        p.displayClientMessage(Component.translatable("message.vehiclefleet.no_seat"), true);
    }

    private void releaseCargo() {
        for (Entity e : new ArrayList<>(getPassengers())) {
            if (e instanceof Player) continue;
            e.stopRiding();
            Vec3 w = toWorld(new Vec3(spec.half_width / 16.0D + 3.0D, 0, 0));
            e.setPos(w.x, spec.isAir() ? e.getY() : getY(), w.z);
        }
    }

    // ------------------------------------------------------------------ Titan Combat Travel Physics
    @Override
    public void travel(Vec3 travelVector) {
        if (this.isAlive()) {
            LivingEntity driver = this.getControllingPassenger();
            if (this.isVehicle() && driver != null) {
                if (this.isControlledByLocalInstance()) {
                    travelTransport(driver, travelVector);
                } else {
                    this.setDeltaMovement(Vec3.ZERO);
                }
                return;
            }
        }
        super.travel(travelVector);
    }

    protected void travelTransport(LivingEntity driver, Vec3 travelVector) {
        if (isPlane()) {
            travelPlane(driver);
        } else if (spec.isAir()) {
            travelHelicopter(driver);
        } else if (spec.isShip()) {
            travelShip(driver);
        } else {
            travelGround(driver);
        }
    }

    /** W/S throttle model ported from Titan Combat. */
    protected void updateThrottle(LivingEntity driver, float maxForward, float maxReverse, float accel, float brake, float drag) {
        float throttle = driver.zza;
        if (throttle != 0.0F && Math.abs(this.currentSpeed) > 0.02F && Math.signum(throttle) != Math.signum(this.currentSpeed)) {
            this.currentSpeed = approach(this.currentSpeed, 0.0F, brake);
        } else if (throttle > 0.0F) {
            this.currentSpeed = approach(this.currentSpeed, maxForward, accel);
        } else if (throttle < 0.0F) {
            this.currentSpeed = approach(this.currentSpeed, -maxReverse, accel);
        } else {
            this.currentSpeed = approach(this.currentSpeed, 0.0F, drag);
        }
    }

    /** Turns hull by yawDelta, moves along heading with grip 1.0 (zero sideways crabbing). */
    protected void moveAlongHeading(float grip, double verticalMotion) {
        this.setYRot(this.getYRot() + this.yawDelta);
        double yawRad = Math.toRadians(this.getYRot());
        Vec3 old = this.getDeltaMovement();
        double vx = Mth.lerp(grip, old.x, -Math.sin(yawRad) * this.currentSpeed);
        double vz = Mth.lerp(grip, old.z, Math.cos(yawRad) * this.currentSpeed);
        this.setDeltaMovement(vx, verticalMotion, vz);
        this.move(MoverType.SELF, this.getDeltaMovement());
        if (this.horizontalCollision) {
            this.currentSpeed *= 0.5F;
        }
    }

    protected double gravityMotion() {
        return this.onGround() ? -0.04D : Math.max(-3.0D, (this.getDeltaMovement().y - 0.08D) * 0.98D);
    }

    protected static float approach(float value, float target, float step) {
        return value < target ? Math.min(value + step, target) : Math.max(value - step, target);
    }

    // 1. Helicopter VTOL Flight (TitanChinookTransporterEntity 1:1)
    private void travelHelicopter(LivingEntity driver) {
        float forwardInput = driver.zza; // W / S
        float strafeInput  = driver.xxa; // A / D
        boolean spaceHeld  = InputHelper.isJumping(driver) || up;
        boolean shiftHeld  = (driver.level().isClientSide && com.vehiclefleet.client.FleetKeys.DESCEND.isDown()) || driver.getXRot() > 25.0F || down;

        // Yaw Rotation via Rudder Pedals
        if (Math.abs(strafeInput) > 0.01F) {
            this.yawDelta = -strafeInput * 2.2F;
        } else {
            this.yawDelta = 0.0F;
        }
        this.setYRot(this.getYRot() + this.yawDelta);

        // Vertical Collective Lift
        double vertSpeed = 0.0D;
        if (spaceHeld) {
            vertSpeed = 0.38D;
        } else if (shiftHeld) {
            vertSpeed = -0.32D;
        } else if (!this.onGround()) {
            vertSpeed = 0.01D; // Hover equilibrium
        }

        // Horizontal Cyclic Thrust
        float targetSpeed = forwardInput * (float) spec.speed;
        this.currentSpeed = approach(this.currentSpeed, targetSpeed, 0.035F);

        float yawRad = this.getYRot() * ((float) Math.PI / 180.0F);
        double fwdX = -Math.sin(yawRad) * this.currentSpeed;
        double fwdZ =  Math.cos(yawRad) * this.currentSpeed;

        this.setDeltaMovement(fwdX, vertSpeed, fwdZ);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.resetFallDistance();
    }

    // 2. Ground Vehicle Driving (TitanTacticalTruckEntity 1:1)
    private void travelGround(LivingEntity driver) {
        float maxFwd = (float) spec.speed;
        float maxRev = maxFwd * 0.35F;
        float accel = spec.id.contains("technical") ? 0.028F : (spec.id.contains("humvee") ? 0.024F : 0.018F);
        updateThrottle(driver, maxFwd, maxRev, accel, 0.06F, 0.008F + Math.abs(this.currentSpeed) * 0.012F);

        // Responsive Ackermann-style steering: Left goes Left, Right goes Right
        this.steer = approach(this.steer, driver.xxa, 0.16F);
        float maxSteerRad = (float) Math.toRadians(36.0D);
        float steerRad = this.steer * maxSteerRad;
        float wheelbase = spec.id.contains("technical") ? 3.2F : (spec.id.contains("humvee") ? 3.6F : 4.5F);
        this.yawDelta = -(float) Math.toDegrees(this.currentSpeed * Math.tan(steerRad) / wheelbase);

        moveAlongHeading(1.0F, gravityMotion());

        // Off-road roost particles
        if (Math.abs(this.currentSpeed) > 0.20F && this.onGround() && this.level().isClientSide) {
            double yawRad = this.getYRot() * (Math.PI / 180.0D);
            double backX = this.getX() - Math.sin(yawRad) * 2.2D;
            double backZ = this.getZ() + Math.cos(yawRad) * 2.2D;
            this.level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    backX + (this.random.nextDouble() - 0.5D) * 1.2D,
                    this.getY() + 0.1D,
                    backZ + (this.random.nextDouble() - 0.5D) * 1.2D,
                    0, 0.08D, 0);
        }
    }

    // 3. Ship Naval Navigation (BaseShipEntity 1:1)
    private void travelShip(LivingEntity driver) {
        if (!this.isInWater() && this.onGround()) { // beached
            this.currentSpeed = approach(this.currentSpeed, 0.0F, 0.05F);
            moveAlongHeading(1.0F, gravityMotion());
            return;
        }

        float maxFwd = (float) spec.speed;
        float accel = "fac_patrol".equals(spec.id) ? 0.016F : 0.008F;
        updateThrottle(driver, maxFwd, maxFwd * 0.35F, accel, accel * 1.6F, accel * 0.35F);

        float steer = Math.abs(this.currentSpeed) < 0.05F ? 0.4F : Math.signum(this.currentSpeed);
        float turnRate = "fac_patrol".equals(spec.id) ? 2.2F : ("transport_sub".equals(spec.id) ? 1.8F : 1.2F);
        this.yawDelta = Math.abs(driver.xxa) > 0.01F ? -driver.xxa * steer * turnRate : 0.0F;

        double vertMotion = gravityMotion();
        if ("transport_sub".equals(spec.id)) {
            if (up || InputHelper.isJumping(driver)) vertMotion = 0.18D;
            else if (down || (driver.level().isClientSide && com.vehiclefleet.client.FleetKeys.DESCEND.isDown())) vertMotion = -0.18D;
        }
        moveAlongHeading(1.0F, vertMotion);

        if (this.level().isClientSide && Math.abs(this.currentSpeed) > 0.08F && this.isInWater()) {
            double yawRad = Math.toRadians(this.getYRot());
            double sx = this.getX() + Math.sin(yawRad) * 4.0D;
            double sz = this.getZ() - Math.cos(yawRad) * 4.0D;
            for (int i = 0; i < 2; i++) {
                this.level().addParticle(ParticleTypes.SPLASH,
                        sx + (this.random.nextDouble() - 0.5D) * 2.0D, this.getY() + 0.3D,
                        sz + (this.random.nextDouble() - 0.5D) * 2.0D,
                        -Math.sin(yawRad) * 0.3D, 0.15D, Math.cos(yawRad) * 0.3D);
            }
        }
    }

    // 4. Heavy Transport Plane (TitanC130HerculesEntity 1:1)
    private void travelPlane(LivingEntity driver) {
        boolean ground = this.onGround();
        float maxSpeed = (float) spec.speed;
        float stallSpeed = maxSpeed * 0.42F;
        updateThrottle(driver, maxSpeed, ground ? 0.12F : 0.0F, ground ? 0.012F : 0.01F, 0.03F, ground ? 0.01F : 0.002F);
        if (!ground) this.currentSpeed = Math.max(this.currentSpeed, 0.2F);

        float flying = Math.min(1.0F, Math.abs(this.currentSpeed) / stallSpeed);
        this.yawDelta = -driver.xxa * (ground ? 1.2F * Math.min(1.0F, Math.abs(this.currentSpeed) * 4.0F) : 1.5F);

        boolean climb = InputHelper.isJumping(driver) || up;
        boolean dive = (driver.level().isClientSide && com.vehiclefleet.client.FleetKeys.DESCEND.isDown()) || driver.getXRot() > 25.0F || down;
        double vert;
        if (this.currentSpeed >= stallSpeed) {
            vert = climb ? 0.28D * flying : dive ? -0.4D : (ground ? 0.0D : 0.0D);
            if (ground && !climb) vert = gravityMotion();
        } else if (ground) {
            vert = gravityMotion();
        } else {
            vert = Math.max(-0.9D, this.getDeltaMovement().y - 0.05D);
            if (driver instanceof Player p && this.tickCount % 30 == 0) p.displayClientMessage(Component.literal("§c[STALL] Airspeed low - throttle up!"), true);
        }
        moveAlongHeading(ground ? 0.95F : 0.6F, vert);
        this.resetFallDistance();
    }

    @Override
    public void tick() {
        this.yawDelta = 0.0F;
        super.tick();

        // Hull points strictly where it drives, never where a mob body would look
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();

        // Ship waterline buoyancy
        if (spec.isShip() && this.isInWater() && !"transport_sub".equals(spec.id)) {
            double fluidHeight = this.getFluidHeight(FluidTags.WATER);
            if (fluidHeight > 0.0D) {
                Vec3 m = this.getDeltaMovement();
                this.setDeltaMovement(m.x, m.y * 0.78D + (fluidHeight - spec.draft / 16.0D) * 0.15D, m.z);
            }
        }

        // Gently auto descend unmanned aircraft
        if (spec.isAir() && !isPlane() && this.getControllingPassenger() == null && !this.onGround() && !this.isInWater()) {
            Vec3 motion = this.getDeltaMovement();
            this.setDeltaMovement(motion.x * 0.90D, Math.max(-0.25D, motion.y - 0.04D), motion.z * 0.90D);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.resetFallDistance();
        }

        if (this.level().isClientSide) {
            double yawRad = Math.toRadians(this.getYRot());
            float forward = (float) ((this.getX() - this.xo) * -Math.sin(yawRad) + (this.getZ() - this.zo) * Math.cos(yawRad));
            this.visSpeed += (forward - this.visSpeed) * 0.3F;
            this.visYawRate += (Mth.wrapDegrees(this.getYRot() - this.yRotO) - this.visYawRate) * 0.3F;
            this.visVy += ((float) (this.getY() - this.yo) - this.visVy) * 0.2F;
            this.wheelRotO = this.wheelRot;
            this.wheelRot += forward / 0.875F;
            com.vehiclefleet.client.FleetEngineSound.ensure(this);
        }

        for (Entity p : this.getPassengers()) {
            p.fallDistance = 0.0F;
        }

        tickAboardEntities();

        if (!this.level().isClientSide) {
            if (!this.collidersSpawned) {
                this.collidersSpawned = true;
                spawnDeckColliders();
            }
            float spd = this.currentSpeed;
            if (Math.abs(spd - entityData.get(DATA_SPEED)) > 0.004F) entityData.set(DATA_SPEED, spd);
            tickLights();
            tickDock();
            if ("recovery_6x6".equals(spec.id) && this.tickCount % 20 == 0) {
                tickRecoveryAura();
            }
        }
    }

    private void tickRecoveryAura() {
        if (!isAlive()) return;
        if (getHealth() < getMaxHealth()) {
            heal(10.0F);
        }
        AABB auraBox = getBoundingBox().inflate(16.0D);
        List<LivingEntity> nearby = level().getEntitiesOfClass(LivingEntity.class, auraBox,
                e -> e != this && e.isAlive() && e.getHealth() < e.getMaxHealth() && isRepairableEntity(e));

        for (LivingEntity target : nearby) {
            target.heal(25.0F);
            if (level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX(), target.getY() + 1.0D, target.getZ(), 3, 0.4D, 0.4D, 0.4D, 0.02D);
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY() + 0.6D, target.getZ(), 2, 0.3D, 0.3D, 0.3D, 0.04D);
            }
        }
        if (!nearby.isEmpty() && tickCount % 60 == 0) {
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 0.6F, 1.4F);
        }
    }

    private static boolean isRepairableEntity(Entity e) {
        if (e instanceof FleetVehicleEntity) return true;
        String name = e.getClass().getName().toLowerCase(Locale.ROOT);
        return name.contains("titan") || name.contains("vehicle") || name.contains("mech")
                || name.contains("chassis") || isWeaponOrCargo(e);
    }

    private final Map<UUID, Vec3> anchoredEntities = new HashMap<>();
    private final Set<UUID> noGravityEntities = new HashSet<>();
    private final Map<UUID, Entity> knownAboardEntities = new HashMap<>();

    public boolean isAnchored(UUID uuid) {
        return anchoredEntities.containsKey(uuid);
    }

    public static boolean isWeaponOrCargo(Entity e) {
        if (e == null) return false;
        var key = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
        String id = key != null ? key.toString().toLowerCase(Locale.ROOT) : "";
        String cls = e.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        return id.contains("sbw") || id.contains("turret") || id.contains("cannon")
                || id.contains("artillery") || id.contains("mortar") || id.contains("howitzer")
                || id.contains("weapon") || id.contains("tacz") || id.contains("container")
                || cls.contains("turret") || cls.contains("cannon") || cls.contains("artillery")
                || cls.contains("mortar") || cls.contains("howitzer") || cls.contains("container")
                || cls.contains("weapon");
    }

    public Double getStandY(double lx, double lz, double ly) {
        if (spec.pads != null) {
            for (FleetVehicles.Pad pad : spec.pads) {
                Vec3 pl = FleetVehicles.local(pad.pos);
                double half = pad.size / 2.0D + 0.35D;
                if (Math.abs(lx - pl.x) <= half && Math.abs(lz - pl.z) <= half && Math.abs(ly - pl.y) <= 2.2D) {
                    return pl.y;
                }
            }
        }
        Double colY = collision().standY(lx, lz, ly, shipBlockBoxes());
        if (colY != null) return colY;
        return null;
    }

    /**
     * Ticks riders and cargo aboard this vehicle every tick on BOTH server and client.
     * Fixed weapons (SBW cannons/turrets/mortars) and unpiloted vehicles (parked helos, titans, containers)
     * are physically anchored to their local coordinates so they NEVER slide, drift, or fall into water.
     */
    private void tickAboardEntities() {
        double r = Math.max(Math.max(Math.abs(spec.length[0]), Math.abs(spec.length[1])), spec.half_width) / 16.0D + 6.0D;
        AABB box = new AABB(getX() - r, getY() - 6.0D, getZ() - r, getX() + r, getY() + 16.0D, getZ() + r);
        List<Entity> list = level().getEntitiesOfClass(Entity.class, box, e ->
                e != this && e.isAlive() && !e.isPassenger() && !hasPassenger(e) && !(e instanceof DeckColliderEntity));

        float dYaw = Mth.wrapDegrees(this.getYRot() - this.yRotO);
        Set<UUID> currentUuids = new HashSet<>();

        for (Entity e : list) {
            Vec3 local = toLocal(e.position());
            boolean inside = inHull(local);
            Double standY = getStandY(local.x, local.z, local.y);

            // Handle player special logic (oxygen in sub, fall damage reset)
            if (e instanceof Player p) {
                if (inside || standY != null) {
                    p.fallDistance = 0.0F;
                    if ("transport_sub".equals(spec.id) && p.getAirSupply() < p.getMaxAirSupply()) {
                        p.setAirSupply(p.getMaxAirSupply());
                    }
                }
                continue; // Walking players on client are carried by AboardHandler
            }

            boolean isWeapon = isWeaponOrCargo(e);

            // Remote players driving other vehicles are resolved on their client.
            // Fixed weapons (cannons/turrets) stay anchored even if a player is in the gun seat aiming/firing!
            Entity pilot = e.getControllingPassenger();
            if (pilot == null && !e.getPassengers().isEmpty()) {
                for (Entity rider : e.getPassengers()) {
                    if (rider instanceof Player) { pilot = rider; break; }
                }
            }
            if (!isWeapon && pilot instanceof Player p && (!level().isClientSide || !p.isLocalPlayer())) {
                continue;
            }

            boolean onDeckOrHull = (standY != null && Math.abs(local.y - standY) <= 1.8D) || (inside && local.y >= hull().minY - 0.5D);

            // If it's a fixed weapon (SBW cannon/turret) OR unpiloted entity sitting on deck:
            if (isWeapon || (pilot == null && onDeckOrHull)) {
                UUID id = e.getUUID();
                currentUuids.add(id);
                knownAboardEntities.put(id, e);

                boolean isNew = !anchoredEntities.containsKey(id);
                Vec3 targetLocal = anchoredEntities.get(id);
                if (targetLocal == null || (standY != null && Math.abs(targetLocal.y - standY) > 0.5D)) {
                    double anchorY = standY != null ? standY : local.y;
                    targetLocal = new Vec3(local.x, anchorY, local.z);
                    anchoredEntities.put(id, targetLocal);
                }

                Vec3 world = toWorld(targetLocal);
                double oldX = isNew || e.distanceToSqr(world) > 16.0D ? world.x : e.getX();
                double oldY = isNew || e.distanceToSqr(world) > 16.0D ? world.y : e.getY();
                double oldZ = isNew || e.distanceToSqr(world) > 16.0D ? world.z : e.getZ();

                e.setPos(world.x, world.y, world.z);
                e.xo = e.xOld = oldX;
                e.yo = e.yOld = oldY;
                e.zo = e.zOld = oldZ;

                if (dYaw != 0.0F) {
                    float oldYaw = e.getYRot();
                    e.setYRot(oldYaw + dYaw);
                    e.yRotO = oldYaw;
                    if (e instanceof LivingEntity living) {
                        float oldHead = living.getYHeadRot();
                        living.setYHeadRot(oldHead + dYaw);
                        living.yHeadRotO = oldHead;
                        float oldBody = living.yBodyRot;
                        living.setYBodyRot(oldBody + dYaw);
                        living.yBodyRotO = oldBody;
                    }
                }

                e.setDeltaMovement(Vec3.ZERO);
                e.fallDistance = 0.0F;
                e.setOnGround(true);
                e.hasImpulse = false;
                if (!e.isNoGravity()) {
                    e.setNoGravity(true);
                    noGravityEntities.add(id);
                }
            }
        }

        // Restore gravity for entities that left or were removed
        for (UUID unanchoredId : new ArrayList<>(noGravityEntities)) {
            if (!currentUuids.contains(unanchoredId)) {
                noGravityEntities.remove(unanchoredId);
                Entity old = knownAboardEntities.remove(unanchoredId);
                if (old != null && old.isAlive()) {
                    old.setNoGravity(false);
                }
            }
        }

        // Clean up entities that left or despawned
        anchoredEntities.keySet().removeIf(id -> !currentUuids.contains(id));
        knownAboardEntities.keySet().removeIf(id -> !currentUuids.contains(id));
    }

    private void tickAboard() {
        tickAboardEntities();
    }

    public List<DeckColliderEntity> getDeckColliders() {
        return deckColliders;
    }

    private void tickLights() {
        boolean on = entityData.get(DATA_LIGHTS);
        if (!on) {
            for (long posLong : lightBlocks) {
                BlockPos p = BlockPos.of(posLong);
                if (level().getBlockState(p).is(Blocks.LIGHT)) level().removeBlock(p, false);
            }
            lightBlocks.clear();
            return;
        }
        if (tickCount % 5 != 0) return;
        if (level().getNearestPlayer(this, 64.0D) == null) return;
        Set<Long> wanted = new HashSet<>();
        for (Vec3 lamp : Collisions.lights(spec.id)) {
            BlockPos p = BlockPos.containing(toWorld(lamp.add(0, -1.0D, 0)));
            wanted.add(p.asLong());
            if (level().getBlockState(p).isAir()) {
                level().setBlock(p, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 15), 3);
            }
        }
        for (long old : new ArrayList<>(lightBlocks)) {
            if (!wanted.contains(old)) {
                BlockPos p = BlockPos.of(old);
                if (level().getBlockState(p).is(Blocks.LIGHT)) level().removeBlock(p, false);
                lightBlocks.remove(old);
            }
        }
        lightBlocks.addAll(wanted);
    }

    private void spawnDeckColliders() {
        if (spec.pads != null && !spec.pads.isEmpty()) {        // generated vehicles: one solid tile per gun ring / deck tile, top flush with the deck
            final float h = 2.0F; // 2.0-block downward foundation prevents falling through into ocean/hull
            for (FleetVehicles.Pad pad : spec.pads) {
                Vec3 l = FleetVehicles.local(pad.pos);
                DeckColliderEntity c = DeckColliderEntity.create(VehicleFleetMod.DECK_COLLIDER.get(), this, pad.size, h, (float) l.x, (float) l.y - h, (float) l.z);
                level().addFreshEntity(c);
                deckColliders.add(c);
            }
        }
    }

    // ------------------------------------------------------------------ blocks built on the vehicle
    private CompoundTag encodeBlocks() {
        CompoundTag out = new CompoundTag();
        ListTag palette = new ListTag();
        Map<BlockState, Integer> index = new HashMap<>();
        int[] cells = new int[shipBlocks.size() * 4];
        int i = 0;
        for (Map.Entry<Long, BlockState> e : shipBlocks.entrySet()) {
            BlockPos bp = BlockPos.of(e.getKey());
            int pi = index.computeIfAbsent(e.getValue(), st -> { palette.add(NbtUtils.writeBlockState(st)); return palette.size() - 1; });
            cells[i++] = bp.getX(); cells[i++] = bp.getY(); cells[i++] = bp.getZ(); cells[i++] = pi;
        }
        out.put("p", palette);
        out.putIntArray("c", cells);
        return out;
    }

    private void decodeBlocks(CompoundTag t) {
        shipBlocks.clear();
        blockBoxes = null;
        ListTag pal = t.getList("p", Tag.TAG_COMPOUND);
        int[] c = t.getIntArray("c");
        List<BlockState> states = new ArrayList<>();
        for (int i = 0; i < pal.size(); i++) states.add(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), pal.getCompound(i)));
        for (int i = 0; i + 3 < c.length; i += 4) {
            if (c[i + 3] >= 0 && c[i + 3] < states.size()) shipBlocks.put(BlockPos.asLong(c[i], c[i + 1], c[i + 2]), states.get(c[i + 3]));
        }
    }

    public Map<Long, BlockState> shipBlocks() {
        if (level().isClientSide) {
            CompoundTag t = entityData.get(DATA_BLOCKS);
            if (t != parsedBlocks) { parsedBlocks = t; decodeBlocks(t); }
        }
        return shipBlocks;
    }

    public List<AABB> shipBlockBoxes() {
        Map<Long, BlockState> blocks = shipBlocks();
        if (blockBoxes == null) {
            List<AABB> out = new ArrayList<>();
            for (Map.Entry<Long, BlockState> e : blocks.entrySet()) {
                BlockPos bp = BlockPos.of(e.getKey());
                for (AABB b : e.getValue().getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) out.add(b.move(bp.getX(), bp.getY(), bp.getZ()));
            }
            blockBoxes = out;
        }
        return blockBoxes;
    }

    private void blocksChanged() {
        blockBoxes = null;
        entityData.set(DATA_BLOCKS, encodeBlocks());
    }

    public boolean nearHull(Vec3 world, double margin) {
        Vec3 l = toLocal(world);
        AABB h = hull();
        return l.x >= h.minX - margin && l.x <= h.maxX + margin && l.z >= h.minZ - margin && l.z <= h.maxZ + margin && l.y >= h.minY - margin && l.y <= h.maxY + margin + 3.0D;
    }

    public record Pick(boolean block, int x, int y, int z, int px, int py, int pz, double dist) {}

    public Pick pick(Vec3 eyeWorld, Vec3 lookWorld, double reach) {
        Vec3 e = toLocal(eyeWorld), d = worldDeltaToLocal(lookWorld).normalize();
        Map<Long, BlockState> blocks = shipBlocks();
        VehicleCollisionData col = collision();
        int lx = Integer.MIN_VALUE, ly = 0, lz = 0;
        boolean haveFree = false;
        for (double t = 0.0D; t <= reach; t += 0.04D) {
            double qx = e.x + d.x * t, qy = e.y + d.y * t, qz = e.z + d.z * t;
            int cx = Mth.floor(qx), cy = Mth.floor(qy), cz = Mth.floor(qz);
            boolean hitBlock = blocks.containsKey(BlockPos.asLong(cx, cy, cz));
            boolean hitStatic = false;
            if (!hitBlock) {
                for (AABB b : col.near(qx, qz, 0.05D)) if (b.contains(qx, qy, qz)) { hitStatic = true; break; }
            }
            if ((hitBlock || hitStatic) && haveFree) return new Pick(hitBlock, cx, cy, cz, lx, ly, lz, t);
            if (!hitBlock && !hitStatic) { lx = cx; ly = cy; lz = cz; haveFree = true; }
        }
        return null;
    }

    public void handleShipBlock(ServerPlayer p, int x, int y, int z, boolean place) {
        Vec3 centre = toWorld(new Vec3(x + 0.5D, y + 0.5D, z + 0.5D));
        if (p.getEyePosition().distanceToSqr(centre) > 10.0D * 10.0D) return;
        long key = BlockPos.asLong(x, y, z);
        if (place) {
            ItemStack held = p.getMainHandItem().getItem() instanceof BlockItem ? p.getMainHandItem() : p.getOffhandItem();
            if (!(held.getItem() instanceof BlockItem bi) || bi.getBlock() instanceof EntityBlock) return;
            if (shipBlocks.containsKey(key) || shipBlocks.size() >= MAX_SHIP_BLOCKS || !inHull(new Vec3(x + 0.5D, y + 0.5D, z + 0.5D))) return;
            BlockState st = bi.getBlock().defaultBlockState();
            if (st.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                st = st.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.fromYRot(p.getYRot() - getYRot()).getOpposite());
            }
            shipBlocks.put(key, st);
            blocksChanged();
            if (!p.getAbilities().instabuild) held.shrink(1);
            SoundType sound = st.getSoundType();
            level().playSound(null, centre.x, centre.y, centre.z, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        } else {
            BlockState st = shipBlocks.remove(key);
            if (st == null) return;
            blocksChanged();
            if (!p.getAbilities().instabuild) spawnAtLocation(new ItemStack(st.getBlock()));
            SoundType sound = st.getSoundType();
            level().playSound(null, centre.x, centre.y, centre.z, sound.getBreakSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        }
    }

    // ------------------------------------------------------------------ optional mech cargo
    private void tickDock() {
        if (tickCount % 10 != 0 || spec.cargo.isEmpty() || !TitanCompat.present()) {
            entityData.set(DATA_CARGO, cargoCount() > 0);
            return;
        }
        int have = cargoCount();
        entityData.set(DATA_CARGO, have > 0);
        if (have >= spec.cargo.size()) return;
        FleetVehicles.Cargo slot = spec.cargo.get(have);
        Vec3 w = toWorld(FleetVehicles.local(slot.pos));
        for (Entity e : level().getEntitiesOfClass(Entity.class, new AABB(w, w).inflate(2.5D, spec.isAir() ? 8.0D : 2.5D, 2.5D))) {
            if (e == this || e.isPassenger() || e instanceof Player || !TitanCompat.isCargo(e)) continue;
            e.startRiding(this, true);
            break;
        }
    }

    // ------------------------------------------------------------------ animation
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, st -> {
            String c = pickClip();
            if (c == null) return PlayState.STOP;
            return st.setAndContinue(RawAnimation.begin().thenLoop("animation." + spec.id + "." + c));
        }));
        if (spec.clips.beacon != null) {
            controllers.add(new AnimationController<>(this, "beacon", 0, st -> st.setAndContinue(RawAnimation.begin().thenLoop("animation." + spec.id + "." + spec.clips.beacon))));
        }
    }

    private String pickClip() {
        FleetVehicles.Clips c = spec.clips;
        boolean driven = getControllingPassenger() != null;
        if (isOpen() && c.open != null) return c.open;
        if (spec.isAir() && hasCargo() && driven && c.sling != null) return c.sling;
        boolean moving = Math.abs(visSpeed) > 0.02F || Math.abs(currentSpeed) > 0.02F || (spec.isAir() && driven);
        if (moving && c.move != null) return c.move;
        if (c.radar != null) return c.radar;
        return c.idle;
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        for (DeckColliderEntity c : deckColliders) {
            c.discard();
        }
        deckColliders.clear();
        for (UUID id : noGravityEntities) {
            Entity old = knownAboardEntities.get(id);
            if (old != null && old.isAlive()) {
                old.setNoGravity(false);
            }
        }
        noGravityEntities.clear();
        knownAboardEntities.clear();
        anchoredEntities.clear();
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        for (DeckColliderEntity c : deckColliders) {
            c.discard();
        }
        deckColliders.clear();
        for (UUID id : noGravityEntities) {
            Entity old = knownAboardEntities.get(id);
            if (old != null && old.isAlive()) {
                old.setNoGravity(false);
            }
        }
        noGravityEntities.clear();
        knownAboardEntities.clear();
        anchoredEntities.clear();
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
