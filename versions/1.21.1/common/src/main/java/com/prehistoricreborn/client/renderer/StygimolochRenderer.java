package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.StygimolochModel;
import com.prehistoricreborn.client.model.StygimolochPoser;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.client.model.BipedFeedPoser;
import net.minecraft.util.Mth;
import net.minecraft.client.model.geom.ModelPart;
import com.prehistoricreborn.entity.Stygimoloch;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Stygimoloch: its own model on the shared biped rig (the tall, narrow dome and its crown of long horns) with its own
 * poses on top (StygimolochPoser: the dome-heads' ram sequence - listening, the ramming stance, pawing, the impact, the
 * head shake, smashing through, nudging a door open, with the feet kept planted - and its crown display), the hide in one
 * of four colour schemes (a calf wears its parent's), and a faint eye-shine in the dark.
 */
public class StygimolochRenderer extends MobRenderer<Stygimoloch, StygimolochModel<Stygimoloch>> {
    private static final float SHADOW = 0.5F;

    public StygimolochRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(StygimolochModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Stygimoloch entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.shadowRadius = entity.isBaby() ? 0.2F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Stygimoloch entity) {
        return Stygimoloch.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Stygimoloch entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Stygimoloch entity) {
        return 0.0F;
    }

    /** The generated model, plus the feeding layer (BipedFeedPoser) and the Stygimoloch' own ram poses (StygimolochPoser) on top. */
    static final class Posed extends StygimolochModel<Stygimoloch> {
        private final StygimolochPoser poser;
        private final BipedFeedPoser feeding;

        Posed(ModelPart root) {
            super(root);
            this.feeding = new BipedFeedPoser(BipedFeedPoser.PACHYCEPHALOSAURUS, this.root(), this.hips, this.body, this.neck1, this.neck2, this.neck3,
                    this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
            this.poser = new StygimolochPoser(this);
        }

        @Override
        public void setupAnim(Stygimoloch entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                              float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            // the feeding layer first (mouth on the plant, at any height), then the ram poses on top
            this.feeding.pose(entity, entity.getAnimState(), Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F), ageInTicks, entity.deathTime > 0);
            if (entity.getAnimState() == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            float dead = entity.deathTime > 0 ? Mth.clamp((entity.deathTime - 1 + pt) / IndominusRex.DEATH_TICKS, 0.0F, 1.0F) : 0.0F;
            this.poser.pose(entity.ramAnim, pt, ageInTicks, 1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead));
            this.poser.display(entity.getDisplayAmount(pt) * (1.0F - IndominusAnimState.sstep(0.15F, 0.7F, dead)), ageInTicks);
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Stygimoloch, StygimolochModel<Stygimoloch>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Stygimoloch, StygimolochModel<Stygimoloch>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Stygimoloch entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Stygimoloch.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
