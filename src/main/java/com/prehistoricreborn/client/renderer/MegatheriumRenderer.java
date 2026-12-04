package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.MegatheriumModel;
import com.prehistoricreborn.client.model.MegatheriumPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Megatherium;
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
 * Megatherium: its own model on the shared quadruped rig (the huge pelvis, the long narrow head with the prehensile lip,
 * the knuckle-walking fore feet with their folded claws, the inturned hind feet, the thick tail, the shaggy coat) with
 * MegatheriumPoser on it: rearing up on the tripod of hind legs and tail - baked into the rest pose BEFORE the model
 * animates, so the feeding layer reaches the high branches from up there - the claws unfolding, the display, the
 * swipe, the two-handed stab and the branch pull. One of four coats (a calf wears its parent's) and a faint eye-shine.
 */
public class MegatheriumRenderer extends MobRenderer<Megatherium, MegatheriumModel<Megatherium>> {
    private static final float SHADOW = 1.2F;

    public MegatheriumRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(MegatheriumModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Megatherium entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.4F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Megatherium entity) {
        return Megatherium.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Megatherium entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Megatherium entity) {
        return 0.0F;
    }

    /** The generated model with the ground sloth's poses around it (as the anim harness applies them). */
    static final class Posed extends MegatheriumModel<Megatherium> {
        private final MegatheriumPoser poser;
        private final float[] plant = new float[3];

        Posed(ModelPart root) {
            super(root);
            this.poser = new MegatheriumPoser(this);
        }

        @Override
        public void setupAnim(Megatherium entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            IndominusAnimState a = entity.getAnimState();
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            float life = 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead);
            float rear = a == null ? 0.0F : MegatheriumPoser.rearFor(entity, a, pt, entity.rearAnim(pt), life, this.plant);
            this.poser.rear(rear);                                   // (before: the rest pose the model animates from)
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            if (a != null) this.poser.pose(a, pt, ageInTicks, life, rear);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Megatherium, MegatheriumModel<Megatherium>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Megatherium, MegatheriumModel<Megatherium>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Megatherium entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Megatherium.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
