package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.ElasmotheriumModel;
import com.prehistoricreborn.client.model.ElasmotheriumPoser;
import com.prehistoricreborn.entity.Elasmotherium;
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
 * Elasmotherium: its own model on the shared quadruped rig (the giant woolly rhino: the long, low head with the frontal
 * dome and its one great horn, the shoulder hump, the shaggy coat) with ElasmotheriumPoser on top (the horn by sex, the
 * head-pumping gallop, the charge, squaring up, sweeping snow, the horn duel), the coat in one of four colour schemes
 * (a calf wears its parent's), the riding saddle when it wears one, and a faint eye-shine in the dark.
 */
public class ElasmotheriumRenderer extends MobRenderer<Elasmotherium, ElasmotheriumModel<Elasmotherium>> {
    private static final float SHADOW = 1.3F;

    public ElasmotheriumRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(ElasmotheriumModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Elasmotherium entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.5F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        this.model.saddle.visible = entity.isSaddled() && !entity.isBaby();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Elasmotherium entity) {
        return Elasmotherium.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Elasmotherium entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Elasmotherium entity) {
        return 0.0F;
    }

    /** The generated model plus the Elasmotherium's own poses (ElasmotheriumPoser) on top of the shared animation. */
    static final class Posed extends ElasmotheriumModel<Elasmotherium> {
        private final ElasmotheriumPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new ElasmotheriumPoser(this);
        }

        @Override
        public void setupAnim(Elasmotherium entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            float life = 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead);
            this.poser.pose(a, pt, ageInTicks, life, entity.hornScale(), entity.windAnim(pt), entity.digAnim(pt), entity.duelAnim(pt));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Elasmotherium, ElasmotheriumModel<Elasmotherium>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Elasmotherium, ElasmotheriumModel<Elasmotherium>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Elasmotherium entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Elasmotherium.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
