package com.prehistoricreborn.entity;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.lib.citadel.animation.Animation;
import com.prehistoricreborn.lib.citadel.animation.IAnimatedEntity;
/** Test double with exactly the members the animation code reads (and a plant-eater's feeding values, set directly). */
public class IndominusRex implements IAnimatedEntity, com.prehistoricreborn.entity.herbivore.FeedingPose {
    public static final float MODEL_SCALE = 1.2F;
    public static final float BABY_SCALE = 0.3F;
    public static final int DEATH_TICKS = 60;
    public double x, y, z, xo, yo, zo;
    public float yBodyRot, yBodyRotO;
    public int deathTime, tickCount;
    public boolean baby, ground = true, charging, stalking;
    public float alert, boldness = 0.5F, curiosity = 0.5F;
    public IndominusState state = IndominusState.IDLE;
    private IndominusAnimState anim;
    private Animation animation = NO_ANIMATION;
    private int animationTick;
    // ---- FeedingPose (the feeding layer): aim 0 = no plant
    public float feedAim; public float[] feedAt = {0F, 24F, -20F}; public float meal; public int feedStyle;
    public float feedAim(float pt) { return feedAim; }
    public boolean feedTarget(float pt, float[] out) { if (feedAim <= 0F) return false; out[0] = feedAt[0]; out[1] = feedAt[1]; out[2] = feedAt[2]; return true; }
    public float mealTime(float pt) { return meal + pt; }
    public int feedStyle() { return feedStyle; }
    public double getX() { return x; } public double getY() { return y; } public double getZ() { return z; }
    public boolean onGround() { return ground; }
    public boolean water; public double fluid;
    public boolean isSwimmingDeep() { return water && fluid > 2.0; }
    // ---- swimming (entity/swim): the body plan's stroke pattern, under the surface, the water's depth / swim depth
    public com.prehistoricreborn.entity.swim.SwimStyle style = com.prehistoricreborn.entity.swim.SwimStyle.THEROPOD;
    public boolean under; public float depth, sink;
    public float swimSinkPx() { return sink; }
    public com.prehistoricreborn.entity.swim.SwimStyle swimStyle() { return style; }
    public boolean isInWater() { return water; }
    public boolean isUnderWater() { return water && under; }
    public float waterDepthRatio() { return water ? depth : 0F; }
    public boolean climbing;
    public boolean isWallClimbing() { return climbing; }
    public boolean holding, knuckle;
    public boolean isHoldingPrey() { return holding; }
    public boolean knuckleWalks() { return knuckle; }
    public boolean jaws;
    public boolean holdsInJaws() { return jaws; }
    public boolean feigning, low, lowStalker;
    public boolean isFeigning() { return feigning; }
    public boolean frill;
    public boolean isFrillFlared() { return frill; }
    public boolean armFan; public float crest = 1.0F;
    public boolean fansArms() { return armFan; }
    public float crestScale() { return crest; }
    public float peering;
    public float peeringAt() { return peering; }
    public boolean flying, gliding, diving;
    public boolean isFlying() { return flying; }
    public boolean isGliding() { return gliding; }
    public float wingbeat = 1.0F;
    public float wingbeatRate() { return wingbeat; }
    public boolean isDiving() { return diving; }
    public boolean isCrouchedLow() { return low; }
    public int leap;
    public int leapPhase() { return leap; }
    public boolean stalksLow() { return lowStalker; }
    public boolean isBaby() { return baby; }
    public float sizeScale() { return MODEL_SCALE * (baby ? BABY_SCALE : 1.0F); }
    public IndominusState getBehaviourState() { return state; }
    public boolean isCharging() { return charging; }
    public boolean isStalking() { return stalking; }
    public boolean camo;
    public boolean isCamouflaged() { return camo; }
    public boolean revealing;
    public boolean isRevealing() { return revealing; }
    public float getAlertLevel() { return alert; }
    public float getBoldness() { return boldness; }
    public float getCuriosity() { return curiosity; }
    public IndominusAnimState getAnimState() { if (anim == null) anim = new IndominusAnimState(this); return anim; }
    public int getAnimationTick() { return animationTick; }
    public void setAnimationTick(int t) { animationTick = t; }
    public Animation getAnimation() { return animation; }
    public void setAnimation(Animation a) { animation = a == null ? NO_ANIMATION : a; }
    public Animation[] getAnimations() { return IndominusAction.BODY_ANIMATIONS; }
    public void broadcastAnimation(int index) { }
    public float keyframeProgress(IndominusAction action, float pt) {
        if (animation != action.animation) return -1.0F;
        return Math.max(0F, Math.min(1F, (animationTick + pt) / action.duration));
    }
    /** Same logic as AnimationHandler.updateAnimations (which needs a real Entity). */
    public void updateAnimations() {
        if (animation != NO_ANIMATION) {
            if (animationTick < animation.getDuration()) animationTick++;
            if (animationTick >= animation.getDuration()) { animationTick = 0; animation = NO_ANIMATION; }
        }
    }
}
