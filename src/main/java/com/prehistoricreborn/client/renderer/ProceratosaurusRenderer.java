package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.ProceratosaurusModel;
import com.prehistoricreborn.client.model.ProceratosaurusPoser;
import com.prehistoricreborn.entity.Proceratosaurus;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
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
 * Proceratosaurus: its own model on the shared rig (the Herrerasaurus' lean frame at half its size, with the long, low
 * skull, the nasal crest over the big nostrils, the D-shaped front teeth and a coat of filament fuzz down the neck,
 * back and tail that bristles in its displays) with ProceratosaurusPoser on top (the head-bob); the hide in one of four
 * colour schemes (a hatchling wears its parent's);
 * <ul>
 *   <li>the CREST FLUSH: while it displays (the crest display, the threat display) the model is drawn again over itself
 *       with &lt;variant&gt;_flush.png (transparent everywhere but the crest and the snout round it), so the crest
 *       flushes red as the blood rushes into it, with a pulse;</li>
 *   <li>the glow pass: a faint eye-shine in the dark.</li>
 * </ul>
 */
public class ProceratosaurusRenderer extends MobRenderer<Proceratosaurus, ProceratosaurusModel<Proceratosaurus>> {
    private static final float SHADOW = 0.45F;

    public ProceratosaurusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(ProceratosaurusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new CrestFlush(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Proceratosaurus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);                  // every skin wears the filament fuzz
        this.shadowRadius = entity.isBaby() ? 0.15F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Proceratosaurus entity) {
        return Proceratosaurus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Proceratosaurus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Proceratosaurus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Proceratosaurus' own layer (ProceratosaurusPoser: the head-bob) on top. */
    static final class Posed extends ProceratosaurusModel<Proceratosaurus> {
        private final ProceratosaurusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new ProceratosaurusPoser(this);
        }

        @Override
        public void setupAnim(Proceratosaurus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null || entity.deathTime > 0) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.poser.pose(a.frillFlare.get(pt), ageInTicks + entity.getId() * 7.0F);
        }
    }

    /** The crest flushing in the display: the flush texture drawn translucent over the hide, its opacity the display. */
    private static final class CrestFlush extends RenderLayer<Proceratosaurus, ProceratosaurusModel<Proceratosaurus>> {
        CrestFlush(RenderLayerParent<Proceratosaurus, ProceratosaurusModel<Proceratosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Proceratosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            IndominusAnimState a = entity.getAnimState();
            float flush = a == null ? 0.0F : IndominusAnimState.smooth(Mth.clamp(a.frillFlare.get(partialTick), 0.0F, 1.0F));
            if (flush <= 0.02F) return;
            flush *= 0.82F + 0.18F * Mth.sin(ageInTicks * 0.4F);           // the blood pulsing through it
            int alpha = Mth.clamp((int) (flush * 240.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Proceratosaurus.flushFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Proceratosaurus, ProceratosaurusModel<Proceratosaurus>> {
        EyeShine(RenderLayerParent<Proceratosaurus, ProceratosaurusModel<Proceratosaurus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Proceratosaurus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Proceratosaurus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
