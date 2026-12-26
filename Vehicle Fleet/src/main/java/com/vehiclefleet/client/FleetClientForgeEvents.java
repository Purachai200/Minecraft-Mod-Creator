package com.vehiclefleet.client;

import com.vehiclefleet.VehicleFleetMod;
import com.vehiclefleet.entity.FleetVehicleEntity;
import com.vehiclefleet.net.FleetNet;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Method;

/** Sends held-key input while riding, one-shot actions, pulls back 3rd-person camera, and runs aboard physics. */
@Mod.EventBusSubscriber(modid = VehicleFleetMod.MODID, value = Dist.CLIENT)
public final class FleetClientForgeEvents {
    private static byte lastFlags;
    private static Method cameraMove;
    private static Method cameraMaxZoom;
    private static boolean reflectionFailed = false;

    private FleetClientForgeEvents() {}

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) return;
        byte flags = 0;
        if (p.getVehicle() instanceof FleetVehicleEntity v && mc.screen == null) {
            if (FleetKeys.CLIMB.isDown() || mc.options.keyJump.isDown()) flags |= 1;
            if (FleetKeys.DESCEND.isDown() || mc.options.keyShift.isDown()) flags |= 2;
            v.setInput(p, flags);
        }
        if (flags != lastFlags) {
            lastFlags = flags;
            FleetNet.CHANNEL.sendToServer(new FleetNet.Input(flags));
        }
        while (FleetKeys.SEAT.consumeClick()) FleetNet.CHANNEL.sendToServer(new FleetNet.Action(FleetNet.ACT_SEAT));
        while (FleetKeys.OPEN.consumeClick()) FleetNet.CHANNEL.sendToServer(new FleetNet.Action(FleetNet.ACT_OPEN));
        while (FleetKeys.LIGHTS.consumeClick()) FleetNet.CHANNEL.sendToServer(new FleetNet.Action(FleetNet.ACT_LIGHTS));
        while (FleetKeys.RELEASE.consumeClick()) FleetNet.CHANNEL.sendToServer(new FleetNet.Action(FleetNet.ACT_RELEASE));
        while (FleetKeys.HORN.consumeClick()) FleetNet.CHANNEL.sendToServer(new FleetNet.Action(FleetNet.ACT_HORN));
        if (!mc.isPaused()) AboardHandler.tick(mc, p);
    }

    /** Right click with a block places it in the vehicle's own grid; left click on such a block removes it. */
    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered e) {
        if (!e.isUseItem() && !e.isAttack()) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || p.isPassenger() || mc.screen != null) return;
        boolean place = e.isUseItem();
        if (place && !(p.getItemInHand(e.getHand()).getItem() instanceof BlockItem bi && !(bi.getBlock() instanceof EntityBlock))) return;

        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1.0F);
        FleetVehicleEntity best = null;
        FleetVehicleEntity.Pick pick = null;
        for (Entity en : mc.level.entitiesForRendering()) {
            if (!(en instanceof FleetVehicleEntity v) || !v.nearHull(eye, 8.0D)) continue;
            FleetVehicleEntity.Pick pk = v.pick(eye, look, 5.5D);
            if (pk != null && (pick == null || pk.dist() < pick.dist())) { best = v; pick = pk; }
        }
        if (pick == null || (!place && !pick.block())) return;
        if (mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK && mc.hitResult.getLocation().distanceTo(eye) < pick.dist() - 0.1D) return;

        if (place) FleetNet.CHANNEL.sendToServer(new FleetNet.ShipBlock(best.getId(), pick.px(), pick.py(), pick.pz(), true));
        else FleetNet.CHANNEL.sendToServer(new FleetNet.ShipBlock(best.getId(), pick.x(), pick.y(), pick.z(), false));
        e.setSwingHand(true);
        e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !(player.getVehicle() instanceof FleetVehicleEntity vehicle)) return;

        if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
            pullBack(event.getCamera(), Math.max(4.0D, vehicle.spec.half_width / 8.0D + 2.5D));
        }
    }

    private static void pullBack(Camera camera, double distance) {
        if (reflectionFailed) return;
        try {
            if (cameraMove == null) {
                cameraMove = ObfuscationReflectionHelper.findMethod(Camera.class, "m_90568_", double.class, double.class, double.class);
                cameraMaxZoom = ObfuscationReflectionHelper.findMethod(Camera.class, "m_90566_", double.class);
            }
            double extra = (double) cameraMaxZoom.invoke(camera, distance);
            cameraMove.invoke(camera, -extra, 0.0D, 0.0D);
        } catch (Exception e) {
            reflectionFailed = true;
        }
    }
}
