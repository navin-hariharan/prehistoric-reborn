package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistoricreborn.client.model.DeinosuchusModel;
import com.prehistoricreborn.client.model.DeinosuchusPoser;
import com.prehistoricreborn.entity.Deinosuchus;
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
 * Deinosuchus: its own model on the shared quadruped rig, laid out as a crocodile, with DeinosuchusPoser on top (the
 * high walk and the belly crawl, the swinging spine, lying in wait with only the eyes out, the gape while basking, the
 * bellow, the jaw hold, carrying a hatchling); the hide in one of four schemes (a hatchling wears its parent's); a faint
 * eye-shine in the dark (a crocodile's eyes shine in torchlight); and the DEATH ROLL: while it rolls, the whole body
 * spins about its long axis (round the middle of its trunk), and rights itself when it stops.
 */
public class DeinosuchusRenderer extends MobRenderer<Deinosuchus, DeinosuchusModel<Deinosuchus>> {
    private static final float SHADOW = 1.4F;

    public DeinosuchusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(DeinosuchusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Deinosuchus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.15F : SHADOW;   // (a ~0.75-block hatchling: DSUCH_BABY_SCALE)
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Deinosuchus entity) {
        return Deinosuchus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Deinosuchus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** The death roll: the body spun about its long axis, round the middle of the trunk. */
    @Override
    //#if MC >= 12005
    protected void setupRotations(Deinosuchus entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale) {
        super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick, scale);
    //#else
    //$$ protected void setupRotations(Deinosuchus entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick) {
    //$$     super.setupRotations(entity, poseStack, bob, yBodyRot, partialTick);
    //#endif
        float angle = Mth.lerp(partialTick, entity.rollAngleO, entity.rollAngle);
        if (Math.abs(Mth.wrapDegrees(angle * Mth.RAD_TO_DEG)) < 0.5F && entity.rollAnim <= 0.0F) return;
        float axis = 12.0F / 16.0F * entity.modelScale();      // the trunk's middle, ~12 model units up (the SCALE attribute is already applied)
        poseStack.translate(0.0F, axis, 0.0F);
        poseStack.mulPose(Axis.ZP.rotation(angle));
        poseStack.translate(0.0F, -axis, 0.0F);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Deinosuchus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Deinosuchus' own layer (DeinosuchusPoser) on top of the shared animation. */
    static final class Posed extends DeinosuchusModel<Deinosuchus> {
        private final DeinosuchusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new DeinosuchusPoser(this);
        }

        @Override
        public void setupAnim(Deinosuchus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dying = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            this.poser.pose(a, pt, ageInTicks, dying, Mth.lerp(pt, entity.lurkAnimO, entity.lurkAnim),
                    Mth.lerp(pt, entity.baskAnimO, entity.baskAnim), Mth.lerp(pt, entity.bellowAnimO, entity.bellowAnim),
                    Mth.lerp(pt, entity.rollAnimO, entity.rollAnim), Mth.lerp(pt, entity.carryAnimO, entity.carryAnim),
                    Mth.lerp(pt, entity.crawlAnimO, entity.crawlAnim));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Deinosuchus, DeinosuchusModel<Deinosuchus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Deinosuchus, DeinosuchusModel<Deinosuchus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Deinosuchus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Deinosuchus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().draw(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
