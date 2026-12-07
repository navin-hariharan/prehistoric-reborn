package com.prehistoricreborn.client;

import com.prehistoricreborn.entity.sauropod.SauropodDinosaur;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/**
 * The ground shakes: when a sauropod comes down from rearing up (SauropodDinosaur#thud), the camera of a player close
 * by jolts and trembles for a moment - stronger the closer they stand (none beyond ~28 blocks). The giants' footfalls
 * make it tremble a little too ({@link #tremor}, from FootstepFX).
 */
public final class SauropodThudShake {
    private static float strength;
    private static long startTick;
    /** The world the shake started in: another world (or the clock running backwards) ends it. */
    private static Level shakeLevel;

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
        start(player, s);
    }

    /** A tremor of this strength (0..1) under the local player's feet, now (a giant's footfall close by). */
    public static void tremor(float s) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || s <= 0.01F) return;
        if (!player.onGround()) s *= 0.3F;
        start(player, s);
    }

    private static void start(LocalPlayer player, float s) {
        float left = strength * decay();
        if (s < left) return;
        strength = s;
        startTick = player.level().getGameTime();
        shakeLevel = player.level();
    }

    private static float decay() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.level() != shakeLevel) return 0.0F;
        float age = player.level().getGameTime() - startTick;
        if (age < 0.0F) return 0.0F;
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
        if (age > 20.0F || age < 0.0F || player.level() != shakeLevel) {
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
