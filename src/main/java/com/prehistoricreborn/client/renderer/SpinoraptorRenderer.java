package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.SpinoraptorModel;
import com.prehistoricreborn.client.model.SpinoraptorPoser;
import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.Spinoraptor;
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
 * Spinoraptor: its own model on the shared rig (the Velociraptor's frame, the Spinosaurus' head and sail) with
 * SpinoraptorPoser on top (the sail display); the hide in one of four colour schemes (a hatchling wears its parent's);
 * <ul>
 *   <li>the SAIL FLUSH: while it shows its sail (the display, the threat display) the model is drawn again over itself
 *       with &lt;variant&gt;_flush.png (transparent everywhere but the sail and the tail fin), so the sail flushes red as
 *       the blood rushes into it - the Lux skin's a bright cyan - with a pulse;</li>
 *   <li>the glow pass: a faint eye-shine in the dark; on the <b>Lux</b> skin (Evolution 2's bioluminescent hybrids) the
 *       band along its flanks, the spots on its sail and the dots on its brow glow too - faintly by day, brightly in
 *       the dark (the darker it is where it stands, the brighter), breathing slowly.</li>
 * </ul>
 */
public class SpinoraptorRenderer extends MobRenderer<Spinoraptor, SpinoraptorModel<Spinoraptor>> {
    private static final float SHADOW = 0.75F;

    public SpinoraptorRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(SpinoraptorModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new SailFlush(this));
        this.addLayer(new Glow(this));
    }

    @Override
    public void render(Spinoraptor entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.25F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Spinoraptor entity) {
        return Spinoraptor.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Spinoraptor entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Spinoraptor entity) {
        return 0.0F;
    }

    /** The generated model, plus the Spinoraptor's own layer (SpinoraptorPoser) on top of the shared animation. */
    static final class Posed extends SpinoraptorModel<Spinoraptor> {
        private final SpinoraptorPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new SpinoraptorPoser(this);
        }

        @Override
        public void setupAnim(Spinoraptor entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float roused = Math.max(a.alert.get(pt), a.charge.get(pt));
            if (entity.getTarget() != null || entity.isAgitated()) roused = Math.max(roused, 0.6F);
            this.poser.pose(a.frillFlare.get(pt), roused, a.stateWeight(IndominusState.SLEEP, pt), ageInTicks);
        }
    }

    /** The sail flushing in the display: the flush texture drawn translucent over the hide, its opacity the display. */
    private static final class SailFlush extends RenderLayer<Spinoraptor, SpinoraptorModel<Spinoraptor>> {
        SailFlush(RenderLayerParent<Spinoraptor, SpinoraptorModel<Spinoraptor>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Spinoraptor entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            IndominusAnimState a = entity.getAnimState();
            float flush = a == null ? 0.0F : IndominusAnimState.smooth(Mth.clamp(a.frillFlare.get(partialTick), 0.0F, 1.0F));
            if (flush <= 0.02F) return;
            flush *= 0.85F + 0.15F * Mth.sin(ageInTicks * 0.35F);           // the blood pulsing through it
            int alpha = Mth.clamp((int) (flush * 235.0F), 0, 255);
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
            ResourceLocation tex = Spinoraptor.flushFor(entity.getVariantId());
            // the Lux skin's sail lights up: drawn full bright, like its glow
            RenderType type = entity.isLux() ? RenderType.eyes(tex) : RenderType.entityTranslucentCull(tex);
            int light = entity.isLux() ? LightTexture.FULL_BRIGHT : packedLight;
            int color = entity.isLux() ? FastColor.ARGB32.color(255, alpha, alpha, alpha) : FastColor.ARGB32.color(alpha, 255, 255, 255);
            VertexConsumer consumer = buffer.getBuffer(type);
            this.getParentModel().renderToBuffer(poseStack, consumer, light, overlay, color);
        }
    }

    /** Emissive layer: the eye-shine; the Lux skin's bioluminescence, brightest in the dark. */
    private static final class Glow extends RenderLayer<Spinoraptor, SpinoraptorModel<Spinoraptor>> {
        Glow(RenderLayerParent<Spinoraptor, SpinoraptorModel<Spinoraptor>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Spinoraptor entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            int color = -1;
            if (entity.isLux()) {
                // the light where it stands (sky light dimmed by the time of day, or a torch's) -> how bright it glows
                int sky = LightTexture.sky(packedLight) - entity.level().getSkyDarken();
                float light = Math.max(LightTexture.block(packedLight), Math.max(0, sky)) / 15.0F;
                float dark = IndominusAnimState.sstep(0.15F, 0.85F, 1.0F - light);
                float glow = (0.22F + 0.78F * dark) * (0.88F + 0.12F * Mth.sin(ageInTicks * 0.06F + entity.getId()));
                int v = Mth.clamp((int) (glow * 255.0F), 0, 255);
                color = FastColor.ARGB32.color(255, v, v, v);
            }
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Spinoraptor.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color);
            this.getParentModel().setGlowPass(false);
        }
    }
}
