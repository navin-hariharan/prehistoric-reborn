package com.prehistoricreborn.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.client.model.IndominusRexModel;
import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Chromatophore camouflage (cuttlefish genes), like the film: the skin itself changes - it does NOT turn see-through.
 * <p>
 * Over the normal (opaque) body this layer draws the same model again with {@code camouflage.png}: a neutral pattern
 * of overlapping leaves, twigs and dappled light painted over the animal's scales. The renderer tints it with the
 * colour of whatever surrounds the animal right now (canopy, bark, grass, a stone wall - sampled live, see
 * CamoSampler) and its opacity is the camouflage amount, so the pattern spreads over the body as it hides and
 * fades off it when it is seen. Teeth, eyes, mouth and claws are transparent in the camouflage texture: the
 * normal skin shows there (the teeth give it away in the film too).
 * <p>
 * The body pass has already written the depth buffer, so this pass (same geometry, depth test LEQUAL, back faces
 * culled) only lands on the visible outer skin: no stacking of the ~1,300 overlapping cubes.
 */
public class IndominusCamoLayer extends RenderLayer<IndominusRex, IndominusRexModel<IndominusRex>> {
    public static final ResourceLocation CAMO_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/indominus_rex/camouflage.png");

    public IndominusCamoLayer(RenderLayerParent<IndominusRex, IndominusRexModel<IndominusRex>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, IndominusRex entity, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        IndominusRexModel<IndominusRex> model = this.getParentModel();
        if (model.camouflageAmount() <= 0.0F || entity.isInvisible()) return;     // value set by the renderer this frame
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0F);
        model.setCamoPass(true);
        model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucentCull(CAMO_TEXTURE)), packedLight, overlay, -1);
        model.setCamoPass(false);
    }
}
