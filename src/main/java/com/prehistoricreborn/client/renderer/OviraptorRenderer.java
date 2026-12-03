package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistoricreborn.client.model.OviraptorModel;
import com.prehistoricreborn.entity.Oviraptor;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Oviraptor: its own feathered model on the shared rig, male or female hide (the female's crest is drawn smaller by
 * the model), a faint eye-shine in the dark, and whatever egg it is carrying held in its beak.
 */
public class OviraptorRenderer extends MobRenderer<Oviraptor, OviraptorModel<Oviraptor>> {

    public OviraptorRenderer(EntityRendererProvider.Context context) {
        super(context, new OviraptorModel<>(context.bakeLayer(OviraptorModel.LAYER_LOCATION)), 0.35F);
        this.addLayer(new EyeShine(this));
        this.addLayer(new HeldInBeak(this, context.getItemRenderer()));
    }

    @Override
    public void render(Oviraptor entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.15F : 0.35F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Oviraptor entity) {
        return entity.isFemale() ? Oviraptor.TEXTURE_FEMALE : Oviraptor.TEXTURE_MALE;
    }

    @Override
    protected void scale(Oviraptor entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse. */
    @Override
    protected float getFlipDegrees(Oviraptor entity) {
        return 0.0F;
    }

    private static final class EyeShine extends RenderLayer<Oviraptor, OviraptorModel<Oviraptor>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Oviraptor, OviraptorModel<Oviraptor>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Oviraptor entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            ResourceLocation glow = entity.isFemale() ? Oviraptor.GLOW_FEMALE : Oviraptor.GLOW_MALE;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(glow));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** The egg it carries, gripped between the beak's tips (follows the posed head, jaw and all). */
    private static final class HeldInBeak extends RenderLayer<Oviraptor, OviraptorModel<Oviraptor>> {
        private static final String[] HEAD_CHAIN = {"root", "hips", "body", "neck1", "neck2", "neck3", "head"};
        private final ItemRenderer itemRenderer;

        HeldInBeak(RenderLayerParent<Oviraptor, OviraptorModel<Oviraptor>> parent, ItemRenderer itemRenderer) {
            super(parent);
            this.itemRenderer = itemRenderer;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Oviraptor entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            ItemStack held = entity.getHeldItem();
            if (held.isEmpty() || entity.isInvisible()) return;
            poseStack.pushPose();
            ModelPart part = this.getParentModel().root();
            part.translateAndRotate(poseStack);
            for (String name : HEAD_CHAIN) {
                if (!part.hasChild(name)) {
                    poseStack.popPose();
                    return;
                }
                part = part.getChild(name);
                part.translateAndRotate(poseStack);
            }
            poseStack.translate(0.0F, 1.0F / 16.0F, -15.0F / 16.0F);   // between the beak tips
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            float k = 0.55F / Math.max(0.05F, entity.modelScale());     // a real-size egg, whatever the model scale
            poseStack.scale(k, k, k);
            this.itemRenderer.renderStatic(entity, held, ItemDisplayContext.GROUND, false, poseStack, buffer, entity.level(),
                    packedLight, OverlayTexture.NO_OVERLAY, entity.getId());
            poseStack.popPose();
        }
    }
}
