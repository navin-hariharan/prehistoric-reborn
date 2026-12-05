package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.ParaceratheriumModel;
import com.prehistoricreborn.client.model.ParaceratheriumPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Paraceratherium;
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
 * Paraceratherium: its own model on the shared quadruped rig (the giant hornless rhino: the long pillar legs, the long
 * neck, the long, low head with the prehensile upper lip, the tusk-like incisors and the big ears; the folded, dusty
 * hide) with ParaceratheriumPoser on top (the lip browsing and twitching, the ears, necking, the rearing stomp, the
 * kick, the dust bath, a mother guarding her calf, each animal's tusk size), the hide in one of four coats (a calf
 * wears its parent's), the double riding saddle when it wears one, and a faint eye-shine in the dark.
 */
public class ParaceratheriumRenderer extends MobRenderer<Paraceratherium, ParaceratheriumModel<Paraceratherium>> {
    private static final float SHADOW = 1.6F;

    public ParaceratheriumRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(ParaceratheriumModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Paraceratherium entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.6F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        this.model.saddle.visible = entity.isSaddled() && !entity.isBaby();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Paraceratherium entity) {
        return Paraceratherium.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Paraceratherium entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Paraceratherium entity) {
        return 0.0F;
    }

    /** The generated model plus the Paraceratherium's own poses (ParaceratheriumPoser) on top of the shared animation. */
    static final class Posed extends ParaceratheriumModel<Paraceratherium> {
        private final ParaceratheriumPoser poser;
        private final ParaceratheriumPoser.Inputs in = new ParaceratheriumPoser.Inputs();

        Posed(ModelPart root) {
            super(root);
            this.poser = new ParaceratheriumPoser(this);
        }

        @Override
        public void setupAnim(Paraceratherium entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            float life = 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead);
            ParaceratheriumPoser.Inputs in = this.in;
            in.feed = entity.feedAim(pt);
            in.neck = entity.neckAnim(pt);
            in.neckSide = entity.neckSideAnim();
            in.dust = entity.dustAnim(pt);
            in.guard = entity.guardAnim(pt);
            in.rear = entity.rearAnim(pt);
            in.heat = entity.heatAnim();
            in.tusk = Paraceratherium.tuskScale(entity.getUUID());
            in.baby = entity.isBaby();
            this.poser.pose(a, pt, ageInTicks, life, in);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Paraceratherium, ParaceratheriumModel<Paraceratherium>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Paraceratherium, ParaceratheriumModel<Paraceratherium>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Paraceratherium entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Paraceratherium.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
