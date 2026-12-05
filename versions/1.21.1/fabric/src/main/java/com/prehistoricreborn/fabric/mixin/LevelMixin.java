package com.prehistoricreborn.fabric.mixin;

import com.prehistoricreborn.fabric.MultipartTracker;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The level's entity queries also return the multipart animals' body parts that are in the box, like vanilla does for
 * the ender dragon (melee / arrow / explosion hit detection, picking with the crosshair). NeoForge / Forge do this for
 * their PartEntity.
 */
@Mixin(Level.class)
public abstract class LevelMixin {
    @Inject(method = "getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;",
            at = @At("RETURN"))
    private void prehistoricreborn$parts(@Nullable Entity except, AABB area, Predicate<? super Entity> predicate, CallbackInfoReturnable<List<Entity>> cir) {
        MultipartTracker.addParts((Level) (Object) this, except, area, predicate, cir.getReturnValue());
    }

    @Inject(method = "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;Ljava/util/List;I)V",
            at = @At("TAIL"))
    private <T extends Entity> void prehistoricreborn$typedParts(EntityTypeTest<Entity, T> test, AABB area, Predicate<? super T> predicate,
                                                                 List<? super T> out, int limit, CallbackInfo ci) {
        MultipartTracker.addParts((Level) (Object) this, test, area, predicate, out, limit);
    }
}
