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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Styracosaurus albertensis, the "spiked lizard" of the Late Cretaceous Dinosaur Park Formation - a centrosaurine
 * ceratopsian two thirds the size of a Triceratops, on the shared herbivore brain ({@link HerbivoreDinosaur}: grazing,
 * herds with a leader, keeping watch, defending its calves, territory, contests, imprinting) and the shared quadruped
 * rig (QuadrupedModel). In the franchise it is on the tour of the Jurassic Park novel, in the games and on the Isla
 * Nublar roster of Fallen Kingdom's Dinosaur Protection Group. Its own:
 * <ul>
 *   <li><b>The nasal-horn charge</b>: one long, straight horn over the nose - it squares up, paws and snorts, then
 *       charges head-down; the horn gores deep (x2 its damage, tossed, dazed) and leaves a bleeding wound.</li>
 *   <li><b>The spiked frill</b>: six long parietal spikes crown its frill. Whatever bites or strikes its head, neck or
 *       frill gets a mouthful of spikes (like Thorns): a predator that bites at its face is hurt and bleeds.</li>
 *   <li><b>The frill display</b>: more intimidating than a Triceratops' - head down, the spikes shaken at the enemy. A
 *       hunter that isn't starving can be bluffed off by it; the more of the herd displaying together, the bigger the
 *       hunter they face down (never the lab hybrids).</li>
 *   <li><b>The calf ring</b> ({@link CalfRing}): the centrosaur bonebeds are herds; when a predator comes and there are
 *       calves about, the adults form a ring round them facing outward, horns and spikes to the front, the calves in the
 *       middle. Only the adults nearest a hunter that comes right up to the ring charge it; the rest hold.</li>
 *   <li><b>Territorial</b> like the Triceratops: come close and it turns to face you, frill up, snorting and pawing
 *       the ground; back off and it calms down, keep coming and it charges.</li>
 *   <li><b>Mixed herds</b> (the Stegosaurus / ceratopsian herds of the films): a lone adult joins a Triceratops or
 *       Stegosaurus herd and helps defend their calves.</li>
 *   <li><b>Rivals</b> shove frill to frill; calves imprint on the player who hatches or feeds them; hunted by the big
 *       predators (a calf, or a lone or weak adult).</li>
 *   <li>Four colour schemes: Nublar (the franchise look), Alberta, Badlands and Ember; a calf takes a parent's.</li>
 * </ul>
 */
public class Styracosaurus extends HerbivoreDinosaur implements CalfRing.Holder {

    /** Renderer scale: ~2.1 blocks to the top of the hips, ~2.6 to the spike tips, ~6.8 blocks from beak to tail tip. */
    public static final float STYRACO_MODEL_SCALE = 0.65F;
    public static final String[] VARIANT_NAMES = {"nublar", "alberta", "badlands", "ember"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/styracosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/styracosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** (Made on first use: registerGoals runs inside the Mob constructor, before field initialisers.) */
    private CalfRing ring;
    /** Which hitbox part was struck this tick (the head / neck: the spiked frill). */
    private String partHit = "";
    private int partHitTick = -1;
    private int lastSpikedId = -1;
    private int lastSpikedTick = -100;
    /** Mixed herds: the Triceratops / Stegosaurus a lone adult tags along with. */
    @Nullable
    private HerbivoreDinosaur mixedLeader;
    private int mixedCheck;

    public Styracosaurus(EntityType<? extends Styracosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 45;
        // the big head with its spiked frill, the short neck, the short thick tail (adult offsets in blocks at the
        // Indominus' scale)
        this.placePart("head", 5.2F, 0.85F);
        this.placePart("neck", 3.35F, 1.3F);
        this.placePart("tail_base", -2.0F, 1.55F);
        this.placePart("tail_mid", -3.35F, 0.85F);
        this.placePart("tail_tip", -5.0F, 0.55F);
    }

    public static AttributeSupplier.Builder createStyracosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 90.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.8D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D);
    }

    @Override
    public CalfRing calfRing() {
        if (this.ring == null) this.ring = new CalfRing(this);
        return this.ring;
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Styracosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.calfRing().isHolding()) return name + (this.isBaby() ? " (in the ring)" : " (ringing the calves)");
        if (this.isCharging()) return name + " (charging)";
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
        return STYRACO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** No arms to swipe with, no stomp of a biped: it fights with its horn and its spiked frill. */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    /** The frill comes up and the spikes fan out in its threat display, in the ring and while it charges. */
    @Override
    public boolean isFrillFlared() {
        return this.getBehaviourState() == IndominusState.THREAT || this.isCharging();
    }

    // =========================================================================== the herbivore hooks

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new HerbivoreRingGoal(this, this.calfRing()));
    }

    @Override
    public DefenceStyle defenceStyle() {
        return DefenceStyle.CHARGE;
    }

    @Override
    public boolean territorial() {
        return IndominusConfig.styracoTerritorial();
    }

    @Override
    public double warnRadius() {
        return IndominusConfig.styracoWarnRadius();
    }

    @Override
    public double chargeRadius() {
        return Math.max(3.0D, this.warnRadius() * 0.55D);
    }

    @Override
    public GrazeHeight grazeHeight() {
        return GrazeHeight.LOW_BROWSE;
    }

    /** A low browser: ferns, cycads and shrubs up to about 2 blocks up. */
    @Override
    public int browseReach() {
        return 2;
    }

    @Override
    public boolean sparsWithRivals() {
        return true;
    }

    /** The bonebeds: big herds. */
    @Override
    public int maxHerdSize() {
        return 12;
    }

    @Override
    public double herdRadius() {
        return 16.0D;
    }

    /** The long nasal horn: the gore goes deep. */
    @Override
    public float chargeDamage() {
        return 2.0F;
    }

    // =========================================================================== the nasal-horn gore

    @Override
    protected void gore(LivingEntity t) {
        super.gore(t);
        if (t.isAlive() && !this.isBaby() && this.goreBleeds()) {
            MobEffectInstance old = t.getEffect(ModEffects.LACERATION.delegate());
            int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
            t.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 120 + 40 * lvl, lvl), this);
        }
    }

    /** Does its gore leave a bleeding wound (a horned cousin built on it may have no horn to gore with)? */
    protected boolean goreBleeds() {
        return IndominusConfig.styracoGoreBleeds();
    }

    // =========================================================================== the spiked frill (thorns)

    @Override
    public boolean hurtFromPart(IndominusPart part, DamageSource source, float amount) {
        this.partHit = part.name;
        this.partHitTick = this.tickCount;
        return super.hurtFromPart(part, source, amount);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive() && IndominusConfig.styracoSpikedFrill()) this.spikesBiteBack(source, amount);
        return result;
    }

    /** A melee blow or a bite at its head, neck or frill: the spikes and the horn hurt the attacker back. */
    private void spikesBiteBack(DamageSource source, float amount) {
        if (!(source.getEntity() instanceof LivingEntity a) || source.getDirectEntity() != a || a == this || source.is(DamageTypes.THORNS)) return;
        if (a instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        if (this.distanceTo(a) > 3.0D + this.getBbWidth() + a.getBbWidth()) return;                 // (melee reach only)
        boolean headHit = this.partHitTick == this.tickCount && ("head".equals(this.partHit) || "neck".equals(this.partHit));
        if (!headHit && !this.inArc(a, 7.0D, 70.0F, false)) return;
        if (a.getId() == this.lastSpikedId && this.tickCount - this.lastSpikedTick < 10) return;
        this.lastSpikedId = a.getId();
        this.lastSpikedTick = this.tickCount;
        float dmg = (float) IndominusConfig.styracoSpikeDamage() + Math.min(5.0F, amount * 0.15F);
        if (this.isBaby()) dmg *= 0.3F;
        if (dmg <= 0.0F) return;
        ModLog.info("{} - {} gets a mouthful of SPIKES ({})", ModLog.who(this), ModLog.who(a), ModLog.num(dmg, 1));
        a.hurt(this.damageSources().thorns(this), dmg);
        if (a.isAlive() && a instanceof IndominusRex r && !r.isHerbivore() && !this.isBaby()) {
            a.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 80, 0), this);   // a torn mouth: it bleeds
        }
    }

    // =========================================================================== the calf ring

    @Override
    protected void onPredatorSpotted(LivingEntity predator) {
        if (IndominusConfig.styracoCalfRing() && this.calfRing().wants(predator)) this.calfRing().form(predator, 300);
        super.onPredatorSpotted(predator);
    }

    /** Facing a predator that keeps its distance: in the ring, if there are calves to guard. */
    @Override
    public void watch(LivingEntity predator) {
        if (IndominusConfig.styracoCalfRing() && this.calfRing().wants(predator)) {
            this.calfRing().form(predator, 300);
            return;
        }
        super.watch(predator);
    }

    /** In the ring it holds its place until the hunter breaches it (then the nearest adults charge it). */
    @Override
    public boolean isHuntable(LivingEntity e) {
        return super.isHuntable(e) && !this.calfRing().holdsBack(e);
    }

    /** A calf in the ring stays in the middle instead of running. */
    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (this.calfRing().calfStays(predator)) return;
        super.fleeFrom(predator, ticks);
    }

    // =========================================================================== the frill display: bluffing hunters

    /** While it displays (warning, watching, in the ring): a hunter that isn't starving and isn't too big backs off. */
    private void intimidate() {
        List<Styracosaurus> displaying = this.level().getEntitiesOfClass(Styracosaurus.class, this.getBoundingBox().inflate(16.0D),
                s -> this.isSameSpecies(s) && s.isAlive() && !s.isBaby() && s.getBehaviourState() == IndominusState.THREAT);
        int n = Math.max(1, displaying.size());
        float bluff = this.getBbWidth() * this.getBbHeight() * Math.min(3.5F, 0.9F + 0.55F * n);
        for (IndominusRex p : this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(16.0D),
                r -> r.isAlive() && !r.isHerbivore() && !r.isBaby() && !r.killsOnSight())) {
            if (p.getBehaviourState() == IndominusState.SUBMIT || p.isHungry()) continue;      // a starving hunter isn't bluffed
            LivingEntity pt = p.getTarget();
            boolean menacing = pt instanceof HerbivoreDinosaur h && (h.isSameSpecies(this) || h.isBaby())
                    || pt == null && p.distanceToSqr(this) < 12.0D * 12.0D;
            if (!menacing || p.getBbWidth() * p.getBbHeight() > bluff || !p.hasLineOfSight(this)) continue;
            ModLog.info("{} is BLUFFED off by the spiked frills of {} Styracosaurus", ModLog.who(p), n);
            p.beginSubmit(this, 60, true);
        }
    }

    // =========================================================================== mixed herds

    /** Its own herd's leader - or, alone, the leader of a Triceratops / Stegosaurus herd close by. */
    @Nullable
    @Override
    public HerbivoreDinosaur getHerdLeader() {
        HerbivoreDinosaur own = super.getHerdLeader();
        if (own != null || this.isBaby() || !IndominusConfig.styracoMixedHerds()) return own;
        if (this.mixedLeader != null && !this.mixedLeader.isAlive()) this.mixedLeader = null;
        return this.mixedLeader;
    }

    /** A lone adult tagging along with a Triceratops / Stegosaurus herd. */
    public boolean inMixedHerd() {
        return this.mixedLeader != null && this.mixedLeader.isAlive();
    }

    private void tickMixedHerd() {
        if (--this.mixedCheck > 0) return;
        this.mixedCheck = 200 + this.random.nextInt(40);
        this.mixedLeader = null;
        if (this.isBaby() || !IndominusConfig.styracoMixedHerds() || this.herdSize(32.0D) > 1) return;
        HerbivoreDinosaur best = null;
        double bestD = 40.0D * 40.0D;
        for (HerbivoreDinosaur h : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(40.0D),
                h -> h.isAlive() && !h.isBaby() && (h instanceof Triceratops || h instanceof Stegosaurus))) {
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

    /** The calves of the other big plant-eaters it lives among: a hunter going for one is taken on. */
    private void guardMixedCalves() {
        if (this.isBaby() || this.getTarget() != null || this.isLethargic() || !IndominusConfig.styracoMixedHerds()) return;
        for (HerbivoreDinosaur calf : this.level().getEntitiesOfClass(HerbivoreDinosaur.class, this.getBoundingBox().inflate(16.0D),
                h -> h.isAlive() && h.isBaby() && !this.isSameSpecies(h) && (h instanceof Triceratops || h instanceof Stegosaurus))) {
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
        this.calfRing().tick();
        this.tickMixedHerd();
        if ((this.tickCount + this.getId()) % 20 == 0) {
            if (!this.isBaby() && IndominusConfig.styracoIntimidation() && this.getBehaviourState() == IndominusState.THREAT) this.intimidate();
            this.guardMixedCalves();
        }
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.styracoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.styracoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.styracoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.styracoArmor();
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
        int colours = mate instanceof Styracosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.STYRACOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Styracosaurus baby = ModEntities.STYRACOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Styracosaurus s && this.random.nextBoolean() ? s.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkStyracosaurusSpawnRules(EntityType<Styracosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Styracosaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.STYRACO_CALF.get() : ModSounds.STYRACO_BELLOW.get();
            case BITE, HEADBUTT, TAIL_WHIP -> ModSounds.STYRACO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> this.isBaby() ? ModSounds.STYRACO_CALF.get() : ModSounds.STYRACO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.STYRACO_STEP.get();
            case CHIRP -> ModSounds.STYRACO_CALF.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.STYRACO_CALF.get() : ModSounds.STYRACO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.8F;
            case HISS, SNARL, FRILL_DISPLAY -> 1.7F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();           // null while listening or fighting
        if (base == null) return null;
        return this.isBaby() ? ModSounds.STYRACO_CALF.get() : ModSounds.STYRACO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.STYRACO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.STYRACO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 1.7F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.STYRACO_STEP.get();
    }
}
