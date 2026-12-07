package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.StenonychosaurusModel;
import com.prehistoricreborn.client.model.StenonychosaurusPoser;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Stenonychosaurus;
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
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/**
 * Stenonychosaurus: its own model on the Troodon's rig (the higher-domed braincase, the huge forward-facing eyes, the
 * long legs, the folding feathered arms, the tail fan) with StenonychosaurusPoser on top (the Troodon's layer: the folded
 * wings, the sprint, the night stalk, the mantling threat); the coat in one of four colour schemes - or, named
 * "Dinosauroid", Russell and Seguin's smooth green skin without the feather coat; and the eye-shine, faint by day and
 * bright in the dark.
 */
public class StenonychosaurusRenderer extends MobRenderer<Stenonychosaurus, StenonychosaurusModel<Stenonychosaurus>> {
    private static final float SHADOW = 0.38F;

    public StenonychosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(StenonychosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Stenonychosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(Stenonychosaurus.featheredSkin(entity.skin()));
        this.shadowRadius = entity.isBaby() ? 0.13F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Stenonychosaurus entity) {
        return Stenonychosaurus.textureFor(entity.skin());
    }

    @Override
    protected void scale(Stenonychosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    @Override
    protected float getFlipDegrees(Stenonychosaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Stenonychosaurus's own layer (StenonychosaurusPoser) on top of the shared animation. */
    static final class Posed extends StenonychosaurusModel<Stenonychosaurus> {
        private final StenonychosaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new StenonychosaurusPoser(this);
        }

        @Override
        public void setupAnim(Stenonychosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float threat = Math.max(a.stateWeight(IndominusState.THREAT, pt), a.frillFlare.get(pt));
            this.poser.pose(a.run.get(pt), a.turn.get(pt), threat, a.stalk.get(pt), ageInTicks);
        }
    }

    /** Emissive layer: the eye-shine, from a faint gleam in daylight to a bright glow in the dark. */
    private static final class EyeShine extends RenderLayer<Stenonychosaurus, StenonychosaurusModel<Stenonychosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Stenonychosaurus, StenonychosaurusModel<Stenonychosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Stenonychosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            float k = 0.25F + 0.75F * entity.darkness();
            int v = Mth.clamp((int) (k * 255.0F), 0, 255);
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Stenonychosaurus.glowFor(entity.skin())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.color(255, v, v, v));
            this.getParentModel().setGlowPass(false);
        }
    }
}
