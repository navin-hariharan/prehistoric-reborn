package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.OthnieliaModel;
import com.prehistoricreborn.client.model.BipedFeedPoser;
import net.minecraft.util.Mth;
import com.prehistoricreborn.entity.Othnielia;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Othnielia: its own model on the shared rig (built lighter than the Hypsilophodon: a small head, a long thin tail), the
 * hide in one of four colour schemes (a hatchling wears its parent's), a faint eye-shine in the dark; the feeding layer
 * and its own poses (OthnieliaPoser: the sentinel standing tall, the dash, the tail as a balancing pole) on top.
 */
public class OthnieliaRenderer extends MobRenderer<Othnielia, OthnieliaModel<Othnielia>> {
    private static final float SHADOW = 0.32F;

    public OthnieliaRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(OthnieliaModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Othnielia entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.shadowRadius = entity.isBaby() ? 0.11F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Othnielia entity) {
        return Othnielia.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Othnielia entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Othnielia entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Othnielia, OthnieliaModel<Othnielia>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Othnielia, OthnieliaModel<Othnielia>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Othnielia entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Othnielia.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** The generated model, plus the feeding layer on top (BipedFeedPoser: the mouth on the plant it is eating, at any height). */
    static final class Posed extends OthnieliaModel<Othnielia> {
        private final BipedFeedPoser feeding;
        private final com.prehistoricreborn.client.model.OthnieliaPoser poser = new com.prehistoricreborn.client.model.OthnieliaPoser(this);

        Posed(ModelPart root) {
            super(root);
            this.feeding = new BipedFeedPoser(com.prehistoricreborn.client.model.OthnieliaPoser.FEED_SPEC, this.root(), this.hips, this.body, this.neck1, this.neck2, this.neck3,
                    this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
        }

        @Override
        public void setupAnim(Othnielia entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.feeding.pose(entity, entity.getAnimState(), pt, ageInTicks, entity.deathTime > 0);
            com.prehistoricreborn.entity.anim.IndominusAnimState a = entity.getAnimState();
            if (a == null || entity.deathTime > 0) return;
            this.poser.pose(a.run.get(pt), a.turn.get(pt), a.alert.get(pt), a.stateWeight(com.prehistoricreborn.entity.IndominusState.FEED, pt));
        }
    }
}
