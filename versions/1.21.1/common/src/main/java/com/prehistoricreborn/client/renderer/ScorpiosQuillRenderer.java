package com.prehistoricreborn.client.renderer;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ScorpiosQuill;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** A flying / stuck venom quill (drawn like an arrow: dark shaft, rust-banded barb). */
//#if MC >= 12102
//$$ public class ScorpiosQuillRenderer extends ArrowRenderer<ScorpiosQuill, net.minecraft.client.renderer.entity.state.ArrowRenderState> {
//#else
public class ScorpiosQuillRenderer extends ArrowRenderer<ScorpiosQuill> {
//#endif
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/scorpios_quill.png");

    public ScorpiosQuillRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    //#if MC >= 12102
    //$$ @Override
    //$$ public net.minecraft.client.renderer.entity.state.ArrowRenderState createRenderState() {
    //$$     return new net.minecraft.client.renderer.entity.state.ArrowRenderState();
    //$$ }
    //$$
    //$$ @Override
    //$$ protected ResourceLocation getTextureLocation(net.minecraft.client.renderer.entity.state.ArrowRenderState state) {
    //$$     return TEXTURE;
    //$$ }
    //#else
    @Override
    public ResourceLocation getTextureLocation(ScorpiosQuill entity) {
        return TEXTURE;
    }
    //#endif
}
