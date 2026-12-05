package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.EdmontosaurusModel;
import com.prehistoricreborn.entity.Edmontosaurus;
import com.prehistoricreborn.entity.IndominusAction;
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
 * Edmontosaurus: its own model on the shared hadrosaur rig (the long, low, crestless head with the broad duck bill; on
 * four legs to graze, on two to run and call), the hide in one of four colour schemes (a calf wears its parent's), and
 * on top of the generated model ({@link Posed}):
 * <ul>
 *   <li>the fleshy COMB (the part crest1) is shown on grown males only (E. regalis' "rooster comb");</li>
 *   <li>the CIRCUMNARIAL SACS (the parts nostrilL / nostrilR) swell as it calls - the bellow (ROAR), the contact call
 *       (RUMBLE) and the display - and sink back after;</li>
 * </ul>
 * and the layers: the COMB FLUSH (&lt;variant&gt;_display.png - transparent everywhere but the comb - drawn over the
 * hide while a male's comb is flushed, eased in and out through the shared animation state's frillFlare), the HEALED
 * TAIL-BITE SCARS (scars.png, once it has survived a bite there) and a faint eye-shine.
 */
public class EdmontosaurusRenderer extends MobRenderer<Edmontosaurus, EdmontosaurusModel<Edmontosaurus>> {
    private static final float SHADOW = 1.6F;

    public EdmontosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(EdmontosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new CombFlush(this));
        this.addLayer(new Scars(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Edmontosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.55F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Edmontosaurus entity) {
        return Edmontosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Edmontosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Edmontosaurus entity) {
        return 0.0F;
    }

    /** The generated model plus the comb (males only) and the swelling nasal sacs. */
    static final class Posed extends EdmontosaurusModel<Edmontosaurus> {
        Posed(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(Edmontosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.crest1.visible = entity.hasComb();
            IndominusAnimState a = entity.getAnimState();
            if (a == null || entity.deathTime > 0) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float swell = Math.max(sac(a.action(IndominusAction.ROAR, pt), 1.0F),
                    Math.max(sac(a.action(IndominusAction.RUMBLE, pt), 0.6F), sac(a.action(IndominusAction.FRILL_DISPLAY, pt), 0.8F)));
            if (swell <= 0.0F) return;
            swell *= 1.0F + 0.04F * Mth.sin(ageInTicks * 1.7F);           // it trembles with the call
            for (ModelPart p : new ModelPart[] {this.nostrilL, this.nostrilR}) {
                p.xScale *= 1.0F + 1.6F * swell;
                p.yScale *= 1.0F + 0.55F * swell;
                p.zScale *= 1.0F + 0.15F * swell;
            }
        }

        /** The sac fills over the first quarter of the call, stays full, empties at the end (0 when not playing). */
        private static float sac(float t, float amount) {
            if (t < 0.0F) return 0.0F;
            float in = IndominusAnimState.sstep(0.05F, 0.3F, t);
            float out = 1.0F - IndominusAnimState.sstep(0.75F, 1.0F, t);
            return amount * in * out;
        }
    }

    /** The comb's breeding / stand-off colours: the display texture drawn translucent over the hide. */
    private static final class CombFlush extends RenderLayer<Edmontosaurus, EdmontosaurusModel<Edmontosaurus>> {
        CombFlush(RenderLayerParent<Edmontosaurus, EdmontosaurusModel<Edmontosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Edmontosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible() || !entity.hasComb()) return;
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float flush = IndominusAnimState.smooth(a.frillFlare.get(partialTick));
            if (flush <= 0.02F) return;
            flush *= 0.88F + 0.12F * Mth.sin(ageInTicks * 0.15F);           // the blood pulsing in it
            int alpha = Mth.clamp((int) (flush * 230.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Edmontosaurus.displayFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** The healed bite scars on its tail - fainter with one bite survived, plain with several. */
    private static final class Scars extends RenderLayer<Edmontosaurus, EdmontosaurusModel<Edmontosaurus>> {
        Scars(RenderLayerParent<Edmontosaurus, EdmontosaurusModel<Edmontosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Edmontosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            int scars = entity.getTailScars();
            if (entity.isInvisible() || scars <= 0 || entity.isBaby()) return;
            int alpha = Mth.clamp(150 + 45 * scars, 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Edmontosaurus.SCARS_TEXTURE));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Edmontosaurus, EdmontosaurusModel<Edmontosaurus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Edmontosaurus, EdmontosaurusModel<Edmontosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Edmontosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Edmontosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
