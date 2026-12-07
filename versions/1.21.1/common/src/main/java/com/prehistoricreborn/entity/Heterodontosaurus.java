package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.config.species.HeterodontosaurusConfig;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Heterodontosaurus tucki - "different-toothed lizard": a tiny ornithischian of the Early Jurassic of southern Africa
 * (the upper Elliot Formation, ~200-190 million years ago), about 1.2 m long and a few kilograms - with THREE kinds of
 * teeth: incisor-like pegs at the front, a pair of big curved TUSKS, and chisel-like cheek teeth. Long, strong arms with
 * big clawed hands; perhaps an omnivore (plants, and the insects and small things it could catch); a coat of long
 * bristles like its cousin Tianyulong's (most of its skins). On screen: The Dinosaurs (Netflix, 2026: a plumed
 * Heterodontosaurus brought to life by ILM). Built on its cousin the Hypsilophodon ({@link Hypsilophodon}): the herd's
 * alarm and lookout, the zig-zag sprint, its shyness and the taming (sweet berries and carrots) and the running mate come
 * with it (and follow the Hypsilophodon's switches). Its own:
 * <ul>
 *   <li><b>The tusk display</b>: a small hunter (a fox, a cat, a wild wolf, a little meat-eating dinosaur) or a rival male
 *       that comes close is met with a gape that bares the tusks and a hiss - and backs off. A wild one stands its ground
 *       against small hunters instead of running (the big ones it still flees).</li>
 *   <li><b>The tusk bite</b>: its bite slashes with the tusks - a bleeding wound (Laceration) for a few seconds.</li>
 *   <li><b>The omnivore</b>: it snaps up the bugs it finds (silverfish, endermites), eats eggs and spider eyes it comes
 *       across - and a tamed one keeps the pests away from its owner.</li>
 *   <li><b>The burrow</b>: badly hurt and chased, it dives into a burrow it scrapes in soft ground and vanishes until the
 *       danger is gone (hunters lose it); in hot, dry country it digs in through the heat of the day - the old idea that
 *       it slept out the dry season underground (aestivation).</li>
 * </ul>
 * Four colour schemes: Elliot, Karoo, Plumed (bristled, the documentaries' look) and Scaly (the old bare-skinned museum
 * look); a hatchling takes a parent's.
 */
public class Heterodontosaurus extends Hypsilophodon {

    /** Renderer scale: hips ~0.4 blocks up, ~1.3 blocks from beak to tail tip. */
    public static final float HETERO_MODEL_SCALE = 0.135F;
    public static final String[] VARIANT_NAMES = {"elliot", "karoo", "plumed", "scaly"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/heterodontosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/heterodontosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Does this skin wear the bristles (the model's feather group)? All but the Scaly one. */
    public static boolean bristled(int variant) {
        return variant != 3;
    }

    /** Its diet: the Hypsilophodon's favourites tame it (sweet berries, carrots); it eats eggs and spider eyes too. */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.34F, 3.0F, Items.SWEET_BERRIES, Items.CARROT)
            .food(0.15F, 2.5F, Items.EGG, Items.SPIDER_EYE, Items.POTATO, Items.BEETROOT, Items.APPLE, Items.GLOW_BERRIES, Items.MELON_SLICE)
            .food(0.07F, 2.0F, Items.WHEAT, Items.KELP, Items.DRIED_KELP)
            .treat(1.5F, Items.FERN, Items.LARGE_FERN, Items.SHORT_GRASS, Items.TALL_GRASS, Items.WHEAT_SEEDS, Items.HANGING_ROOTS)
            .build();

    /** Synced pet flags: in its burrow; baring its tusks. */
    private static final int FLAG_BURROWED = FLAG_SPECIES_2;
    private static final int FLAG_DISPLAY = FLAG_SPECIES_3;

    // ---- the tusk display
    private int displayTicks;
    private int displayCooldown = 60;
    private int duelCheck = 200;
    // ---- the burrow
    private int burrowTicks;
    private int burrowCooldown = 200;
    private boolean burrowForHeat;
    private int heatCheck;
    private boolean hotCountry;

    public Heterodontosaurus(EntityType<? extends Heterodontosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 2;
        // the short head, the neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.4F, 4.7F);
        this.placePart("neck", 2.3F, 4.2F);
        this.placePart("tail_base", -1.3F, 3.6F);
        this.placePart("tail_mid", -3.3F, 3.45F);
        this.placePart("tail_tip", -5.6F, 3.3F);
    }

    public static AttributeSupplier.Builder createHeterodontosaurusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.4D)
                .add(Attributes.ATTACK_DAMAGE, 2.5D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Heterodontosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isBurrowed()) return name + " (in its burrow)";
        if (this.isTame()) return name + " (tamed)";
        return name + " (group of " + this.getHerdSize() + ")";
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
        return HETERO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    public boolean isBurrowed() {
        return this.petFlag(FLAG_BURROWED);
    }

    public boolean isBaringTusks() {
        return this.petFlag(FLAG_DISPLAY);
    }

    // =========================================================================== the pet (as the Hypsilophodon; its own diet and abilities)

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return HeterodontosaurusConfig.taming();
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.HETERO_CALL.get();
    }

    /** It leads no one home (that is the Hypsilophodon's), and digs no roots: its companion gift is pest control. */
    @Override
    protected boolean pathfinder() {
        return false;
    }

    @Override
    protected boolean forager() {
        return false;
    }

    @Override
    protected SoundEvent callSound(boolean alarmCall) {
        return alarmCall ? ModSounds.HETERO_ALARM.get() : ModSounds.HETERO_CALL.get();
    }

    @Override
    protected String alarmMessage() {
        return "message.prehistoricreborn.heterodontosaurus.alarm";
    }

    /** The omnivore: wild, it picks up eggs and spider eyes (and eats them). */
    @Override
    public boolean wildTakes(ItemEntity item) {
        ItemStack s = item.getItem();
        return HeterodontosaurusConfig.omnivore() && !this.isBurrowed() && (s.is(Items.EGG) || s.is(Items.SPIDER_EYE) || s.is(Items.TURTLE_EGG));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || HeterodontosaurusConfig.omnivore() && stack.is(Items.TURTLE_EGG);
    }

    // =========================================================================== the omnivore: bugs

    private static boolean isBug(LivingEntity e) {
        return e instanceof Silverfish || e instanceof Endermite;
    }

    /** It goes for the bugs it sees (and a tamed one keeps them off its owner). */
    @Override
    protected boolean extraHuntable(LivingEntity e) {
        return HeterodontosaurusConfig.omnivore() && !this.isBaby() && isBug(e);
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity victim) {
        boolean r = super.killedEntity(level, victim);
        if (isBug(victim)) {
            ModLog.debug("{} snaps up {}", ModLog.who(this), ModLog.who(victim));
            this.heal(2.0F);
            this.onAte();
            if (!this.isActionLocked()) this.playAction(IndominusAction.SWALLOW);
        }
        return r;
    }

    // =========================================================================== the tusk display

    /** A small hunter it faces down: a fox, a cat or ocelot, a wild wolf, a little meat-eating dinosaur. */
    private boolean isSmallHunter(LivingEntity e) {
        if (!e.isAlive() || e == this || this.trusts(e) || this.isFriend(e)) return false;
        if (e instanceof IndominusRex r) {
            if (r.isHerbivore() || r instanceof Heterodontosaurus) return false;
            return r.isBaby() || r.getBbWidth() <= 0.9F && r.getBbHeight() <= 1.4F;
        }
        if (e instanceof Wolf w) return !w.isTame();
        if (e instanceof Cat c) return !c.isTame();
        return e instanceof Fox || e instanceof Ocelot;
    }

    /** A grown one doesn't run from a small hunter (it bares its tusks at it instead); everything else as the Hypsilophodon. */
    @Override
    protected boolean isThreat(LivingEntity e) {
        if (HeterodontosaurusConfig.tuskDisplay() && !this.isBaby() && this.isSmallHunter(e)) return false;
        return super.isThreat(e);
    }

    /** The gape that bares the tusks, and a hiss: small hunters near it back off. */
    public void tuskDisplay(@Nullable LivingEntity at) {
        this.displayTicks = 40;
        this.displayCooldown = 100 + this.random.nextInt(80);
        this.setPetFlag(FLAG_DISPLAY, true);
        if (at != null) this.getLookControl().setLookAt(at, 60.0F, 60.0F);
        if (!this.isActionLocked()) this.playAction(IndominusAction.FRILL_DISPLAY);
        else this.playSound(ModSounds.HETERO_THREAT.get(), 1.0F, this.getVoicePitch());
        ModLog.info("{} BARES ITS TUSKS{}", ModLog.who(this), at != null ? " at " + ModLog.who(at) : "");
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(8.0D, 3.0D, 8.0D),
                this::isSmallHunter)) {
            if (e instanceof IndominusRex r) {
                r.beginSubmit(this, 60, true);
                r.ignoreTarget(this, 400);
            } else if (e instanceof net.minecraft.world.entity.PathfinderMob m) {
                if (m.getTarget() == this || m.getTarget() != null && this.isFriend(m.getTarget())) m.setTarget(null);
                Vec3 to = net.minecraft.world.entity.ai.util.DefaultRandomPos.getPosAway(m, 10, 5, this.position());
                if (to != null) m.getNavigation().moveTo(to.x, to.y, to.z, 1.4D);
            }
        }
    }

    private void tickDisplay() {
        if (this.displayCooldown > 0) this.displayCooldown--;
        if (this.displayTicks > 0 && --this.displayTicks == 0) this.setPetFlag(FLAG_DISPLAY, false);
        if (!HeterodontosaurusConfig.tuskDisplay() || this.isBaby() || this.isBurrowed() || this.isSleeping()
                || (this.tickCount + this.getId()) % 10 != 0) return;
        // a small hunter coming close: bare the tusks; one that keeps coming gets bitten
        LivingEntity near = null;
        double best = 6.0D * 6.0D;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(6.0D, 3.0D, 6.0D), this::isSmallHunter)) {
            double d = this.distanceToSqr(e);
            if (d < best && this.clearSight(e)) {
                best = d;
                near = e;
            }
        }
        if (near != null) {
            if (this.displayCooldown <= 0) this.tuskDisplay(near);
            else if (best < 2.5D * 2.5D && this.getTarget() == null && !this.isSitting()) this.provoke(near);
            return;
        }
        // rival males: two wild grown males close together face off, tusks bared; the lesser one gives way
        if (this.isTame() || this.isFemale() || --this.duelCheck > 0) return;
        this.duelCheck = 40 + this.random.nextInt(40);
        for (Heterodontosaurus rival : this.packmates(Heterodontosaurus.class, 5.0D)) {
            if (rival.isBaby() || rival.isFemale() || rival.isTame() || this.random.nextInt(6) != 0) continue;
            this.tuskDisplay(rival);
            rival.tuskDisplay(this);
            Heterodontosaurus loser = this.getHealth() * (0.8F + 0.4F * this.random.nextFloat())
                    >= rival.getHealth() * (0.8F + 0.4F * this.random.nextFloat()) ? rival : this;
            loser.flee(loser == this ? rival : this, 60);
            ModLog.debug("{} gives way to its rival's tusks", ModLog.who(loser));
            break;
        }
    }

    // =========================================================================== the tusk bite

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        super.resolveAttack(action, target);
        if (action == IndominusAction.BITE && HeterodontosaurusConfig.tuskBite() && target != null && target.isAlive() && !this.isBaby()
                && this.distanceTo(target) < 1.6D + target.getBbWidth() * 0.5D) {
            MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
            if (old == null || old.getDuration() < 40) target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 80, 0), this);
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), 4, 0.2D, 0.2D, 0.2D, 0.1D);
            }
        }
    }

    /** Hurt by something small, a grown one fights back with its tusks (a big predator it still runs from). */
    @Override
    protected void onHurtBy(LivingEntity attacker) {
        if (!this.isBaby() && this.isSmallHunter(attacker) && HeterodontosaurusConfig.tuskDisplay() && this.getHealth() > this.getMaxHealth() * 0.3F) {
            this.provoke(attacker);
            return;
        }
        super.onHurtBy(attacker);
    }

    // =========================================================================== the burrow

    /** Soft ground it can scrape a burrow in. */
    private boolean diggable(BlockState s) {
        return s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL) || s.is(Blocks.FARMLAND) || s.is(Blocks.MUD)
                || s.is(Blocks.DIRT_PATH);
    }

    private void startBurrow(boolean heat) {
        BlockPos below = this.blockPosition().below();
        BlockState under = this.level().getBlockState(below);
        this.burrowForHeat = heat;
        this.burrowTicks = heat ? 1200 + this.random.nextInt(1200) : 240 + this.random.nextInt(160);
        this.burrowCooldown = heat ? 600 : 900;
        this.setPetFlag(FLAG_BURROWED, true);
        this.setInvisible(true);
        this.getNavigation().stop();
        this.setTarget(null);
        this.digParticles(under, 20);
        this.playSound(ModSounds.HETERO_DIG.get(), 0.8F, this.getVoicePitch());
        // hunters lose it
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(24.0D), m -> m.getTarget() == this)) {
            m.setTarget(null);
            if (m instanceof IndominusRex r) r.ignoreTarget(this, 400);
        }
        ModLog.info("{} DIVES INTO ITS BURROW{}", ModLog.who(this), heat ? " (the heat of the day)" : "");
    }

    public void leaveBurrow() {
        if (!this.isBurrowed()) return;
        this.burrowTicks = 0;
        this.setPetFlag(FLAG_BURROWED, false);
        this.setInvisible(false);
        this.digParticles(this.level().getBlockState(this.blockPosition().below()), 14);
        this.playSound(ModSounds.HETERO_DIG.get(), 0.7F, this.getVoicePitch() * 1.1F);
        ModLog.debug("{} comes out of its burrow", ModLog.who(this));
    }

    private void digParticles(BlockState under, int n) {
        if (!(this.level() instanceof ServerLevel sl) || under.isAir()) return;
        sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), this.getX(), this.getY() + 0.1D, this.getZ(), n, 0.25D, 0.05D, 0.25D, 0.05D);
    }

    private void tickBurrow() {
        if (this.burrowCooldown > 0) this.burrowCooldown--;
        if (--this.heatCheck <= 0) {
            this.heatCheck = 100;
            Holder<Biome> b = this.level().getBiome(this.blockPosition());
            this.hotCountry = b.is(BiomeTags.IS_BADLANDS) || b.is(BiomeTags.IS_SAVANNA)
                    || b.value().getBaseTemperature() >= 1.5F && !b.value().hasPrecipitation();
        }
        long t = this.level().getDayTime() % 24000L;
        boolean midday = t > 4500L && t < 8500L && this.level().canSeeSky(this.blockPosition());
        if (this.isBurrowed()) {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, Math.min(0.0D, this.getDeltaMovement().y), 0.0D);
            if (this.tickCount % 50 == 0) this.digParticles(this.level().getBlockState(this.blockPosition().below()), 2);
            LivingEntity owner = this.getOwner();
            boolean ownerLeaving = owner != null && this.isFollowing() && this.distanceToSqr(owner) > 12.0D * 12.0D;
            if (--this.burrowTicks <= 0 || !HeterodontosaurusConfig.burrow() || this.isInWater() || ownerLeaving
                    || this.burrowForHeat && !midday) {
                this.leaveBurrow();
            }
            return;
        }
        if (!HeterodontosaurusConfig.burrow() || this.burrowCooldown > 0 || !this.onGround() || this.isInWater() || this.isCarrying()
                || this.isActionLocked() || this.isGuiding()) return;
        if (!this.diggable(this.level().getBlockState(this.blockPosition().below()))) return;
        // chased and hurt (or a big hunter right on it): into the burrow
        LivingEntity from = this.getFleeFrom() instanceof LivingEntity l ? l : null;
        if (from != null && from.isAlive() && (this.getHealth() < this.getMaxHealth() * 0.6F
                || isBigPredator(from) && this.distanceToSqr(from) < 7.0D * 7.0D)) {
            this.startBurrow(false);
            return;
        }
        // the heat of the day in hot, dry country: a wild one (or a tamed one told to stay or wander) digs in
        if (this.hotCountry && midday && (!this.isTame() || !this.isFollowing()) && this.getTarget() == null && from == null
                && (this.tickCount + this.getId()) % 40 == 0 && this.random.nextInt(3) == 0) {
            this.startBurrow(true);
        }
    }

    /** In its burrow nothing finds it (it comes out if hurt anyway: a lucky blow, a fire). */
    @Override
    public boolean isQuarryFor(IndominusRex predator) {
        return !this.isBurrowed() && super.isQuarryFor(predator);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide() && this.isBurrowed()) this.leaveBurrow();
        return super.hurt(source, amount);
    }

    /** Asleep in the burrow through the midday heat. */
    @Override
    public boolean isRestTime() {
        return this.isBurrowed() && this.burrowForHeat || super.isRestTime();
    }

    // =========================================================================== ticking & saving

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickBurrow();
        this.tickDisplay();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("BurrowTicks", this.isBurrowed() ? this.burrowTicks : 0);
        tag.putBoolean("BurrowHeat", this.burrowForHeat);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.burrowTicks = tag.getInt("BurrowTicks");
        this.burrowForHeat = tag.getBoolean("BurrowHeat");
        boolean in = this.burrowTicks > 0;
        this.setPetFlag(FLAG_BURROWED, in);
        this.setInvisible(in);
    }

    // =========================================================================== Jade

    @Override
    public void jadeServerData(CompoundTag data) {
        if (this.hotCountry) data.putBoolean("HeteroHot", true);
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        String colours = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        lines.add(Component.translatable("jade.prehistoricreborn.heterodontosaurus.colours",
                Component.translatable("variant.prehistoricreborn.heterodontosaurus." + colours)).withStyle(ChatFormatting.GRAY));
        if (!this.isTame() && !this.isBaby() && this.getHerdSize() > 1) {
            lines.add(Component.translatable("jade.prehistoricreborn.heterodontosaurus.group", this.getHerdSize()).withStyle(ChatFormatting.GRAY));
        }
        if (this.isLookout()) lines.add(Component.translatable("jade.prehistoricreborn.heterodontosaurus.lookout").withStyle(ChatFormatting.YELLOW));
        if (this.isBurrowed()) lines.add(Component.translatable("jade.prehistoricreborn.heterodontosaurus.burrowed").withStyle(ChatFormatting.GOLD));
        if (this.isBaringTusks()) lines.add(Component.translatable("jade.prehistoricreborn.heterodontosaurus.tusks").withStyle(ChatFormatting.RED));
        if (data.getBoolean("HeteroHot")) lines.add(Component.translatable("jade.prehistoricreborn.heterodontosaurus.hot").withStyle(ChatFormatting.GRAY));
    }

    // =========================================================================== config

    @Override
    protected boolean naturalBreeding() {
        return HeterodontosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return HeterodontosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return HeterodontosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return HeterodontosaurusConfig.armor();
    }

    // =========================================================================== breeding (its own kind only)

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Heterodontosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.HETERODONTOSAURUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Heterodontosaurus baby = ModEntities.HETERODONTOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Heterodontosaurus h && this.random.nextBoolean() ? h.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkHeterodontosaurusSpawnRules(EntityType<Heterodontosaurus> type, net.minecraft.world.level.ServerLevelAccessor level,
                                                           net.minecraft.world.entity.MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION;
    }

    // =========================================================================== sounds (the Hypsilophodon's and Leaellynasaura's recordings, higher; a hiss)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.HETERO_CALL.get();
            case ALERT_SNAP -> this.alarmCallNow() ? ModSounds.HETERO_ALARM.get() : null;
            case CHIRP -> this.callingNow() ? ModSounds.HETERO_CALL.get() : this.isBaby() ? ModSounds.HETERO_CHIRP.get() : ModSounds.HETERO_AMBIENT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.HETERO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.HETERO_THREAT.get();
            case SCRATCH -> ModSounds.HETERO_DIG.get();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> this.isBaby() ? ModSounds.HETERO_CHIRP.get() : ModSounds.HETERO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isBurrowed() || this.isActionLocked() || this.getBehaviourState() == IndominusState.SLEEP) return null;
        if (this.getTarget() != null) return ModSounds.HETERO_THREAT.get();
        return this.isBaby() ? ModSounds.HETERO_CHIRP.get() : ModSounds.HETERO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.HETERO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.HETERO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.4F : 0.7F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.4F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.12F;
    }
}
