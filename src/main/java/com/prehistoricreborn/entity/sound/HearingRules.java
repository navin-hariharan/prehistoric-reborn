package com.prehistoricreborn.entity.sound;

import com.prehistoricreborn.PrehistoricReborn;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import org.jetbrains.annotations.Nullable;

/** Who made a sound, for the hearing policy described in {@link SoundKind}. */
public final class HearingRules {
    private HearingRules() {}

    /** Any creature from this mod (Indominus and the dinosaurs added later). */
    public static boolean isDinosaur(@Nullable Entity e) {
        if (e == null) return false;
        ResourceLocation id = EntityType.getKey(e.getType());
        return PrehistoricReborn.MODID.equals(id.getNamespace());
    }

    /**
     * A person (player or villager - both are hunted), something a player rides / is ridden by (boats, minecarts,
     * horses), or a projectile a player or dinosaur fired.
     */
    public static boolean playerMade(@Nullable Entity e) {
        if (e == null) return false;
        if (e instanceof Player p) return !p.isSpectator();
        if (e instanceof AbstractVillager) return true;
        if (e instanceof Projectile p) {
            Entity owner = p.getOwner();
            return owner instanceof Player || isDinosaur(owner);
        }
        if (e.getControllingPassenger() instanceof Player || e.getFirstPassenger() instanceof Player) return true;
        return e.getVehicle() instanceof Player;
    }

    /**
     * Animals it may eat: this mod's animals and the food chain's prey (the prey entity type tags; other mods' animals by
     * their size) - never the undead, slimes, golems or anything that flies. See entity.ecology.FoodChain#isEdible.
     */
    public static boolean isFoodAnimal(@Nullable Entity e) {
        return com.prehistoricreborn.entity.ecology.FoodChain.isEdible(e);
    }

    public static boolean sneaking(@Nullable Entity e) {
        return e != null && (e.isSteppingCarefully() || e.isShiftKeyDown());
    }
}
