package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistoricreborn.client.model.LivyatanModel;
import com.prehistoricreborn.client.model.LivyatanPoser;
import com.prehistoricreborn.entity.Livyatan;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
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
 * Livyatan: its own model on the swimmer rig (MarineModel.java.tpl) with a whale's touches on top (LivyatanPoser:
 * the tail beating up and down to horizontal flukes, the head-butt, lobtailing), its colours in one of four schemes (a
 * calf wears a parent's) and a faint eye-shine in the dark. Like every swimmer it is pitched by the entity's x rotation
 * about the middle of its body when it climbs and dives.
 */
public class LivyatanRenderer extends MobRenderer<Livyatan, LivyatanModel<Livyatan>> {
    /** Height of the body's middle above the feet, in model units (the hitbox is 32 units deep). */
    private static final float PITCH_PIVOT = 16.0F / 16.0F;

    public LivyatanRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(LivyatanModel.LAYER_LOCATION)), 2.8F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Livyatan entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.7F : 2.8F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Livyatan entity) {
        return Livyatan.textureFor(entity.getVariantId());
    }

    /** The model's scale, and the body's pitch (diving / climbing / the lunge) about the middle of the body. */
    @Override
    protected void scale(Livyatan entity, PoseStack poseStack, float partialTick) {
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

    /** No vanilla "tip over" on death: the model rolls belly-up by itself, as a dead whale floats. */
    @Override
    protected float getFlipDegrees(Livyatan entity) {
        return 0.0F;
    }

    /** The generated model, plus the Livyatan's own touches (LivyatanPoser) on top of the shared animation. */
    static final class Posed extends LivyatanModel<Livyatan> {
        private final LivyatanPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new LivyatanPoser(this);
        }

        @Override
        public void setupAnim(Livyatan entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.poser.pose(a, entity.swimAnim(), pt, ageInTicks, entity.deathTime);
        }
    }

    private static final class EyeShine extends RenderLayer<Livyatan, LivyatanModel<Livyatan>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Livyatan, LivyatanModel<Livyatan>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Livyatan entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Livyatan.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
