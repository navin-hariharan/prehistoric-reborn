package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.BipedFeedPoser;
import com.prehistoricreborn.client.model.OrnithomimusModel;
import com.prehistoricreborn.client.model.OrnithomimusPoser;
import com.prehistoricreborn.entity.Ornithomimus;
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
 * Ornithomimus: its own model on the shared rig (the Gallimimus' frame), feathered in every one of its four schemes
 * (a chick wears its parent's, with only down - no arm fans), the wing display and the sprint posture on top
 * (OrnithomimusPoser), the feeding layer (BipedFeedPoser) and a faint eye-shine in the dark.
 */
public class OrnithomimusRenderer extends MobRenderer<Ornithomimus, OrnithomimusModel<Ornithomimus>> {
    private static final float SHADOW = 0.45F;

    public OrnithomimusRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(OrnithomimusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Ornithomimus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.15F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Ornithomimus entity) {
        return Ornithomimus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Ornithomimus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Ornithomimus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark (big eyes). */
    private static final class EyeShine extends RenderLayer<Ornithomimus, OrnithomimusModel<Ornithomimus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Ornithomimus, OrnithomimusModel<Ornithomimus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Ornithomimus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Ornithomimus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** The generated model, plus the feeding layer and the Ornithomimus' own poses on top. */
    static final class Posed extends OrnithomimusModel<Ornithomimus> {
        private final BipedFeedPoser feeding;
        private final OrnithomimusPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.feeding = new BipedFeedPoser(BipedFeedPoser.GALLIMIMUS, this.root(), this.hips, this.body, this.neck1, this.neck2, this.neck3,
                    this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
            this.poser = new OrnithomimusPoser(this);
        }

        @Override
        public void setupAnim(Ornithomimus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            IndominusAnimState a = entity.getAnimState();
            this.feeding.pose(entity, a, pt, ageInTicks, entity.deathTime > 0);
            this.poser.showWings(!entity.isBaby());
            this.poser.pose(a.run.get(pt), a.turn.get(pt), a.frillFlare.get(pt), ageInTicks);
        }
    }
}
