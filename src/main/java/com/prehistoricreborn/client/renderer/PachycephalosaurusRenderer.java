package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.PachycephalosaurusModel;
import com.prehistoricreborn.client.model.PachycephalosaurusPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.client.model.BipedFeedPoser;
import net.minecraft.util.Mth;
import net.minecraft.client.model.geom.ModelPart;
import com.prehistoricreborn.entity.Pachycephalosaurus;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Pachycephalosaurus: its own model on the shared biped rig (the bony dome and its ring of knobs) with its own poses on
 * top (PachycephalosaurusPoser: listening, the ramming stance, pawing, the impact, the head shake, smashing through,
 * nudging a door open - with the feet kept planted), the hide in one of four colour schemes (a calf wears its parent's),
 * and a faint eye-shine in the dark.
 */
public class PachycephalosaurusRenderer extends MobRenderer<Pachycephalosaurus, PachycephalosaurusModel<Pachycephalosaurus>> {
    private static final float SHADOW = 0.7F;

    public PachycephalosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(PachycephalosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Pachycephalosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.shadowRadius = entity.isBaby() ? 0.25F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Pachycephalosaurus entity) {
        return Pachycephalosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Pachycephalosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Pachycephalosaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the feeding layer (BipedFeedPoser) and the Pachycephalosaurus' own ram poses (PachycephalosaurusPoser) on top. */
    static final class Posed extends PachycephalosaurusModel<Pachycephalosaurus> {
        private final PachycephalosaurusPoser poser;
        private final BipedFeedPoser feeding;

        Posed(ModelPart root) {
            super(root);
            this.feeding = new BipedFeedPoser(BipedFeedPoser.PACHYCEPHALOSAURUS, this.root(), this.hips, this.body, this.neck1, this.neck2, this.neck3,
                    this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
            this.poser = new PachycephalosaurusPoser(this);
        }

        @Override
        public void setupAnim(Pachycephalosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                              float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            // the feeding layer first (mouth on the plant, at any height), then the ram poses on top
            this.feeding.pose(entity, entity.getAnimState(), Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F), ageInTicks, entity.deathTime > 0);
            if (entity.getAnimState() == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            this.poser.pose(entity.ramAnim, pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Pachycephalosaurus, PachycephalosaurusModel<Pachycephalosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Pachycephalosaurus, PachycephalosaurusModel<Pachycephalosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Pachycephalosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Pachycephalosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
