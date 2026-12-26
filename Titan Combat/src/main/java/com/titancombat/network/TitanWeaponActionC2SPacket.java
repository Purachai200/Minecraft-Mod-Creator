package com.titancombat.network;

import com.titancombat.entity.BaseTitanEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Pilot weapon handling that isn't the trigger: reload, holster/draw. */
public class TitanWeaponActionC2SPacket {
    public static final byte RELOAD = 0;
    public static final byte TOGGLE_LOWERED = 1;
    public static final byte SALUTE = 2;
    public static final byte FLIGHT_START = 3;
    public static final byte FLIGHT_STOP = 4;
    public static final byte RANGE_UP = 5;
    public static final byte RANGE_DOWN = 6;
    public static final byte RELEASE_CARGO = 7;
    public static final byte FIRE_HOWITZER = 8;
    public static final byte CYCLE_AUTO_MODE = 9;

    private final byte action;

    public TitanWeaponActionC2SPacket(byte action) {
        this.action = action;
    }

    public TitanWeaponActionC2SPacket(FriendlyByteBuf buf) {
        this.action = buf.readByte();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeByte(this.action);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && player.getVehicle() instanceof BaseTitanEntity titan) {
                switch (this.action) {
                    case RELOAD -> {
                        if (titan.hasHowitzer() && (player.isShiftKeyDown() || !titan.hasWeapon() || titan.isWeaponStowed())) {
                            titan.cycleHowitzerShellType(player);
                        } else {
                            titan.startReload(player);
                        }
                    }
                    case TOGGLE_LOWERED -> titan.toggleWeaponLowered(player);
                    case SALUTE -> titan.triggerSalute(player);
                    case FLIGHT_START -> titan.setFlightThrust(true);
                    case FLIGHT_STOP -> titan.setFlightThrust(false);
                    case RANGE_UP -> { if (titan.hasHowitzer()) titan.nudgeArtilleryTarget(player, 1); }
                    case RANGE_DOWN -> { if (titan.hasHowitzer()) titan.nudgeArtilleryTarget(player, -1); }
                    case FIRE_HOWITZER -> titan.requestHowitzerFire(player, false);
                    case CYCLE_AUTO_MODE -> titan.cycleAutoMode(player);
                    default -> {}
                }
            } else if (player != null && this.action == CYCLE_AUTO_MODE) {
                BaseTitanEntity owned = com.titancombat.util.TitanWarpHelper.findCurrentTitanOfPlayer(player.getServer(), player);
                if (owned != null && owned.level() == player.level() && owned.distanceToSqr(player) <= 64.0D * 64.0D) {
                    owned.cycleAutoMode(player);
                } else {
                    player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.titancombat.auto_no_titan"), true);
                }
            } else if (player != null && this.action == RELEASE_CARGO
                    && player.getVehicle() instanceof com.titancombat.entity.transport.BaseTransportVehicleEntity transport
                    && transport.getDriver() == player) {
                // Own key, not Shift: Shift is the vanilla dismount and would throw the driver out too.
                if (transport instanceof com.titancombat.entity.transport.TitanSkyCraneDroneEntity drone && !drone.onGround()) {
                    drone.performAirborneHotDrop(player);
                } else {
                    transport.releaseMountedTitans(player);
                }
            }
        });
        return true;
    }
}
