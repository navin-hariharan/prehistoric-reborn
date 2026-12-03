package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.prehistoricreborn.client.model.IndominusRexModel;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class IndominusRexRenderer extends MobRenderer<IndominusRex, IndominusRexModel<IndominusRex>> {
    /** Below this camouflage amount no chromatophore pass is drawn. */
    static final float CAMO_MIN = 0.002F;

    public IndominusRexRenderer(EntityRendererProvider.Context context) {
        super(context, new IndominusRexModel<>(context.bakeLayer(IndominusRexModel.LAYER_LOCATION)), 2.4F);
        this.addLayer(new IndominusCamoLayer(this));          // chromatophore skin over the body while camouflaged
        this.addLayer(new IndominusGlowLayer(this));
    }

    @Override
    public void render(IndominusRex entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        IndominusAnimState anim = entity.getAnimState();
        float camo = anim == null ? 0.0F : anim.camo.get(partialTick);
        if (camo <= CAMO_MIN) camo = 0.0F;
        // camouflage: the skin takes on the pattern and colour of its surroundings (sampled live, see CamoSampler);
        // the body stays solid - its shadow just softens a little in the dappled light
        int tint = camo > 0.0F && anim != null ? anim.camoColor(partialTick) : 0xFFFFFF;
        this.model.setCamouflage(camo, tint);
        this.shadowRadius = (entity.isBaby() ? 0.8F : 2.4F) * (1.0F - 0.35F * camo);
        this.model.setDistant(RenderDetail.distant(this.entityRenderDispatcher, entity));
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(IndominusRex entity) {
        return entity.getVariant().getTexture();
    }

    @Override
    protected void scale(IndominusRex entity, PoseStack poseStack, float partialTick) {
        float s = entity.modelScale();         // the SCALE attribute is already applied by LivingEntityRenderer
        poseStack.scale(s, s, s);
    }

    /** No vanilla "tip over" on death: the model plays its own collapse animation. */
    @Override
    protected float getFlipDegrees(IndominusRex entity) {
        return 0.0F;
    }
}
