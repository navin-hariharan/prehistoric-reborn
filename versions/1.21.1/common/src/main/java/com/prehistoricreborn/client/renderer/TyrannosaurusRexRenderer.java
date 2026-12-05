package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.prehistoricreborn.client.model.TyrannosaurusRexModel;
import com.prehistoricreborn.entity.TyrannosaurusRex;
import com.prehistoricreborn.entity.TyrannosaurusVariant;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * T. rex: its own model (same rig and animation code as the Indominus), the coat of its variant - or the spotted
 * juvenile coat while it is a hatchling - the feather coat only on the feathered variant, and a faint amber eye-shine.
 * No camouflage layer.
 */
public class TyrannosaurusRexRenderer extends MobRenderer<TyrannosaurusRex, TyrannosaurusRexModel<TyrannosaurusRex>> {

    public TyrannosaurusRexRenderer(EntityRendererProvider.Context context) {
        super(context, new TyrannosaurusRexModel<>(context.bakeLayer(TyrannosaurusRexModel.LAYER_LOCATION)), 2.3F);
        this.addLayer(new EyeShine(this));
    }

    @Override
    public void render(TyrannosaurusRex entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight) {
        this.model.setCamouflage(0.0F, 0xFFFFFF);
        this.model.showFeathers(entity.getTrexVariant().hasFeathers());
        this.shadowRadius = entity.isBaby() ? 0.75F : 2.3F;
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(TyrannosaurusRex entity) {
        return entity.isBaby() ? TyrannosaurusVariant.JUVENILE_TEXTURE : entity.getTrexVariant().getTexture();
    }

    private static ResourceLocation glowTexture(TyrannosaurusRex entity) {
        return entity.isBaby() ? TyrannosaurusVariant.JUVENILE_GLOW : entity.getTrexVariant().getGlowTexture();
    }

    @Override
    protected void scale(TyrannosaurusRex entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute (bigger females) is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(TyrannosaurusRex entity) {
        return 0.0F;
    }

    /** Emissive layer: a faint amber eye-shine (it glints in the dark, it doesn't glow like the Indominus). */
    private static final class EyeShine extends RenderLayer<TyrannosaurusRex, TyrannosaurusRexModel<TyrannosaurusRex>> {
        private static final int FULL_BRIGHT = 15728640;

        EyeShine(RenderLayerParent<TyrannosaurusRex, TyrannosaurusRexModel<TyrannosaurusRex>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, TyrannosaurusRex entity, float limbSwing,
                           float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (entity.isInvisible()) return;
            VertexConsumer consumer = buffer.getBuffer(RenderType.eyes(glowTexture(entity)));
            this.getParentModel().setGlowPass(true);
            this.getParentModel().renderToBuffer(poseStack, consumer, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            this.getParentModel().setGlowPass(false);
        }
    }
}
