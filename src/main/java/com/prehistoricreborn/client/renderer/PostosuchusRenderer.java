package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.PostosuchusModel;
import com.prehistoricreborn.client.model.PostosuchusPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Postosuchus;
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
 * Postosuchus: its own model on the shared quadruped rig (the big, deep skull with its serrated daggers, the paired
 * osteoderm rows, the pillar-erect legs with the short fore limbs) with its poses laid over the shared animation
 * (PostosuchusPoser: rearing up on its hind legs - baked into the rest pose before the model animates - the threat
 * display, the roar, the grab and shake, the ambush burst, the dominance shove, scent marking, panting in the drought),
 * one of four skins (a hatchling wears its parent's) and a faint eye-shine in the dark.
 */
public class PostosuchusRenderer extends MobRenderer<Postosuchus, PostosuchusModel<Postosuchus>> {
    private static final float SHADOW = 0.85F;

    public PostosuchusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(PostosuchusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Postosuchus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.3F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Postosuchus entity) {
        return Postosuchus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Postosuchus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Postosuchus entity) {
        return 0.0F;
    }

    /** The generated model, plus the Postosuchus' own poses around the shared animation. */
    static final class Posed extends PostosuchusModel<Postosuchus> {
        private final PostosuchusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new PostosuchusPoser(this);
        }

        @Override
        public void setupAnim(Postosuchus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            IndominusAnimState a = entity.getAnimState();
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            float life = 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead);
            float rear = a == null ? 0.0F : PostosuchusPoser.rearFor(a, pt, entity.rearAnim(pt), life);
            this.poser.rear(rear);                                   // (before: the rest pose the model animates from)
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (a != null) this.poser.pose(a, pt, ageInTicks, life, rear, entity.pantAnim(pt));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Postosuchus, PostosuchusModel<Postosuchus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Postosuchus, PostosuchusModel<Postosuchus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Postosuchus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Postosuchus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
