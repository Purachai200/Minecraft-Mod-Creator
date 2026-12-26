package com.vehiclefleet.client;

import com.vehiclefleet.entity.FleetVehicleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Draws the model, then the lamp panels again from <texture>_glowmask.png at full brightness so lamps glow in the dark. */
public class FleetRenderer extends GeoEntityRenderer<FleetVehicleEntity> {
    public FleetRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new FleetModel());
        addRenderLayer(new SafeFleetGlowingLayer(this));
        this.shadowRadius = 0.0F;
    }

    @Override
    public RenderType getRenderType(FleetVehicleEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }

    /** Model first, then the blocks players built on the vehicle, turned with the hull. */
    @Override
    public void render(FleetVehicleEntity entity, float entityYaw, float partialTick, PoseStack pose, MultiBufferSource buffer, int light) {
        super.render(entity, entityYaw, partialTick, pose, buffer, light);
        Map<Long, BlockState> blocks = entity.shipBlocks();
        if (blocks.isEmpty()) return;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot())));
        for (Map.Entry<Long, BlockState> e : blocks.entrySet()) {
            BlockPos bp = BlockPos.of(e.getKey());
            pose.pushPose();
            pose.translate(bp.getX(), bp.getY(), bp.getZ());
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(e.getValue(), pose, buffer, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        pose.popPose();
    }
}
