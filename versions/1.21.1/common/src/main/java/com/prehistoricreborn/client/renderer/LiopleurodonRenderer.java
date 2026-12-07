package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistoricreborn.client.model.LiopleurodonModel;
import com.prehistoricreborn.entity.Liopleurodon;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Liopleurodon: its own model on the swimmer rig (MarineModel.java.tpl), its hide in one of five colour schemes (a young
 * one wears a parent's), a faint eye-shine in the dark, and the size the config asks for (modelScale: the real animal or
 * the Walking with Dinosaurs giant). A swimmer climbs and dives: the whole model is pitched by
 * the entity's x rotation about the middle of its body (the rig itself has no pitch) - every swimmer's renderer does
 * the same in {@link #scale}.
 */
public class LiopleurodonRenderer extends MobRenderer<Liopleurodon, LiopleurodonModel<Liopleurodon>> {
    /** Height of the body's middle above the feet, in model units (the hitbox is 24 units deep). */
    private static final float PITCH_PIVOT = 12.0F / 16.0F;   // (in model units: scaled with the model)

    public LiopleurodonRenderer(EntityRendererProvider.Context context) {
        super(context, new LiopleurodonModel<>(context.bakeLayer(LiopleurodonModel.LAYER_LOCATION)), 1.2F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Liopleurodon entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.shadowRadius = (entity.isBaby() ? 0.35F : 1.2F) * entity.giantFactor();
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Liopleurodon entity) {
        return Liopleurodon.textureFor(entity.getVariantId());
    }

    /** The model's scale, and the body's pitch (diving / climbing / the breach) about the middle of the body. */
    @Override
    protected void scale(Liopleurodon entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
        float pitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        // dying, the body levels out as it rolls over (no snap to level on the first tick of death)
        if (entity.deathTime > 0) pitch *= Math.max(0.0F, 1.0F - (entity.deathTime + partialTick) / 20.0F);
        if (Math.abs(pitch) > 0.01F) {
            poseStack.translate(0.0F, -PITCH_PIVOT, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
            poseStack.translate(0.0F, PITCH_PIVOT, 0.0F);
        }
    }

    /** No vanilla "tip over" on death: the model rolls belly-up by itself. */
    @Override
    protected float getFlipDegrees(Liopleurodon entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Liopleurodon, LiopleurodonModel<Liopleurodon>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Liopleurodon, LiopleurodonModel<Liopleurodon>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Liopleurodon entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Liopleurodon.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
