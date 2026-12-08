package com.prehistoricreborn.client.version;

//#if MC >= 12102
//$$ import net.minecraft.client.model.EntityModel;
//#else
import net.minecraft.client.model.HierarchicalModel;
//#endif
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;

/**
 * Base class of the mod's animal models (tools/model_generator's templates). On the master (1.21.1) a HierarchicalModel
 * animated from the entity; from 1.21.2 vanilla draws models from a render state (PrRenderState, which carries the
 * entity), so there it is an EntityModel of that state that calls the same 1.21.1-style setupAnim.
 */
//#if MC >= 12102
//$$ public abstract class PrModel<T extends Entity> extends EntityModel<PrRenderState> {
//$$     protected PrModel(ModelPart root) {
//$$         super(root);
//$$     }
//$$
//$$     /** The 1.21.1 animation entry point (the templates and the renderers' posed subclasses override it). */
//$$     public abstract void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch);
//$$
//$$     @Override
//$$     @SuppressWarnings("unchecked")
//$$     public final void setupAnim(PrRenderState state) {
//$$         if (state.entity == null) return;
//$$         this.loadState(state);
//$$         this.setupAnim((T) state.entity, state.limbSwing, state.limbSwingAmount, state.ageInTicks, state.netHeadYaw, state.headPitch);
//$$     }
//$$
//$$     /** Copies the switches the renderer set this frame (camouflage, distance...) into the state. */
//$$     public void saveState(PrRenderState state) {}
//$$
//$$     /** Puts the switches saved by saveState back before the model is posed and drawn (the model is shared). */
//$$     protected void loadState(PrRenderState state) {}
//$$ }
//#else
public abstract class PrModel<T extends Entity> extends HierarchicalModel<T> {
    protected PrModel(ModelPart root) {
        super();
    }
}
//#endif
