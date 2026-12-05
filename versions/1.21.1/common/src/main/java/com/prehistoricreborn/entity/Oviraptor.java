package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.IndominusEatGoal;
import com.prehistoricreborn.entity.ai.IndominusTendNestGoal;
import com.prehistoricreborn.entity.ai.OviraptorBroodGoal;
import com.prehistoricreborn.entity.ai.OviraptorEggGoal;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.PetPackGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * Oviraptor: a small, feathered, bird-like omnivore (this mod's own design) - the one dinosaur here that can be a pet.
 * <ul>
 *   <li><b>Peaceful unless provoked</b>: it never picks a fight. It pecks and claws back at whatever hurts it (a player
 *       included) for a while, then calms down. Badly hurt, it runs.</li>
 *   <li><b>Tamed with eggs</b> (the shared pet code, {@link SmallPetDinosaur}): feed a wild one Minecraft eggs - each has
 *       about a 1 in 3 chance (hearts when it works, smoke when it doesn't). A tamed one follows its owner, sits / stands
 *       up when the owner right-clicks it (sneak + right-click: wander / follow), defends its owner (it goes for whatever
 *       hurts the owner and whatever the owner attacks), and never turns on its owner: the owner's blows do nothing at
 *       all. Eggs heal it; a tamed male and female fed eggs breed.</li>
 *   <li><b>An egg thief</b>: it snaps up dropped eggs, pesters chickens until one drops an egg in fright, and wild ones
 *       raid turtle nests and other dinosaurs' eggs. A tamed one fetches the eggs it finds and brings them to its
 *       owner (and now and then drops a feather).</li>
 *   <li><b>Nests and broods</b>: a pair lays a clutch in a twig nest; the parents sit on it (mostly at night) and give
 *       the threat display - arms and feathers fanned, a hiss - to anything that comes close. Creatures that keep
 *       coming are attacked; a wild one pecks a player who keeps coming ([aggression] carnivoresAttackPlayers), a tamed
 *       one only warns other players.</li>
 *   <li><b>Its owner is never a threat</b> (PetTrust): a tamed one never warns, hisses at, startles at or runs from its
 *       owner - nor the owner's mount, pets, team or what the owner throws. At the nest the owner is greeted with a chirp
 *       and can take the eggs; coming back to it, it greets them too.</li>
 *   <li><b>Flocks</b>: wild ones live in small flocks. One that sees a big predator gives the alarm call and the whole
 *       flock runs; one that is attacked calls and the flock mobs the attacker together.</li>
 * </ul>
 * Males carry the big red casque and the bright blue face; females have a smaller, duller crest.
 */
public class Oviraptor extends SmallPetDinosaur {

    /** Renderer scale: hips ~0.8 blocks up, ~3.5 blocks from beak to tail tip. */
    public static final float OVI_MODEL_SCALE = 0.28F;
    public static final ResourceLocation TEXTURE_MALE = tex("male");
    public static final ResourceLocation TEXTURE_FEMALE = tex("female");
    public static final ResourceLocation GLOW_MALE = tex("male_glow");
    public static final ResourceLocation GLOW_FEMALE = tex("female_glow");
    public static final int MALE = 0, FEMALE = 1;

    /** Eggs: what it eats, what tames it (about 1 in 3), heals it and gets a tamed pair breeding. */
    public static final PetDiet DIET = PetDiet.builder().favourite(0.34F, 5.0F, Items.EGG).build();

    private static final int FLAG_DISPLAY = FLAG_SPECIES_1;

    /** How far its calls carry to the rest of the flock. */
    public static final double FLOCK_RANGE = 24.0D;

    private int displayTicks;
    private int displayCooldown;
    private int callCooldown;
    private int alarmCooldown = 40;
    private int featherTime;
    /** Playing the ROAR action as a call (soundFor picks the call / alarm over the screech). */
    private boolean calling;
    private boolean alarm;

    public Oviraptor(EntityType<? extends Oviraptor> type, Level level) {
        super(type, level);
        this.xpReward = 5;
        this.featherTime = 6000 + this.random.nextInt(6000);
        // the head at the top of the long neck, the shortish tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.8F, 3.7F);
        this.placePart("neck", 2.15F, 3.15F);
        this.placePart("tail_base", -1.95F, 2.3F);
        this.placePart("tail_mid", -3.3F, 2.05F);
        this.placePart("tail_tip", -4.6F, 1.75F);
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/oviraptor/" + name + ".png");
    }

    public static AttributeSupplier.Builder createOviraptorAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 18.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.1D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    // =========================================================================== goals

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // no ambushes (it never hunts anything), it only tends its own nest (OviraptorBroodGoal), and it finds its own
        // food (OviraptorEggGoal, foraging) - the shared eat goal would have a pet eat the eggs it just brought its owner
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal || g instanceof IndominusTendNestGoal
                || g instanceof IndominusEatGoal);
        this.addPetGoals();                                            // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(2, new OviraptorBroodGoal(this));
        this.goalSelector.addGoal(6, new OviraptorEggGoal(this));
        this.goalSelector.addGoal(9, new PetPackGoal(this, 12.0D));    // the wild flock keeps together
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Oviraptor";
    }

    @Override
    public String variantName() {
        return (this.isFemale() ? "female" : "male") + (this.isTame() ? " (tamed)" : "");
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return id == FEMALE ? FEMALE : MALE;
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(this.random.nextBoolean() ? MALE : FEMALE);
    }

    @Override
    public boolean ownSexSystem() {
        return true;
    }

    @Override
    public void setSexFromGenes(boolean male) {
        this.setVariantId(male ? MALE : FEMALE);
    }

    @Override
    public boolean isFemale() {
        return this.getVariantId() == FEMALE;
    }

    @Override
    public float crestScale() {
        return this.isFemale() ? 0.62F : 1.0F;
    }

    @Override
    public boolean fansArms() {
        return true;
    }

    @Override
    public float modelScale() {
        return OVI_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return IndominusConfig.oviTaming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.EGG_NUDGE;
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.OVI_TAMED.get();
    }

    // =========================================================================== the threat display

    @Override
    public boolean isFrillFlared() {
        return this.petFlag(FLAG_DISPLAY);
    }

    public boolean canDisplay() {
        return this.displayCooldown <= 0 && !this.isActionLocked() && !this.isBaby();
    }

    /** Arms swung up and out with the flight feathers fanned, tail fan raised, beak open: a hiss. */
    public void threatDisplay() {
        this.displayTicks = Math.max(this.displayTicks, IndominusAction.FRILL_DISPLAY.duration + 8);
        this.setPetFlag(FLAG_DISPLAY, true);
        this.playAction(IndominusAction.FRILL_DISPLAY);
        this.displayCooldown = 100 + this.random.nextInt(60);
    }

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        // squaring up to something: now and then the display before it goes in (never at its owner's side)
        if (sees && !this.trusts(target) && this.canDisplay() && dist > 2.5D && dist < 9.0D && this.random.nextInt(4) == 0) {
            this.getNavigation().stop();
            this.turnBodyToward(target.getX(), target.getZ(), 60.0F);
            this.threatDisplay();
            return true;
        }
        return false;
    }

    @Override
    public boolean isPrey(LivingEntity entity) {
        return false;                                                 // eggs, seeds and greens: it hunts nothing
    }

    // =========================================================================== the flock

    /** Something hurt this one: it calls, and the flock mobs the attacker - or runs from a big predator. */
    @Override
    protected void onHurtBy(LivingEntity attacker) {
        if (!IndominusConfig.oviFlockCalls() || this.callCooldown > 0) return;
        boolean predator = isBigPredator(attacker);
        int joined = 0;
        for (Oviraptor mate : this.flockmates()) {
            if (predator) {
                if (!mate.isTame()) mate.flee(attacker, 120);
            } else if (!mate.trusts(attacker) && !mate.isBaby()) {
                mate.provoke(attacker);
            }
            joined++;
        }
        if (predator && !this.isTame()) this.flee(attacker, 120);
        this.call(predator);
        ModLog.debug("{} hurt by {} - calls the flock ({} {})", ModLog.who(this), ModLog.who(attacker), joined,
                predator ? "run" : "mob it");
    }

    /** Every other Oviraptor of its own side within {@link #FLOCK_RANGE}. */
    public java.util.List<Oviraptor> flockmates() {
        return this.packmates(Oviraptor.class, FLOCK_RANGE);
    }

    /** Its alarm at a frightening sound (SoundFrightGoal): the alarm call. */
    @Override
    public void soundAlarmCall() {
        this.call(true);
    }

    /** A call: the contact / rally call, or the alarm when a predator is about. */
    public void call(boolean alarmCall) {
        this.callCooldown = 160 + this.random.nextInt(80);
        if (this.isActionLocked()) {
            this.playSound(alarmCall ? ModSounds.OVI_ALARM.get() : ModSounds.OVI_CALL.get(), 2.2F, this.getVoicePitch());
            return;
        }
        this.calling = true;
        this.alarm = alarmCall;
        try {
            this.playAction(IndominusAction.ROAR);
        } finally {
            this.calling = false;
            this.alarm = false;
        }
    }

    /** Every second: a big predator in sight? The alarm call - and the flock runs. */
    private void watchForPredators() {
        if (this.alarmCooldown > 0 || this.isBaby() || this.isSleeping() || !IndominusConfig.oviFlockCalls()) return;
        IndominusRex rex = this.bigPredatorInSight(16.0D);
        if (rex == null) return;
        ModLog.debug("{} spots {} - ALARM CALL", ModLog.who(this), ModLog.who(rex));
        this.alarmCooldown = 300;
        this.call(true);
        if (!this.isTame()) this.flee(rex, 140);
        for (Oviraptor mate : this.flockmates()) {
            if (!mate.isTame()) mate.flee(rex, 140);
            mate.alarmCooldown = Math.max(mate.alarmCooldown, 200);
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if (this.displayTicks > 0 && --this.displayTicks == 0) this.setPetFlag(FLAG_DISPLAY, false);
        if (this.tickCount % 20 == 0) this.watchForPredators();
        // a tamed adult moults a feather now and then
        if (this.isTame() && !this.isBaby() && IndominusConfig.oviFeathers() && --this.featherTime <= 0) {
            this.featherTime = 6000 + this.random.nextInt(6000);
            this.spawnAtLocation(new ItemStack(Items.FEATHER));
            SoundEvent plop = VanillaSounds.get(VanillaSounds.CHICKEN_EGG);
            if (plop != null) this.playSound(plop, 0.6F, 1.3F);
        }
        // an omnivore: hungry and nothing better about, it pecks up seeds, shoots and insects from the ground
        if (this.isHungry() && this.tickCount % 100 == 0 && this.getTarget() == null && !this.isActionLocked()
                && this.getBehaviourState() == IndominusState.IDLE && this.onGround() && this.random.nextInt(3) == 0
                && this.level().getBlockState(this.blockPosition().below()).is(net.minecraft.tags.BlockTags.DIRT)) {
            this.getNavigation().stop();
            this.playAction(IndominusAction.CHEW);
            this.onAte();
            ModLog.debug("{} forages", ModLog.who(this));
        }
        // a wild one doesn't carry things about for long: whatever it holds, it eats
        if (!this.isTame() && this.isCarrying() && this.tickCount % 40 == 0 && !this.isActionLocked()) {
            this.eatHeld();
        }
    }

    /** Hunts nothing, so it isn't driven out by hunger: it rests in the heat of the day and sleeps at night. */
    @Override
    public boolean isRestTime() {
        long time = this.level().getDayTime() % 24000L;
        return time > 5500L && time < 7500L;
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return false;
    }

    @Override
    protected boolean attackVillagersConfig() {
        return false;
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.oviNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.oviMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.oviAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.oviArmor();
    }

    // =========================================================================== breeding & the nest

    /** A pair is a male and a female. */
    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Oviraptor o && o.isFemale() != this.isFemale() && this.sameSide(o);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Oviraptor o && o.isFemale() != this.isFemale();
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        return ModBlocks.OVIRAPTOR_EGG.get().defaultBlockState();
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Oviraptor baby = ModEntities.OVIRAPTOR.get().create(level);
        if (baby != null) {
            baby.setVariantId(level.getRandom().nextBoolean() ? MALE : FEMALE);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    // =========================================================================== spawning & saving

    /** In small flocks in savannas, badlands and the edges of jungles. */
    public static boolean checkOviraptorSpawnRules(EntityType<Oviraptor> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                   BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        // (the cheap ground test first: the entity count searches a wide area)
        if (!Mob.checkMobSpawnRules(type, level, spawnType, pos, random)) return false;
        return level.getEntitiesOfClass(Oviraptor.class, new AABB(pos).inflate(96.0D)).size() < 6;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("FeatherTime", this.featherTime);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("FeatherTime")) this.featherTime = Math.max(1, tag.getInt("FeatherTime"));
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? (this.alarm ? ModSounds.OVI_ALARM.get() : ModSounds.OVI_CALL.get()) : ModSounds.OVI_SCREECH.get();
            case BITE, HEADBUTT -> ModSounds.OVI_PECK.get();
            case CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.OVI_HISS.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.OVI_HISS.get();
            case STOMP, STAGGER -> this.stepType().getStepSound();
            case CHIRP, RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.OVI_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.calling ? 2.4F : 1.8F;
            case FRILL_DISPLAY, HISS -> 1.3F;
            case EGG_NUDGE, NUZZLE -> 0.6F;
            default -> super.volumeFor(action) * 0.5F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP || this.getTarget() != null) return null;
        return ModSounds.OVI_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.OVI_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.OVI_DEATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 160;
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.0F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.6F : this.isFemale() ? 1.08F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }

    // ---- footsteps: like Minecraft's own mobs, the step sound of whatever block it walks on (grass, sand, stone,
    // wood, snow...), quiet, played on the tick each foot plants in the animation

    /** The block whose step sound it makes: what it stands on, or a carpet / snow layer it walks through. */
    private net.minecraft.world.level.block.SoundType stepType() {
        BlockPos pos = this.getOnPos();
        BlockState state = this.level().getBlockState(pos);
        BlockState inside = this.level().getBlockState(pos.above());
        if (inside.is(net.minecraft.tags.BlockTags.INSIDE_STEP_SOUND_BLOCKS)) {
            pos = pos.above();
            state = inside;
        }
        if (state.isAir()) return net.minecraft.world.level.block.SoundType.GRASS;
        return com.prehistoricreborn.platform.Services.PLATFORM.getSoundType(state, this.level(), pos, this);
    }

    @Override
    protected SoundEvent footstepSound() {
        return this.stepType().getStepSound();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return this.stepType().getStepSound();
    }

    @Override
    protected float footstepPitch(float strength) {
        return this.stepType().getPitch() * (1.0F + (this.random.nextFloat() - 0.5F) * 0.08F);
    }

    /** About as loud as a vanilla mob's step (the block's step volume x 0.15) at a walk, a little louder at a run. */
    @Override
    protected float footstepVolume() {
        return 0.06F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.35F * this.stepType().getVolume();
    }
}
