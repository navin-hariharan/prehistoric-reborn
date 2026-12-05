package com.prehistoricreborn.entity.mount;

import com.prehistoricreborn.platform.event.CommonEvents;
import com.prehistoricreborn.IndominusConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * No falling off a flying mount by accident: sneaking (the dismount key) high in the air doesn't drop you - the mount
 * comes down instead (RiddenFlight descends while sneak is held) and you get off once it is on the ground or nearly
 * there. Dismounts the mount asks for itself (water, death...) and every other way of getting off still work.
 * Config: [pteranodon] safeDismount.
 */
public final class FlyingMountEvents {
    private FlyingMountEvents() {}

    public static void register() {
        CommonEvents.DISMOUNT.register(FlyingMountEvents::allowDismount);
    }

    /** @return false: the rider stays on */
    private static boolean allowDismount(Entity rider, Entity vehicle) {
        if (!IndominusConfig.pteroSafeDismount()) return true;
        if (!(rider instanceof Player player) || !(vehicle instanceof FlyingMount mount) || !(vehicle instanceof LivingEntity body)) return true;
        if (!player.isAlive() || !body.isAlive() || mount.dismountAllowed() || !mount.isFlying() || !player.isShiftKeyDown()) return true;
        if (body.getControllingPassenger() != player) return true;
        // close to the ground: let them hop off
        return !body.level().noCollision(body, body.getBoundingBox().move(0.0D, -2.0D, 0.0D));
    }
}
