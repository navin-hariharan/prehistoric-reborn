package com.prehistoricreborn.fabric.mixin;

import com.prehistoricreborn.platform.event.CommonEvents;
import net.minecraft.world.entity.projectile.Projectile;
//#if MC >= 12005
import net.minecraft.world.entity.projectile.ProjectileDeflection;
//#endif
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A projectile hitting something (CommonEvents.PROJECTILE_IMPACT - the Pachycephalosaurus' taunt). NeoForge / Forge: ProjectileImpactEvent. */
@Mixin(Projectile.class)
public abstract class ProjectileMixin {
    //#if MC >= 12005
    @Inject(method = "hitTargetOrDeflectSelf", at = @At("HEAD"))
    private void prehistoricreborn$impact(HitResult hit, CallbackInfoReturnable<ProjectileDeflection> cir) {
    //#else
    //$$ @Inject(method = "onHit", at = @At("HEAD"))
    //$$ private void prehistoricreborn$impact(HitResult hit, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
    //#endif
        CommonEvents.fireProjectileImpact((Projectile) (Object) this, hit);
    }
}
