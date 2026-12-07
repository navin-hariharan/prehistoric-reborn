package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.PachycephalosaurusBarrierGoal;
import com.prehistoricreborn.entity.ai.PachycephalosaurusContestGoal;
import com.prehistoricreborn.entity.anim.PachyRamAnim;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.sound.NoiseCallGate;
import com.prehistoricreborn.entity.sound.SoundKind;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Pachycephalosaurus wyomingensis, the "thick-headed lizard" of the latest Cretaceous (Hell Creek and Lance formations):
 * a stocky biped about 4.5 m long and ~450 kg, its skull roof a dome of solid bone up to 25 cm thick, ringed with bony
 * knobs. Built on the shared herbivore brain ({@link HerbivoreDinosaur}: grazing, a small herd, keeping watch,
 * defending its calves, territory, imprinting) - with the HEADBUTT as its weapon - on the shared biped rig (its own
 * model, like the Gallimimus). Its own:
 * <ul>
 *   <li><b>The dome ram</b> (The Lost World: the dome-head the InGen hunters round up rams their vehicles and the men
 *       trying to catch it): it lowers its head and charges; the dome hits with a crack of bone - a heavy blow and a
 *       huge knockback (players are thrown off their feet and dazed). It knocks riders out of boats, minecarts and
 *       saddles and dents the vehicle (a few rams wreck it); a raised shield is battered aside (disabled). Up close it
 *       butts with short, hard jabs.</li>
 *   <li><b>Through the wall</b> (Fallen Kingdom: Stiggy, let out of its cell, rams through the wall and bowls the
 *       guards over): charging, it smashes through weak walls in its way - planks, glass, doors, fences, mud brick
 *       (#prehistoricreborn:pachycephalosaurus_rammable; mobGriefing permitting). Stone stops it: it reels from the
 *       impact (staggers).</li>
 *   <li><b>No hiding from it</b> ({@link PachycephalosaurusBarrierGoal}, Stiggy and the Lost World dome-head): taunt it -
 *       hit it, shoot or throw anything at it (even a snowball), keep coming after its warning, or make a loud noise
 *       near it - and it holds a grudge. Run into a house or behind a fence and it comes after you: it walks up to the
 *       door, sizes it up, paws the ground, backs off and charges, ramming it again and again (the wood cracks a little
 *       more each time) until it bursts through, barges in through the doorway and chases you room to room (the next
 *       door you shut goes the same way). A loud noise from the other side of a door
 *       or fence (a bell, a goat horn, a note block) brings it through the same way. mobGriefing off: it presses doors,
 *       gates and trapdoors open with its dome instead, and never breaks a block.</li>
 *   <li><b>Territorial</b>: come too close to an adult (closer still with calves about) and it warns you off - head
 *       down, dome to the front, snorting, pawing the ground - then rams you if you keep coming.</li>
 *   <li><b>Head-butting contests</b> (palaeontology: the healed lesions on real domes, and the long debate over head-
 *       to-head versus flank butting): now and then two adult males square up, back off and run at each other, domes
 *       meeting with a crack heard far off - again and again - or shove and butt at each other's flanks, until one
 *       gives way ({@link PachycephalosaurusContestGoal}).</li>
 *   <li><b>The thick skull</b>: blows and shots from the front glance off the dome (a share of the damage is turned
 *       aside).</li>
 *   <li><b>A browser</b> (the small, leaf-shaped teeth): it crops low plants and leaves and loves fruit and seeds -
 *       berries, apples, melon. It never hunts.</li>
 *   <li><b>Prey</b>: a hungry big hunter takes a calf, or a lone or weak adult - and gets rammed for it.</li>
 *   <li>Not tameable; a calf imprints on whoever hatches or feeds it (the herbivores' imprinting), as Camp
 *       Cretaceous' kids befriended their dinosaurs.</li>
 *   <li>Four skins: Lost World (the film's brown with slate-blue bands), Hell Creek, Crimson Crown (a display dome
 *       flushed red) and Badlands.</li>
 * </ul>
 */
public class Pachycephalosaurus extends HerbivoreDinosaur {

    /** Renderer scale: hips ~1.4 blocks up, the top of the dome ~2.2 blocks up, ~4.8 blocks from beak to tail tip. */
    public static final float PACHY_MODEL_SCALE = 0.5F;
    /** The colour schemes, by variant id (textures/entity/pachycephalosaurus/<name>.png). */
    public static final String[] VARIANT_NAMES = {"lost_world", "hell_creek", "crimson_crown", "badlands"};
    /** What a charging Pachycephalosaurus smashes through (data-driven). */
    public static final TagKey<Block> RAMMABLE = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "pachycephalosaurus_rammable"));
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/pachycephalosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/pachycephalosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    // ---- the ram
    /** Vehicles already rammed in this charge (each is hit once per charge). */
    private final Set<Integer> rammedThisCharge = new HashSet<>();
    private int wallCrackCooldown;
    // ---- the barrier sequence (PachycephalosaurusBarrierGoal): the synced phase, its client timing, the grudge, noises
    /** Low 4 bits: the {@link PachyRamAnim} phase; high bits: the impact's weight class. */
    private static final EntityDataAccessor<Byte> DATA_BARRIER = SynchedEntityData.defineId(Pachycephalosaurus.class, EntityDataSerializers.BYTE);
    /** Barrier blocks it goes through (data-driven): doors, gates, trapdoors, fences, walls, panes, bars. */
    public static final TagKey<Block> BARRIERS = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "pachycephalosaurus_barriers"));
    /** Client: the barrier sequence's timing for the poses (PachycephalosaurusPoser). */
    public final PachyRamAnim ramAnim = new PachyRamAnim();
    /** The player it holds a grudge against, until (game time). Saved. */
    @Nullable
    private UUID grudge;
    private String grudgeName = "";
    private long grudgeUntil;
    /** The last loud noise it heard (a bell, a goat horn, a note block) and when. */
    @Nullable
    private Vec3 noisePos;
    private long noiseAt;
    private String noiseName = "";
    /** When it last heard a loud noise (set before the shared hearing reacts, so the first call is already counted). */
    private long loudNoiseAt = NoiseCallGate.never();
    /** Where it last stopped to listen (a noise far from it is a new one). */
    @Nullable
    private Vec3 listenedAt;
    /** Its angry calls at what it hears: at most one per noiseCallCooldownSeconds, a herd taking turns. */
    private final NoiseCallGate noiseGate = new NoiseCallGate();
    /** Above 0 while the shared hearing (IndominusRex#onHeard) reacts to a sound: whatever it calls then is a reaction to a noise. */
    private int hearing;
    /** Working on a barrier (the goal is running): no instant smashing, no head-against-the-wall stop. */
    private boolean barrierBusy;
    /** Just through a doorway / gap: the head box doesn't snag on the frame for a moment. */
    private int throughTicks;
    /** The barrier it is working on (so the rest of the herd leave that one to it). */
    @Nullable
    private BlockPos barrierTarget;
    // ---- contests (PachycephalosaurusContestGoal)
    @Nullable
    private Pachycephalosaurus contestPartner;
    private int contestCooldown = 1200;

    public Pachycephalosaurus(EntityType<? extends Pachycephalosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        // the domed head on the short neck, the long stiff tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.8F, 3.5F);
        this.placePart("neck", 2.6F, 2.9F);
        this.placePart("tail_base", -1.9F, 2.6F);
        this.placePart("tail_mid", -4.0F, 2.6F);
        this.placePart("tail_tip", -6.1F, 2.6F);
    }

    public static AttributeSupplier.Builder createPachycephalosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)          // a quick, stocky runner (see IndominusRex SPEED_*)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // its own contests (backing off and running at each other) instead of the herbivores' shoving match
        this.goalSelector.addGoal(4, new PachycephalosaurusContestGoal(this));
        // after whoever taunted it - through the door they hid behind - and after loud noises
        this.goalSelector.addGoal(2, new PachycephalosaurusBarrierGoal(this));
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Pachycephalosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        int phase = this.getBarrierPhase();
        if (phase == PachyRamAnim.LISTEN) return name + " (listening)";
        if (phase == PachyRamAnim.NUDGE) return name + " (opening a door)";
        if (phase == PachyRamAnim.BARGE) return name + " (barging in)";
        if (phase != PachyRamAnim.NONE) return name + " (ramming a door)";
        if (this.isCharging()) return name + " (ramming)";
        if (this.contestPartner != null) return name + " (contest)";
        return name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
    }

    @Override
    public float modelScale() {
        return PACHY_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Small hands: it never claws. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    /** A short, stiff tail: no tail whip. */
    @Override
    public boolean canWhip(LivingEntity target) {
        return false;
    }

    // =========================================================================== the herbivore hooks

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.HEADBUTT;
    }

    @Override
    public boolean territorial() {
        return IndominusConfig.pachyTerritorial();
    }

    @Override
    public double warnRadius() {
        return IndominusConfig.pachyWarnRadius();
    }

    @Override
    public double chargeRadius() {
        return IndominusConfig.pachyWarnRadius() * 0.55D;
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.LOW_BROWSE;
    }

    /** Small groups (bonebeds of dome-heads are rare: probably small herds, or loners). */
    @Override
    public int maxHerdSize() {
        return 6;
    }

    @Override
    public double herdRadius() {
        return 12.0D;
    }

    /** (Its contests are its own: PachycephalosaurusContestGoal.) */
    @Override
    public boolean sparsWithRivals() {
        return false;
    }

    /** A full charging ram (x the attack damage). */
    @Override
    public float chargeDamage() {
        return 1.7F;
    }

    /** Plant food - and fruit and seeds (the leaf-shaped teeth of a browser that may have eaten fruit). */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || stack.is(Items.GLOW_BERRIES) || stack.is(Items.WHEAT_SEEDS) || stack.is(Items.MELON_SEEDS)
                || stack.is(Items.PUMPKIN_SEEDS) || stack.is(Items.BEETROOT_SEEDS) || stack.is(Items.SWEET_BERRIES)
                || stack.is(Items.GOLDEN_APPLE) || stack.is(Items.CHORUS_FRUIT);
    }

    // =========================================================================== the dome ram

    /** Charging, it smashes through weak walls (its own tag); otherwise nothing (doors are rammed down: see below). */
    @Override
    protected TagKey<Block> smashableTag() {
        // doors, gates and fences are rammed down (several rams: PachycephalosaurusBarrierGoal), they never just vanish
        // at a bump while it chases you; only a full charge in the open still bursts through a weak wall in its way
        if (this.barrierBusy || !this.isCharging() || this.inBuildingChase()) return BlockTags.LEAVES;
        return IndominusConfig.pachyRamWalls() ? RAMMABLE : super.smashableTag();
    }

    /**
     * After a player who is under a roof (or itself under one): a charge never smashes the walls of the house - it gets
     * in by the door (PachycephalosaurusBarrierGoal), and nothing but the barrier it rams is ever broken.
     */
    private boolean inBuildingChase() {
        return this.getTarget() instanceof Player p && (!this.isOutdoors(p) || !this.isOutdoors(this));
    }

    /**
     * The head box (IndominusRex: keeps a big animal's head out of walls) is off at a door (and for a moment after
     * going through: its head is right up against / inside the frame), and all the while it goes after the one it holds
     * a grudge against into a building: the box reaches 2.2 blocks up, higher than a doorway, so near a house it would
     * stop it short of every door - and wedge it, backing and turning, in front of an open one.
     */
    @Override
    protected boolean usesHeadCollision() {
        if (this.barrierBusy || this.throughTicks > 0) return false;
        return !(this.getTarget() instanceof Player p && this.grudge != null && p.getUUID().equals(this.grudge)
                && (!this.isOutdoors(p) || !this.isOutdoors(this)));
    }

    /** The full ram at the end of a charge: bone on bone - riders unseated, shields battered aside, thrown far. */
    @Override
    protected void gore(LivingEntity t) {
        ModLog.info("{} RAMS {}", ModLog.who(this), ModLog.who(t));
        this.playAction(IndominusAction.HEADBUTT);
        this.ram(t, this.chargeDamage(), (float) IndominusConfig.pachyRamKnockback(), true);
    }

    /** Up close: a short, hard butt with the dome. */
    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (action == IndominusAction.HEADBUTT) {
            if (this.isDeadOrDying()) return;
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.inArc(target, 8.0D, 55.0F, false)
                    && this.distanceTo(target) < 3.5D * s + 2.0D + target.getBbWidth() * 0.5D) {
                this.ram(target, 1.1F, (float) IndominusConfig.pachyRamKnockback() * 0.55F, false);
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** The dome strikes: unseat a rider (and dent the vehicle), batter a shield aside, hurt and throw. */
    protected void ram(LivingEntity t, float damageMul, float knockback, boolean full) {
        this.crack(t.position().add(this.position()).scale(0.5D).add(0.0D, this.getBbHeight() * 0.6D, 0.0D), full ? 1.6F : 0.9F);
        Vec3 dir = new Vec3(t.getX() - this.getX(), 0.0D, t.getZ() - this.getZ());
        dir = dir.lengthSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, this.getYRot()) : dir.normalize();
        Entity vehicle = t.getVehicle();
        if (vehicle != null && IndominusConfig.pachyRamVehicles() && !this.isBaby()) {
            ModLog.info("{} rams {} out of {}", ModLog.who(this), ModLog.who(t), vehicle.getType().toShortString());
            t.stopRiding();
            if (vehicle instanceof VehicleEntity v) this.dent(v, dir, full ? 1.6F : 0.8F);
            else vehicle.push(dir.x * 0.4D, 0.1D, dir.z * 0.4D);
        }
        if (t instanceof Player p && p.isBlocking() && !this.isBaby()) {
            // the shield takes it: it is battered aside (disabled, as an axe does) and only half the blow comes through
            p.getCooldowns().addCooldown(Items.SHIELD, full ? 100 : 60);
            p.stopUsingItem();
            this.level().broadcastEntityEvent(p, (byte) 30);
            knockback *= 0.6F;
        }
        this.hurtOne(t, damageMul, knockback);
        if (!t.isAlive() || this.isBaby()) return;
        this.afterRam(t, full);
        // thrown: off its feet (a player is tossed high - Stiggy flipping the guard)
        double up = full ? (t instanceof Player ? 0.75D : 0.5D) : 0.3D;
        t.push(dir.x * (full ? 0.6D : 0.3D), up, dir.z * (full ? 0.6D : 0.3D));
        t.hurtMarked = true;
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, full ? 60 : 30, full ? 2 : 1), this);
        if (full && t instanceof Player) t.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0), this);
    }

    /** After a ram lands on something still standing (the Stygimoloch's horns rake it). */
    protected void afterRam(LivingEntity t, boolean full) {
    }

    /** Bursting through a door it rammed down onto whoever hid behind it: the full ram. */
    public void ramThrough(LivingEntity t) {
        ModLog.info("{} bursts through onto {}", ModLog.who(this), ModLog.who(t));
        this.ram(t, this.chargeDamage(), (float) IndominusConfig.pachyRamKnockback(), true);
    }

    /** A boat, minecart or other vehicle rammed: dented (damaged - a few rams wreck it), shoved, its riders thrown out. */
    private void dent(VehicleEntity v, Vec3 dir, float amount) {
        if (!this.rammedThisCharge.add(v.getId()) && this.isCharging()) return;
        ModLog.info("{} DENTS {}", ModLog.who(this), v.getType().toShortString());
        v.ejectPassengers();
        v.hurt(this.damageSources().mobAttack(this), amount);
        v.push(dir.x * 0.9D, 0.25D, dir.z * 0.9D);
        v.hurtMarked = true;
        this.crack(v.position().add(0.0D, 0.5D, 0.0D), 1.4F);
    }

    /** The crack of the dome striking (bone on bone, wood, metal): the sound and a puff of dust. */
    public void crack(Vec3 at, float volume) {
        this.level().playSound(null, at.x, at.y, at.z, ModSounds.PACHY_RAM.get(), SoundSource.NEUTRAL, volume,
                0.9F + this.random.nextFloat() * 0.2F);
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 8, 0.3D, 0.3D, 0.3D, 0.2D);
            sl.sendParticles(ParticleTypes.POOF, at.x, at.y, at.z, 3, 0.2D, 0.2D, 0.2D, 0.02D);
        }
    }

    /** Charging: vehicles in its path are rammed (riders or not), and a wall it hits rings with the crack. */
    private void tickRam() {
        if (this.wallCrackCooldown > 0) this.wallCrackCooldown--;
        if (!this.isCharging()) {
            this.rammedThisCharge.clear();
            return;
        }
        if (this.isBaby()) return;
        Vec3 look = Vec3.directionFromRotation(0.0F, this.getYRot());
        if (IndominusConfig.pachyRamVehicles()) {
            for (VehicleEntity v : this.level().getEntitiesOfClass(VehicleEntity.class,
                    this.getBoundingBox().move(look.scale(0.8D)).inflate(0.4D, 0.0D, 0.4D), Entity::isAlive)) {
                if (this.rammedThisCharge.contains(v.getId())) continue;
                this.playAction(IndominusAction.HEADBUTT);
                this.dent(v, look, 1.6F);
            }
        }
        if (this.horizontalCollision && this.wallCrackCooldown <= 0 && !this.barrierBusy) {
            this.wallCrackCooldown = 12;
            this.crack(this.position().add(look.scale(this.getBbWidth() * 0.6D + 0.4D)).add(0.0D, this.getBbHeight() * 0.55D, 0.0D), 1.5F);
        }
    }

    // =========================================================================== contests

    @Nullable
    public Pachycephalosaurus getContestPartner() {
        return this.contestPartner;
    }

    public void setContestPartner(@Nullable Pachycephalosaurus partner) {
        this.contestPartner = partner;
    }

    public void setContestCooldown(int ticks) {
        this.contestCooldown = ticks;
    }

    /** Can it take part in a contest right now? (a healthy, idle adult male) */
    public boolean fitForContest() {
        return IndominusConfig.pachyContests() && this.isAlive() && !this.isBaby() && !this.isFemale() && this.contestPartner == null
                && this.contestCooldown <= 0 && this.getHealth() > this.getMaxHealth() * 0.75F && this.getTarget() == null
                && this.getBehaviourState() == IndominusState.IDLE && !this.isActionLocked() && !this.isInLove() && !this.isFleeing()
                && !this.isInWater();
    }

    /** A blow from a rival in a contest: a little damage, none of the reactions to an attack. */
    public void takeContestBlow(Pachycephalosaurus from, float amount) {
        this.rawHurt(this.damageSources().mobAttack(from), amount);
    }

    // =========================================================================== reactions

    /** The thick skull: blows and shots from the front glance off the dome. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        // hit, shot, or pelted with something harmless (a snowball, an egg): a taunt
        if (!this.level().isClientSide() && source.getEntity() instanceof Player p && this.isAlive()
                && (source.getDirectEntity() == p || IndominusConfig.pachyTauntByProjectiles())) {
            this.taunt(p, source.getDirectEntity() == p ? "hit it" : "shot / threw something at it");
        }
        if (!this.level().isClientSide() && !this.isBaby() && !source.is(DamageTypeTags.BYPASSES_ARMOR)) {
            Vec3 from = source.getSourcePosition();
            if (from != null && this.isFacing(from.x, from.z, 40.0F)) {
                amount *= (float) (1.0D - IndominusConfig.pachyDomeProtection());
            }
        }
        return super.hurt(source, amount);
    }

    // =========================================================================== taunts, the grudge and loud noises

    /**
     * A player taunted it (hit it, shot or threw something at it, ignored its warning, made a loud noise near it): it
     * holds a grudge for {@code grudgeSeconds} and comes after them - through the door they hide behind.
     */
    public void taunt(Player p, String why) {
        if (this.level().isClientSide() || this.isBaby() || !this.isAlive() || p.isCreative() || p.isSpectator() || this.isFriend(p)) return;
        int seconds = IndominusConfig.pachyGrudgeSeconds();
        if (seconds <= 0) return;
        boolean fresh = !p.getUUID().equals(this.grudge) || this.level().getGameTime() >= this.grudgeUntil;
        this.grudge = p.getUUID();
        this.grudgeName = p.getName().getString();
        this.grudgeUntil = this.level().getGameTime() + seconds * 20L;
        this.addEnemy(p, seconds * 20);
        if (this.isSleeping()) this.wakeUp();
        if (fresh) ModLog.info("{} holds a GRUDGE against {} ({})", ModLog.who(this), this.grudgeName, why);
    }

    /** The player it holds a grudge against, if they are about (alive, in reach of its senses, not creative). */
    @Nullable
    public Player getGrudgePlayer() {
        if (this.grudge == null) return null;
        if (this.level().getGameTime() >= this.grudgeUntil) {
            this.grudge = null;
            return null;
        }
        Player p = this.level().getPlayerByUUID(this.grudge);
        if (p == null || !p.isAlive() || p.isCreative() || p.isSpectator() || this.distanceToSqr(p) > 48.0D * 48.0D) return null;
        return p;
    }

    public String getGrudgeName() {
        return this.grudge != null && this.level().getGameTime() < this.grudgeUntil ? this.grudgeName : "";
    }

    /** Ticks of grudge left. */
    public int grudgeTicksLeft() {
        return this.grudge == null ? 0 : (int) Math.max(0L, this.grudgeUntil - this.level().getGameTime());
    }

    /** Takes up the chase again (no new grudge: that only comes from a taunt). */
    public void pursue(Player p) {
        super.engage(p, Math.max(200, this.grudgeTicksLeft()));
    }

    /** Whatever it fights for (a warning ignored, its calf or herd attacked) is a taunt too. */
    @Override
    public void engage(LivingEntity e, int memory) {
        super.engage(e, memory);
        if (e instanceof Player p) this.taunt(p, "provoked it");
    }

    /** The last loud noise (null if none, or older than {@code maxAge} ticks). */
    @Nullable
    public Vec3 getNoise(int maxAge) {
        if (this.noisePos == null || this.level().getGameTime() - this.noiseAt > maxAge) return null;
        return this.noisePos;
    }

    public long noiseAge() {
        return this.noisePos == null ? Long.MAX_VALUE : this.level().getGameTime() - this.noiseAt;
    }

    public String getNoiseName() {
        return this.noiseName;
    }

    public void clearNoise() {
        this.noisePos = null;
    }

    /** Hearing: a bell, a goat horn or a note block near it is a provocation (whoever made it earns a grudge). */
    @Override
    public void onHeard(Vec3 pos, @Nullable Entity source, float volume, SoundKind kind) {
        if (this.level().isClientSide()) return;
        // a bell / horn / note block: marked before the shared hearing snaps round at it, so ITS call counts too
        double range = IndominusConfig.pachyNoiseRange();
        String loud = this.isAlive() && !this.isNoAi() && this.distanceToSqr(pos) <= range * range ? this.loudNoise(pos, source, kind) : null;
        if (loud != null) this.loudNoiseAt = this.level().getGameTime();
        this.hearing++;
        try {
            super.onHeard(pos, source, volume, kind);
        } finally {
            this.hearing--;
        }
        if (this.isBaby() || !this.isAlive() || this.isNoAi() || !IndominusConfig.pachyHearsNoises()) return;
        String what = loud;
        if (what == null) return;
        long now = this.level().getGameTime();
        boolean repeat = this.noisePos != null && now - this.noiseAt < 40 && this.noisePos.distanceToSqr(pos) < 4.0D;
        this.noisePos = pos;
        this.noiseAt = now;
        this.noiseName = what;
        if (!repeat) ModLog.info("{} hears a {} at {} - LISTENS", ModLog.who(this), what, ModLog.pos(pos));
        if (this.isSleeping()) this.wakeUp();
        // who made it: whoever blew the horn / played the block, else the player standing at the bell or note block
        Player culprit = source instanceof Player p ? p : this.level().getNearestPlayer(pos.x, pos.y, pos.z, 5.0D,
                e -> e instanceof Player pl && !pl.isSpectator());
        if (culprit != null) this.taunt(culprit, "made a loud noise: " + what);
    }

    /** A bell, a goat horn or a note block (null: something else). */
    @Nullable
    private String loudNoise(Vec3 pos, @Nullable Entity source, SoundKind kind) {
        if (source instanceof Player p && (kind == SoundKind.PLAYER || kind == SoundKind.NOISE)
                && (p.getUseItem().is(Items.GOAT_HORN) || p.getMainHandItem().is(Items.GOAT_HORN) || p.getOffhandItem().is(Items.GOAT_HORN))) {
            return "goat horn";
        }
        if (kind != SoundKind.MECHANISM && kind != SoundKind.NOISE) return null;
        BlockPos at = BlockPos.containing(pos);
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 1, 1))) {
            Block b = this.level().getBlockState(q).getBlock();
            if (b instanceof BellBlock) return "bell";
            if (b instanceof NoteBlock && q.equals(at)) return "note block";
        }
        return null;
    }

    // ---- its calls at noises: rate-limited (a bell on a redstone clock must not set it off every second)

    /** The angry calls and the displays that go with them (all of them voice PACHY_THREAT / PACHY_CALL). */
    private static boolean angryCall(IndominusAction action) {
        return switch (action) {
            case STARTLE, ALERT_SNAP, HISS, SNARL, ROAR, FRILL_DISPLAY -> true;
            default -> false;
        };
    }

    /**
     * Is what it does now a reaction to a noise? While the hearing reacts to a sound, and for a few seconds after a loud
     * noise (the chase it starts: the snort as it sets off, the bellow as it gives up) - but not in a real fight: hit by
     * something in the last 5 seconds, going for something other than a player, or warning someone off (THREAT).
     */
    private boolean noiseDriven() {
        if (this.hearing > 0) return true;
        if (this.level().getGameTime() - this.loudNoiseAt > 80L) return false;
        if (this.getLastHurtByMob() != null && this.tickCount - this.getLastHurtByMobTimestamp() < 100) return false;
        LivingEntity t = this.getTarget();
        if (t != null && !(t instanceof Player)) return false;
        return this.getBehaviourState() != IndominusState.THREAT;
    }

    /**
     * May it call at a noise now (the snort, the bellow, the questioning grunt)? At most once per
     * {@code noiseCallCooldownSeconds}, and not in the same moment as a herd-mate (they take turns). A yes uses it up.
     */
    public boolean noiseCall() {
        int cooldown = IndominusConfig.pachyNoiseCallCooldownTicks();
        if (cooldown <= 0) return true;
        long now = this.level().getGameTime();
        if (!this.noiseGate.ready(now, cooldown)) return false;
        long herd = NoiseCallGate.never();
        for (Pachycephalosaurus p : this.level().getEntitiesOfClass(Pachycephalosaurus.class, this.getBoundingBox().inflate(24.0D),
                p -> p != this && p.isAlive())) {
            herd = Math.max(herd, p.noiseGate.lastCall());
        }
        boolean ok = this.noiseGate.tryCall(now, cooldown, herd);
        if (!ok) ModLog.debugThrottled(this, "noise-call", 100, "{} keeps quiet (called at a noise {} ticks ago)", ModLog.who(this),
                now - this.noiseGate.lastCall());
        return ok;
    }

    /**
     * May it stop and LISTEN (head up, cocked one way then the other) at this noise? Once per cooldown for the same noise
     * (a bell rung over and over); at once for one somewhere else. A yes counts as listening.
     */
    public boolean mayListen(@Nullable Vec3 at) {
        int cooldown = IndominusConfig.pachyNoiseCallCooldownTicks();
        long now = this.level().getGameTime();
        boolean elsewhere = at != null && (this.listenedAt == null
                || this.listenedAt.distanceToSqr(at) > NoiseCallGate.NEW_SOURCE_DISTANCE * NoiseCallGate.NEW_SOURCE_DISTANCE);
        if (cooldown > 0 && !this.noiseGate.mayListen(now, cooldown, elsewhere)) return false;
        this.noiseGate.listened(now);
        if (at != null) this.listenedAt = at;
        return true;
    }

    /** Noise-driven angry calls are rate-limited (the whole display: no head toss without its call either). */
    @Override
    public void playAction(IndominusAction action) {
        if (!this.level().isClientSide() && angryCall(action) && this.noiseDriven() && !this.noiseCall()) return;
        super.playAction(action);
    }

    // ---- the barrier sequence's state (PachycephalosaurusBarrierGoal sets it; the client poses it)

    public int getBarrierPhase() {
        return PachyRamAnim.phaseOf(this.entityData.get(DATA_BARRIER));
    }

    public void setBarrierPhase(int phase, int strength) {
        byte b = PachyRamAnim.pack(phase, strength);
        if (this.entityData.get(DATA_BARRIER) != b) this.entityData.set(DATA_BARRIER, b);
    }

    @Nullable
    public BlockPos getBarrierTarget() {
        return this.barrierTarget;
    }

    public void setBarrierTarget(@Nullable BlockPos pos) {
        this.barrierTarget = pos;
    }

    public void setBarrierBusy(boolean busy) {
        this.barrierBusy = busy;
    }

    /** Going through the gap it made / the door it opened: the head doesn't snag on the frame. */
    public void passThrough(int ticks) {
        this.throughTicks = Math.max(this.throughTicks, ticks);
    }

    /** Working its way in (the herbivore chase doesn't call the quarry out of reach). */
    @Override
    public boolean busyGettingIn() {
        return this.barrierBusy;
    }

    // =========================================================================== ticking

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BARRIER, (byte) 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) this.ramAnim.tick(this.isAlive() ? this.entityData.get(DATA_BARRIER) : (byte) 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.grudge != null && this.grudgeTicksLeft() > 0) {
            tag.putUUID("Grudge", this.grudge);
            tag.putString("GrudgeName", this.grudgeName);
            tag.putInt("GrudgeTicks", this.grudgeTicksLeft());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Grudge")) {
            this.grudge = tag.getUUID("Grudge");
            this.grudgeName = tag.getString("GrudgeName");
            this.grudgeUntil = this.level().getGameTime() + tag.getInt("GrudgeTicks");
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.throughTicks > 0) this.throughTicks--;
        if (this.contestCooldown > 0) this.contestCooldown--;
        if (this.contestPartner != null && !this.contestPartner.isAlive()) this.contestPartner = null;
        this.tickRam();
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.pachyNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.pachyMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.pachyAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.pachyArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;                                          // any adult of the herd
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return this.isSameSpecies(other) && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && this.isSameSpecies(other);
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Pachycephalosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.PACHYCEPHALOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Pachycephalosaurus baby = ModEntities.PACHYCEPHALOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Pachycephalosaurus p && this.random.nextBoolean() ? p.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkPachycephalosaurusSpawnRules(EntityType<Pachycephalosaurus> type, ServerLevelAccessor level,
                                                            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Pachycephalosaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR, CHIRP -> this.isBaby() ? ModSounds.PACHY_CALF.get() : ModSounds.PACHY_CALL.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY, ALERT_SNAP -> this.isBaby() ? ModSounds.PACHY_CALF.get() : ModSounds.PACHY_THREAT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.PACHY_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.PACHY_STEP.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.PACHY_CALF.get() : ModSounds.PACHY_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR, CHIRP -> 2.2F;
            case HISS, SNARL, FRILL_DISPLAY, STARTLE -> 1.4F;
            default -> super.volumeFor(action) * 0.7F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null || this.getBarrierPhase() != PachyRamAnim.NONE) return null;   // (and in its own listening stance)
        return this.isBaby() ? ModSounds.PACHY_CALF.get() : ModSounds.PACHY_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.PACHY_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.PACHY_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.7F : 1.4F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.35F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.PACHY_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.5F;
    }
}
