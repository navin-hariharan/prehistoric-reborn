//#if MC >= 12102
//$$ package com.prehistoricreborn.client.version;
//$$
//$$ import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
//$$ import net.minecraft.world.entity.LivingEntity;
//$$
//$$ /**
//$$  * The render state of the mod's animals (Minecraft 1.21.2+ renders entities from a state extracted each frame; the
//$$  * models are shared and drawn later). The mod's models animate from the live entity, so the state carries it, plus the
//$$  * 1.21.1-style setupAnim inputs and the switches the renderer sets on the model each frame (PrModel#saveState /
//$$  * #loadState put them back before the model is posed and drawn).
//$$  */
//$$ public class PrRenderState extends LivingEntityRenderState {
//$$     public LivingEntity entity;
//$$     public float partialTick;
//$$     public float limbSwing;
//$$     public float limbSwingAmount;
//$$     public float netHeadYaw;
//$$     public float headPitch;
//$$     // the model's switches (see the model templates in tools/model_generator)
//$$     public boolean distant;
//$$     public float camo;
//$$     public int camoTint = 0xFFFFFF;
//$$     public boolean feathers = true;
//$$ }
//#endif
