package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.effect.DilophosaurusVenomEffect;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * A gob of the Dilophosaurus' black venom, spat at the face. It flies in a low arc trailing black droplets; on a
 * creature it splashes over the head: blindness, nausea, slowness and weakness (and, for a player, the venom
 * splattered over the screen, dripping down it - the DILOPHOSAURUS_VENOM effect). A raised shield in the way takes it
 * instead. Water washes it out of the air; a block catches it with a splash.
 */
public class VenomSpit extends Projectile {
    private static final DustParticleOptions DROP = new DustParticleOptions(new Vector3f(0.05F, 0.05F, 0.05F), 1.1F);
    private static final DustParticleOptions SHEEN = new DustParticleOptions(new Vector3f(0.12F, 0.16F, 0.1F), 0.7F);

    public VenomSpit(EntityType<? extends VenomSpit> type, Level level) {
        super(type, level);
    }

    public VenomSpit(Level level, LivingEntity spitter, Vec3 mouth) {
        this(ModEntities.VENOM_SPIT.get(), level);
        this.setOwner(spitter);
        this.setPos(mouth.x, mouth.y, mouth.z);
    }

    //#if MC >= 12005
    @Override
    //#endif
    protected double getDefaultGravity() {
        return 0.04D;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 v = this.getDeltaMovement();
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) this.onHit(hit);
        if (this.isRemoved()) return;
        double nx = this.getX() + v.x;
        double ny = this.getY() + v.y;
        double nz = this.getZ() + v.z;
        this.updateRotation();
        if (this.level().isClientSide()) {                         // the black venom trailing droplets
            for (int i = 0; i < 3; i++) {
                double f = i / 3.0D;
                this.level().addParticle(i == 0 ? SHEEN : DROP, this.getX() - v.x * f, this.getY() - v.y * f, this.getZ() - v.z * f,
                        0.0D, 0.0D, 0.0D);
            }
            if (this.random.nextInt(3) == 0) {
                this.level().addParticle(ParticleTypes.SQUID_INK, this.getX(), this.getY(), this.getZ(), v.x * 0.1D, -0.02D, v.z * 0.1D);
            }
        }
        if (this.isInWaterOrBubble() || this.tickCount > 60) {
            this.discard();
            return;
        }
        this.setDeltaMovement(v.scale(0.99D));
        //#if MC >= 12005
        this.applyGravity();
        //#else
        //$$ if (!this.isNoGravity()) this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -this.getDefaultGravity(), 0.0D));
        //#endif
        this.setPos(nx, ny, nz);
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target)                                         // never its own kind (nor its body parts)
                && !(com.prehistoricreborn.platform.Services.PLATFORM.partOwner(target) instanceof Dilophosaurus);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (this.level().isClientSide()) return;
        Entity e = result.getEntity();
        e = com.prehistoricreborn.platform.Services.PLATFORM.partOwner(e);
        Entity owner = this.getOwner();
        splash(this.position());
        if (!(e instanceof LivingEntity target)) {
            this.discard();
            return;
        }
        // a raised shield, facing the spit, takes the venom
        if (target instanceof Player p && p.isBlocking() && facing(p, this.getDeltaMovement())) {
            this.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.8F, 1.2F);
            ModLog.debug("{} caught the venom on a shield", ModLog.who(p));
            this.discard();
            return;
        }
        DamageSource source = owner instanceof LivingEntity le ? this.damageSources().mobProjectile(this, le) : this.damageSources().generic();
        target.hurt(source, 2.0F);
        venom(target, owner);
        this.discard();
    }

    /** The venom in the eyes. */
    public static void venom(LivingEntity target, Entity owner) {
        if (!IndominusConfig.diloSpit()) return;
        int t = DilophosaurusVenomEffect.DURATION;
        target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, t - 40, 0), owner);
        target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, t + 60, 0), owner);           // nausea
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, t, 1), owner);
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, t + 40, 0), owner);
        target.addEffect(new MobEffectInstance(ModEffects.DILOPHOSAURUS_VENOM.delegate(), t, 0, false, false, true), owner);
        target.level().playSound(null, target.getX(), target.getEyeY(), target.getZ(), SoundEvents.SLIME_SQUISH_SMALL,
                SoundSource.HOSTILE, 1.0F, 0.7F);
        ModLog.info("{} gets the venom in the eyes{} - blinded, sick, slowed and weakened", ModLog.who(target),
                owner != null ? " from " + ModLog.who(owner) : "");
    }

    private static boolean facing(Player p, Vec3 incoming) {
        Vec3 look = p.getViewVector(1.0F);
        Vec3 from = incoming.lengthSqr() < 1.0E-6D ? look.reverse() : incoming.normalize().reverse();
        return look.dot(from) > 0.35D;
    }

    private void splash(Vec3 at) {
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(DROP, at.x, at.y, at.z, 14, 0.25D, 0.25D, 0.25D, 0.02D);
            server.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y, at.z, 6, 0.2D, 0.2D, 0.2D, 0.02D);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            splash(result.getLocation());
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SLIME_SQUISH_SMALL, SoundSource.HOSTILE, 0.6F, 0.8F);
            this.discard();
        }
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.setDeltaMovement(packet.getXa(), packet.getYa(), packet.getZa());
    }
}
