package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.ElaphrosaurusModel;
import com.prehistoricreborn.client.model.BipedFeedPoser;
import net.minecraft.util.Mth;
import net.minecraft.client.model.geom.ModelPart;
import com.prehistoricreborn.entity.Elaphrosaurus;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Elaphrosaurus: its own model on the Gallimimus' rig (the long, low body, the long neck, the tiny vestigial arms, the
 * short beak), the hide in one of four colour schemes (a chick wears its parent's) - the Plumed skin with its fuzzy coat
 * (the model's feather tufts), the others scaly - the feeding layer (BipedFeedPoser) and a faint eye-shine in the dark.
 */
public class ElaphrosaurusRenderer extends MobRenderer<Elaphrosaurus, ElaphrosaurusModel<Elaphrosaurus>> {
    private static final float SHADOW = 0.6F;

    public ElaphrosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(ElaphrosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Elaphrosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(Elaphrosaurus.featheredSkin(entity.getVariantId()));
        this.shadowRadius = entity.isBaby() ? 0.2F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Elaphrosaurus entity) {
        return Elaphrosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Elaphrosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Elaphrosaurus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Elaphrosaurus, ElaphrosaurusModel<Elaphrosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Elaphrosaurus, ElaphrosaurusModel<Elaphrosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Elaphrosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Elaphrosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** The generated model, plus the feeding layer on top (BipedFeedPoser: the mouth on the plant it is eating, at any height). */
    static final class Posed extends ElaphrosaurusModel<Elaphrosaurus> {
        /** Its mouth in the head's frame (geometry_elaphrosaurus.py: the short beak), a gulper like the Gallimimus. */
        private static final BipedFeedPoser.Spec ELAPHRO_MOUTH = new BipedFeedPoser.Spec(-0.75F, -18.5F, 2.0F, -18.5F, false, 0.0F);
        private final BipedFeedPoser feeding;

        Posed(ModelPart root) {
            super(root);
            this.feeding = new BipedFeedPoser(ELAPHRO_MOUTH, this.root(), this.hips, this.body, this.neck1, this.neck2, this.neck3,
                    this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
        }

        @Override
        public void setupAnim(Elaphrosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.feeding.pose(entity, entity.getAnimState(), Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F), ageInTicks, entity.deathTime > 0);
        }
    }
}
