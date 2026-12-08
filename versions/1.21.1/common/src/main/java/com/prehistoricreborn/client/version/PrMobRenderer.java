//#if MC >= 12102
//$$ package com.prehistoricreborn.client.version;
//$$
//$$ import com.mojang.blaze3d.vertex.PoseStack;
//$$ import net.minecraft.client.renderer.entity.EntityRendererProvider;
//$$ import net.minecraft.client.renderer.entity.MobRenderer;
//$$ import net.minecraft.resources.ResourceLocation;
//$$ import net.minecraft.world.entity.Mob;
//#if MC >= 12109
//$$ import net.minecraft.client.renderer.SubmitNodeCollector;
//$$ import net.minecraft.client.renderer.state.level.CameraRenderState;
//#else
//$$ import net.minecraft.client.renderer.MultiBufferSource;
//#endif
//$$
//$$ /**
//$$  * Base class of the mod's animal renderers from Minecraft 1.21.2 (tools/multiversion/renames.json makes them extend it
//$$  * instead of MobRenderer): vanilla now extracts a render state each frame and draws from it, while the mod's renderers
//$$  * keep their 1.21.1 shape. This bridges the two: the renderer's old render() (which sets the model's switches) runs
//$$  * while the state is extracted, and getTextureLocation / scale / setupRotations / getFlipDegrees get the entity again.
//$$  */
//$$ public abstract class PrMobRenderer<T extends Mob, M extends PrModel<T>> extends MobRenderer<T, PrRenderState, M> {
//$$     /** The state being drawn (getFlipDegrees takes none). */
//$$     private PrRenderState current;
//$$
//$$     protected PrMobRenderer(EntityRendererProvider.Context context, M model, float shadowRadius) {
//$$         super(context, model, shadowRadius);
//$$     }
//$$
//$$     @Override
//$$     public PrRenderState createRenderState() {
//$$         return new PrRenderState();
//$$     }
//$$
//$$     @Override
//$$     public void extractRenderState(T entity, PrRenderState state, float partialTick) {
//$$         // the renderer's per-frame settings first (they may change the shadow, which the state takes next)
//$$         this.render(entity, entity.getYRot(), partialTick, null, null, 0);
//$$         super.extractRenderState(entity, state, partialTick);
//$$         state.entity = entity;
//$$         state.partialTick = partialTick;
//$$         // setupAnim's inputs as 1.21.1's LivingEntityRenderer worked them out
//$$         float swing = 0.0F;
//$$         float amount = 0.0F;
//$$         if (!entity.isPassenger() && entity.isAlive()) {
//$$             amount = Math.min(1.0F, entity.walkAnimation.speed(partialTick));
//$$             swing = entity.walkAnimation.position(partialTick);
//$$             if (entity.isBaby()) swing *= 3.0F;
//$$         }
//$$         state.limbSwing = swing;
//$$         state.limbSwingAmount = amount;
//$$         state.netHeadYaw = state.yRot;
//$$         state.headPitch = state.xRot;
//$$         this.model.saveState(state);
//$$     }
//$$
//$$     /** The renderer's per-frame model settings (the 1.21.1 render() override; on its own here it draws nothing). */
//#if MC >= 12109
//$$     public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack, Buffers buffer, int packedLight) {}
//#else
//$$     public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {}
//#endif
//$$
//$$     //#if MC >= 12109
//$$     @Override
//$$     public void submit(PrRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
//$$         this.current = state;
//$$         super.submit(state, poseStack, collector, camera);
//$$     }
//$$     //#else
//$$     //$$ @Override
//$$     //$$ public void render(PrRenderState state, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
//$$     //$$     this.current = state;
//$$     //$$     super.render(state, poseStack, buffer, packedLight);
//$$     //$$ }
//$$     //#endif
//$$
//$$     /**
//$$      * A per-frame offset (1.21.1's EntityRenderer#getRenderOffset(entity, partialTick); from 1.21.2 vanilla asks the
//$$      * state): the renderers that move the model (the Aquilops dug in, the Microraptor on a shoulder) override this one.
//$$      */
//$$     public net.minecraft.world.phys.Vec3 getRenderOffset(T entity, float partialTick) {
//$$         return net.minecraft.world.phys.Vec3.ZERO;
//$$     }
//$$
//$$     @Override
//$$     @SuppressWarnings("unchecked")
//$$     public net.minecraft.world.phys.Vec3 getRenderOffset(PrRenderState state) {
//$$         net.minecraft.world.phys.Vec3 base = super.getRenderOffset(state);
//$$         if (state.entity == null) return base;
//$$         return base.add(this.getRenderOffset((T) state.entity, state.partialTick));
//$$     }
//$$
//$$     /** The sauropods' culling box takes in the neck and tail (1.21.2 moved it from the entity to the renderer). */
//$$     @Override
//$$     protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(T entity, float partialTick) {
//$$         return entity instanceof com.prehistoricreborn.entity.sauropod.SauropodDinosaur s ? s.getBoundingBoxForCulling()
//$$                 : super.getBoundingBoxForCulling(entity, partialTick);
//$$     }
//$$
//$$     @Override
//$$     @SuppressWarnings("unchecked")
//$$     public ResourceLocation getTextureLocation(PrRenderState state) {
//$$         return this.getTextureLocation((T) state.entity);
//$$     }
//$$
//$$     public abstract ResourceLocation getTextureLocation(T entity);
//$$
//$$     @Override
//$$     @SuppressWarnings("unchecked")
//$$     protected void scale(PrRenderState state, PoseStack poseStack) {
//$$         this.scale((T) state.entity, poseStack, state.partialTick);
//$$     }
//$$
//$$     protected void scale(T entity, PoseStack poseStack, float partialTick) {}
//$$
//$$     @Override
//$$     @SuppressWarnings("unchecked")
//$$     protected void setupRotations(PrRenderState state, PoseStack poseStack, float bodyRot, float scale) {
//$$         this.setupRotations((T) state.entity, poseStack, state.ageInTicks, bodyRot, state.partialTick, scale);
//$$     }
//$$
//$$     protected void setupRotations(T entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale) {
//$$         super.setupRotations(this.current, poseStack, yBodyRot, scale);
//$$     }
//$$
//$$     @Override
//$$     @SuppressWarnings("unchecked")
//$$     protected float getFlipDegrees() {
//$$         return this.current == null ? super.getFlipDegrees() : this.getFlipDegrees((T) this.current.entity);
//$$     }
//$$
//$$     protected float getFlipDegrees(T entity) {
//$$         return super.getFlipDegrees();
//$$     }
//$$ }
//#endif
