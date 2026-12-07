package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistoricreborn.client.model.PlesiosaurusModel;
import com.prehistoricreborn.client.model.PlesiosaurusPoser;
import com.prehistoricreborn.entity.Plesiosaurus;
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
 * Plesiosaurus: its own model on the swimmer rig (MarineModel.java.tpl) with PlesiosaurusPoser on top (the four-flipper
 * underwater flight, the long neck's turn and sway spread down its four segments, the Loch Ness pose), its colours in one of
 * four schemes (a hatchling wears a parent's), the riding saddle when it is saddled, and a faint eye-shine in the dark.
 * Like every swimmer it is pitched by the entity's x rotation about the middle of its body when it climbs and dives.
 */
public class PlesiosaurusRenderer extends MobRenderer<Plesiosaurus, PlesiosaurusModel<Plesiosaurus>> {
    /** Height of the body's middle above the feet, in model units . */
    private static final float PITCH_PIVOT = 13.0F / 16.0F;

    public PlesiosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(PlesiosaurusModel.LAYER_LOCATION)), 0.9F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Plesiosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.3F : 0.9F;
        this.model.saddle.visible = entity.seaTaming().isSaddled() && !entity.isBaby();   // (tamed and saddled: SeaTaming)
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Plesiosaurus entity) {
        return Plesiosaurus.textureFor(entity.getVariantId());
    }

    /** The model's scale, and the body's pitch (diving / climbing / the lunge) about the middle of the body. */
    @Override
    protected void scale(Plesiosaurus entity, PoseStack poseStack, float partialTick) {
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

    /** No vanilla "tip over" on death: the model rolls belly-up by itself, as a dead animal floats. */
    @Override
    protected float getFlipDegrees(Plesiosaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Plesiosaurus's own touches (PlesiosaurusPoser) on top of the shared animation. */
    static final class Posed extends PlesiosaurusModel<Plesiosaurus> {
        private final PlesiosaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new PlesiosaurusPoser(this);
        }

        @Override
        public void setupAnim(Plesiosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.poser.pose(a, entity.swimAnim(), pt, ageInTicks, entity.deathTime, Mth.lerp(pt, entity.periscopeAnimO, entity.periscopeAnim));
        }
    }

    private static final class EyeShine extends RenderLayer<Plesiosaurus, PlesiosaurusModel<Plesiosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Plesiosaurus, PlesiosaurusModel<Plesiosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Plesiosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Plesiosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
