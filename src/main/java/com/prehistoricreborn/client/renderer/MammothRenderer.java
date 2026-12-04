package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.MammothModel;
import com.prehistoricreborn.client.model.MammothPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.Mammoth;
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
 * Woolly mammoth: its own model on the shared quadruped rig (the high domed head, the trunk, the spiralling tusks, the
 * shoulder hump, the shaggy skirt of hair) with MammothPoser on top (the trunk's poses - the trumpet, the sniff, the
 * touch, carrying an item, the spray, the snow sweep -, the tusk swing, the ears, each animal's tusk size), the coat in
 * one of four colour schemes (a calf wears its parent's), the saddle when it wears one, and a faint eye-shine in the
 * dark. A cow is drawn smaller than a bull (Mammoth#modelScale).
 */
public class MammothRenderer extends MobRenderer<Mammoth, MammothModel<Mammoth>> {
    private static final float SHADOW = 1.5F;

    public MammothRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(MammothModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Mammoth entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.6F : SHADOW * entity.modelScale() / Mammoth.BULL_SCALE;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        this.model.saddle.visible = entity.isSaddled() && !entity.isBaby();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Mammoth entity) {
        return Mammoth.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Mammoth entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Mammoth entity) {
        return 0.0F;
    }

    /** The generated model plus the mammoth's own poses (MammothPoser) on top of the shared animation. */
    static final class Posed extends MammothModel<Mammoth> {
        private final MammothPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new MammothPoser(this);
        }

        @Override
        public void setupAnim(Mammoth entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            float life = 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead);
            this.poser.pose(a, pt, ageInTicks, life, Mammoth.tuskScale(entity.getUUID(), entity.isFemale()), entity.isBaby(),
                    entity.holdAnim(pt), entity.sprayAnim(pt), entity.sweepAnim(pt));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Mammoth, MammothModel<Mammoth>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Mammoth, MammothModel<Mammoth>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Mammoth entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Mammoth.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
