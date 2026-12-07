package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.TropeognathusModel;
import com.prehistoricreborn.client.model.TropeognathusPoser;
import com.prehistoricreborn.entity.Tropeognathus;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/**
 * Tropeognathus: its own model on the shared pterosaur rig (the toothed snout with its two keel crests, the long narrow
 * wings it walks on) with its own touches on top (TropeognathusPoser: skim-fishing, the lek display, the crest slap, the
 * snatch), one of four colour schemes (a hatchling wears its parent's), the keels by sex (a female's are low), the
 * breeding colour (the keels flushing red: the flush layer) and a faint eye-shine in the dark.
 */
public class TropeognathusRenderer extends MobRenderer<Tropeognathus, TropeognathusRenderer.Model> {

    /** The generated model, plus the poser and what depends on the animal itself: the keels' size. */
    public static final class Model extends TropeognathusModel<Tropeognathus> {
        private final TropeognathusPoser poser;

        public Model(ModelPart root) {
            super(root);
            this.poser = new TropeognathusPoser(this);
        }

        @Override
        public void setupAnim(Tropeognathus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.saddle.visible = entity.taming().isSaddled() && !entity.isBaby();   // (tamed and saddled: FlierTaming)
            IndominusAnimState a = entity.getAnimState();
            if (a != null) {
                float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
                this.poser.pose(a, pt, Mth.lerp(pt, entity.displayAnimO, entity.displayAnim), Mth.lerp(pt, entity.slapAnimO, entity.slapAnim),
                        (entity.getId() & 1) == 0 ? 1.0F : -1.0F, Mth.lerp(pt, entity.skimAnimO, entity.skimAnim), ageInTicks, entity.snatch().pose());
            }
            // the keels: tall on a male, low on a female, a bump on a hatchling
            float size = entity.isBaby() ? 0.35F : entity.crestScale();
            this.crestBone.yScale = size;
            this.crestBone.zScale = entity.isBaby() ? 0.7F : 0.8F + 0.2F * size;
            this.jawKeel.yScale = entity.isBaby() ? 0.4F : 0.6F + 0.4F * size;
        }
    }

    public TropeognathusRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(TropeognathusModel.LAYER_LOCATION)), 0.8F);
        this.addLayer(new KeelFlush(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Tropeognathus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.25F : entity.isFlying() ? 1.3F : 0.8F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Tropeognathus entity) {
        return Tropeognathus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Tropeognathus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Tropeognathus entity) {
        return 0.0F;
    }

    /** The breeding colour: the keels' flush texture drawn translucent over the hide, rising and fading slowly; a pulse
     *  of blood through it while he displays or duels. */
    private static final class KeelFlush extends RenderLayer<Tropeognathus, Model> {
        KeelFlush(RenderLayerParent<Tropeognathus, Model> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Tropeognathus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible() || entity.isBaby()) return;
            float flush = IndominusAnimState.smooth(Mth.lerp(partialTick, entity.flushAnimO, entity.flushAnim));
            float display = Mth.lerp(partialTick, entity.displayAnimO, entity.displayAnim);
            flush = Math.min(1.0F, flush * (0.85F + 0.15F * display));
            if (flush <= 0.02F) return;
            flush *= 0.9F + 0.1F * Mth.sin(ageInTicks * (0.1F + 0.15F * display));     // the pulse
            int alpha = Mth.clamp((int) (flush * 235.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Tropeognathus.flushFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Tropeognathus, Model> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Tropeognathus, Model> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Tropeognathus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Tropeognathus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
