package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.AquilopsModel;
import com.prehistoricreborn.entity.Aquilops;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/**
 * Aquilops: its own model on the shared quadruped rig, raven-sized (the Protoceratops' frame made slender: the hooked
 * eagle's beak, the short frill, long legs, a long slim tail), the hide in one of five colour schemes (a hatchling wears
 * its parent's), a faint eye-shine in the dark, a female's frill drawn a little smaller, and THE BURROW: dug in, it is
 * drawn sunk into the ground (eased in and out: Aquilops#burrowAmount) with only its beak and frill showing.
 */
public class AquilopsRenderer extends MobRenderer<Aquilops, AquilopsModel<Aquilops>> {
    private static final float SHADOW = 0.22F;

    public AquilopsRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(AquilopsModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Aquilops entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.1F : SHADOW * (1.0F - 0.8F * entity.burrowAmount(partialTick));
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    /**
     * Dug in: sunk into the ground until only the beak and the frill show - an offset the renderer dispatcher applies
     * (from 1.21.2 the render() above only sets the model up - see PrMobRenderer).
     */
    @Override
    public Vec3 getRenderOffset(Aquilops entity, float partialTick) {
        float sink = entity.burrowAmount(partialTick);
        if (sink <= 0.0F) return super.getRenderOffset(entity, partialTick);
        return new Vec3(0.0D, -sink * entity.getBbHeight() * 0.7D, 0.0D);
    }

    @Override
    public ResourceLocation getTextureLocation(Aquilops entity) {
        return Aquilops.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Aquilops entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Aquilops entity) {
        return 0.0F;
    }

    /** The generated model, plus the Aquilops' own touches on top of the shared animation. */
    static final class Posed extends AquilopsModel<Aquilops> {
        Posed(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(Aquilops entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            // a female's frill a little smaller (as in its cousin the Protoceratops)
            if (entity.isFemale() && !entity.isBaby()) scale(this.shield, 0.88F);
        }

        private static void scale(ModelPart p, float s) {
            p.xScale *= s;
            p.yScale *= s;
            p.zScale *= s;
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Aquilops, AquilopsModel<Aquilops>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Aquilops, AquilopsModel<Aquilops>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Aquilops entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Aquilops.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().draw(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
