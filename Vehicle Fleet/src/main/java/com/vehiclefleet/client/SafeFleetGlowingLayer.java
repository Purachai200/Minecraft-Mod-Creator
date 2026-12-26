package com.vehiclefleet.client;

import com.vehiclefleet.entity.FleetVehicleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Safely renders emissive lamp/panel glowmasks (<texture>_glowmask.png) using RenderType.eyes at full brightness (15728880).
 * Checks if the glowmask file actually exists in ResourceManager before attempting to render.
 * If no glowmask exists for a texture/variant, skips cleanly to avoid black rendering artifacts.
 */
public class SafeFleetGlowingLayer extends GeoRenderLayer<FleetVehicleEntity> {

    private static final Map<ResourceLocation, Optional<ResourceLocation>> GLOWMASK_CACHE = new ConcurrentHashMap<>();

    public SafeFleetGlowingLayer(GeoRenderer<FleetVehicleEntity> renderer) {
        super(renderer);
    }

    private Optional<ResourceLocation> resolveGlowmask(FleetVehicleEntity animatable) {
        ResourceLocation currentTex = this.getTextureResource(animatable);
        return GLOWMASK_CACHE.computeIfAbsent(currentTex, tex -> {
            String path = tex.getPath();
            // Try variant-specific glowmask first: e.g. "textures/entity/opv_cutter_thai_glowmask.png"
            String glowPath = path.endsWith(".png") ? path.substring(0, path.length() - 4) + "_glowmask.png" : path + "_glowmask.png";
            ResourceLocation candidate = new ResourceLocation(tex.getNamespace(), glowPath);
            try {
                if (Minecraft.getInstance().getResourceManager().getResource(candidate).isPresent()) {
                    return Optional.of(candidate);
                }
            } catch (Exception ignored) {}

            // Try base vehicle glowmask: e.g. "textures/entity/opv_cutter_glowmask.png"
            if (animatable.spec != null && animatable.spec.id != null) {
                ResourceLocation baseCandidate = new ResourceLocation(tex.getNamespace(), "textures/entity/" + animatable.spec.id + "_glowmask.png");
                try {
                    if (Minecraft.getInstance().getResourceManager().getResource(baseCandidate).isPresent()) {
                        return Optional.of(baseCandidate);
                    }
                } catch (Exception ignored) {}
            }

            return Optional.empty();
        });
    }

    @Override
    public void render(PoseStack poseStack, FleetVehicleEntity animatable, BakedGeoModel bakedModel, RenderType renderType,
                       MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick,
                       int packedLight, int packedOverlay) {
        Optional<ResourceLocation> glowmaskOpt = resolveGlowmask(animatable);
        if (glowmaskOpt.isEmpty()) {
            return;
        }

        ResourceLocation glowmask = glowmaskOpt.get();
        RenderType glowRenderType = RenderType.eyes(glowmask);
        VertexConsumer glowBuffer = bufferSource.getBuffer(glowRenderType);
        this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable,
                glowRenderType, glowBuffer, partialTick, 15728880, OverlayTexture.NO_OVERLAY,
                1.0F, 1.0F, 1.0F, 1.0F);
    }
}
