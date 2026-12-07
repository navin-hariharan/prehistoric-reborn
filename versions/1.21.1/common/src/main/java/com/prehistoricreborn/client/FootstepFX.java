package com.prehistoricreborn.client;

import com.prehistoricreborn.entity.IndominusRex;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

/**
 * Footfalls you can read with your ears (client). Every step is a positional (mono) sound at the foot that came down -
 * left or right of the body - so its direction comes through the speakers, and it is layered by distance:
 * <ul>
 *   <li><b>The step itself</b> (entity.&lt;animal&gt;.step: 8 variants, the giants with a deep sub-bass impact under them).
 *       Its loudness falls off with distance (16 blocks for a small animal, 28 for a heavy one, 48 for a giant).</li>
 *   <li><b>The ground</b>: the block's own step sound under it (grass rustles, gravel crunches, planks knock), quietly,
 *       deeper for a heavier animal.</li>
 *   <li><b>The far layer</b> (entity.&lt;animal&gt;.step_far, for the heavy and the giant): only the low end and a rolling
 *       tail - the way a footfall sounds from far off - faded in as the listener gets further away, heard up to ~70
 *       blocks for a big animal and ~160+ for a giant. So: crisp and sharp = close; a dull, deep boom = far.</li>
 *   <li><b>The giants</b> (adult hitbox w x w x h of 26 or more: the T. rex and its kind, the sauropods...): the ground
 *       trembles under the player close by (a small camera tremor) and still water near the player ripples with each
 *       step - you feel it coming before you see it.</li>
 * </ul>
 */
public final class FootstepFX {
    /** The weights at which the far layer and the giants' effects start (IndominusRex#footstepWeight). */
    public static final float HEAVY = 7.0F, GIANT = 26.0F;
    private static final Map<ResourceLocation, SoundEvent> FAR = new HashMap<>();
    private static final SoundEvent NONE = SoundEvent.createVariableRangeEvent(ResourceLocation.withDefaultNamespace("none"));

    private FootstepFX() {
    }

    public static void init() {
        IndominusRex.footstepPlayer = FootstepFX::play;
    }

    private static void play(IndominusRex rex, double x, double y, double z, float strength, SoundEvent sound, float volume, float pitch) {
        Level level = rex.level();
        Minecraft mc = Minecraft.getInstance();
        SoundSource source = rex.getSoundSource();
        // 1. the step
        level.playLocalSound(x, y, z, sound, source, volume, pitch, false);
        float weight = rex.footstepWeight();
        Vec3 ear = mc.gameRenderer.getMainCamera().getPosition();
        double d = ear.distanceTo(new Vec3(x, y, z));
        // 2. the ground under it
        BlockPos under = BlockPos.containing(x, y - 0.2D, z);
        BlockState ground = level.getBlockState(under);
        if (!ground.isAir() && level.getFluidState(BlockPos.containing(x, y + 0.1D, z)).isEmpty() && d < 24.0D) {
            SoundType type = ground.getSoundType();
            float heavy = Mth.clamp(weight / GIANT, 0.0F, 1.0F);
            level.playLocalSound(x, y, z, type.getStepSound(), source, (0.15F + 0.35F * heavy) * type.getVolume() * (0.6F + 0.4F * strength),
                    type.getPitch() * (1.0F - 0.35F * heavy) * (0.9F + 0.1F * strength), false);
        }
        if (weight < HEAVY || rex.isBaby()) return;
        // 3. the far layer, faded in with distance
        boolean giant = weight >= GIANT;
        SoundEvent far = farOf(mc, sound);
        if (far != null) {
            float g = smooth((float) ((d - (giant ? 6.0D : 4.0D)) / (giant ? 26.0D : 16.0D)));
            if (g > 0.02F) {
                level.playLocalSound(x, y, z, far, source, g * (0.75F + 0.25F * strength) * (giant ? 1.25F : 1.0F),
                        pitch * (0.95F + 0.1F * rex.getRandom().nextFloat()), false);
            }
        }
        if (!giant) return;
        // 4. the giants: the ground trembles, still water ripples
        float size = Mth.clamp((weight - 20.0F) / 80.0F, 0.18F, 1.0F);
        double reach = 30.0D + 10.0D * size;
        if (d < reach) {
            float near = (float) (1.0D - d / reach);
            SauropodThudShake.tremor(size * near * near * (0.35F + 0.25F * strength) * (rex.isCharging() ? 1.4F : 1.0F));
        }
        if (d < reach + 10.0D && mc.player != null) ripples(level, mc.player.blockPosition(), (float) (1.0D - d / (reach + 10.0D)), rex.getRandom());
    }

    /** The water near the player trembles: little rings on the still surfaces round them. */
    private static void ripples(Level level, BlockPos at, float k, RandomSource r) {
        int n = Mth.ceil(6.0F * k);
        for (int i = 0; i < n * 3 && n > 0; i++) {
            BlockPos p = at.offset(r.nextInt(11) - 5, r.nextInt(5) - 2, r.nextInt(11) - 5);
            if (!level.getFluidState(p).is(FluidTags.WATER) || !level.getBlockState(p.above()).isAir()) continue;
            double h = p.getY() + level.getFluidState(p).getHeight(level, p);
            level.addParticle(ParticleTypes.SPLASH, p.getX() + r.nextDouble(), h + 0.02D, p.getZ() + r.nextDouble(), 0.0D, 0.04D, 0.0D);
            if (--n <= 0) break;
        }
    }

    /** entity.x.step -> entity.x.step_far, if the resource packs have it (null otherwise). */
    private static SoundEvent farOf(Minecraft mc, SoundEvent step) {
        ResourceLocation loc = step.getLocation();
        SoundEvent far = FAR.computeIfAbsent(loc, l -> {
            ResourceLocation f = l.withPath(l.getPath() + "_far");
            return mc.getSoundManager().getSoundEvent(f) != null ? SoundEvent.createVariableRangeEvent(f) : NONE;
        });
        return far == NONE ? null : far;
    }

    /** Clears the cache (resource reload: the packs may add or drop far layers). */
    public static void clear() {
        FAR.clear();
    }

    private static float smooth(float t) {
        t = Mth.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }
}
