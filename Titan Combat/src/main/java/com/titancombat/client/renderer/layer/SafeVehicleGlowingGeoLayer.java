package com.titancombat.client.renderer.layer;

import com.titancombat.entity.transport.BaseTransportVehicleEntity;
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
 * Safely renders emissive glowmasks (<texture>_glowmask.png) using RenderType.eyes at full brightness (15728880).
 * Unlike GeckoLib's built-in AutoGlowingGeoLayer:
 * 1. Checks if the glowmask file actually exists in ResourceManager before attempting to render.
 *    If no glowmask exists, it skips cleanly with ZERO black rendering artifacts.
 * 2. Safely resolves dynamic procedural textures (such as CamoTextures) back to the base vehicle glowmask,
 *    preventing NoSuchElementException crashes on the render thread when cycling camouflage.
 */
public class SafeVehicleGlowingGeoLayer<T extends BaseTransportVehicleEntity> extends GeoRenderLayer<T> {

    private static final Map<ResourceLocation, Optional<ResourceLocation>> GLOWMASK_CACHE = new ConcurrentHashMap<>();

    public SafeVehicleGlowingGeoLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    private Optional<ResourceLocation> resolveGlowmask(T animatable) {
        ResourceLocation currentTex = this.getTextureResource(animatable);
        return GLOWMASK_CACHE.computeIfAbsent(currentTex, tex -> {
            String path = tex.getPath();
            // Handle dynamic camo texture paths: "camo/textures_entity_transport_<vehicle>_<camo>"
            if (path.startsWith("camo/")) {
                int lastUnderscore = path.lastIndexOf('_');
                if (lastUnderscore > 5) {
                    String basePart = path.substring(5, lastUnderscore).replace('_', '/');
                    ResourceLocation candidate = new ResourceLocation(tex.getNamespace(), basePart + "_glowmask.png");
                    try {
                        if (Minecraft.getInstance().getResourceManager().getResource(candidate).isPresent()) {
                            return Optional.of(candidate);
                        }
                    } catch (Exception ignored) {}
                }
                return Optional.empty();
            }

            // Normal texture: e.g. "textures/entity/transport/foo.png"
            String glowPath = path.endsWith(".png") ? path.substring(0, path.length() - 4) + "_glowmask.png" : path + "_glowmask.png";
            ResourceLocation candidate = new ResourceLocation(tex.getNamespace(), glowPath);
            try {
                if (Minecraft.getInstance().getResourceManager().getResource(candidate).isPresent()) {
                    return Optional.of(candidate);
                }
            } catch (Exception ignored) {}

            return Optional.empty();
        });
    }

    @Override
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel, RenderType renderType,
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
