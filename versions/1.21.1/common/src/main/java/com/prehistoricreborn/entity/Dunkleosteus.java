package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.marine.MarineAnimal;
import com.prehistoricreborn.entity.marine.MarinePhase;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Dunkleosteus: the armoured giant of the Late Devonian seas (Dunkleosteus terrelli of the Cleveland Shale, ~372-359
 * million years ago), the placoderm "bone-head" - ~7.5 blocks from snout to tail fin (the popular 6-9 m; the latest
 * estimates make it nearer 4 m). A FISH on the swimmer framework (MarineAnimal): it breathes water, never leaves it, and
 * suffocates out of it. Its own:
 * <ul>
 *   <li><b>Bony blades, not teeth</b>: the self-sharpening edges of its jaw plates shear like guillotines - its bite
 *       <b>cuts through armour</b> (it ignores half of it and wears the armour down several times faster), <b>smashes a
 *       raised shield aside</b> (disabled, badly damaged) and leaves deep, bleeding wounds (laceration).</li>
 *   <li><b>The fastest jaws</b>: its four-bar jaw linkage throws the mouth open in a fiftieth of a second (the skull
 *       lifts as the lower jaw drops): the water rushing in <b>sucks small swimmers into its mouth</b> - and pulls a
 *       swimming player toward the blades.</li>
 *   <li><b>A slow cruiser that ambushes</b>: it drifts slowly, and when hungry it <b>lies in wait</b> low in the water;
 *       prey that comes in front of it meets a sudden <b>lunge</b> (a burst of speed and a harder bite).</li>
 *   <li><b>Armoured front, soft rear</b>: the bony head and chest shield blunt blows from the front (arrows glance off),
 *       the unarmoured back half and tail take extra damage - get behind it.</li>
 *   <li><b>Eats anything that swims</b>: fish (small ones swallowed whole), squid, turtles (it crunches through their
 *       shells), dolphins, drowned, players in the water; it <b>bites through boats</b> (Sea Monsters' shark cage).</li>
 *   <li><b>Boluses</b>: it could not digest bones - some time after a big meal it <b>coughs up a ball of bones</b>
 *       (the fossil boluses of the Cleveland Shale).</li>
 *   <li><b>Cannibal</b> (Walking with Monsters, and the bite wounds on fossil Dunkleosteus): strange adults fight to
 *       the death, and a hungry adult eats the young of others. The fry keep to the shallows and eat tiny fish.</li>
 *   <li>A fish: <b>eggs</b> laid on the bottom (the lab's can be placed in water), it <b>suffocates on land</b>.</li>
 *   <li><b>Four colour schemes</b>: Monsters (Walking with Monsters), Cleveland, Grouper and Barred; the young take a
 *       parent's.</li>
 * </ul>
 */
public class Dunkleosteus extends MarineAnimal {

    /** Renderer scale (one block = 13.3 model units): ~7.5 blocks from snout to tail fin, 1.6 blocks deep at the shield. */
    public static final float DUNK_MODEL_SCALE = 1.2F;
    /** A newly hatched fry's size (of an adult's): ~1.3 blocks long. */
    public static final float DUNK_BABY_SCALE = 0.18F;
    /** The colour schemes, by variant id (textures/entity/dunkleosteus/<name>.png). Never reorder (saved, and on eggs). */
    public static final String[] VARIANT_NAMES = {"monsters", "cleveland", "grouper", "barred"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/dunkleosteus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/dunkleosteus/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    private int lungeCooldown = 40;
    private int suctionTicks;
    private boolean lungeStrike;
    private int boatCooldown;
    @Nullable
    private Boat biteBoat;
    /** Ticks until it coughs up the bones of its last meals (0 = nothing to bring up). */
    private int bolusTimer;
    private int bolusMeals;
    private int fryFeedCooldown = 60;
    /** Ticks left of the lunge's burst (the model's charge pose) / of the bite at a boat. */
    private int burstTicks;
    private int boatBiteTicks;
    /** The hitbox part the current blow landed on (head / neck: the armour; tail: the soft rear), or null. */
    @Nullable
    private String partHit;

    public Dunkleosteus(EntityType<? extends Dunkleosteus> type, Level level) {
        super(type, level);
        this.xpReward = 60;
        // the bony head in front, the joint behind it inside the chest shield, the tapering tail (adult offsets in
        // blocks at the Indominus' scale - this model is drawn at that scale)
        this.placePart("head", 2.2F, 0.0F);
        this.placePart("neck", 1.0F, -0.25F);
        this.placePart("tail_base", -1.9F, -0.05F);
        this.placePart("tail_mid", -3.1F, 0.15F);
        this.placePart("tail_tip", -4.2F, 0.3F);
    }

    public static AttributeSupplier.Builder createDunkleosteusAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 120.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ATTACK_DAMAGE, 17.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.ARMOR, 10.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 4.0D);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Dunkleosteus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        return this.isStranded() ? name + " (stranded)" : this.isLurking() ? name + " (lying in wait)" : name;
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
        return DUNK_MODEL_SCALE * (this.isBaby() ? DUNK_BABY_SCALE : 1.0F);
    }

    @Override
    public float getAgeScale() {
        return this.isBaby() ? DUNK_BABY_SCALE : 1.0F;
    }

    /** No chromatophores. */
    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    // =========================================================================== the swimmer's settings

    /** A fish: it breathes water through its gills, and suffocates out of it. */
    @Override
    public boolean breathesAir() {
        return false;
    }

    @Override
    public int strandTolerance() {
        return IndominusConfig.dunkSuffocates() ? (this.isBaby() ? 100 : 200) : Integer.MAX_VALUE;
    }

    /** A slow cruiser (it is built like a tank): its speed is all in the lunge. */
    @Override
    public double swimSpeedFactor() {
        return this.isBaby() ? 0.1D : 0.075D;
    }

    @Override
    public float turnRateDegrees() {
        return this.isBaby() ? 22.0F : 9.0F;
    }

    @Override
    public float mouthAhead() {
        return 0.6F;
    }

    @Override
    public float biteReach() {
        return 1.6F;
    }

    /** It smells blood in the water (fish do, keenly), not as far as the Mosasaurus. */
    @Override
    public double bloodScentRange() {
        return this.isBaby() ? 0.0D : 24.0D;
    }

    /** A fish: eggs on the bottom. */
    @Override
    public boolean givesLiveBirth() {
        return false;
    }

    /** It shears and tears; it doesn't carry prey off. */
    @Override
    public boolean canSeize(LivingEntity e) {
        return false;
    }

    /** (No suffocation on land if the config turns it off: keep the gills "wet".) */
    @Override
    public void baseTick() {
        super.baseTick();
        if (!this.level().isClientSide() && this.isAlive() && !IndominusConfig.dunkSuffocates()) this.setAirSupply(this.getMaxAirSupply());
    }

    /** Hungry, grown and with nothing in sight: it lies in wait, low and still, for prey to come past its jaws. */
    public boolean isLurking() {
        return !this.isBaby() && this.isInWater() && this.getTarget() == null && this.wantsFood() && !this.isRetreating()
                && this.getBehaviourState() != IndominusState.SLEEP;
    }

    /** It has bones in its gut it will cough up (a bolus). */
    public boolean isDigesting() {
        return this.bolusTimer > 0;
    }

    /**
     * Lying in wait it barely moves: a few blocks at a time, hugging the bottom (the young stay up in the shallows -
     * the framework keeps hatchlings near the surface).
     */
    @Nullable
    @Override
    public Vec3 findSwimTarget(int radius, @Nullable Vec3 awayFrom) {
        if (awayFrom != null || !this.isLurking()) return super.findSwimTarget(radius, awayFrom);
        Vec3 p = super.findSwimTarget(Math.min(radius, 5), null);
        if (p == null) return null;
        BlockPos.MutableBlockPos b = BlockPos.containing(p).mutable();
        int n = 0;
        while (n++ < 24 && this.level().getFluidState(b.below()).is(FluidTags.WATER)) b.move(0, -1, 0);
        double floor = b.getY() + 0.4D;
        return new Vec3(p.x, Math.min(p.y, floor + this.getBbHeight() * 0.3D), p.z);
    }

    // =========================================================================== temperament & prey

    /** A natural predator: it hunts to eat and fights back (the lab hybrids attack everything). */
    @Override
    public boolean killsOnSight() {
        return false;
    }

    /**
     * Prey (when it is hungry or hurt): anything that swims and fits in its jaws - fish, squid, turtles, dolphins,
     * axolotls, drowned, guardians - animals in the water, dinosaurs in the water much smaller than it, and (config)
     * the young of other Dunkleosteus.
     */
    @Override
    public boolean isPrey(LivingEntity e) {
        if (!this.canHunt() || e instanceof Player || this.isBaby()) return false;
        if (!this.canReach(e)) return false;
        if (!this.wantsFood() && !this.needsHealing()) return false;
        if (e instanceof Dunkleosteus other) return IndominusConfig.dunkCannibalism() && other.isBaby() && !this.isAlly(other);
        if (e instanceof IndominusRex r) return r.isBaby() || dwarfs(this, r);
        return e.getBbWidth() < 2.0F && e.getBbWidth() * e.getBbHeight() < this.getBbWidth() * this.getBbHeight() * 0.8F;
    }

    /**
     * What it goes for once it sees it: players and villagers in its reach (config); prey ({@link #isPrey}); a strange
     * adult Dunkleosteus (a rival - they fought to the death); and anything that attacked it.
     */
    @Override
    public boolean isHuntable(LivingEntity e) {
        if (e instanceof IndominusRex other) {
            if (e == this || !other.isAlive() || !this.canAttack(other) || this.isRetreating() || this.isBaby()) return false;
            if (!this.canReach(other) || this.isAlly(other)) return false;
            if (other instanceof Dunkleosteus) return this.isRival(other) || this.provokedBy(other) || this.isPrey(other);
            return this.isPrey(other) || this.provokedBy(other);
        }
        return super.isHuntable(e);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH) || stack.is(Items.COOKED_COD)
                || stack.is(Items.COOKED_SALMON) || stack.is(Items.BEEF) || stack.is(Items.PORKCHOP) || stack.is(Items.MUTTON)
                || stack.is(Items.CHICKEN) || stack.is(Items.RABBIT) || stack.is(Items.ROTTEN_FLESH);
    }

    // =========================================================================== attacks

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || !this.isInWater()) return false;
        float s = this.sizeFactor();
        // a boat on the water: it comes up under it and bites through the hull (the shark cage in Sea Monsters)
        if (target.getVehicle() instanceof Boat boat) {
            if (!IndominusConfig.dunkBiteBoats() || this.boatCooldown > 0) return false;
            Vec3 mouth = this.mouthPoint();
            if (mouth.distanceToSqr(boat.position()) < Mth.square(3.0D * s) && this.isFacing(boat.getX(), boat.getZ(), 70.0F)) {
                ModLog.info("{} bites at the boat of {}", ModLog.who(this), ModLog.who(target));
                this.biteBoat = boat;
                this.boatCooldown = 60;
                this.boatBiteTicks = 14;
                this.startAttack(IndominusAction.HEADBUTT, target);
                return true;
            }
            return false;
        }
        // the lunge: prey in front of it, a few lengths off - a burst of speed, the jaws thrown open (suction), the snap
        if (this.lungeCooldown <= 0 && target.isInWater() && dist > 2.2D * s && dist < 8.0D * s
                && this.isFacing(target.getX(), target.getZ(), 25.0F) && this.strikeClear(this.headCenter(), target)) {
            Vec3 aim = target.getBoundingBox().getCenter().subtract(this.mouthPoint());
            double len = aim.length();
            if (len < 1.0E-3D) return false;
            Vec3 dir = aim.scale(1.0D / len);
            double burst = Mth.clamp(len * 0.14D, 0.45D, 0.95D);
            this.setDeltaMovement(this.getDeltaMovement().scale(0.3D).add(dir.scale(burst)));
            this.hasImpulse = true;
            this.lungeCooldown = 80 + this.random.nextInt(60);
            this.lungeStrike = true;
            this.burstTicks = 12;
            this.startSuction();
            this.startAttack(IndominusAction.BITE, target);
            if (this.level() instanceof ServerLevel sl) {
                Vec3 tail = this.bodyPoint(-3.5F, 0.8F);
                sl.sendParticles(ParticleTypes.BUBBLE, tail.x, tail.y, tail.z, 18, 0.5D * s, 0.4D * s, 0.5D * s, 0.15D);
            }
            ModLog.info("{} LUNGES at {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(len, 1));
            return true;
        }
        return false;
    }

    /** The jaws snap open: for a moment the water (and whatever small is swimming in it) rushes into its mouth. */
    private void startSuction() {
        if (!IndominusConfig.dunkSuction()) return;
        this.suctionTicks = 8;
        if (this.level() instanceof ServerLevel sl) {
            Vec3 m = this.mouthPoint();
            float s = this.sizeFactor();
            sl.sendParticles(ParticleTypes.BUBBLE, m.x, m.y, m.z, 24, 0.6D * s, 0.4D * s, 0.6D * s, 0.05D);
        }
    }

    private void tickSuction() {
        if (this.suctionTicks <= 0) return;
        this.suctionTicks--;
        if (this.isBaby() || !this.isInWater()) return;
        float s = this.sizeFactor();
        Vec3 mouth = this.mouthPoint();
        double range = 3.5D * s;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(mouth, mouth).inflate(range),
                e -> e != this && e.isAlive() && e.isInWater() && e.getBbWidth() <= 1.0F
                        && !(e instanceof Dunkleosteus d && !d.isBaby())
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            Vec3 c = e.getBoundingBox().getCenter();
            Vec3 to = mouth.subtract(c);
            double d = to.length();
            if (d > range || d < 1.0E-3D || !this.isFacing(c.x, c.z, 55.0F)) continue;
            if (!(e instanceof Player) && !(e instanceof IndominusRex) && e.getBbWidth() <= 0.8F && e.getMaxHealth() <= 12.0F && d < 1.3D * s
                    && (this.wantsFood() || this.getTarget() == e)) {
                // a small fish sucked right in: swallowed whole
                ModLog.info("{} sucks in {} and swallows it", ModLog.who(this), ModLog.who(e));
                e.hurt(this.damageSources().mobAttack(this), e.getMaxHealth() * 10.0F);
                if (!e.isAlive()) this.onSwallowed(e);
                continue;
            }
            double pull = 0.22D * (1.0D - d / range) + 0.06D;
            if (e instanceof Player) pull *= 0.7D;
            e.setDeltaMovement(e.getDeltaMovement().add(to.scale(pull / d)));
            e.hurtMarked = true;
        }
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        float s = this.sizeFactor();
        if (action == IndominusAction.HEADBUTT) {
            // the bite through a boat's hull
            Boat boat = this.biteBoat;
            this.biteBoat = null;
            if (boat != null && boat.isAlive() && this.mouthPoint().distanceToSqr(boat.position()) < Mth.square(4.0D * s)) {
                this.biteThroughBoat(boat);
                if (target != null && target.isAlive() && this.canBiteMarine(target)) this.marineBite(target);
                return;
            }
            if (target != null && target.isAlive() && this.canBiteMarine(target)) this.marineBite(target);
            return;
        }
        if (action == IndominusAction.TAIL_WHIP) {
            // a slap of the (short) tail: everything close behind it
            Vec3 tail = this.bodyPoint(-3.8F, 0.8F);
            for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, new AABB(tail, tail).inflate(2.2D * s),
                    e -> e != this && e.isAlive() && !(e instanceof Dunkleosteus)
                            && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
                this.hurtOne(e, 0.5F, 1.5F);
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /**
     * The bite of the bony blades: small fish are swallowed whole; anything else is sheared - a raised shield is
     * smashed aside, armour is cut through (half of it ignored) and worn down hard, and the wound bleeds.
     */
    @Override
    protected void marineBite(LivingEntity target) {
        float mul = this.lungeStrike ? 1.3F : 1.0F;
        this.lungeStrike = false;
        if (!(target instanceof Player) && !(target instanceof IndominusRex) && target.getBbWidth() <= 0.8F && target.getMaxHealth() <= 20.0F) {
            ModLog.info("{} swallows {} whole", ModLog.who(this), ModLog.who(target));
            target.hurt(this.damageSources().mobAttack(this), target.getMaxHealth() * 10.0F);
            this.setLastHurtMob(target);
            if (!target.isAlive()) {
                this.onSwallowed(target);
                return;
            }
        }
        if (target instanceof Player p && p.isBlocking() && IndominusConfig.dunkShieldBreak() && !this.isBaby()) this.smashShield(p);
        float damage = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * mul;
        if (IndominusConfig.dunkArmourCrush() && !this.isBaby()) {
            mul *= this.armourPiercing(target, damage);
            this.wearArmour(target, damage);
        }
        this.hurtOne(target, mul, 0.6F);
        if (target.isAlive()) {
            if (!this.isBaby()) {
                MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
                int lvl = old == null ? 0 : Math.min(2, old.getAmplifier() + 1);
                target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 120 + 40 * lvl, lvl), this);
            }
        } else if (target.getBbWidth() < 1.5F) {
            this.onSwallowed(target);
        }
        if (target instanceof Player || target.getBbWidth() > 0.8F) {
            SoundEvent crunch = VanillaSounds.get("entity.player.attack.crit");
            if (crunch != null) this.playSound(crunch, 1.2F, 0.55F);
        }
    }

    /**
     * How much harder the blow must be so that it gets through as if the victim wore half its armour (vanilla's armour
     * formula: armour absorbs clamp(armour - 4 x damage / (toughness + 8), armour / 5, 20) / 25 of a blow).
     */
    private float armourPiercing(LivingEntity target, float damage) {
        float armour = target.getArmorValue();
        if (armour <= 0.0F || damage <= 0.0F) return 1.0F;
        float toughness = (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        float absorbed = Mth.clamp(armour - 4.0F * damage / (toughness + 8.0F), armour * 0.2F, 20.0F) / 25.0F;
        return Mth.clamp((1.0F - 0.5F * absorbed) / Math.max(0.2F, 1.0F - absorbed), 1.0F, 2.5F);
    }

    /** The blades grind the armour: every worn piece loses several times the wear of a normal blow. */
    private void wearArmour(LivingEntity target, float damage) {
        int wear = Math.max(4, Mth.ceil(damage * 0.75F));
        boolean any = false;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = target.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;
            stack.hurtAndBreak(wear, target, slot);
            any = true;
        }
        if (any) ModLog.debug("{} grinds the armour of {} (-{} durability a piece)", ModLog.who(this), ModLog.who(target), wear);
    }

    /** A raised shield doesn't stop the blades: it is wrenched aside (disabled, as an axe does) and badly damaged. */
    private void smashShield(Player p) {
        ItemStack shield = p.getUseItem();
        if (!shield.isEmpty() && shield.isDamageableItem()) shield.hurtAndBreak(24, p, LivingEntity.getSlotForHand(p.getUsedItemHand()));
        p.getCooldowns().addCooldown(Items.SHIELD, 100);
        p.stopUsingItem();
        this.level().broadcastEntityEvent(p, (byte) 30);
        ModLog.info("{} smashes the shield of {} aside", ModLog.who(this), ModLog.who(p));
    }

    /** Bites a hole in a boat: it breaks apart, its riders fall into the water. */
    private void biteThroughBoat(Boat boat) {
        List<Entity> riders = new ArrayList<>(boat.getPassengers());
        boat.ejectPassengers();
        for (Entity e : riders) {
            e.setDeltaMovement(e.getDeltaMovement().add(0.0D, -0.2D, 0.0D));
            e.hurtMarked = true;
        }
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.SPLASH, boat.getX(), boat.getY() + 0.4D, boat.getZ(), 40, 0.8D, 0.3D, 0.8D, 0.25D);
        }
        SoundEvent crack = VanillaSounds.get("entity.zombie.break_wooden_door");
        if (crack != null) this.level().playSound(null, boat.getX(), boat.getY(), boat.getZ(), crack, this.getSoundSource(), 1.3F, 0.8F);
        ModLog.info("{} BITES THROUGH a boat ({} into the water)", ModLog.who(this), riders.size());
        boat.hurt(this.damageSources().mobAttack(this), 1000.0F);
    }

    // =========================================================================== armour: the bony front, the soft rear

    /** A hit on a hitbox part: the head (and the joint behind it) is the armour, the tail the soft, unarmoured rear. */
    @Override
    public boolean hurtFromPart(IndominusPart part, DamageSource source, float amount) {
        this.partHit = part.name;
        try {
            return this.hurt(source, amount);
        } finally {
            this.partHit = null;
        }
    }

    /**
     * Where the blow landed: on the bony head / chest shield (from the front: halved; arrows glance off) or on the
     * unarmoured back half (from behind, or the tail: +35 %). Damage that ignores armour is unaffected; a fry's plates
     * have not yet hardened.
     */
    private float armourFactor(DamageSource source) {
        if (!IndominusConfig.dunkArmouredHead() || this.isBaby() || source.is(DamageTypeTags.BYPASSES_ARMOR)) return 1.0F;
        boolean projectile = source.is(DamageTypeTags.IS_PROJECTILE);
        if (this.partHit != null) {
            if (this.partHit.startsWith("tail")) return 1.35F;
            return projectile ? 0.25F : 0.5F;                                  // head / neck: the armour
        }
        Vec3 from = source.getSourcePosition();
        if (from == null) return 1.0F;
        float angle = (float) (Mth.atan2(from.z - this.getZ(), from.x - this.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        float diff = Math.abs(Mth.wrapDegrees(angle - this.yBodyRot));
        if (diff <= 60.0F) return projectile ? 0.25F : 0.5F;                 // head-on: the shield
        if (diff >= 115.0F) return 1.35F;                                      // from behind: the soft rear
        return 0.85F;                                                          // the flanks of the chest shield
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide()) return super.hurt(source, amount);
        float factor = this.armourFactor(source);
        boolean deflected = factor <= 0.25F;
        if (factor != 1.0F) ModLog.debug("{} struck on the {} ({}x)", ModLog.who(this), factor < 1.0F ? "ARMOUR" : "soft rear", ModLog.num(factor, 2));
        boolean result = super.hurt(source, amount * factor);
        if (deflected) {
            this.level().playSound(null, this.getX(), this.getY() + this.getBbHeight() * 0.7D, this.getZ(), SoundEvents.SHIELD_BLOCK,
                    SoundSource.NEUTRAL, 0.9F, 0.6F + this.random.nextFloat() * 0.2F);
        }
        return result;
    }

    // =========================================================================== eating: boluses

    @Override
    protected void onSwallowed(LivingEntity prey) {
        super.onSwallowed(prey);
        this.swallowedBones(prey.getBbWidth() > 0.9F ? 2 : 1);
    }

    @Override
    public void eatItem(ItemEntity item) {
        boolean bony = item.getItem().is(Items.COD) || item.getItem().is(Items.SALMON) || item.getItem().is(Items.TROPICAL_FISH)
                || item.getItem().is(Items.PORKCHOP) || item.getItem().is(Items.MUTTON) || item.getItem().is(Items.CHICKEN)
                || item.getItem().is(Items.RABBIT);
        super.eatItem(item);
        if (bony) this.swallowedBones(1);
        if (!this.isBaby()) this.playSound(ModSounds.DUNK_GULP.get(), 1.0F, this.getVoicePitch());
    }

    private void swallowedBones(int amount) {
        if (!IndominusConfig.dunkBoluses() || this.isBaby()) return;
        this.bolusMeals = Math.min(6, this.bolusMeals + amount);
        if (this.bolusTimer <= 0) this.bolusTimer = 1200 + this.random.nextInt(1200);
    }

    /** It brings up what it could not digest: a ball of bones (bones and bone meal drift out of its mouth). */
    private void tickBolus() {
        if (this.bolusTimer <= 0 || --this.bolusTimer > 0) return;
        if (this.isActionLocked() || this.isAttacking() || this.getTarget() != null || !this.isAlive()) {
            this.bolusTimer = 60;                                         // not now: in a while
            return;
        }
        Vec3 m = this.mouthPoint();
        int bones = Math.max(1, Math.min(4, this.bolusMeals));
        this.spawnAtMouth(new ItemStack(Items.BONE, bones), m);
        this.spawnAtMouth(new ItemStack(Items.BONE_MEAL, 1 + this.random.nextInt(2)), m);
        this.playAction(IndominusAction.SHAKE);
        this.playSound(ModSounds.DUNK_GULP.get(), 1.4F, 0.8F);
        if (this.level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.BUBBLE, m.x, m.y, m.z, 20, 0.4D, 0.3D, 0.4D, 0.05D);
        ModLog.info("{} coughs up a bolus of bones ({} meals)", ModLog.who(this), this.bolusMeals);
        this.bolusMeals = 0;
    }

    private void spawnAtMouth(ItemStack stack, Vec3 m) {
        ItemEntity item = new ItemEntity(this.level(), m.x, m.y, m.z, stack);
        Vec3 fwd = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        item.setDeltaMovement(fwd.x * 0.15D, 0.05D, fwd.z * 0.15D);
        item.setPickUpDelay(40);
        this.level().addFreshEntity(item);
    }

    /** The fry snap up tiny fish swimming right in front of them (they don't hunt anything bigger). */
    private void tickFryFeeding() {
        if (!this.isBaby() || --this.fryFeedCooldown > 0) return;
        this.fryFeedCooldown = 60;
        if (!this.wantsFood() || !this.isInWater()) return;
        Vec3 m = this.mouthPoint();
        for (WaterAnimal fish : this.level().getEntitiesOfClass(WaterAnimal.class, new AABB(m, m).inflate(1.5D),
                f -> f.isAlive() && f.getBbWidth() <= 0.5F && f.getMaxHealth() <= 6.0F)) {
            ModLog.info("{} (a fry) snaps up {}", ModLog.who(this), ModLog.who(fish));
            fish.hurt(this.damageSources().mobAttack(this), 100.0F);
            if (!fish.isAlive()) this.onSwallowed(fish);
            return;
        }
    }

    // =========================================================================== young

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Dunkleosteus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.DUNKLEOSTEUS_EGG.get().defaultBlockState().setValue(IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Dunkleosteus baby = ModEntities.DUNKLEOSTEUS.get().create(level);
        if (baby != null) {
            int colours = otherParent instanceof Dunkleosteus other && level.getRandom().nextBoolean() ? other.getVariantId() : this.getVariantId();
            baby.setVariantId(colours);
            baby.markVariantDecided();
            baby.setClan(this.getClan());
        }
        return baby;
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Dunkleosteus;        // (super checks the sexes)
    }

    // =========================================================================== ticking & saving

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.lungeCooldown > 0) this.lungeCooldown--;
        if (this.boatCooldown > 0) this.boatCooldown--;
        if (this.burstTicks > 0) {
            this.burstTicks--;
            this.setMarinePhase(MarinePhase.CHARGE);
        } else if (this.boatBiteTicks > 0) {
            this.boatBiteTicks--;
            this.setMarinePhase(MarinePhase.RAM);
        }
        if (this.getTarget() == null) this.biteBoat = null;
        this.tickSuction();
        this.tickBolus();
        this.tickFryFeeding();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DunkBolusTimer", this.bolusTimer);
        tag.putInt("DunkBolusMeals", this.bolusMeals);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.bolusTimer = tag.getInt("DunkBolusTimer");
        this.bolusMeals = tag.getInt("DunkBolusMeals");
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.dunkAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.dunkAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.dunkNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.dunkMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.dunkAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.dunkArmor();
    }

    /** (No natural spawns: every Dunkleosteus comes from the lab. Kept for the spawn placement registration.) */
    public static boolean checkDunkleosteusSpawnRules(EntityType<Dunkleosteus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                      BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        return level.getFluidState(pos).is(FluidTags.WATER) && random.nextInt(4) == 0;
    }

    // =========================================================================== sounds (the Dunkleosteus recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR, HISS, SNARL, STARTLE -> ModSounds.DUNK_THREAT.get();
            case BITE, GRAB, POUNCE, HEADBUTT, TAIL_WHIP -> ModSounds.DUNK_ATTACK.get();
            case SWALLOW, SHAKE -> ModSounds.DUNK_GULP.get();
            case CHIRP -> this.isBaby() ? ModSounds.DUNK_CHIRP.get() : ModSounds.DUNK_AMBIENT.get();
            case RUMBLE, NUZZLE, YAWN, STOMP, STAGGER, SCRATCH, GROOM, STRETCH_LEGS, EGG_NUDGE, LAP, CLAW_SWIPE -> null;
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        if (base == null || this.isStranded() || this.isLurking()) return null;
        return this.isBaby() ? ModSounds.DUNK_CHIRP.get() : ModSounds.DUNK_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 480;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.DUNK_CHIRP.get() : ModSounds.DUNK_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.DUNK_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 2.0F;
    }
}
