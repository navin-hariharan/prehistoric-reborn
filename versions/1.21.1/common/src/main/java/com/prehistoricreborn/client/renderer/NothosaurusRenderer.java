package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.NothosaurusModel;
import com.prehistoricreborn.client.model.NothosaurusPoser;
import com.prehistoricreborn.entity.Nothosaurus;
import com.prehistoricreborn.entity.IndominusRex;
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
 * Nothosaurus: its own model on the shared quadruped rig, laid out on the Nothosaurus' crocodile frame, with
 * NothosaurusPoser on top (the sprawling walk and the seal's galumph, hauled out basking, floating at the surface with the
 * neck up, the bark, a fish carried in its jaws); its colours in one of four schemes - a youngster wears the dark,
 * banded juvenile coat - and a faint eye-shine in the dark.
 */
public class NothosaurusRenderer extends MobRenderer<Nothosaurus, NothosaurusModel<Nothosaurus>> {
    private static final float SHADOW = 0.45F;

    public NothosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(NothosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Nothosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.15F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Nothosaurus entity) {
        return Nothosaurus.textureFor(entity.coatId());
    }

    @Override
    protected void scale(Nothosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Nothosaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Nothosaurus' own layer (NothosaurusPoser) on top of the shared animation. */
    static final class Posed extends NothosaurusModel<Nothosaurus> {
        private final NothosaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new NothosaurusPoser(this);
        }

        @Override
        public void setupAnim(Nothosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dying = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            this.poser.pose(a, pt, ageInTicks, dying, Mth.lerp(pt, entity.floatAnimO, entity.floatAnim),
                    Mth.lerp(pt, entity.baskAnimO, entity.baskAnim), Mth.lerp(pt, entity.barkAnimO, entity.barkAnim),
                    Mth.lerp(pt, entity.carryAnimO, entity.carryAnim), Mth.lerp(pt, entity.crawlAnimO, entity.crawlAnim));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Nothosaurus, NothosaurusModel<Nothosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Nothosaurus, NothosaurusModel<Nothosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Nothosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Nothosaurus.glowFor(entity.coatId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
