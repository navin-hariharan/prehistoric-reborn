package com.prehistoricreborn.client;

import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;

/**
 * The ground shakes: when a sauropod comes down from rearing up (SauropodDinosaur#thud), the camera of a player close
 * by jolts and trembles for a moment - stronger the closer they stand (none beyond ~28 blocks).
 */
public final class SauropodThudShake {
    private static float strength;
    private static long startTick;

    private SauropodThudShake() {
    }

    public static void init() {
        SauropodDinosaur.thudListener = SauropodThudShake::onThud;
    }

    private static void onThud(SauropodDinosaur animal, Float amount) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || animal.isBaby()) return;
        double d = player.distanceTo(animal);
        float s = amount * (float) Mth.clamp(1.0D - d / 28.0D, 0.0D, 1.0D);
        if (s <= 0.02F) return;
        if (!player.onGround()) s *= 0.3F;                     // (in the air you only hear it)
        strength = Math.max(strength * decay(), s);
        startTick = player.level().getGameTime();
    }

    private static float decay() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return 0.0F;
        float age = player.level().getGameTime() - startTick;
        return Mth.clamp(1.0F - age / 20.0F, 0.0F, 1.0F);
    }

    /**
     * The camera shake to add this frame (loader glue: NeoForge / Forge ViewportEvent.ComputeCameraAngles, Fabric mixins
     * on the camera): adds to {@code angles} = {pitch, yaw, roll} in degrees.
     * @return false: no shake right now (angles untouched)
     */
    public static boolean addShake(float partialTick, float[] angles) {
        if (strength <= 0.0F) return false;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            strength = 0.0F;
            return false;
        }
        float age = player.level().getGameTime() - startTick + partialTick;
        if (age > 20.0F) {
            strength = 0.0F;
            return false;
        }
        float k = strength * (1.0F - age / 20.0F);
        k *= k;
        float jolt = age < 3.0F ? (3.0F - age) / 3.0F : 0.0F;
        angles[0] += (Mth.sin(age * 2.9F) * 1.4F + jolt * 2.5F) * k;
        angles[2] += Mth.sin(age * 2.3F + 1.0F) * 1.1F * k;
        angles[1] += Mth.sin(age * 3.7F + 2.0F) * 0.6F * k;
        return true;
    }
}
