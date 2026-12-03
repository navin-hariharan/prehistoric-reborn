package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistoricreborn.client.model.CompsognathusModel;
import com.prehistoricreborn.entity.Compsognathus;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Compsognathus: its own model on the shared rig, the hide in one of four colour schemes (a hatchling wears its
 * parent's), a faint eye-shine in the dark, and whatever it is carrying (a fetched item, a stolen trinket) held in its
 * jaws.
 */
public class CompsognathusRenderer extends MobRenderer<Compsognathus, CompsognathusModel<Compsognathus>> {
    private static final float SHADOW = 0.2F;

    public CompsognathusRenderer(EntityRendererProvider.Context context) {
        super(context, new CompsognathusModel<>(context.bakeLayer(CompsognathusModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
        this.addLayer(new HeldInJaws(this, context.getItemRenderer()));
    }

    @Override
    public void render(Compsognathus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(false);
        this.shadowRadius = entity.isBaby() ? 0.08F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Compsognathus entity) {
        return Compsognathus.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Compsognathus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Compsognathus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Compsognathus, CompsognathusModel<Compsognathus>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Compsognathus, CompsognathusModel<Compsognathus>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Compsognathus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Compsognathus.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** What it carries, gripped in the tip of its jaws (follows the posed head). */
    private static final class HeldInJaws extends RenderLayer<Compsognathus, CompsognathusModel<Compsognathus>> {
        private static final String[] HEAD_CHAIN = {"root", "hips", "body", "neck1", "neck2", "neck3", "head"};
        private final ItemRenderer itemRenderer;

        HeldInJaws(RenderLayerParent<Compsognathus, CompsognathusModel<Compsognathus>> parent, ItemRenderer itemRenderer) {
            super(parent);
            this.itemRenderer = itemRenderer;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Compsognathus entity, float limbSwing,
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
            poseStack.translate(0.0F, 1.5F / 16.0F, -16.0F / 16.0F);   // between the jaw tips
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            float k = 0.3F / Math.max(0.02F, entity.modelScale());     // a small item, whatever the model scale
            poseStack.scale(k, k, k);
            this.itemRenderer.renderStatic(entity, held, ItemDisplayContext.GROUND, false, poseStack, buffer, entity.level(),
                    packedLight, OverlayTexture.NO_OVERLAY, entity.getId());
            poseStack.popPose();
        }
    }
}
