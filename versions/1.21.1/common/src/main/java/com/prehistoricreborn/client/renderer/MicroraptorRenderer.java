package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.prehistoricreborn.client.model.MicroraptorModel;
import com.prehistoricreborn.client.model.MicroraptorPoser;
import com.prehistoricreborn.entity.Microraptor;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Microraptor: its own model on the shared rig with its four wings posed on top (MicroraptorPoser: folded on the ground,
 * spread in the glide, tight on its owner's shoulder), the plumage in one of four colour schemes (a hatchling wears its
 * parent's), a faint eye-shine in the dark, and whatever it carries held in its jaws. On its owner's shoulder it is
 * drawn exactly where the owner's (interpolated) shoulder is, so it never lags behind them.
 */
public class MicroraptorRenderer extends MobRenderer<Microraptor, MicroraptorModel<Microraptor>> {
    private static final float SHADOW = 0.15F;

    public MicroraptorRenderer(EntityRendererProvider.Context context) {
        super(context, new Posed(context.bakeLayer(MicroraptorModel.LAYER_LOCATION)), SHADOW);
        this.addLayer(new EyeShine(this));
        this.addLayer(new HeldInJaws(this, context.getItemRenderer()));
    }

    @Override
    public void render(Microraptor entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isOnShoulder() ? 0.0F : entity.isBaby() ? 0.06F : SHADOW;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    /**
     * On the owner's shoulder it sits where the shoulder is drawn this frame (not where it was at the last tick): an
     * offset the renderer dispatcher applies (from 1.21.2 the render() above only sets the model up - see PrMobRenderer).
     */
    @Override
    public Vec3 getRenderOffset(Microraptor entity, float partialTick) {
        if (entity.isOnShoulder() && entity.getOwner() instanceof Player owner) {
            Vec3 want = Microraptor.shoulderPos(owner, Mth.lerp(partialTick, owner.xo, owner.getX()), Mth.lerp(partialTick, owner.yo, owner.getY()),
                    Mth.lerp(partialTick, owner.zo, owner.getZ()), Mth.rotLerp(partialTick, owner.yBodyRotO, owner.yBodyRot));
            double x = Mth.lerp(partialTick, entity.xo, entity.getX());
            double y = Mth.lerp(partialTick, entity.yo, entity.getY());
            double z = Mth.lerp(partialTick, entity.zo, entity.getZ());
            return new Vec3(want.x - x, want.y - y, want.z - z);
        }
        return super.getRenderOffset(entity, partialTick);
    }

    @Override
    public ResourceLocation getTextureLocation(Microraptor entity) {
        return Microraptor.textureFor(entity.getVariantId());
    }

    @Override
    protected void scale(Microraptor entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Microraptor entity) {
        return 0.0F;
    }

    /** The generated model, plus its wings (MicroraptorPoser) on top of the shared animation. */
    static final class Posed extends MicroraptorModel<Microraptor> {
        private final MicroraptorPoser poser;

        Posed(ModelPart root) {
            super(root);
            this.poser = new MicroraptorPoser(this);
        }

        @Override
        public void setupAnim(Microraptor entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a == null) return;
            float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
            this.poser.pose(a, pt, Mth.lerp(pt, entity.perchAnimO, entity.perchAnim));
        }
    }

    /** Emissive layer: a faint eye-shine in the dark. */
    private static final class EyeShine extends RenderLayer<Microraptor, MicroraptorModel<Microraptor>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Microraptor, MicroraptorModel<Microraptor>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Microraptor entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Microraptor.glowFor(entity.getVariantId())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().draw(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }

    /** What it carries (a fish it caught, a stolen trinket), gripped in the tip of its jaws (follows the posed head). */
    private static final class HeldInJaws extends RenderLayer<Microraptor, MicroraptorModel<Microraptor>> {
        private static final String[] HEAD_CHAIN = {"root", "hips", "body", "neck1", "neck2", "neck3", "head"};
        private final ItemRenderer itemRenderer;

        HeldInJaws(RenderLayerParent<Microraptor, MicroraptorModel<Microraptor>> parent, ItemRenderer itemRenderer) {
            super(parent);
            this.itemRenderer = itemRenderer;
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Microraptor entity, float limbSwing,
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
            poseStack.translate(0.0F, 1.5F / 16.0F, -17.0F / 16.0F);   // between the jaw tips
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            float k = 0.28F / Math.max(0.02F, entity.modelScale());    // a small item, whatever the model scale
            poseStack.scale(k, k, k);
            this.itemRenderer.renderStatic(entity, held, ItemDisplayContext.GROUND, false, poseStack, buffer, entity.level(),
                    packedLight, OverlayTexture.NO_OVERLAY, entity.getId());
            poseStack.popPose();
        }
    }
}
