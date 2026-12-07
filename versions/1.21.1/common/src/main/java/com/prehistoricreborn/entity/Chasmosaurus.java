package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.herbivore.CalfRing;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.herbivore.HerbivoreRingGoal;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Chasmosaurus belli (and "russelli"), the "opening lizard" of the Late Cretaceous Dinosaur Park Formation of Alberta - a
 * chasmosaurine ceratopsid about 4.5-5 m long, named for the two huge openings in its very long frill. On the shared
 * herbivore brain ({@link HerbivoreDinosaur}: grazing, herds with a leader, keeping watch, defending its calves,
 * territory, imprinting) and the shared quadruped rig (QuadrupedModel + ChasmosaurusPoser). In Jurassic World Evolution
 * 1 and 2 (and Primal Ops). Its own:
 * <ul>
 *   <li><b>The frill display</b>: the frill is a light frame - two great openings under skin - too weak to be a shield:
 *       a billboard, not armour. When it displays (warning you off, facing a hunter, courting, against a rival) the
 *       frill FLUSHES with colour (blood into the skin: the renderer's flush overlay) and is TILTED and WAVED toward the
 *       one it is meant for, head canted so the whole broad frill faces them (ChasmosaurusPoser).</li>
 *   <li><b>Bluff before it fights</b>: its brow and nose horns are short (weak next to a Triceratops' or a
 *       Styracosaurus'), so it would rather not fight: a hunter that isn't starving is often bluffed off by the flushed
 *       frill alone (the bigger the displaying herd, the bigger the hunter), and the first time it has to drive
 *       something off it makes a <b>bluff charge</b> - the head-down rush that pulls up short, a skid, the frill flashed
 *       right in their face and a bellow. Only if they come again (or hurt it) does it charge for real.</li>
 *   <li><b>Weaker horns, a sharp beak</b>: its gore does little, but up close it bites with the shearing parrot beak
 *       (Paul: the beak was its main weapon) - a cutting bite that bleeds.</li>
 *   <li><b>Display contests</b>: rival males square up and duel with their frills - flushed, tilted side-on, waved - and
 *       most contests are settled that way, the smaller show backing down. Only an even match comes to locking horns
 *       and shoving.</li>
 *   <li><b>Courtship</b>: a male in love flushes and waves his frill at the female.</li>
 *   <li><b>The herd</b> (the bonebeds): the calf ring ({@link CalfRing}) against predators, a lone adult joins a
 *       Triceratops, Styracosaurus or Sinoceratops herd and defends its calves; it stands its ground at a sound.</li>
 *   <li>Its brow horns vary from stubs to long horns (the old "C. kaiseni") - every animal its own.</li>
 *   <li>Four colour schemes: Evolution (Jurassic World Evolution's reddish brown, the frill blue streaked red), Belli,
 *       Russelli and Red Deer; a calf takes a parent's.</li>
 * </ul>
 */
public class Chasmosaurus extends HerbivoreDinosaur implements CalfRing.Holder {

    /** Renderer scale: ~2.0 blocks to the top of the hips, ~2.6 to the frill's back edge, ~6.6 blocks from beak to tail tip. */
    public static final float CHASMO_MODEL_SCALE = 0.6F;
    public static final String[] VARIANT_NAMES = {"evolution", "belli", "russelli", "red_deer"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] FLUSH_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    /** What the frill is doing (synced: the flush overlay and the poser's tilt): */
    public static final byte DISPLAY_NONE = 0, DISPLAY_THREAT = 1, DISPLAY_COURT = 2, DISPLAY_BLUFF = 3, DISPLAY_CONTEST = 4;
    private static final EntityDataAccessor<Byte> DATA_DISPLAY = SynchedEntityData.defineId(Chasmosaurus.class, EntityDataSerializers.BYTE);

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            String base = "textures/entity/chasmosaurus/" + VARIANT_NAMES[i];
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_glow.png");
            FLUSH_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, base + "_flush.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    public static ResourceLocation flushFor(int variant) {
        return FLUSH_TEXTURES[Mth.clamp(variant, 0, FLUSH_TEXTURES.length - 1)];
    }

    /**
     * How long this animal's brow horns are (x the model's): from stubs (0.55) to long horns (1.7, the old
     * "C. kaiseni") - fixed for each animal by its UUID, so every client draws it the same.
     */
    public static float browHornScale(UUID id) {
        long h = id.getLeastSignificantBits() * 0x9E3779B97F4A7C15L ^ id.getMostSignificantBits();
        float u = ((h >>> 40) & 0xFFFF) / 65535.0F;
        // most short, a few long: a skewed spread
        return 0.55F + 1.15F * u * u * u;
    }

    /** A word for Jade: "short", "medium" or "long" brow horns. */
    public static String browHornWord(UUID id) {
        float s = browHornScale(id);
        return s < 0.8F ? "short" : s < 1.2F ? "medium" : "long";
    }

    /** (Made on first use: registerGoals runs inside the Mob constructor, before field initialisers.) */
    private CalfRing ring;
    /** Mixed herds: the Triceratops / Styracosaurus / Sinoceratops a lone adult tags along with. */
    @Nullable
    private HerbivoreDinosaur mixedLeader;
    private int mixedCheck;
    /** The bluff charge: who it is aimed at (the goal runs while this is set), and whom it has bluffed lately. */
    @Nullable
    private LivingEntity bluffTarget;
    private final Map<UUID, Long> bluffed = new HashMap<>();
    /** A display contest with a rival male (ContestGoal). */
    @Nullable
    private Chasmosaurus contestPartner;
    private int contestCooldown = 2400;
    private boolean contestLocked;
    /** > 0: courting a female (the flushed frill waved at her). */
    private int courtTicks;
    /** Client: how far the display is the courting one (eased, for ChasmosaurusPoser) - this tick and the last. */
    private float courtAnim, courtAnimO;

    public Chasmosaurus(EntityType<? extends Chasmosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 40;
        // the long head with its long frill, the short neck, the short thick tail (adult offsets in blocks at the
        // Indominus' scale: the Styracosaurus' frame, the head a little longer)
        this.placePart("head", 5.5F, 0.95F);
        this.placePart("neck", 3.35F, 1.3F);
        this.placePart("tail_base", -2.0F, 1.55F);
        this.placePart("tail_mid", -3.35F, 0.85F);
        this.placePart("tail_tip", -5.0F, 0.55F);
    }

    public static AttributeSupplier.Builder createChasmosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.31D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.4D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_DISPLAY, DISPLAY_NONE);
    }

    @Override
    public CalfRing calfRing() {
        if (this.ring == null) this.ring = new CalfRing(this);
        return this.ring;
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Chasmosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        return switch (this.getDisplay()) {
            case DISPLAY_BLUFF -> name + " (bluff charge)";
            case DISPLAY_CONTEST -> name + (this.contestLocked ? " (locking horns)" : " (frill contest)");
            case DISPLAY_COURT -> name + " (courting)";
            default -> this.calfRing().isHolding() ? name + (this.isBaby() ? " (in the ring)" : " (ringing the calves)")
                    : this.isCharging() ? name + " (charging)" : name;
        };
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
        return CHASMO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No arms to swipe with: it fights with its short horns and its beak. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    /** What the frill is doing now (DISPLAY_*; synced). */
    public byte getDisplay() {
        return this.entityData.get(DATA_DISPLAY);
    }

    /** The frill displayed: flushed and tilted (the renderer's overlay and the poser follow the animation state's flare). */
    @Override
    public boolean isFrillFlared() {
        return this.getDisplay() != DISPLAY_NONE || this.getBehaviourState() == IndominusState.THREAT || this.isCharging();
    }

    public boolean isCourting() {
        return this.getDisplay() == DISPLAY_COURT;
    }

    /** 0..1 how much its display is the courting one (client, eased; the poser blends courting and the threat tilt). */
    public float courtAnim(float pt) {
        return Mth.lerp(pt, this.courtAnimO, this.courtAnim);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.courtAnimO = this.courtAnim;
            byte d = this.getDisplay();
            if (d == DISPLAY_COURT) this.courtAnim = Math.min(1.0F, this.courtAnim + 0.08F);
            else if (d != DISPLAY_NONE) this.courtAnim = Math.max(0.0F, this.courtAnim - 0.08F);
            // (DISPLAY_NONE: kept as it was, so the frill flush fades out in the pose it had)
        }
    }

    public boolean isBluffing() {
        return this.getDisplay() == DISPLAY_BLUFF;
    }

    public boolean inContest() {
        return this.getDisplay() == DISPLAY_CONTEST;
    }

    public boolean isLockingHorns() {
        return this.inContest() && this.contestLocked;
    }

    private void updateDisplay() {
        byte d = DISPLAY_NONE;
        if (this.isAlive() && !this.isBaby()) {
            if (this.bluffTarget != null) d = DISPLAY_BLUFF;
            else if (this.contestPartner != null) d = DISPLAY_CONTEST;
            else if (this.courtTicks > 0) d = DISPLAY_COURT;
            else if (IndominusConfig.chasmoFrillFlush() && (this.getBehaviourState() == IndominusState.THREAT || this.isCharging()
                    || this.getTarget() != null)) {
                d = DISPLAY_THREAT;
            }
        }
        if (d != this.getDisplay()) this.entityData.set(DATA_DISPLAY, d);
    }

    // =========================================================================== the herbivore hooks

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new BluffChargeGoal(this));
        this.goalSelector.addGoal(3, new HerbivoreRingGoal(this, this.calfRing()));
        this.goalSelector.addGoal(4, new ContestGoal(this));
    }

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.CHARGE;
    }

    @Override
    public boolean territorial() {
        return IndominusConfig.chasmoTerritorial();
    }

    @Override
    public double warnRadius() {
        return IndominusConfig.chasmoWarnRadius();
    }

    @Override
    public double chargeRadius() {
        return Math.max(3.0D, this.warnRadius() * 0.55D);
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.LOW_BROWSE;
    }

    /** A low browser: ferns, cycads, horsetails and shrubs up to about 2 blocks up. */
    @Override
    public int browseReach() {
        return 2;
    }

    /** (Its rivals duel with their frills first - ContestGoal - and only lock horns over an even match.) */
    @Override
    public boolean sparsWithRivals() {
        return false;
    }

    /** The bonebeds: big herds. */
    @Override
    public int maxHerdSize() {
        return 14;
    }

    @Override
    public double herdRadius() {
        return 16.0D;
    }

    /** Short brow and nose horns: its gore does little (a Styracosaurus' is x2). */
    @Override
    public float chargeDamage() {
        return 1.1F;
    }

    // =========================================================================== the beak

    /** Up close it often bites with the shearing beak instead of thrusting its short horns. */
    @Override
    public void startAttack(IndominusAction action, LivingEntity target) {
        if (action == IndominusAction.HEADBUTT && !this.isBaby() && IndominusConfig.chasmoBeakBite() && this.random.nextFloat() < 0.45F) {
            action = IndominusAction.BITE;
        }
        super.startAttack(action, target);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (action == IndominusAction.BITE && !this.isDeadOrDying()) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.inArc(target, 7.0D, 45.0F, false)
                    && this.distanceTo(target) < 2.0D + 3.5D * s + target.getBbWidth() * 0.5D) {
                ModLog.info("{} BITES {} with its beak", ModLog.who(this), ModLog.who(target));
                this.hurtOne(target, 1.3F, 0.6F);
                if (target.isAlive() && !this.isBaby() && IndominusConfig.chasmoBeakBite()) {
                    target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 80, 0), this);   // a shearing cut: it bleeds
                }
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    // =========================================================================== the bluff charge

    /**
     * Takes on an enemy: the first time (it hasn't been hurt by them, it hasn't bluffed them lately, they aren't a lab
     * hybrid, no calf of its herd has been hurt by them) it only BLUFFS - a mock charge that pulls up short.
     */
    @Override
    public void engage(LivingEntity e, int memory) {
        if (this.level().isClientSide()) return;
        if (e == this.bluffTarget) return;                                         // (already bluffing them)
        if (this.wantsToBluff(e)) {
            this.addEnemy(e, memory);                                               // (remembered: next time it is real)
            this.bluffTarget = e;
            return;
        }
        super.engage(e, memory);
    }

    private boolean wantsToBluff(LivingEntity e) {
        if (!IndominusConfig.chasmoBluffCharge() || this.isBaby() || this.isLethargic() || this.getTarget() != null
                || this.bluffTarget != null || !e.isAlive() || this.isInWater() || !this.onGround()) return false;
        if (e instanceof IndominusRex r && r.killsOnSight()) return false;           // a lab hybrid: no bluffing that
        if (e == this.getLastHurtByMob() && this.tickCount - this.getLastHurtByMobTimestamp() < 600) return false;
        Long when = this.bluffed.get(e.getUUID());
        if (when != null && this.level().getGameTime() - when < 1200) return false; // bluffed them lately: for real now
        for (HerbivoreDinosaur calf : this.calvesNear(20.0D)) {
            if (calf.getLastHurtByMob() == e && calf.tickCount - calf.getLastHurtByMobTimestamp() < 200) return false;
        }
        return this.distanceTo(e) < 22.0D && this.hasLineOfSight(e);
    }

    /** The bluff is over: remember them (next time is real); a hunter bluffed off submits. */
    void endBluff(boolean pulledUp) {
        LivingEntity t = this.bluffTarget;
        this.bluffTarget = null;
        this.setCharging(false);
        if (t == null) return;
        this.bluffed.put(t.getUUID(), this.level().getGameTime());
        if (pulledUp && t instanceof IndominusRex r && !r.isHerbivore() && this.bluffs(r, 1)) {
            ModLog.info("{} is BLUFFED off by the bluff charge of {}", ModLog.who(r), ModLog.who(this));
            r.beginSubmit(this, 80, true);
        }
    }

    // =========================================================================== the frill display: bluffing hunters

    /** Would a display by `n` Chasmosaurus face down this hunter? (not a starving one, a lab hybrid or a giant) */
    private boolean bluffs(IndominusRex p, int n) {
        if (p.isBaby() || p.killsOnSight() || p.isHungry() || p.getBehaviourState() == IndominusState.SUBMIT) return false;
        // the long frill makes it look far bigger than it is: more than a Styracosaurus' spikes
        float bluff = this.getBbWidth() * this.getBbHeight() * Math.min(4.2F, 1.15F + 0.6F * n);
        return p.getBbWidth() * p.getBbHeight() <= bluff;
    }

    /** While it displays (warning, watching, in the ring): a hunter that isn't starving and isn't too big backs off. */
    private void intimidate() {
        List<Chasmosaurus> displaying = this.level().getEntitiesOfClass(Chasmosaurus.class, this.getBoundingBox().inflate(16.0D),
                s -> s.isAlive() && !s.isBaby() && s.isFrillFlared());
        int n = Math.max(1, displaying.size());
        for (IndominusRex p : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(16.0D),
                r -> r.isAlive() && !r.isHerbivore())) {
            if (!this.bluffs(p, n)) continue;
            LivingEntity pt = p.getTarget();
            boolean menacing = pt instanceof HerbivoreDinosaur h && (h.isSameSpecies(this) || h.isBaby())
                    || pt == null && p.distanceToSqr(this) < 12.0D * 12.0D;
            if (!menacing || !p.hasLineOfSight(this)) continue;
            ModLog.info("{} is BLUFFED off by the flushed frills of {} Chasmosaurus", ModLog.who(p), n);
            p.beginSubmit(this, 60, true);
        }
    }

    // =========================================================================== the calf ring

    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        if (IndominusConfig.chasmoCalfRing() && this.calfRing().wants(predator)) this.calfRing().form(predator, 300);
        super.onPredatorSpotted(predator);
    }

    @Override
    public void watch(LivingEntity predator) {
        if (IndominusConfig.chasmoCalfRing() && this.calfRing().wants(predator)) {
            this.calfRing().form(predator, 300);
            return;
        }
        super.watch(predator);
    }

    @Override
    public boolean isHuntable(LivingEntity e) {
        return super.isHuntable(e) && !this.calfRing().holdsBack(e);
    }

    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (this.calfRing().calfStays(predator)) return;
        super.fleeFrom(predator, ticks);
    }

    // =========================================================================== courtship

    /** A male in love flushes his frill and waves it at a female in love close by. */
    private void tickCourtship() {
        if (this.courtTicks > 0) this.courtTicks--;
        if ((this.tickCount + this.getId()) % 20 != 0 || this.isBaby() || this.isFemale() || !this.isInLove()
                || !IndominusConfig.chasmoCourtship() || this.getTarget() != null) return;
        Chasmosaurus her = null;
        double best = 14.0D * 14.0D;
        for (Chasmosaurus c : this.level().getEntitiesOfClass(Chasmosaurus.class, this.getBoundingBox().inflate(14.0D),
                c -> c != this && c.isAlive() && !c.isBaby() && c.isFemale() && c.isInLove())) {
            double d = this.distanceToSqr(c);
            if (d < best) {
                best = d;
                her = c;
            }
        }
        if (her == null) return;
        if (this.courtTicks <= 0) ModLog.info("{} COURTS {} - frill flushed", ModLog.who(this), ModLog.who(her));
        this.courtTicks = 60;
        this.getLookControl().setLookAt(her, 30.0F, 30.0F);
        if (!this.isActionLocked() && this.random.nextInt(3) == 0) this.playAction(IndominusAction.FRILL_DISPLAY);
    }

    // =========================================================================== mixed herds

    @Nullable
    @Override
    public HerbivoreDinosaur getHerdLeader() {
        HerbivoreDinosaur own = super.getHerdLeader();
        if (own != null || this.isBaby() || !IndominusConfig.chasmoMixedHerds()) return own;
        if (this.mixedLeader != null && !this.mixedLeader.isAlive()) this.mixedLeader = null;
        return this.mixedLeader;
    }

    public boolean inMixedHerd() {
        return this.mixedLeader != null && this.mixedLeader.isAlive();
    }

    private static boolean otherCeratopsian(HerbivoreDinosaur h) {
        return h instanceof Triceratops || h instanceof Styracosaurus || h instanceof Sinoceratops;
    }

    private void tickMixedHerd() {
        if (--this.mixedCheck > 0) return;
        this.mixedCheck = 200 + this.random.nextInt(40);
        this.mixedLeader = null;
        if (this.isBaby() || !IndominusConfig.chasmoMixedHerds() || this.herdSize(32.0D) > 1) return;
        HerbivoreDinosaur best = null;
        double bestD = 40.0D * 40.0D;
        for (HerbivoreDinosaur h : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(40.0D),
                h -> h.isAlive() && !h.isBaby() && otherCeratopsian(h))) {
            double d = this.distanceToSqr(h);
            if (d < bestD) {
                bestD = d;
                best = h;
            }
        }
        if (best != null) {
            HerbivoreDinosaur lead = best.getHerdLeader();
            this.mixedLeader = lead != null ? lead : best;
            ModLog.debug("{} joins the mixed herd of {}", ModLog.who(this), ModLog.who(this.mixedLeader));
        }
    }

    /** The calves of the other horned dinosaurs it lives among: a hunter going for one is taken on. */
    private void guardMixedCalves() {
        if (this.isBaby() || this.getTarget() != null || this.isLethargic() || !IndominusConfig.chasmoMixedHerds()) return;
        for (HerbivoreDinosaur calf : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(16.0D),
                h -> h.isAlive() && h.isBaby() && !this.isSameSpecies(h) && otherCeratopsian(h))) {
            LivingEntity attacker = calf.getLastHurtByMob();
            if (attacker == null || !attacker.isAlive() || calf.tickCount - calf.getLastHurtByMobTimestamp() > 200) {
                attacker = null;
                for (Mob m : this.level().getEntitiesOfClass(Mob.class, calf.getBoundingBox().inflate(12.0D), m -> m.getTarget() == calf && m.isAlive())) {
                    attacker = m;
                    break;
                }
            }
            if (attacker != null && !(attacker instanceof HerbivoreDinosaur) && !this.isFriend(attacker)) {
                ModLog.info("{} defends the {} calf {} from {}", ModLog.who(this), calf.speciesLabel(), ModLog.who(calf), ModLog.who(attacker));
                this.engage(attacker, 1200);
                return;
            }
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.contestPartner != null && (this.tickCount + this.getId()) % 20 == 0
                && (this.contestPartner.isRemoved() || !this.contestPartner.isAlive() || this.contestPartner.contestPartner != this)) {
            this.contestPartner = null;                                                  // (the other one is gone: the contest is off)
        }
        if (this.bluffTarget != null && (this.bluffTarget.isRemoved() || !this.bluffTarget.isAlive()
                || this.bluffTarget.level() != this.level())) {
            this.bluffTarget = null;                                              // (gone: nothing left to bluff)
        }
        this.calfRing().tick();
        this.tickMixedHerd();
        this.tickCourtship();
        if (this.contestCooldown > 0) this.contestCooldown--;
        if ((this.tickCount + this.getId()) % 20 == 0) {
            if (!this.isBaby() && IndominusConfig.chasmoIntimidation() && (this.getBehaviourState() == IndominusState.THREAT
                    || this.isBluffing())) {
                this.intimidate();
            }
            this.guardMixedCalves();
        }
        if (this.tickCount % 1200 == 0) {
            long now = this.level().getGameTime();
            this.bluffed.values().removeIf(t -> now - t > 2400);
        }
        this.updateDisplay();
    }

    @Override
    public void die(DamageSource source) {
        this.bluffTarget = null;
        super.die(source);
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.chasmoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.chasmoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.chasmoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.chasmoArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;                                          // any adult of the herd
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Chasmosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Chasmosaurus;
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Chasmosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.CHASMOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Chasmosaurus baby = ModEntities.CHASMOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Chasmosaurus s && this.random.nextBoolean() ? s.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ContestCooldown", this.contestCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("ContestCooldown")) this.contestCooldown = tag.getInt("ContestCooldown");
    }

    // =========================================================================== spawning

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkChasmosaurusSpawnRules(EntityType<Chasmosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Chasmosaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.CHASMO_CALF.get() : ModSounds.CHASMO_BELLOW.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.CHASMO_ATTACK.get();
            case FRILL_DISPLAY -> this.isBaby() ? ModSounds.CHASMO_CALF.get()
                    : this.isCourting() ? ModSounds.CHASMO_MATE.get() : ModSounds.CHASMO_THREAT.get();
            case HISS, SNARL, STARTLE -> this.isBaby() ? ModSounds.CHASMO_CALF.get() : ModSounds.CHASMO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.CHASMO_STEP.get();
            case CHIRP -> ModSounds.CHASMO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.CHASMO_CALF.get()
                    : this.isInLove() ? ModSounds.CHASMO_MATE.get() : ModSounds.CHASMO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.6F;
            case HISS, SNARL, FRILL_DISPLAY -> 1.6F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null) return null;
        if (this.isBaby()) return ModSounds.CHASMO_CALF.get();
        return this.isInLove() ? ModSounds.CHASMO_MATE.get() : ModSounds.CHASMO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CHASMO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CHASMO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.6F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.CHASMO_STEP.get();
    }

    // =========================================================================== goals

    /**
     * The bluff charge: squares up (a stamp, the frill flushed), rushes head-down - and pulls up short a few blocks from
     * them, skidding, the frill flashed at them with a bellow. Then it stands its ground and watches; the real charge
     * only comes if they push it (HerbivoreDinosaur#engage, the second time).
     */
    static final class BluffChargeGoal extends Goal {
        private static final int WIND_UP = 14, RUSH = 40, HOLD = 50;
        private final Chasmosaurus rex;
        private int ticks;
        private int stage;          // 0 wind-up, 1 rush, 2 pulled up (display)
        private Vec3 dir = Vec3.ZERO;

        BluffChargeGoal(Chasmosaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = this.rex.bluffTarget;
            return t != null && t.isAlive() && !this.rex.isBaby() && !this.rex.isRetreating();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity t = this.rex.bluffTarget;
            return t != null && t.isAlive() && this.stage < 3 && !this.rex.isInWater() && !this.rex.isRetreating()
                    && this.rex.getBehaviourState() != IndominusState.SUBMIT && this.rex.getBehaviourState() != IndominusState.SLEEP
                    && this.rex.getTarget() == null && this.rex.distanceToSqr(t) < 40.0D * 40.0D;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.stage = 0;
            LivingEntity t = this.rex.bluffTarget;
            if (t == null) return;
            ModLog.info("{} squares up to BLUFF-CHARGE {}", ModLog.who(this.rex), ModLog.who(t));
            this.rex.getNavigation().stop();
            this.rex.setBehaviourState(IndominusState.THREAT);
            if (!this.rex.isActionLocked()) this.rex.playAction(IndominusAction.STOMP);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = this.rex.bluffTarget;
            if (t == null) return;
            this.ticks++;
            this.rex.claimState();
            this.rex.getLookControl().setLookAt(t, 30.0F, 30.0F);
            float s = this.rex.sizeScale() / MODEL_SCALE;
            double stopAt = 2.5D + 3.5D * s + t.getBbWidth() * 0.5D;        // (pulls up just out of its horns' reach)
            switch (this.stage) {
                case 0 -> {
                    this.rex.getNavigation().stop();
                    this.rex.setDeltaMovement(0.0D, this.rex.getDeltaMovement().y, 0.0D);
                    this.rex.turnBodyToward(t.getX(), t.getZ(), 15.0F);
                    if (this.ticks >= WIND_UP) {
                        Vec3 d = new Vec3(t.getX() - this.rex.getX(), 0.0D, t.getZ() - this.rex.getZ());
                        this.dir = d.lengthSqr() < 1.0E-4D ? Vec3.directionFromRotation(0.0F, this.rex.getYRot()) : d.normalize();
                        this.rex.setBehaviourState(IndominusState.IDLE);
                        this.rex.setCharging(true);
                        this.stage = 1;
                        this.ticks = 0;
                        ModLog.info("{} BLUFF-CHARGES {}", ModLog.who(this.rex), ModLog.who(t));
                    }
                }
                case 1 -> {
                    double dist = this.rex.distanceTo(t);
                    Vec3 aim = this.rex.position().add(this.dir.scale(8.0D));
                    this.rex.getNavigation().stop();
                    this.rex.getMoveControl().setWantedPosition(aim.x, this.rex.getY(), aim.z, SPEED_CHARGE);
                    if (dist < stopAt + 1.5D || this.ticks >= RUSH || this.rex.horizontalCollision && this.ticks > 6) {
                        // pulls up short: the skid, then the frill flashed in their face
                        this.rex.setCharging(false);
                        this.rex.getNavigation().stop();
                        this.rex.getMoveControl().setWantedPosition(this.rex.getX(), this.rex.getY(), this.rex.getZ(), 0.0D);
                        this.rex.skidForward(0.25D);
                        this.rex.setBehaviourState(IndominusState.THREAT);
                        this.rex.playAction(IndominusAction.FRILL_DISPLAY);
                        ModLog.info("{} pulls up SHORT of {} - the frill flashed", ModLog.who(this.rex), ModLog.who(t));
                        this.stage = 2;
                        this.ticks = 0;
                    }
                }
                default -> {
                    this.rex.getNavigation().stop();
                    this.rex.turnBodyToward(t.getX(), t.getZ(), 10.0F);
                    if (this.ticks == 20 && !this.rex.isActionLocked()) this.rex.playAction(IndominusAction.ROAR);
                    if (this.ticks >= HOLD) this.stage = 3;
                }
            }
        }

        @Override
        public void stop() {
            boolean pulledUp = this.stage >= 2;
            this.rex.endBluff(pulledUp);
            if (this.rex.getBehaviourState() == IndominusState.THREAT && this.rex.getTarget() == null) {
                this.rex.setBehaviourState(IndominusState.IDLE);
            }
            this.stage = 0;
        }
    }

    /**
     * Rival males: a frill contest. They square up, then take turns turning side-on to show the flushed, tilted frill
     * (FRILL_DISPLAY, the poser's tilt) - most contests end there, the smaller show backing down; an even match comes to
     * locking horns: head to head, shoving and twisting, until one gives way. Nobody is killed: a contest that drags
     * on, or leaves either of them hurt, ends.
     */
    static final class ContestGoal extends Goal {
        private final Chasmosaurus rex;
        @Nullable
        private Chasmosaurus rival;
        private int ticks;
        private int clashes;
        private boolean done;

        ContestGoal(Chasmosaurus rex) {
            this.rex = rex;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        private static boolean fit(Chasmosaurus h) {
            IndominusState s = h.getBehaviourState();
            return h.isAlive() && !h.isBaby() && !h.isFemale() && h.contestPartner == null && h.contestCooldown <= 0 && !h.isLethargic()
                    && h.getHealth() > h.getMaxHealth() * 0.75F && h.getTarget() == null && h.bluffTarget == null && !h.isInLove()
                    && !h.isFleeing() && (s == IndominusState.IDLE || s == IndominusState.FEED || s == IndominusState.ALERT);
        }

        @Override
        public boolean canUse() {
            if (!IndominusConfig.chasmoDisplayContests() || !fit(this.rex) || this.rex.getRandom().nextInt(350) != 0) return false;
            for (Chasmosaurus h : this.rex.level().getEntitiesOfClass(Chasmosaurus.class, this.rex.getBoundingBox().inflate(14.0D),
                    h -> h != this.rex && fit(h))) {
                this.rival = h;
                return true;
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            Chasmosaurus r = this.rival;
            return !this.done && r != null && r.isAlive() && r.contestPartner == this.rex && this.ticks < 600 && this.rex.getTarget() == null
                    && r.getTarget() == null && this.rex.getHealth() > this.rex.getMaxHealth() * 0.6F && r.getHealth() > r.getMaxHealth() * 0.6F
                    && !this.rex.isFleeing() && !r.isFleeing() && this.rex.getBehaviourState() != IndominusState.SUBMIT;
        }

        @Override
        public void start() {
            Chasmosaurus r = this.rival;
            if (r == null) return;
            ModLog.info("{} and {} square up - a FRILL CONTEST", ModLog.who(this.rex), ModLog.who(r));
            this.ticks = 0;
            this.clashes = 0;
            this.done = false;
            this.rex.contestPartner = r;
            r.contestPartner = this.rex;
            this.rex.contestLocked = false;
            r.contestLocked = false;
            this.rex.setBehaviourState(IndominusState.THREAT);
            r.setBehaviourState(IndominusState.THREAT);
            this.rex.playAction(IndominusAction.FRILL_DISPLAY);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        /** How good a show it makes: its health, boldness, size - and its frill (the long-horned ones look bigger). */
        private static float show(Chasmosaurus c) {
            return c.getHealth() / c.getMaxHealth() + c.getBoldness() * 0.3F + 0.15F * browHornScale(c.getUUID())
                    + c.getRandom().nextFloat() * 0.25F;
        }

        @Override
        public void tick() {
            Chasmosaurus r = this.rival;
            if (r == null) return;
            this.ticks++;
            this.rex.claimState();
            r.setBehaviourState(IndominusState.THREAT);              // (it owns the rival's state for the contest)
            r.getNavigation().stop();
            r.turnBodyToward(this.rex.getX(), this.rex.getZ(), 8.0F);
            r.getLookControl().setLookAt(this.rex, 30.0F, 30.0F);
            this.rex.getLookControl().setLookAt(r, 30.0F, 30.0F);
            double gap = (this.rex.getBbWidth() + r.getBbWidth()) * 0.5D + 3.0D * this.rex.sizeScale();
            double d = Math.sqrt(this.rex.distanceToSqr(r));
            if (!this.rex.contestLocked) {
                // the frill duel: a few lengths apart, each in turn flashing the flushed frill side-on at the other
                if (d > gap + 6.0D) {
                    this.rex.getNavigation().moveTo(r, 0.5D);
                } else {
                    this.rex.getNavigation().stop();
                    this.rex.turnBodyToward(r.getX(), r.getZ(), 8.0F);
                }
                if (this.ticks % 40 == 10) {
                    Chasmosaurus shower = (this.ticks / 40) % 2 == 0 ? this.rex : r;
                    if (!shower.isActionLocked()) shower.playAction(IndominusAction.FRILL_DISPLAY);
                }
                if (this.ticks % 40 == 30 && !r.isActionLocked() && this.rex.getRandom().nextInt(3) == 0) r.playAction(IndominusAction.SNARL);
                if (this.ticks >= 170) {
                    float mine = show(this.rex), theirs = show(r);
                    if (Math.abs(mine - theirs) > 0.15F) {
                        this.decide(mine >= theirs ? this.rex : r, "the frill display");
                    } else {
                        ModLog.info("{} and {} are an even match - they LOCK HORNS", ModLog.who(this.rex), ModLog.who(r));
                        this.rex.contestLocked = true;
                        r.contestLocked = true;
                        this.ticks = 0;
                    }
                }
                return;
            }
            // locking horns: head to head, they shove and twist - one gains a little ground, then the other
            if (d > gap + 0.5D) {
                this.rex.getNavigation().moveTo(r, 0.6D);
                return;
            }
            this.rex.getNavigation().stop();
            this.rex.turnBodyToward(r.getX(), r.getZ(), 8.0F);
            if (this.ticks % 30 == 0) {
                Chasmosaurus pusher = (this.clashes % 2 == 0) ? this.rex : r;
                Chasmosaurus pushed = pusher == this.rex ? r : this.rex;
                pusher.playAction(IndominusAction.HEADBUTT);
                Vec3 dir = pushed.position().subtract(pusher.position());
                dir = dir.horizontalDistanceSqr() < 1.0E-4D ? Vec3.ZERO : new Vec3(dir.x, 0.0D, dir.z).normalize();
                pushed.push(dir.x * 0.3D, 0.0D, dir.z * 0.3D);
                pushed.rawHurt(pushed.damageSources().mobAttack(pusher), 0.8F);
                this.clashes++;
            }
            if (this.clashes >= 5 + this.rex.getRandom().nextInt(4)) {
                float mine = this.rex.getHealth() / this.rex.getMaxHealth() + this.rex.getBoldness() * 0.2F + this.rex.getRandom().nextFloat() * 0.2F;
                float theirs = r.getHealth() / r.getMaxHealth() + r.getBoldness() * 0.2F + r.getRandom().nextFloat() * 0.2F;
                this.decide(mine >= theirs ? this.rex : r, "locking horns");
            }
        }

        private void decide(Chasmosaurus winner, String how) {
            Chasmosaurus r = this.rival;
            if (r == null) return;
            Chasmosaurus loser = winner == this.rex ? r : this.rex;
            ModLog.info("{} wins the contest ({}) - {} backs down", ModLog.who(winner), how, ModLog.who(loser));
            loser.setBehaviourState(IndominusState.IDLE);
            winner.setBehaviourState(IndominusState.IDLE);
            loser.beginSubmit(winner, 120, true);
            winner.playAction(IndominusAction.ROAR);
            this.done = true;
        }

        @Override
        public void stop() {
            Chasmosaurus r = this.rival;
            if (r != null) {
                r.contestPartner = null;
                r.contestLocked = false;
                r.contestCooldown = 3000 + r.getRandom().nextInt(3000);
                if (r.getBehaviourState() == IndominusState.THREAT) r.setBehaviourState(IndominusState.IDLE);
            }
            this.rex.contestPartner = null;
            this.rex.contestLocked = false;
            this.rex.contestCooldown = 3000 + this.rex.getRandom().nextInt(3000);
            if (this.rex.getBehaviourState() == IndominusState.THREAT) this.rex.setBehaviourState(IndominusState.IDLE);
            this.rival = null;
        }
    }
}
