package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.entity.sound.HearingRules;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Tyrannosaurus rex. Built on the Indominus: the same senses (eyesight-only targeting, hearing, touch), hunting
 * phases, retreat-heal-return, swimming, nests, eggs and clans, the same animation system on its own model. What
 * makes it a T. rex:
 * <ul>
 *   <li><b>Not a killing machine:</b> it attacks players and villagers on sight, but hunts animals only when it is
 *       hungry (or hurt and needs to eat to heal). Other creatures are left alone unless they attack it.</li>
 *   <li><b>Arch-rival of the Indominus:</b> the two always fight when they meet (see {@link IndominusRex#isRival}).</li>
 *   <li><b>T. rex never fight each other - they team up</b> (like in the films): when one goes into a fight, the
 *       others within 48 blocks join it, and when one is attacked they come running.</li>
 *   <li><b>No camouflage</b> and no "pretend to give up" ambush: it stalks in the open and, losing its quarry, searches.</li>
 *   <li>Tiny arms (no claw swipe); the strongest bite. A bit smaller than the Indominus; females are larger.</li>
 *   <li>Males and females (a breeding pair is a male and a female) and the coats from the reference sheet.</li>
 * </ul>
 */
public class TyrannosaurusRex extends IndominusRex {

    /** Renderer scale of the model (adult ~4.5 blocks tall at the hips/back, ~14.5 blocks long). */
    public static final float TREX_MODEL_SCALE = 1.1F;
    /** Females are about 6 % bigger (as in real tyrannosaurs). */
    private static final ResourceLocation FEMALE_SIZE = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "female_size");
    private static final double FEMALE_SIZE_BONUS = 0.06D;

    /** How far a T. rex in a fight (or under attack) brings the others. */
    private static final double TEAM_RANGE = 48.0D;

    private boolean female;
    private boolean sexDecided;
    /** Joining a fight because another T. rex called (so it doesn't call everyone again). */
    private boolean answeringCall;
    private int lastCallForHelp = -1000;

    public TyrannosaurusRex(EntityType<? extends TyrannosaurusRex> type, Level level) {
        super(type, level);
        this.xpReward = 110;
        // the head sits a little lower on the short, thick S-neck (adult offsets in blocks, like the Indominus)
        this.placePart("head", 5.7F, 3.85F);
        this.placePart("neck", 3.6F, 3.2F);
    }

    public static AttributeSupplier.Builder createTyrannosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 140.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D)
                .add(Attributes.ARMOR, 7.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 3.0D);
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "T.rex";
    }

    @Override
    public String variantName() {
        return this.getTrexVariant().getName() + (this.female ? " F" : " M");
    }

    public TyrannosaurusVariant getTrexVariant() {
        return TyrannosaurusVariant.byId(this.getVariantId());
    }

    public void setTrexVariant(TyrannosaurusVariant variant) {
        this.setVariantId(variant.forSex(this.female).getId());
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return TyrannosaurusVariant.byId(id).getId();
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setTrexVariant(TyrannosaurusVariant.forBiome(biome, this.random, this.female));
    }

    public boolean isFemale() {
        return this.female;
    }

    @Override
    public boolean ownSexSystem() {
        return true;
    }

    @Override
    public void setSexFromGenes(boolean male) {
        this.setFemale(!male);
    }

    /** Sets the sex (and with it the female size bonus); a sex-specific coat is swapped to match. */
    public void setFemale(boolean female) {
        this.female = female;
        this.sexDecided = true;
        AttributeInstance scale = this.getAttribute(Attributes.SCALE);
        if (scale != null) {
            scale.removeModifier(FEMALE_SIZE);
            if (female) scale.addPermanentModifier(new AttributeModifier(FEMALE_SIZE, FEMALE_SIZE_BONUS, AttributeModifier.Operation.ADD_VALUE));
        }
        this.refreshDimensions();
        this.setVariantId(this.getTrexVariant().forSex(female).getId());
    }

    private void ensureSex() {
        if (!this.sexDecided) this.setFemale(this.random.nextBoolean());
    }

    @Override
    public float modelScale() {
        return TREX_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    // =========================================================================== temperament

    /**
     * What it goes for once it SEES it. Unlike the Indominus it doesn't kill everything in sight:
     * <ul>
     *   <li>players and villagers: on sight (config)</li>
     *   <li>the Indominus: always (arch-rivals); a strange T. rex: territorial rival</li>
     *   <li>animals: only when it is hungry, or hurt and needs to eat to heal ({@link #isPrey})</li>
     *   <li>anything else (monsters, golems, other mods' mobs): only if it attacked the T. rex</li>
     * </ul>
     * Creative / spectator players, its family and what it can't reach are always spared.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e == this || !e.isAlive() || !this.canAttack(e) || this.isRetreating()) return false;
        if (e instanceof IndominusRex other) {
            // rivals; a small dinosaur when it is hungry; and any dinosaur that goes for it (not its own kind)
            return this.isRival(other) || other.isSmallDinosaur() && this.isPrey(other) || this.provokedBy(other) && !this.isAlly(other);
        }
        boolean strongEnough = this.getHealth() >= this.getMaxHealth() * 0.4F;
        if (e instanceof Player p) {
            return !p.isCreative() && !p.isSpectator() && this.canHuntPlayer(p) && strongEnough && this.canReach(p);
        }
        if (!(e instanceof Mob) || !this.canHunt() || !this.canReach(e)) return false;
        if (e instanceof AbstractVillager) return this.attackVillagersConfig() && strongEnough;
        if (this.isPrey(e)) return true;                       // a meal - only when hungry or needing to heal
        return this.provokedBy(e) && strongEnough;              // it fights back, but doesn't start it
    }


    /** A natural predator: it hunts for food and fights back, but doesn't attack everything it sees. */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    // =========================================================================== the pack: T. rex team up

    /** Another T. rex is never a rival (they team up); the Indominus always is. */
    @Override
    public boolean isRival(IndominusRex other) {
        if (this.isSameSpecies(other)) return false;
        return super.isRival(other);
    }

    /** Every T. rex is a friend (its roars are familiar, never a stranger to go and fight). */
    @Override
    public boolean isAlly(IndominusRex other) {
        return this.isSameSpecies(other) && other != this;
    }

    /** Going into a fight: the other T. rex around come and join it. */
    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (target != null && target != old && !this.level().isClientSide() && !this.answeringCall && !this.isBaby()) {
            this.rally(target, false);
        }
    }

    /** Attacked: the other T. rex around come running, even if they haven't seen the attacker yet. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level().isClientSide() && this.isAlive() && source.getEntity() instanceof LivingEntity attacker
                && attacker != this && !this.isSameSpecies(attacker) && this.tickCount - this.lastCallForHelp > 60) {
            this.lastCallForHelp = this.tickCount;
            this.rally(attacker, true);
        }
        return result;
    }

    /**
     * Brings the other T. rex within {@link #TEAM_RANGE} into this fight. Those already fighting, retreating to heal,
     * hatchlings and the ones that can't get at the enemy stay out. A meal is only shared by the hungry: allies join
     * a hunt for an animal only if they want it themselves.
     */
    private void rally(LivingEntity enemy, boolean attacked) {
        if (this.isSameSpecies(enemy) || !enemy.isAlive()) return;
        boolean meal = !attacked && HearingRules.isFoodAnimal(enemy) && !(enemy instanceof IndominusRex);
        int joined = 0;
        for (TyrannosaurusRex ally : this.level().getEntitiesOfClass(TyrannosaurusRex.class, this.getBoundingBox().inflate(TEAM_RANGE),
                a -> a != this && this.isSameSpecies(a) && a.isAlive() && !a.isBaby())) {
            if (ally.getTarget() != null || ally.isRetreating() || !ally.canAttack(enemy) || !ally.canReach(enemy)) continue;
            if (meal && !ally.isHuntable(enemy)) continue;
            if (ally.isSleeping()) ally.wakeUp();
            ally.answeringCall = true;
            try {
                ally.setTarget(enemy);
            } finally {
                ally.answeringCall = false;
            }
            joined++;
            ModLog.info("{} TEAMS UP with {} against {}", ModLog.who(ally), ModLog.who(this), ModLog.who(enemy));
        }
        if (joined > 0 && !this.isActionLocked() && attacked) this.playAction(IndominusAction.ROAR);   // the call
    }

    /** Teamwork: another T. rex fighting the same enemy has it in sight - so this one knows where it is too. */
    @Override
    public boolean packSees(LivingEntity target) {
        for (TyrannosaurusRex ally : this.level().getEntitiesOfClass(TyrannosaurusRex.class, this.getBoundingBox().inflate(TEAM_RANGE),
                a -> a != this && this.isSameSpecies(a) && a.isAlive() && a.getTarget() == target)) {
            if (ally.isTargetVisible()) return true;
        }
        return false;
    }

    /** Tiny two-fingered arms: no claw swipe (it bites, stomps, headbutts and swings its tail). */
    @Override
    public boolean canClaw(LivingEntity target) {
        return false;
    }

    // =========================================================================== no camouflage, no ambush

    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    /** No chameleon skin to lie hidden with: having lost its quarry it searches for it instead. */
    @Override
    public boolean tryBeginAmbush(Vec3 hidingSpot, Player quarry) {
        return false;
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.trexAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.trexAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.trexNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.trexMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.trexAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.trexArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return this.isSameSpecies(other) && other instanceof TyrannosaurusRex t && t.female != this.female;
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && this.isSameSpecies(other) && other instanceof TyrannosaurusRex t && t.female != this.female;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        TyrannosaurusRex baby = ModEntities.TYRANNOSAURUS_REX.get().create(level);
        if (baby != null) {
            baby.setFemale(level.getRandom().nextBoolean());
            baby.setTrexVariant(this.inheritCoat(otherParent, level.getRandom()));
            baby.markVariantDecided();
            baby.setClan(this.getClan());                          // family: never fights its parents
        }
        return baby;
    }

    private TyrannosaurusVariant inheritCoat(@Nullable AgeableMob other, RandomSource random) {
        if (random.nextInt(10) == 0) return TyrannosaurusVariant.random(random, random.nextBoolean());
        if (other instanceof TyrannosaurusRex t && random.nextBoolean()) return t.getTrexVariant();
        return this.getTrexVariant();
    }

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        return ModBlocks.TYRANNOSAURUS_EGG.get().defaultBlockState()
                .setValue(IndominusEggBlock.VARIANT, this.inheritCoat(mate, random).getId());
    }

    // =========================================================================== spawning & saving

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType,
                                        @Nullable SpawnGroupData spawnGroupData) {
        this.ensureSex();                                          // before the coat is picked (some coats are sex-specific)
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    public static boolean checkTyrannosaurusSpawnRules(EntityType<TyrannosaurusRex> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                       BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide() && !this.sexDecided) this.ensureSex();   // (summoned without finalizeSpawn)
        super.tick();
        // allies meeting: an unbonded male and female sometimes court and pair up (as the Indominus does with strangers)
        if (!this.level().isClientSide() && this.isAlive() && !this.isBaby() && this.getTarget() == null
                && (this.tickCount + this.getId()) % 100 == 0) {
            for (TyrannosaurusRex other : this.level().getEntitiesOfClass(TyrannosaurusRex.class, this.getBoundingBox().inflate(24.0D),
                    o -> o != this && this.isSameSpecies(o) && o.isAlive() && !o.isBaby() && o.getTarget() == null)) {
                if (this.tryCourt(other)) break;
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Female", this.female);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Female")) {
            this.female = tag.getBoolean("Female");
            this.sexDecided = true;
            this.setVariantId(this.getTrexVariant().forSex(this.female).getId());
            // (the female size modifier is saved with the attributes)
        }
    }

    // =========================================================================== sounds (T. rex recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.TREX_ROAR.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP -> ModSounds.TREX_ATTACK.get();
            case STOMP, STAGGER -> ModSounds.TREX_STEP.get();
            case HISS, SNARL, STARTLE -> ModSounds.TREX_SNARL.get();
            case CHIRP -> this.isBaby() ? ModSounds.TREX_CHIRP.get() : ModSounds.TREX_RUMBLE.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.TREX_RUMBLE.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.TREX_STEP.get();
    }

    /** Its everyday idle sound is mostly a low rumble (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.TREX_RUMBLE.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null) return null;
        return this.isBaby() ? ModSounds.TREX_CHIRP.get() : ModSounds.TREX_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.TREX_CHIRP.get() : ModSounds.TREX_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TREX_DEATH.get();
    }
}
