package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.sound.HearingRules;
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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Allosaurus, the apex hunter of the Late Jurassic (the Morrison Formation), as palaeontology, Walking with Dinosaurs'
 * "Big Al", Jurassic World: Fallen Kingdom and the short film Battle at Big Rock show it. Built on the shared senses and
 * AI (eyesight-only targeting, hearing, touch, retreat-heal-return, nests and eggs); a natural predator
 * ({@link #killsOnSight()} is false), with:
 * <ul>
 *   <li><b>The hatchet bite</b> (palaeontology, Walking with Dinosaurs): it stops, gapes its jaws impossibly wide, then
 *       drives the upper jaw down like an axe - a heavy, slashing blow that leaves a bleeding
 *       {@link com.prehistoricreborn.effect.LacerationEffect laceration} (deepening with every hatchet bite; milk cures it).</li>
 *   <li><b>Bleed and wait</b> (how it is thought to have hunted giants): after a hatchet bite on prey bigger than
 *       itself it backs off, keeps its distance and shadows the wounded animal, following the blood trail by scent,
 *       until the bleeding has worn it down - then it goes in again.</li>
 *   <li><b>Loose groups</b> (the Cleveland-Lloyd bonebed, Walking with Dinosaurs): Allosaurus never fight their own
 *       kind on sight; when one starts a hunt or a fight, others nearby may join it (each decides for itself: a hungry
 *       one comes for a big meal, a fed one often doesn't), and those chasing the same quarry share what they see. They
 *       squabble over a kill: the weaker one backs off.</li>
 *   <li><b>Hunts giants</b>: big plant-eaters (sauropods, stegosaurs, hadrosaurs, the big horned ones) are prey only
 *       for a group of them - or for a lone one whose quarry is already wounded and bleeding. The young of any big
 *       plant-eater are always fair game when it is hungry (Battle at Big Rock's Nasutoceratops calf).</li>
 *   <li><b>The campsite raid</b> (Battle at Big Rock): hungry at night, it smells a camp - a lit campfire with people
 *       round it - from afar and comes crashing in.</li>
 *   <li><b>Knows when to give up</b> (Battle at Big Rock): hit hard in the face by an arrow or a bolt, or taking a beating
 *       from something it hunts (a parent defending its young), it breaks off and slinks back into the forest.</li>
 *   <li><b>The stampede</b> (Fallen Kingdom): burnt or caught in an explosion, it bolts in panic - and every Allosaurus
 *       nearby stampedes with it.</li>
 *   <li><b>Big Al's limp</b> (Walking with Dinosaurs): badly hurt, it limps (slower) until it has healed.</li>
 *   <li>Long arms with three big hooked claws (it rakes with them); rivals: the Ceratosaurus and Torvosaurus of its
 *       own world, the Carnotaurus, and (as for every big predator) the other big carnivores.</li>
 *   <li>Four colour schemes: Fallen Kingdom (the film look), Big Rock (the short film's scarred animal), Morrison and
 *       Fern; a hatchling takes a parent's.</li>
 * </ul>
 * Male and female; never tamed.
 */
public class Allosaurus extends IndominusRex {

    /** Renderer scale: hips ~2.2 blocks up, ~11 blocks from snout to tail tip (a T. rex is 14.5). */
    public static final float ALLO_MODEL_SCALE = 0.78F;
    /** The colour schemes, by variant id (textures/entity/allosaurus/<name>.png); 0 is the film's look. */
    public static final String[] VARIANT_NAMES = {"fallen_kingdom", "big_rock", "morrison", "fern"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/allosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/allosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /**
     * Big plant-eaters (by entity id, this mod's or another's): too big for one Allosaurus, prey for a group. Their
     * young are prey for any hungry one.
     */
    public static final Set<String> BIG_GAME = Set.of(
            "brachiosaurus", "apatosaurus", "brontosaurus", "diplodocus", "camarasaurus", "mamenchisaurus", "dreadnoughtus",
            "nigersaurus", "argentinosaurus", "patagotitan", "stegosaurus", "kentrosaurus", "ankylosaurus", "parasaurolophus",
            "edmontosaurus", "corythosaurus", "lambeosaurus", "iguanodon", "camptosaurus", "triceratops", "styracosaurus",
            "sinoceratops", "nasutoceratops", "therizinosaurus", "pachycephalosaurus");
    /** Rival predators: the Ceratosaurus and Torvosaurus of the Morrison Formation (the Carnotaurus by class). */
    public static final Set<String> RIVALS = Set.of("ceratosaurus", "torvosaurus", "saurophaganax");
    /** How far the others come from to join a hunt / a fight, and how far a stampede spreads. */
    public static final double GROUP_RANGE = 40.0D;
    private static final double STAMPEDE_RANGE = 24.0D;
    /** The hatchet bite: the gape before the blow (ticks), and its damage (x the bite). */
    private static final int GAPE_TICKS = 10;
    private static final float HATCHET_DAMAGE = 1.5F;
    /** Bleed and wait: how far it hangs back from its wounded quarry. */
    private static final double WAIT_MIN = 11.0D;
    private static final double WAIT_MAX = 20.0D;
    /** How much of its health it takes in a few seconds from what it hunts before it gives up (Battle at Big Rock). */
    private static final float GIVE_UP_SHARE = 0.25F;
    private static final ResourceLocation LIMP_ID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "allosaurus_limp");

    // ---- the hatchet bite / bleed and wait
    private int hatchetCooldown = 60;
    private int gapeTicks;
    @Nullable
    private LivingEntity gapeTarget;
    private boolean pendingHatchet;
    private int waitTicks;
    @Nullable
    private LivingEntity waitTarget;
    // ---- the group
    private boolean answering;
    private int callCooldown;
    // ---- giving up
    private float recentDamage;
    private int recentDamageTicks;
    // ---- stampede, camp raids
    private int stampedeTicks;
    @Nullable
    private Vec3 stampedeFrom;
    private int campCooldown = 200;

    public Allosaurus(EntityType<? extends Allosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 90;
        // the long head on its S-curved neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 5.6F, 4.6F);
        this.placePart("neck", 3.7F, 3.9F);
        this.placePart("tail_base", -2.8F, 2.6F);
        this.placePart("tail_mid", -4.6F, 2.3F);
        this.placePart("tail_tip", -7.0F, 2.1F);
    }

    public static AttributeSupplier.Builder createAllosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 110.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.ARMOR, 5.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.25D);
    }

    // =========================================================================== identity & body

    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    @Override
    public String speciesLabel() {
        return "Allosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.gapeTicks > 0) return name + " (gaping)";
        if (this.waitTicks > 0) return name + " (waiting for its quarry to bleed)";
        if (this.stampedeTicks > 0) return name + " (stampeding)";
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
        return ALLO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    private static String idOf(Entity e) {
        return EntityType.getKey(e.getType()).getPath();
    }

    /** A big plant-eater (see {@link #BIG_GAME}). */
    public static boolean isBigGame(Entity e) {
        return BIG_GAME.contains(idOf(e));
    }

    /** Badly hurt it limps (Big Al): below 30 % of its health until it is back above half. */
    public boolean isLimping() {
        if (this.isBaby() || !this.isAlive()) return false;
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);     // (synced: the client sees it too)
        return this.getHealth() < this.getMaxHealth() * 0.3F
                || speed != null && speed.hasModifier(LIMP_ID) && this.getHealth() < this.getMaxHealth() * 0.5F;
    }

    // =========================================================================== temperament

    /**
     * What it goes for once it SEES it: players and villagers (config), its rivals, animals, small dinosaurs and the
     * young of big ones when it is hungry or needs to heal, big plant-eaters with a group (or a lone one whose quarry is
     * bleeding), and whatever attacks it. Not while it stampedes, not the quarry it is waiting on.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e) || this.isRetreating() || this.stampedeTicks > 0) return false;
        if (e instanceof IndominusRex other) {
            if (this.isAlly(other)) return false;
            return this.isRival(other) || this.isPrey(other) || this.provokedBy(other);
        }
        boolean strongEnough = this.getHealth() >= this.getMaxHealth() * 0.4F;
        if (e instanceof Player p) {
            return !p.isCreative() && !p.isSpectator() && this.canHuntPlayer(p) && strongEnough && this.canReach(p);
        }
        if (!(e instanceof Mob) || !this.canHunt() || !this.canReach(e)) return false;
        if (e instanceof AbstractVillager) return this.attackVillagersConfig() && strongEnough;
        if (this.isPrey(e)) return true;
        return this.provokedBy(e) && strongEnough;
    }

    /**
     * Food: as for the others (animals, small dinosaurs, when hungry or hurt), plus the young of big plant-eaters, and
     * big game itself (big plant-eaters, the biggest animals) when it hunts with others or its quarry is already
     * bleeding.
     */
    @Override
    public boolean isPrey(LivingEntity e) {
        if (super.isPrey(e)) return true;
        if (!this.canHunt() || !(this.wantsFood() || this.needsHealing()) || !HearingRules.isFoodAnimal(e)) return false;
        if (e instanceof FlyingAnimal || !this.canReach(e) || e instanceof Allosaurus) return false;
        boolean bleeding = e.hasEffect(ModEffects.LACERATION.delegate()) || e.getHealth() < e.getMaxHealth() * 0.35F;
        if (e instanceof IndominusRex r) {
            if (!isBigGame(r)) return false;                                     // (another predator: a rival, not food)
            if (r.isBaby()) return true;                                         // the calf (Battle at Big Rock)
            return IndominusConfig.alloGroupHunting() && this.groupNearby() > 0 || bleeding;
        }
        // the biggest animals (a camel, a horse, a sniffer...) and other mods' big plant-eaters
        if (!(e instanceof Animal)) return false;
        if (isBigGame(e)) return e.isBaby() || IndominusConfig.alloGroupHunting() && this.groupNearby() > 0 || bleeding;
        return e.getBbWidth() < 2.5F && (IndominusConfig.alloGroupHunting() && this.groupNearby() > 0 || bleeding);
    }

    /**
     * Other Allosaurus are never rivals (they live in loose groups and only fight back); big plant-eaters are prey, not
     * rivals; its own world's predators and the Carnotaurus are; and, as for every big predator, the other big carnivores.
     */
    @Override
    public boolean isRival(IndominusRex other) {
        if (other == this || !other.isAlive() || this.isBaby()) return false;
        if (other instanceof Allosaurus || isBigGame(other)) return false;
        if (other.isBaby()) return false;
        if (other instanceof Carnotaurus || RIVALS.contains(idOf(other))) return true;
        return super.isRival(other);
    }

    /** It follows a wounded quarry's blood trail; close behind what it hunts, it keeps on its scent. */
    @Override
    public boolean smells(LivingEntity target) {
        if (target.isAlive() && (target == this.getTarget() || target == this.waitTarget)) {
            double d = this.distanceToSqr(target);
            if (target.hasEffect(ModEffects.LACERATION.delegate()) && d < 40.0D * 40.0D) return true;
            if (d < 12.0D * 12.0D) return true;
        }
        return super.smells(target);
    }

    // =========================================================================== the hatchet bite

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (this.pendingHatchet && !this.isAttacking()) this.pendingHatchet = false;   // (the bite was cut short)
        if (this.gapeTicks > 0 || this.pendingHatchet) return true;              // (busy: the hunt goal waits)
        if (!IndominusConfig.alloHatchetBite() || !sees || this.isBaby() || this.isInWater() || this.hatchetCooldown > 0
                || this.isAttacking()) {
            return false;
        }
        float s = this.sizeScale() / MODEL_SCALE;
        // in front of the jaws, a little further than a plain bite reaches (it lunges into the blow)
        if (!this.inArc(target, 9.5D, 40.0F, false) || this.distanceTo(target) > 3.0D * s + 4.0D + target.getBbWidth() * 0.5D
                || !this.clearSight(target)) {
            return false;
        }
        boolean big = target.getBbWidth() * target.getBbHeight() >= this.getBbWidth() * this.getBbHeight() * 0.7F;
        if (this.random.nextInt(big ? 2 : 3) != 0) return false;
        ModLog.info("{} GAPES its jaws for the hatchet bite at {}", ModLog.who(this), ModLog.who(target));
        this.gapeTarget = target;
        this.gapeTicks = GAPE_TICKS;
        this.getNavigation().stop();
        this.playAction(IndominusAction.HISS);                                   // (the jaws gape wide)
        return true;
    }

    private void tickHatchet() {
        if (this.hatchetCooldown > 0) this.hatchetCooldown--;
        if (this.pendingHatchet && !this.isAttacking()) this.pendingHatchet = false;   // (another action cut the bite short)
        if (this.gapeTicks <= 0) return;
        LivingEntity t = this.gapeTarget;
        if (t == null || !t.isAlive() || t != this.getTarget() || this.isRetreating() || this.stampedeTicks > 0) {
            this.gapeTicks = 0;
            this.gapeTarget = null;
            return;
        }
        this.getNavigation().stop();
        this.turnBodyToward(t.getX(), t.getZ(), 20.0F);
        this.getLookControl().setLookAt(t, 30.0F, 30.0F);
        if (--this.gapeTicks > 0) return;
        // the blow: a lunge, the upper jaw driven down like a hatchet
        this.gapeTarget = null;
        this.hatchetCooldown = 70 + this.random.nextInt(50);
        if (this.isAttacking()) return;
        this.skidForward(0.35D);
        this.pendingHatchet = true;
        this.startAttack(IndominusAction.BITE, t);
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.BITE && this.pendingHatchet) {
            this.pendingHatchet = false;
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.inArc(target, 9.5D, 45.0F, false)
                    && this.distanceTo(target) < 3.0D * s + 3.5D + target.getBbWidth() * 0.5D && this.clearSight(target)) {
                this.hatchet(target);
            } else {
                ModLog.debug("{} hatchet bite missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** The hatchet bite lands: a heavy slash, and the wound keeps bleeding (deeper with every one). */
    private void hatchet(LivingEntity t) {
        ModLog.info("{} HATCHET BITE on {}", ModLog.who(this), ModLog.who(t));
        this.hurtOne(t, HATCHET_DAMAGE, 1.0F);
        if (!t.isAlive() || t instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        MobEffectInstance old = t.getEffect(ModEffects.LACERATION.delegate());
        int level = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
        t.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 200 + 60 * level, level), this);
        if (t instanceof Player) t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0), this);
        // a giant: back off and let it bleed
        boolean big = t.getBbWidth() * t.getBbHeight() >= this.getBbWidth() * this.getBbHeight() * 0.9F
                || t.getMaxHealth() >= this.getMaxHealth();
        if (big && !(t instanceof Player)) this.beginWait(t);
    }

    // =========================================================================== bleed and wait

    private void beginWait(LivingEntity t) {
        ModLog.info("{} backs off to let {} BLEED", ModLog.who(this), ModLog.who(t));
        this.waitTarget = t;
        this.waitTicks = 100 + this.random.nextInt(80);
        this.ignoreTarget(t, this.waitTicks);
        this.setTarget(null);
        this.setCharging(false);
    }

    private void endWait(boolean resume) {
        LivingEntity t = this.waitTarget;
        this.waitTicks = 0;
        this.waitTarget = null;
        if (t != null) this.ignoreTarget(t, 0);                                  // (it may go for it again)
        if (resume && t != null && t.isAlive() && this.getTarget() == null && !this.isRetreating() && this.canAttack(t)) {
            ModLog.info("{} goes back in on {} (it has bled long enough)", ModLog.who(this), ModLog.who(t));
            this.setTarget(t);
            if (!this.isActionLocked()) this.playAction(IndominusAction.SNARL);
        }
    }

    private void tickWait() {
        if (this.waitTicks <= 0) return;
        LivingEntity t = this.waitTarget;
        if (t == null || !t.isAlive() || t.level() != this.level() || this.isRetreating() || this.stampedeTicks > 0
                || this.distanceToSqr(t) > 64.0D * 64.0D) {
            this.endWait(false);
            return;
        }
        // something else came for it: the wait is over
        if (this.getTarget() != null && this.getTarget() != t) {
            this.endWait(false);
            return;
        }
        if (--this.waitTicks <= 0 || !t.hasEffect(ModEffects.LACERATION.delegate()) && this.waitTicks < 60) {
            this.endWait(true);
            return;
        }
        // shadow it: close enough to follow, too far for its horns, tail or feet
        double d = this.distanceTo(t);
        if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
            if (d < WAIT_MIN) {
                Vec3 to = this.fleePoint(t.position(), 10);
                if (to != null) this.getNavigation().moveTo(to.x, to.y, to.z, SPEED_TROT);
            } else if (d > WAIT_MAX) {
                this.getNavigation().moveTo(t, SPEED_WALK);
            } else {
                this.getNavigation().stop();
            }
        }
        this.getLookControl().setLookAt(t, 20.0F, 20.0F);
    }

    public boolean isWaitingForBleed() {
        return this.waitTicks > 0;
    }

    // =========================================================================== the loose group

    /** Adult Allosaurus near enough to hunt with. */
    private int groupNearby() {
        return this.level().getEntitiesOfClass(Allosaurus.class, this.getBoundingBox().inflate(24.0D),
                a -> a != this && a.isAlive() && !a.isBaby() && !a.isRetreating()).size();
    }

    /** How many others are hunting its quarry with it right now (Jade). */
    public int huntingGroupSize() {
        LivingEntity t = this.getTarget() != null ? this.getTarget() : this.waitTarget;
        if (t == null) return 0;
        return this.level().getEntitiesOfClass(Allosaurus.class, this.getBoundingBox().inflate(GROUP_RANGE),
                a -> a != this && a.isAlive() && (a.getTarget() == t || a.waitTarget == t)).size();
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (target == null || target == old || this.level().isClientSide() || this.answering || this.isBaby()) return;
        if (IndominusConfig.alloGroupHunting() && !(target instanceof Allosaurus)) this.callGroup(target, false);
    }

    /**
     * A hunt or a fight starts: the others nearby may join it, each for its own reasons - a big meal draws the hungry
     * ones (and most others), a fight about half of them, a small meal only the hungry.
     */
    private void callGroup(LivingEntity enemy, boolean attacked) {
        if (!enemy.isAlive()) return;
        boolean bigMeal = isBigGame(enemy) || enemy.getBbWidth() * enemy.getBbHeight() >= this.getBbWidth() * this.getBbHeight() * 0.7F
                && HearingRules.isFoodAnimal(enemy);
        boolean meal = !attacked && HearingRules.isFoodAnimal(enemy) && !(enemy instanceof Player);
        int joined = 0;
        for (Allosaurus other : this.level().getEntitiesOfClass(Allosaurus.class, this.getBoundingBox().inflate(GROUP_RANGE),
                a -> a != this && a.isAlive() && !a.isBaby())) {
            if (other.getTarget() != null || other.isRetreating() || other.stampedeTicks > 0 || other.waitTicks > 0) continue;
            if (!other.canAttack(enemy) || !other.canReach(enemy)) continue;
            if (enemy instanceof Player p && (p.isCreative() || p.isSpectator() || !other.canHuntPlayer(p))) continue;
            boolean joins;
            if (bigMeal) joins = other.wantsFood() || other.getRandom().nextInt(3) != 0;
            else if (meal) joins = other.wantsFood() && other.isHuntable(enemy);
            else joins = other.isClanmate(this) || other.getRandom().nextBoolean();
            if (!joins) continue;
            if (other.isSleeping()) other.wakeUp();
            other.answering = true;
            try {
                other.setTarget(enemy);
            } finally {
                other.answering = false;
            }
            joined++;
            ModLog.info("{} joins {} against {}", ModLog.who(other), ModLog.who(this), ModLog.who(enemy));
        }
        if (joined > 0 && this.callCooldown <= 0) {
            this.callCooldown = 300;
            this.playSound(ModSounds.ALLO_CALL.get(), 3.0F, this.getVoicePitch());
        }
    }

    /** Those chasing the same quarry close by share what they see. */
    @Override
    public boolean packSees(LivingEntity target) {
        for (Allosaurus other : this.level().getEntitiesOfClass(Allosaurus.class, this.getBoundingBox().inflate(24.0D),
                a -> a != this && a.isAlive() && a.getTarget() == target)) {
            if (other.isTargetVisible()) return true;
        }
        return false;
    }

    /** Squabbling over a kill: two feeding side by side snarl at each other, and the weaker one backs off. */
    private void tickSquabble() {
        if ((this.tickCount + this.getId()) % 60 != 0 || this.isBaby() || this.getBehaviourState() != IndominusState.FEED) return;
        for (Allosaurus other : this.level().getEntitiesOfClass(Allosaurus.class, this.getBoundingBox().inflate(7.0D),
                a -> a != this && a.isAlive() && !a.isBaby() && a.getBehaviourState() == IndominusState.FEED && !a.isClanmate(this))) {
            if (this.random.nextInt(3) != 0) continue;
            Allosaurus weaker = other.getHealth() * other.getScale() < this.getHealth() * this.getScale() ? other : this;
            Allosaurus stronger = weaker == this ? other : this;
            ModLog.info("{} squabbles over the kill with {} - {} backs off", ModLog.who(this), ModLog.who(other), ModLog.who(weaker));
            if (!stronger.isActionLocked()) stronger.playAction(IndominusAction.SNARL);
            weaker.beginSubmit(stronger, 80, false);
            return;
        }
    }

    // =========================================================================== giving up, stampedes, limping

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        if (this.gapeTicks > 0 && amount >= 4.0F) {                                  // (a hard hit breaks the gape)
            this.gapeTicks = 0;
            this.gapeTarget = null;
        }
        // Fallen Kingdom: fire or a blast - it bolts, and the others stampede with it
        if (IndominusConfig.alloStampede() && !this.isBaby()
                && (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_EXPLOSION))) {
            Vec3 from = source.getSourcePosition() != null ? source.getSourcePosition() : this.position();
            this.stampede(from, true);
            return result;
        }
        LivingEntity attacker = source.getEntity() instanceof LivingEntity l && l != this ? l : null;
        if (attacker == null) return result;
        if (IndominusConfig.alloGroupHunting() && !(attacker instanceof Allosaurus)) this.callGroup(attacker, true);
        // Battle at Big Rock: a beating from what it hunts (or a parent defending its young) - it gives up
        if (!(attacker instanceof IndominusRex r && this.isRival(r))) {
            this.recentDamage += amount;
            this.recentDamageTicks = 100;
            if (this.recentDamage >= this.getMaxHealth() * GIVE_UP_SHARE && !this.isRetreating()) this.giveUp(attacker, "takes a beating");
        }
        return result;
    }

    /** Battle at Big Rock: a bolt in the face makes it think again. */
    @Override
    public boolean hurtFromPart(IndominusPart part, DamageSource source, float amount) {
        boolean hit = super.hurtFromPart(part, source, amount);
        if (hit && !this.level().isClientSide() && this.isAlive() && "head".equals(part.name)
                && source.is(DamageTypeTags.IS_PROJECTILE) && amount * part.damageScale >= 3.0F
                && source.getEntity() instanceof LivingEntity shooter && !this.isRetreating()) {
            this.playAction(IndominusAction.RECOIL);
            this.giveUp(shooter, "shot in the face");
        }
        return hit;
    }

    /** It isn't a persistent hunter: it breaks off, backs away and slinks back into the forest. */
    private void giveUp(LivingEntity from, String why) {
        ModLog.info("{} GIVES UP on {} ({}) - slinks away", ModLog.who(this), ModLog.who(from), why);
        this.recentDamage = 0.0F;
        this.gapeTicks = 0;
        this.gapeTarget = null;
        if (this.waitTicks > 0) this.endWait(false);
        this.setTarget(null);
        this.setCharging(false);
        this.ignoreTarget(from, 2400);
        if (!this.isActionLocked()) this.playAction(IndominusAction.HISS);
        this.fleeFrom(from, 120);
        this.setHuntCooldown(600);
    }

    /** Panic: it runs from the fire / the blast; every Allosaurus near it runs too. */
    private void stampede(Vec3 from, boolean spread) {
        if (this.stampedeTicks > 0) {
            this.stampedeTicks = Math.max(this.stampedeTicks, 60);
            return;
        }
        ModLog.info("{} STAMPEDES away from {}", ModLog.who(this), ModLog.pos(from));
        this.stampedeTicks = 100 + this.random.nextInt(40);
        this.stampedeFrom = from;
        this.gapeTicks = 0;
        this.gapeTarget = null;
        if (this.waitTicks > 0) this.endWait(false);
        this.setTarget(null);
        if (this.isSleeping()) this.wakeUp();
        if (!this.isActionLocked()) this.playAction(IndominusAction.STARTLE);
        if (!spread) return;
        for (Allosaurus other : this.level().getEntitiesOfClass(Allosaurus.class, this.getBoundingBox().inflate(STAMPEDE_RANGE),
                a -> a != this && a.isAlive() && !a.isBaby() && a.stampedeTicks <= 0)) {
            other.stampede(from, false);
        }
    }

    private void tickStampede() {
        if (this.stampedeTicks <= 0) return;
        Vec3 from = this.stampedeFrom != null ? this.stampedeFrom : this.position();
        if (--this.stampedeTicks <= 0) {
            this.stampedeFrom = null;
            return;
        }
        if (this.getTarget() != null) this.setTarget(null);
        this.useStamina(0.5F);
        if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
            Vec3 to = this.fleePoint(from, 24);
            if (to != null) this.getNavigation().moveTo(to.x, to.y, to.z, SPEED_RUN);
        }
    }

    /** Big Al: badly hurt, it limps (a quarter slower) until it has healed past half its health. */
    private void tickLimp() {
        if (this.tickCount % 20 != 0) return;
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        boolean limping = speed.hasModifier(LIMP_ID);
        if (!limping && !this.isBaby() && this.getHealth() < this.getMaxHealth() * 0.3F) {
            ModLog.info("{} is badly hurt - it LIMPS", ModLog.who(this));
            speed.addOrUpdateTransientModifier(new AttributeModifier(LIMP_ID, -0.25D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else if (limping && (this.getHealth() >= this.getMaxHealth() * 0.5F || this.isBaby())) {
            speed.removeModifier(LIMP_ID);
        }
    }

    // =========================================================================== the campsite raid (Battle at Big Rock)

    /** Hungry at night, it smells a camp (a lit campfire with people round it) from far off and comes for it. */
    private void tickCampRaid() {
        if (this.campCooldown > 0) {
            this.campCooldown--;
            return;
        }
        this.campCooldown = 100;
        if (!IndominusConfig.alloCampRaids() || !this.attackPlayersConfig() || this.isBaby() || !this.level().isNight()
                || !this.wantsFood() || this.getTarget() != null || this.isRetreating() || this.stampedeTicks > 0
                || this.waitTicks > 0 || this.getBehaviourState() == IndominusState.SUBMIT) {
            return;
        }
        for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(48.0D, 16.0D, 48.0D),
                p -> !p.isCreative() && !p.isSpectator() && p.isAlive())) {
            BlockPos fire = campfireNear(p.blockPosition());
            if (fire == null) continue;
            ModLog.info("{} smells the camp at {} ({})", ModLog.who(this), ModLog.pos(Vec3.atCenterOf(fire)), p.getName().getString());
            this.campCooldown = 1200;
            if (!this.isActionLocked()) this.playAction(IndominusAction.SNIFF);
            this.rushTo(Vec3.atBottomCenterOf(fire), 0.7F, "smells a camp");
            return;
        }
    }

    @Nullable
    private BlockPos campfireNear(BlockPos around) {
        for (BlockPos pos : BlockPos.betweenClosed(around.offset(-6, -2, -6), around.offset(6, 3, 6))) {
            BlockState state = this.level().getBlockState(pos);
            if (CampfireBlock.isLitCampfire(state)) return pos.immutable();
        }
        return null;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.recentDamageTicks > 0 && --this.recentDamageTicks == 0) this.recentDamage = 0.0F;
        if (this.getTarget() == null && this.gapeTicks > 0) {
            this.gapeTicks = 0;
            this.gapeTarget = null;
        }
        this.tickHatchet();
        this.tickWait();
        this.tickStampede();
        this.tickSquabble();
        this.tickLimp();
        this.tickCampRaid();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.alloAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.alloAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.alloNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.alloMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.alloAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.alloArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Allosaurus && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Allosaurus;            // (super checks the sexes)
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Allosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.ALLOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Allosaurus baby = ModEntities.ALLOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Allosaurus a && this.random.nextBoolean() ? a.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
        }
        return baby;
    }

    // =========================================================================== spawning

    /** Only ever hatched from an egg (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkAllosaurusSpawnRules(EntityType<Allosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                    BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    // =========================================================================== sounds (the Allosaurus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.ALLO_ROAR.get();
            case BITE, CLAW_SWIPE, HEADBUTT, TAIL_WHIP -> ModSounds.ALLO_ATTACK.get();
            case HISS, SNARL, STARTLE -> ModSounds.ALLO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.ALLO_STEP.get();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.ALLO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 3.4F;
            case HISS, SNARL -> 2.0F;
            default -> super.volumeFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        return base == null ? null : ModSounds.ALLO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ALLO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.ALLO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.8F : 2.0F;
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.ALLO_STEP.get();
    }

    @Override
    protected float footstepVolume() {
        return 0.8F;
    }
}
