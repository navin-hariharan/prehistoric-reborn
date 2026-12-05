package com.prehistoricreborn.fabric.mixin;

import com.prehistoricreborn.platform.event.CommonEvents;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A projectile hitting something (CommonEvents.PROJECTILE_IMPACT - the Pachycephalosaurus' taunt). NeoForge / Forge: ProjectileImpactEvent. */
@Mixin(Projectile.class)
public abstract class ProjectileMixin {
    @Inject(method = "hitTargetOrDeflectSelf", at = @At("HEAD"))
    private void prehistoricreborn$impact(HitResult hit, CallbackInfoReturnable<ProjectileDeflection> cir) {
        CommonEvents.fireProjectileImpact((Projectile) (Object) this, hit);
    }
}
