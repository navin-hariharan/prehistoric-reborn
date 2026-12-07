package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.PterodactylusModel;
import com.prehistoricreborn.client.model.PterodactylusPoser;
import com.prehistoricreborn.entity.Pterodactylus;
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
 * Pterodactylus: its own model on the Dimorphodon's pterosaur rig (the long, low, fine-toothed skull with its soft crest,
 * the long neck, the stub of a tail, the membrane wings), one of four colour schemes (every chick in the mottled
 * flapling coat) and a faint eye-shine in the dark. On its owner's shoulder it takes its perched pose (PterodactylusPoser).
 */
public class PterodactylusRenderer extends MobRenderer<Pterodactylus, PterodactylusRenderer.Model> {

    /** The generated model, plus the Pterodactylus's own touches on top: the snatch (PterodactylusPoser). */
    public static final class Model extends PterodactylusModel<Pterodactylus> {
        private final PterodactylusPoser poser;

        public Model(ModelPart root) {
            super(root);
            this.poser = new PterodactylusPoser(this);
        }

        @Override
        public void setupAnim(Pterodactylus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            IndominusAnimState a = entity.getAnimState();
            if (a != null) {
                float pt = Mth.clamp(ageInTicks - entity.tickCount, 0.0F, 1.0F);
                this.poser.pose(a, pt, entity.snatch().pose(), ageInTicks);
                if (entity.isPerched()) {
                    float look = Mth.clamp(Mth.wrapDegrees(netHeadYaw) / 60.0F, -1.0F, 1.0F);
                    this.poser.perch(1.0F, look, ageInTicks);
                }
            }
        }
    }

    public PterodactylusRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.bakeLayer(PterodactylusModel.LAYER_LOCATION)), 0.25F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(Pterodactylus entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(true);
        this.shadowRadius = entity.isBaby() ? 0.08F : entity.isClinging() ? 0.0F : entity.isPerched() ? 0.0F : entity.isFlying() ? 0.3F : 0.2F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(Pterodactylus entity) {
        return Pterodactylus.textureFor(entity.skin());
    }

    @Override
    protected void scale(Pterodactylus entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(Pterodactylus entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint eye-shine in the dark (a dusk-and-dawn hunter). */
    private static final class EyeShine extends RenderLayer<Pterodactylus, Model> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<Pterodactylus, Model> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Pterodactylus entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(Pterodactylus.glowFor(entity.skin())));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
