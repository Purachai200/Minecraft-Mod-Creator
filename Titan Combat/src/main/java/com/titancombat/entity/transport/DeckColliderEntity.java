package com.titancombat.entity.transport;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Invisible solid slab that follows a vehicle so players can walk, sprint, jump,
 * and external entities (helicopters, titans, exoframes, and mobs) can land and ride along without jitter or drift.
 */
public class DeckColliderEntity extends Entity {
    private static final EntityDataAccessor<Integer> PARENT = SynchedEntityData.defineId(DeckColliderEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(DeckColliderEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HEIGHT = SynchedEntityData.defineId(DeckColliderEntity.class, EntityDataSerializers.FLOAT);
    /** Tile centre in the parent's local frame (blocks, +X left, +Z forward) and the tile's bottom y offset. */
    private static final EntityDataAccessor<Float> LX = SynchedEntityData.defineId(DeckColliderEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LY = SynchedEntityData.defineId(DeckColliderEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LZ = SynchedEntityData.defineId(DeckColliderEntity.class, EntityDataSerializers.FLOAT);

    /** The hull's pose as of this tile's last tick. */
    private double px, py, pz;
    private float pyaw;
    private boolean seen = false;

    /** Tracks the game time when an entity was last carried, separating server and client. */
    private static final Map<UUID, Long> LAST_CARRIED_TICK_SERVER = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_CARRIED_TICK_CLIENT = new java.util.concurrent.ConcurrentHashMap<>();

    public DeckColliderEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static DeckColliderEntity create(EntityType<DeckColliderEntity> type, Entity parent, float size, float height, float lx, float ly, float lz) {
        DeckColliderEntity e = new DeckColliderEntity(type, parent.level());
        e.entityData.set(PARENT, parent.getId());
        e.entityData.set(SIZE, size);
        e.entityData.set(HEIGHT, height);
        e.entityData.set(LX, lx);
        e.entityData.set(LY, ly);
        e.entityData.set(LZ, lz);
        e.followParent(parent);
        e.refreshDimensions();
        return e;
    }

    /** Lays a row of square tiles (side {@code size}) along the parent's local Z from z0 to z1, overlapping as needed. */
    public static List<DeckColliderEntity> spawnRow(Entity parent, float size, float height, float x, float yBottom, double z0, double z1) {
        EntityType<DeckColliderEntity> type = com.titancombat.entity.ModEntities.DECK_COLLIDER.get();
        double span = Math.abs(z1 - z0);
        int tiles = Math.max(1, (int) Math.ceil(span / size));
        double step = tiles > 1 ? (z1 - z0 - Math.signum(z1 - z0) * size) / (tiles - 1) : 0.0D;
        List<DeckColliderEntity> list = new ArrayList<>(tiles);
        for (int i = 0; i < tiles; i++) {
            float z = tiles > 1 ? (float) (z0 + Math.signum(z1 - z0) * size / 2.0D + i * step) : (float) ((z0 + z1) / 2.0D);
            DeckColliderEntity collider = create(type, parent, size, height, x, yBottom, z);
            parent.level().addFreshEntity(collider);
            list.add(collider);
            if (parent instanceof BaseTransportVehicleEntity btve) {
                btve.getDeckColliders().add(collider);
            }
        }
        return list;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(PARENT, -1);
        this.entityData.define(SIZE, 1.0F);
        this.entityData.define(HEIGHT, 1.0F);
        this.entityData.define(LX, 0.0F);
        this.entityData.define(LY, 0.0F);
        this.entityData.define(LZ, 0.0F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SIZE.equals(key) || HEIGHT.equals(key)) this.refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.fixed(this.entityData.get(SIZE), this.entityData.get(HEIGHT));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public Entity getParent() {
        return this.level().getEntity(this.entityData.get(PARENT));
    }

    private Vec3 localToWorld(Entity parent, double x, double y, double z) {
        float yawRad = parent.getYRot() * Mth.DEG_TO_RAD;
        double cos = Math.cos(yawRad), sin = Math.sin(yawRad);
        return new Vec3(parent.getX() + x * cos - z * sin, parent.getY() + y, parent.getZ() + x * sin + z * cos);
    }

    private void followParent(Entity parent) {
        Vec3 p = localToWorld(parent, this.entityData.get(LX), this.entityData.get(LY), this.entityData.get(LZ));
        this.setPos(p.x, p.y, p.z);
        this.xo = p.x; this.yo = p.y; this.zo = p.z;
    }

    @Override
    public void tick() {
        Entity parent = getParent();
        if (parent == null || !parent.isAlive()) {
            if (!this.level().isClientSide) this.discard();
            return;
        }
        // Pick up riders on the tile's old position first so a vertical bob doesn't drop anything through
        if (!seen) {
            seen = true;
            px = parent.getX(); py = parent.getY(); pz = parent.getZ(); pyaw = parent.getYRot();
        }
        List<Entity> riders = ridersOnTop(parent);
        followParent(parent);
        carryRiders(parent, riders);
        px = parent.getX(); py = parent.getY(); pz = parent.getZ(); pyaw = parent.getYRot();
    }

    private List<Entity> ridersOnTop(Entity parent) {
        AABB top = this.getBoundingBox();
        // 0.25-block horizontal margin for seamless transitions across tiles.
        // Upward height to +2.5D ensures players jumping or sprinting on deck stay carried with the ship!
        AABB zone = new AABB(top.minX - 0.25D, top.maxY - 0.8D, top.minZ - 0.25D, top.maxX + 0.25D, top.maxY + 2.5D, top.maxZ + 0.25D);
        return this.level().getEntities(this, zone, e -> !(e instanceof DeckColliderEntity) && e != parent && !e.isPassenger()
                && e.getY() >= top.maxY - 0.8D && e.getY() <= top.maxY + 2.4D && claims(parent, e));
    }

    /** Tiles overlap, so a rider belongs only to the nearest tile at its height; otherwise it would be carried twice per tick. */
    private boolean claims(Entity parent, Entity e) {
        float yaw = -pyaw * Mth.DEG_TO_RAD; // world -> parent's local frame, as of last tick like the carry itself
        double rx = e.getX() - px, rz = e.getZ() - pz;
        double lx = rx * Math.cos(yaw) - rz * Math.sin(yaw), lz = rx * Math.sin(yaw) + rz * Math.cos(yaw);
        double mine = localDistSqr(lx, lz);
        List<DeckColliderEntity> colliders = (parent instanceof BaseTransportVehicleEntity btve && !btve.getDeckColliders().isEmpty())
                ? btve.getDeckColliders()
                : this.level().getEntitiesOfClass(DeckColliderEntity.class, e.getBoundingBox().inflate(16.0D));
        for (DeckColliderEntity t : colliders) {
            if (t != this && t.isAlive() && t.getParent() == parent && Math.abs(t.top() - top()) < 0.05F) {
                double d = t.localDistSqr(lx, lz);
                if (d < mine || (d == mine && t.getId() < this.getId())) return false;
            }
        }
        return true;
    }

    private float top() {
        return this.entityData.get(LY) + this.entityData.get(HEIGHT);
    }

    private double localDistSqr(double lx, double lz) {
        double dx = lx - this.entityData.get(LX), dz = lz - this.entityData.get(LZ);
        return dx * dx + dz * dz;
    }

    /**
     * Carries anything standing on this tile with the parent vehicle.
     * Players on foot move on their own client to prevent network rubberbanding.
     * Unmanned vehicles, aircraft, titans, and mobs move on BOTH server and client so they render 100% solid without jitter or drift.
     */
    private void carryRiders(Entity parent, List<Entity> riders) {
        double dy = parent.getY() - py;
        float dYaw = Mth.wrapDegrees(parent.getYRot() - pyaw);
        double deckTop = this.getBoundingBox().maxY;
        long gameTime = this.level().getGameTime();
        var carriedMap = this.level().isClientSide ? LAST_CARRIED_TICK_CLIENT : LAST_CARRIED_TICK_SERVER;

        for (Entity e : riders) {
            if (e == null || !e.isAlive() || e == parent || parent.hasPassenger(e)) continue;

            // If the parent vehicle entity already anchored this entity (e.g. parked helo, titan, mech), skip tile carry
            if (parent instanceof BaseTransportVehicleEntity btve && btve.isAnchored(e.getUUID())) continue;

            Entity pilot = e instanceof Player ? e : e.getControllingPassenger();
            if (pilot == null && !e.getPassengers().isEmpty()) {
                for (Entity rider : e.getPassengers()) {
                    if (rider instanceof Player) { pilot = rider; break; }
                }
            }

            // Ownership rule:
            // 1. Local player (walking or driving): update on local client only (no network rubberbanding).
            // 2. Remote player: update on their own client.
            // 3. Unmanned vehicle, helicopter, titan, or mob (pilot == null):
            //    Update on BOTH server and client! (Updating on client makes it render 100% smooth without jitter!)
            boolean isLocalPlayer = pilot instanceof Player p && this.level().isClientSide && p.isLocalPlayer();
            boolean isRemotePlayer = pilot instanceof Player && (!this.level().isClientSide || !((Player) pilot).isLocalPlayer());
            if (isRemotePlayer) continue;

            // Enforce single-carry per tick across all tiles
            Long lastTick = carriedMap.get(e.getUUID());
            if (lastTick != null && lastTick == gameTime) continue;
            carriedMap.put(e.getUUID(), gameTime);

            double rx = e.getX() - px, rz = e.getZ() - pz; // relative to where the ship was last tick
            float r = dYaw * Mth.DEG_TO_RAD;
            double nx = rx * Math.cos(r) - rz * Math.sin(r), nz = rx * Math.sin(r) + rz * Math.cos(r);

            // Ride the deck height: if entity is on/below deckTop, pin to deckTop.
            // If jumping or airborne, preserve relative jump height (+dy).
            double newY = Math.max(e.getY() + dy, deckTop);
            e.setPos(parent.getX() + nx, newY, parent.getZ() + nz);

            if (dYaw != 0.0F) {
                e.setYRot(e.getYRot() + dYaw);
                e.yRotO += dYaw;
                if (e instanceof LivingEntity living) {
                    living.setYHeadRot(living.getYHeadRot() + dYaw);
                    living.yHeadRotO += dYaw;
                    living.setYBodyRot(living.yBodyRot + dYaw);
                    living.yBodyRotO += dYaw;
                }
            }

            // Reset fall distance so players and entities don't take phantom fall damage while running/jumping on deck
            e.fallDistance = 0.0F;

            // Ground state: if feet are on or near the deck surface, set onGround true
            if (Math.abs(newY - deckTop) < 0.25D) {
                e.setOnGround(true);
            }

            // For unpiloted entities (parked helicopters, titans, mobs, etc.):
            // Lock velocity so they don't slide, skate, or drift across the deck!
            if (pilot == null) {
                e.setDeltaMovement(Vec3.ZERO);
                e.hasImpulse = false;
            }
        }
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Entity parent = getParent();
        return parent != null && parent.hurt(source, amount);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        Entity parent = getParent();
        return parent != null ? player.interactOn(parent, hand) : InteractionResult.PASS;
    }

    @Override
    public boolean shouldBeSaved() {
        return false; // the ship respawns its tiles on load
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
