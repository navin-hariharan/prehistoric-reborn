package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.MajungasaurusModel;
import com.prehistoricreborn.client.model.MajungasaurusPoser;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Majungasaurus;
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
 * Majungasaurus: its own model on the shared rig (the short, broad skull with its rough nasals and the rounded horn on
 * its forehead, the thick neck, the barrel body on short, stocky legs, the vestigial arms, the scute row) with
 * MajungasaurusPoser on top (the horn display, the bite-and-hold worry, the waggling arms); the hide in one of four
 * colour schemes (a hatchling wears its parent's) and a faint eye-shine in the dark. No camouflage, no feathers.
 */
public class MajungasaurusRenderer extends MobRenderer<Majungasaurus, MajungasaurusModel<Majungasaurus>> {
    private static final float SHADOW = 1.3F;

    public MajungasaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(MajungasaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Majungasaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.45F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Majungasaurus entity) {
        return Majungasaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Majungasaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Majungasaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Majungasaurus' own layer (MajungasaurusPoser) on top of the shared animation. */
    static final class Posed extends MajungasaurusModel<Majungasaurus> {
        private final MajungasaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new MajungasaurusPoser(this);
        }

        @Override
        public void setupAnim(Majungasaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float roused = Math.max(a.alert.get(pt), a.charge.get(pt));
            if (entity.getTarget() != null) roused = Math.max(roused, 0.6F);
            this.poser.pose(a.frillFlare.get(pt), a.hold.get(pt), roused, a.stateWeight(IndominusState.SLEEP, pt), ageInTicks);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Majungasaurus, MajungasaurusModel<Majungasaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Majungasaurus, MajungasaurusModel<Majungasaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Majungasaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Majungasaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
