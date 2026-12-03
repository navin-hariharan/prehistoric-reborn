/*
 * Adapted from Citadel by Alexthe666 - https://github.com/AlexModGuy/Citadel
 *   original file: com/github/alexthe666/citadel/client/model/ModelAnimator.java   (Citadel 2.3.3, Minecraft 1.19.3 Forge)
 *   original author(s): Alexthe666
 * Licensed under the GNU Lesser General Public License v3.0 - see the "Appendix A: GNU Lesser General Public License v3.0" section of LICENSE.md in the mod jar / repository.
 *
 * Modifications for Prehistoric Reborn (also LGPL-3.0):
 *   - relocated to package com.prehistoricreborn.lib.citadel so it can never clash with an installed Citadel
 *     (no shared class names, mod id, network channel, mixins or registries); no dependency on Citadel
 *   - ported to Minecraft 1.21.1 / NeoForge 21.1
 *   - animates vanilla ModelPart instead of Citadel's AdvancedModelBox (xRot/yRot/zRot, x/y/z)
 *   - the partial tick is passed to update() instead of reading Minecraft.getFrameTime()
 *   - added scale(): multiplies every keyframe delta by a weight (used to fade animations out on death)
 */
package com.prehistoricreborn.lib.citadel.client.model;

import com.prehistoricreborn.lib.citadel.animation.Animation;
import com.prehistoricreborn.lib.citadel.animation.IAnimatedEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;

/**
 * Keyframe animator: describe an animation as a sequence of keyframes (rotate / move parts), and it eases
 * (sine in/out) between them based on the entity's current animation tick.
 * <pre>
 *   animator.update(entity, partialTick);
 *   if (animator.setAnimation(ROAR)) {
 *       animator.startKeyframe(10); animator.rotate(head, -0.5F, 0, 0); animator.endKeyframe();
 *       animator.setStaticKeyframe(20);
 *       animator.resetKeyframe(8);
 *   }
 * </pre>
 *
 * @author Alexthe666 (Citadel)
 */
public class ModelAnimator {
    private int tempTick;
    private int prevTempTick;
    private boolean correctAnimation;
    private IAnimatedEntity entity;
    private float partialTick;
    private float weight = 1.0F;
    private final Map<ModelPart, Transform> transformMap = new HashMap<>();
    private final Map<ModelPart, Transform> prevTransformMap = new HashMap<>();

    public static ModelAnimator create() {
        return new ModelAnimator();
    }

    public IAnimatedEntity getEntity() {
        return this.entity;
    }

    /**
     * Update the animations of this model (call once per frame before the keyframe definitions).
     */
    public void update(IAnimatedEntity entity, float partialTick) {
        this.tempTick = this.prevTempTick = 0;
        this.correctAnimation = false;
        this.entity = entity;
        this.partialTick = partialTick;
        this.weight = 1.0F;
        this.transformMap.clear();
        this.prevTransformMap.clear();
    }

    /** Multiplies all following keyframe deltas (Prehistoric Reborn addition). */
    public void scale(float weight) {
        this.weight = weight;
    }

    /**
     * Start defining an animation.
     *
     * @return true if it's the entity's current animation
     */
    public boolean setAnimation(Animation animation) {
        this.tempTick = this.prevTempTick = 0;
        this.correctAnimation = this.entity.getAnimation() == animation;
        return this.correctAnimation;
    }

    public void startKeyframe(int duration) {
        if (!this.correctAnimation) {
            return;
        }
        this.prevTempTick = this.tempTick;
        this.tempTick += duration;
    }

    /** Hold the previous keyframe's pose for {@code duration} ticks. */
    public void setStaticKeyframe(int duration) {
        this.startKeyframe(duration);
        this.endKeyframe(true);
    }

    /** Ease back to the default pose over {@code duration} ticks. */
    public void resetKeyframe(int duration) {
        this.startKeyframe(duration);
        this.endKeyframe();
    }

    /** Rotate a part in the current keyframe (relative, radians). */
    public void rotate(ModelPart box, float x, float y, float z) {
        if (!this.correctAnimation) {
            return;
        }
        this.getTransform(box).addRotation(x, y, z);
    }

    /** Move a part's pivot in the current keyframe (relative, model units). */
    public void move(ModelPart box, float x, float y, float z) {
        if (!this.correctAnimation) {
            return;
        }
        this.getTransform(box).addOffset(x, y, z);
    }

    private Transform getTransform(ModelPart box) {
        return this.transformMap.computeIfAbsent(box, b -> new Transform());
    }

    public void endKeyframe() {
        this.endKeyframe(false);
    }

    private void endKeyframe(boolean stationary) {
        if (!this.correctAnimation) {
            return;
        }
        int animationTick = this.entity.getAnimationTick();

        if (animationTick >= this.prevTempTick && animationTick < this.tempTick) {
            if (stationary) {
                for (Map.Entry<ModelPart, Transform> e : this.prevTransformMap.entrySet()) {
                    apply(e.getKey(), e.getValue(), this.weight);
                }
            } else {
                float tick = (animationTick - this.prevTempTick + this.partialTick) / (this.tempTick - this.prevTempTick);
                float inc = Mth.sin((float) (Mth.clamp(tick, 0.0F, 1.0F) * Math.PI / 2.0F));
                float dec = 1.0F - inc;
                for (Map.Entry<ModelPart, Transform> e : this.prevTransformMap.entrySet()) {
                    apply(e.getKey(), e.getValue(), dec * this.weight);
                }
                for (Map.Entry<ModelPart, Transform> e : this.transformMap.entrySet()) {
                    apply(e.getKey(), e.getValue(), inc * this.weight);
                }
            }
        }

        if (!stationary) {
            this.prevTransformMap.clear();
            this.prevTransformMap.putAll(this.transformMap);
            this.transformMap.clear();
        }
    }

    private static void apply(ModelPart box, Transform t, float f) {
        box.xRot += f * t.getRotationX();
        box.yRot += f * t.getRotationY();
        box.zRot += f * t.getRotationZ();
        box.x += f * t.getOffsetX();
        box.y += f * t.getOffsetY();
        box.z += f * t.getOffsetZ();
    }
}
