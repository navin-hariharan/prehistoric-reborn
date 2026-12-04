package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.ArsinoitheriumModel;
import com.prehistoricreborn.client.model.ArsinoitheriumPoser;
import com.prehistoricreborn.entity.Arsinoitherium;
import com.prehistoricreborn.entity.IndominusRex;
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
 * Arsinoitherium: its own model on the shared quadruped rig (the heavy barrel on pillar legs, the great paired horns
 * over the nose and the small knobs behind them) with ArsinoitheriumPoser on top (presenting the horns, the horn toss,
 * clashing horns, the bellow, each animal's horns - a female's smaller and more upright - the ear flicks and the tail
 * swish), the hide in one of four colourings (a calf wears a parent's), a faint eye-shine in the dark, and the WET HIDE:
 * while it wades, swims, wallows in mud or stands in the rain, and for a minute and a half after as it dries
 * (Arsinoitherium#wetness), the model is drawn again over itself with &lt;variant&gt;_wet.png - the hide darkened and
 * glossy, water running down it, the legs slick with fresh mud - at that opacity.
 */
public class ArsinoitheriumRenderer extends MobRenderer<Arsinoitherium, ArsinoitheriumModel<Arsinoitherium>> {
    private static final float SHADOW = 1.1F;

    public ArsinoitheriumRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(ArsinoitheriumModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new WetHide(this));
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Arsinoitherium entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.5F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Arsinoitherium entity) {
        return Arsinoitherium.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Arsinoitherium entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Arsinoitherium entity) {
        return 0.0F;
    }

    /** The generated model plus the Arsinoitherium's own poses (ArsinoitheriumPoser) on top of the shared animation. */
    static final class Posed extends ArsinoitheriumModel<Arsinoitherium> {
        private final ArsinoitheriumPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new ArsinoitheriumPoser(this);
        }

        @Override
        public void setupAnim(Arsinoitherium entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            float life = 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead);
            this.poser.pose(a, pt, ageInTicks, life, entity.clashAnim(pt), entity.bellowAnim(pt),
                    Arsinoitherium.hornScale(entity.getUUID(), entity.isFemale()), entity.isFemale(), entity.getId());
        }
    }

    /** The wet hide: the wet texture drawn translucent over the hide, its opacity how wet it still is. */
    private static final class WetHide extends RenderLayer<Arsinoitherium, ArsinoitheriumModel<Arsinoitherium>> {
        WetHide(RenderLayerParent<Arsinoitherium, ArsinoitheriumModel<Arsinoitherium>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Arsinoitherium entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            float wet = IndominusAnimState.smooth(Mth.clamp(entity.wetness(partialTick), 0.0F, 1.0F));
            if (wet <= 0.02F) return;
            int alpha = Mth.clamp((int) (wet * 235.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            VertexConsumer consumer = buffer.getBuffer(RenderType.entityTranslucentCull(Arsinoitherium.wetFor(entity.getVariantId())));
            this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, overlay, FastColor.ARGB32.color(alpha, 255, 255, 255));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Arsinoitherium, ArsinoitheriumModel<Arsinoitherium>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Arsinoitherium, ArsinoitheriumModel<Arsinoitherium>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Arsinoitherium entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Arsinoitherium.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
