package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.BeelzebufoModel;
import com.prehistoricreborn.client.model.BeelzebufoPoser;
import com.prehistoricreborn.entity.Beelzebufo;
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
 * Beelzebufo: its own model on the shared quadruped rig (the round body, the huge head with its bony shield and the
 * horned eyelids, the Pac-Man mouth, the folded frog's legs; the tadpole's tail) with the frog's own body plan laid over
 * the shared animation (BeelzebufoPoser: the hop, the frog kick, buried in the mud with the toe lure, puffed up, the
 * tongue, the gulp, the call, the tadpole), one of four skins (the young wear their parent's) and a faint eye-shine in
 * the dark - which is all that shows of a buried one at night. Buried, it casts no shadow.
 */
public class BeelzebufoRenderer extends MobRenderer<Beelzebufo, BeelzebufoModel<Beelzebufo>> {
    private static final float SHADOW = 0.45F;

    public BeelzebufoRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(BeelzebufoModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Beelzebufo entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        float buried = entity.buriedBlend(partialTick);
        this.shadowRadius = (entity.isBaby() ? 0.15F : SHADOW) * (1.0F - buried);
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Beelzebufo entity) {
        return Beelzebufo.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Beelzebufo entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Beelzebufo entity) {
        return 0.0F;
    }

    /** The generated model, plus the frog's own body plan on top of the shared animation. */
    static final class Posed extends BeelzebufoModel<Beelzebufo> {
        private final BeelzebufoPoser poser;
        private final BeelzebufoPoser.In in = new BeelzebufoPoser.In();

        Posed(ModelPart root) {
            super(root);
            this.poser = new BeelzebufoPoser(this);
        }

        @Override
        public void setupAnim(Beelzebufo entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            BeelzebufoPoser.In in = this.in.clear();
            in.hopPhase = entity.hopPhase(pt);
            in.speed = entity.groundSpeed(pt);
            in.hop = entity.hopBlend(pt);
            in.buried = entity.buriedBlend(pt);
            in.lure = entity.lureBlend(pt);
            in.inflate = entity.inflateBlend(pt);
            in.tadpole = entity.tadpoleBlend();
            in.tail = entity.tailBlend();
            this.poser.pose(a, pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead), in);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Beelzebufo, BeelzebufoModel<Beelzebufo>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Beelzebufo, BeelzebufoModel<Beelzebufo>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Beelzebufo entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Beelzebufo.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
