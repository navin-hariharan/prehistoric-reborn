package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.BipedFeedPoser;
import com.prehistoricreborn.client.model.DodoModel;
import com.prehistoricreborn.client.model.DodoPoser;
import com.prehistoricreborn.entity.Dodo;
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
 * Dodo: its own model on the shared biped rig (the plump plumage ball, the Raphus rex's dodo head at 0.72x, the stubby
 * wings, the curly tail tuft; the plumes always shown), one of four colour schemes (a chick wears its parent's), a faint
 * eye-shine in the dark; the feeding layer and its own poses (DodoPoser: the waddle, the wing-flap display, the clumsy
 * stumble, the big beak tucked in) on top.
 */
public class DodoRenderer extends MobRenderer<Dodo, DodoModel<Dodo>> {
    private static final float SHADOW = 0.3F;

    public DodoRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(DodoModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Dodo entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.1F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Dodo entity) {
        return Dodo.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Dodo entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Dodo entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Dodo, DodoModel<Dodo>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Dodo, DodoModel<Dodo>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Dodo entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Dodo.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** The generated model, plus the feeding layer (BipedFeedPoser: the beak on the fruit it is eating) and DodoPoser. */
    static final class Posed extends DodoModel<Dodo> {
        private final BipedFeedPoser feeding;
        private final DodoPoser poser = new DodoPoser(this);

        Posed(ModelPart root) {
            super(root);
            this.feeding = new BipedFeedPoser(DodoPoser.FEED_SPEC, this.root(), this.hips, this.body, this.neck1, this.neck2, this.neck3,
                    this.head, this.jaw, this.throat, this.tail1, this.leftUpperArm, this.rightUpperArm, this.leftForearm, this.rightForearm);
        }

        @Override
        public void setupAnim(Dodo entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.feeding.pose(entity, entity.getAnimState(), pt, ageInTicks, entity.deathTime > 0);
            this.poser.pose(entity.getAnimState(), pt, ageInTicks, entity.deathTime > 0);
        }
    }
}
