package com.prehistoricreborn.fabric.mixin.client;

import com.prehistoricreborn.client.SauropodThudShake;
import com.prehistoricreborn.fabric.client.PrehistoricRebornFabricClient;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The sauropod thud's camera shake (client.SauropodThudShake): pitch and yaw added once the camera is set up for the
 * frame; the roll is applied by GameRendererMixin. NeoForge / Forge: ViewportEvent.ComputeCameraAngles.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    //#if MC >= 260100
    //$$ @Shadow
    //$$ public abstract float xRot();
    //$$
    //$$ @Shadow
    //$$ public abstract float yRot();
    //$$
    //$$ private float getXRot() {
    //$$     return this.xRot();
    //$$ }
    //$$
    //$$ private float getYRot() {
    //$$     return this.yRot();
    //$$ }
    //#else
    @Shadow
    public abstract float getXRot();

    @Shadow
    public abstract float getYRot();
    //#endif

    //#if MC >= 260100
    //$$ // (26.x: Camera#setup became update(DeltaTracker); the angles are set in alignWithEntity, before the view
    //$$ // matrices and the culling frustum are made - exact version unsure)
    //$$ @Inject(method = "alignWithEntity", at = @At("TAIL"))
    //$$ private void prehistoricreborn$shake(float partialTick, CallbackInfo ci) {
    //#else
    @Inject(method = "setup", at = @At("TAIL"))
    private void prehistoricreborn$shake(BlockGetter level, Entity entity, boolean detached, boolean mirrored, float partialTick, CallbackInfo ci) {
    //#endif
        float[] angles = {0.0F, 0.0F, 0.0F};
        if (SauropodThudShake.addShake(partialTick, angles)) {
            this.setRotation(this.getYRot() + angles[1], this.getXRot() + angles[0]);
            PrehistoricRebornFabricClient.cameraRoll = angles[2];
        } else {
            PrehistoricRebornFabricClient.cameraRoll = 0.0F;
        }
    }
}
