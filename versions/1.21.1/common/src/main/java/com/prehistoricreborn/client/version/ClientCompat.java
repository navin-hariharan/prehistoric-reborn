package com.prehistoricreborn.client.version;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;

/** Client-side twin of platform.version.VersionCompat: rendering API differences between Minecraft versions. */
public final class ClientCompat {
    private ClientCompat() {}

    /** Model#renderToBuffer with an ARGB colour (1.21: one int; before: four floats). */
    public static void renderModel(Model model, PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        //#if MC >= 12100
        model.renderToBuffer(poseStack, buffer, light, overlay, color);
        //#else
        //$$ model.renderToBuffer(poseStack, buffer, light, overlay, (color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F,
        //$$         (color & 0xFF) / 255.0F, (color >>> 24) / 255.0F);
        //#endif
    }

    /** One vertex of an entity-format quad (1.21: addVertex / setColor...; before: vertex / color ... endVertex). */
    public static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, int argb, float u, float v,
                              int overlay, int light, float nx, float ny, float nz) {
        //#if MC >= 12100
        out.addVertex(pose, x, y, z).setColor(argb).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, nx, ny, nz);
        //#else
        //$$ out.vertex(pose.pose(), x, y, z).color(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, argb >>> 24).uv(u, v)
        //$$         .overlayCoords(overlay).uv2(light).normal(pose.normal(), nx, ny, nz).endVertex();
        //#endif
    }

    /** LivingEntityRenderer#getOverlayCoords for a live entity (from 1.21.2 vanilla's takes the render state). */
    public static int overlayCoords(net.minecraft.world.entity.LivingEntity entity, float whiteOverlay) {
        return net.minecraft.client.renderer.texture.OverlayTexture.pack(net.minecraft.client.renderer.texture.OverlayTexture.u(whiteOverlay),
                net.minecraft.client.renderer.texture.OverlayTexture.v(entity.hurtTime > 0 || entity.deathTime > 0));
    }
}
