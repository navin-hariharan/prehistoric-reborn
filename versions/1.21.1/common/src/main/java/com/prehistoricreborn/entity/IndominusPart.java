package com.prehistoricreborn.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.prehistoricreborn.platform.PartEntityBase;
import org.jetbrains.annotations.Nullable;

/**
 * One hitbox of the multipart Indominus (head, neck, tail sections), like the Ender Dragon's parts. Lets players hit
 * and shoot the head or tail of a 16-block animal, and gives the head a real volume that cannot pass through walls
 * (see IndominusRex#move). Damage goes to the parent, scaled per part (the head is a weak spot).
 */
public class IndominusPart extends PartEntityBase<IndominusRex> {
    public final String name;
    /** Offsets in blocks for an adult (scaled by size): forward along the body, up from the feet. */
    public float forward;
    public float up;
    public final float damageScale;
    private final float width;
    private final float height;
    private float scale = 1.0F;

    public IndominusPart(IndominusRex parent, String name, float forward, float up, float width, float height, float damageScale) {
        super(parent);
        this.name = name;
        this.forward = forward;
        this.up = up;
        this.width = width;
        this.height = height;
        this.damageScale = damageScale;
        this.refreshDimensions();
    }

    /** Hatchlings: shrink the hitbox with the model. */
    void setScale(float scale) {
        if (Math.abs(scale - this.scale) > 1.0E-3F) {
            this.scale = scale;
            this.refreshDimensions();
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    //#if MC >= 12106
    //$$ @Override
    //$$ protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) {
    //$$ }
    //$$
    //$$ @Override
    //$$ protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) {
    //$$ }
    //#else
    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
    //#endif

    @Override
    public boolean isPickable() {
        return true;
    }

    @Nullable
    @Override
    public ItemStack getPickResult() {
        return this.getParent().getPickResult();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source)) return false;
        return this.getParent().hurtFromPart(this, source, amount);
    }

    /** Right-clicking the head or tail counts as clicking the animal (feeding it meat, name tags, leads...). */
    @Override
    //#if MC >= 260100
    //$$ public InteractionResult interact(Player player, InteractionHand hand, net.minecraft.world.phys.Vec3 location) {
    //$$     return this.getParent().interact(player, hand, location);
    //$$ }
    //#else
    public InteractionResult interact(Player player, InteractionHand hand) {
        return this.getParent().interact(player, hand);
    }
    //#endif

    @Override
    public boolean is(Entity entity) {
        return this == entity || this.getParent() == entity;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(this.width * this.scale, this.height * this.scale);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }
}
