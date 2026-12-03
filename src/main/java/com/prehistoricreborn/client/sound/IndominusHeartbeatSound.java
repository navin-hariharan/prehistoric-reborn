package com.prehistoricreborn.client.sound;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

import java.util.function.BooleanSupplier;

/**
 * Client: the slow, heavy heartbeat of a resting or healing Indominus. Loops while IndominusRex#wantsHeartbeat holds,
 * follows the animal's chest, fades in and out, and beats faster after exertion (pitch).
 */
public final class IndominusHeartbeatSound extends AbstractTickableSoundInstance {
    /** Only start it for animals this close to the listener. */
    private static final double START_RANGE = 28.0D;

    private final IndominusRex rex;
    private float fade;

    private IndominusHeartbeatSound(IndominusRex rex) {
        super(ModSounds.INDOMINUS_HEARTBEAT.get(), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.rex = rex;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.01F;
        this.follow();
    }

    /** IndominusRex.heartbeatStarter: start one (if the listener is close enough); returns "still playing?". */
    public static BooleanSupplier start(IndominusRex rex) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.distanceToSqr(rex) > START_RANGE * START_RANGE) return () -> false;
        IndominusHeartbeatSound sound = new IndominusHeartbeatSound(rex);
        mc.getSoundManager().play(sound);
        return () -> !sound.isStopped();
    }

    private void follow() {
        float s = this.rex.sizeScale() / IndominusRex.MODEL_SCALE;
        this.x = this.rex.getX();
        this.y = this.rex.getY() + 2.6D * s;
        this.z = this.rex.getZ();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (this.rex.isRemoved() || !this.rex.isAlive()) {
            this.stop();
            return;
        }
        IndominusAnimState anim = this.rex.getAnimState();
        boolean want = this.rex.wantsHeartbeat(anim);
        this.fade = Mth.clamp(this.fade + (want ? 0.05F : -0.04F), 0.0F, 1.0F);
        if (this.fade <= 0.0F && !want) {
            this.stop();
            return;
        }
        this.volume = Math.max(0.001F, this.fade * (this.rex.isBaby() ? 0.45F : 1.0F));
        this.pitch = this.rex.heartbeatPitch(anim);
        this.follow();
    }
}
