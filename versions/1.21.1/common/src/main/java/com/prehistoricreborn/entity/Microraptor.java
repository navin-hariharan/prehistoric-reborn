package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.IndominusAmbushGoal;
import com.prehistoricreborn.entity.ai.MicroraptorGoals;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.entity.pet.PetFetchGoal;
import com.prehistoricreborn.entity.pet.PetPackGoal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * Microraptor gui - the four-winged dromaeosaur of the Early Cretaceous Jehol forests of Liaoning, China (~120 million
 * years ago): about 80 cm long, most of it tail, a kilogram or so, with long flight feathers on its arms AND its legs
 * and a frond of feathers at the tail tip. Its fossil feathers keep their melanosomes: glossy, iridescent black, like a
 * crow's or a starling's. One specimen has a bird in its belly, another a fish, another a small mammal, another a lizard.
 * It climbed and it glided (whether it truly flew is still argued). Built on the shared small-pet code
 * ({@link SmallPetDinosaur}).
 * <ul>
 *   <li><b>A glider</b>: it can't take off from the ground, but it never just falls - a drop of a couple of blocks and it
 *       spreads all four wings and glides, slow and shallow, steering where it wants to go; it takes no fall damage.
 *       From a tree, a ledge or a roof it <i>launches</i> itself into a glide after its prey (striking it as it lands,
 *       harder than a bite) or after its owner. Running into a trunk mid-glide it grabs on and climbs.</li>
 *   <li><b>A climber</b>: hooked hand and foot claws - it goes straight up tree trunks, cliffs and walls it runs into,
 *       and scrambles up through the leaves; at night a wild one climbs the nearest tree and roosts on top.</li>
 *   <li><b>Small prey</b>: fish it snatches from the shallows (its forward-angled front teeth), frogs, rabbits, chicks,
 *       bats, silverfish and endermites; it scavenges meat and fish lying about.</li>
 *   <li><b>A magpie, drawn to light</b> (Jurassic World Dominion): wild ones steal shiny things left lying about, and
 *       at night flutter to lanterns, torches and campfires to peer at them - and now and then knock a lantern down,
 *       which can set fire to what it falls on.</li>
 *   <li><b>Wary</b>: wild ones live in small flocks, keep away from you and run - up a tree if there is one - when a
 *       big predator comes close.</li>
 *   <li><b>As a pet</b> (tame it with raw cod or salmon, about 1 in 3; other small prey less often): following you, it
 *       hops up onto your <b>shoulder</b> like a parrot (sneak to put it down); there it is a <b>parachute</b> - fall
 *       and it spreads its wings: you glide gently down (Slow Falling, no fall damage) - and a <b>scout</b>: it
 *       spots monsters hidden from you (behind walls, round corners, in the dark) and marks them. It fetches fish it
 *       catches and shiny things it finds, and glides down after you when you jump off something.</li>
 * </ul>
 * Four colour schemes: Dominion (the film look: jet black with a blue-violet iridescence), Jehol (the colour of its
 * fossil feathers: glossy black with a starling's green-purple sheen and pale spangles), Barred and Rufous; a hatchling
 * takes a parent's.
 */
public class Microraptor extends SmallPetDinosaur {

    /** Renderer scale: hips ~0.19 blocks up, ~0.8 blocks from snout to tail tip (plus the tail frond) - the real animal. */
    public static final float MICRO_MODEL_SCALE = 0.065F;
    /** The colour schemes, by variant id (textures/entity/microraptor/<name>.png). */
    public static final String[] VARIANT_NAMES = {"dominion", "jehol", "barred", "rufous"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/microraptor/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/microraptor/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /**
     * Feeding preferences: fish is its favourite (a Microraptor fossil has a fish in its belly) - raw cod and salmon tame
     * it best (1 in 3) and get a tamed pair breeding; other small prey (chicken, rabbit, tropical fish, spider eyes - the
     * insects) less often; cooked food rarely; an egg is a treat (it ate birds) but never wins it over.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.34F, 3.0F, Items.COD, Items.SALMON)
            .food(0.15F, 2.5F, Items.TROPICAL_FISH, Items.CHICKEN, Items.RABBIT, Items.SPIDER_EYE)
            .food(0.06F, 2.0F, Items.COOKED_COD, Items.COOKED_SALMON, Items.COOKED_CHICKEN, Items.COOKED_RABBIT)
            .treat(1.5F, Items.EGG)
            .build();

    /** Shiny things a wild one steals (and a tamed one fetches), the lantern it knocked down among them. */
    private static final Set<Item> SHINY = Set.of(Items.GOLD_NUGGET, Items.IRON_NUGGET, Items.GOLD_INGOT, Items.IRON_INGOT,
            Items.COPPER_INGOT, Items.RAW_GOLD, Items.DIAMOND, Items.EMERALD, Items.AMETHYST_SHARD, Items.QUARTZ,
            Items.LAPIS_LAZULI, Items.COMPASS, Items.CLOCK, Items.SPYGLASS, Items.GOLDEN_APPLE, Items.ECHO_SHARD,
            Items.PRISMARINE_CRYSTALS, Items.LANTERN, Items.SOUL_LANTERN, Items.GLOW_BERRIES);
    /** The catch a tamed one brings its owner (when it isn't hungry itself). */
    private static final Set<Item> CATCH = Set.of(Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.FEATHER, Items.RABBIT_HIDE);

    /** Synced pet flags: gliding on its wings; sitting on its owner's shoulder. */
    private static final int FLAG_GLIDING = FLAG_SPECIES_1;
    private static final int FLAG_SHOULDER = FLAG_SPECIES_2;

    /** Its shoulder perch: height above the owner's feet (standing / sneaking) and offset to the side (blocks). */
    private static final double SHOULDER_UP = 1.4D, SHOULDER_UP_CROUCHED = 1.15D, SHOULDER_SIDE = 0.4D;
    /** The glide: forward speed, sink rate (blocks per tick), and how hard it turns toward where it is going. */
    private static final double GLIDE_SPEED = 0.3D, GLIDE_SINK = 0.12D, GLIDE_STEER = 0.2D;

    // ---- the glide
    @Nullable
    private Vec3 glideTarget;
    @Nullable
    private LivingEntity glideQuarry;
    private int glideTicks;
    private int launchCooldown = 60;
    // ---- the shoulder
    private int shoulderCooldown = 100;
    private int ownerFallTicks;
    // ---- roosting, lights, the scout, the flock
    private boolean roosting;
    private int scoutCooldown = 40;
    private int alarmCooldown = 40;
    private int callCooldown;
    private int flutterSoundIn;
    /** Client: the shoulder pose eased in and out (MicroraptorRenderer reads it). */
    public float perchAnim, perchAnimO;

    public Microraptor(EntityType<? extends Microraptor> type, Level level) {
        super(type, level);
        this.xpReward = 2;
        // the head on its short neck, the long tail (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.2F, 2.4F);
        this.placePart("neck", 2.0F, 2.3F);
        this.placePart("tail_base", -2.0F, 2.0F);
        this.placePart("tail_mid", -3.9F, 1.95F);
        this.placePart("tail_tip", -6.0F, 1.9F);
    }

    public static AttributeSupplier.Builder createMicroraptorAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D)
                .add(Attributes.ATTACK_DAMAGE, 1.5D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.STEP_HEIGHT, 0.6D)
                .add(Attributes.SAFE_FALL_DISTANCE, 64.0D);
    }

    // =========================================================================== goals & navigation

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(g -> g instanceof IndominusAmbushGoal);
        this.addPetGoals();                                                      // sit, flee, follow, wander, defend its owner
        this.goalSelector.addGoal(0, new MicroraptorGoals.Shoulder(this));       // riding on its owner's shoulder
        this.goalSelector.addGoal(1, new MicroraptorGoals.Roost(this));          // up a tree for the night
        this.goalSelector.addGoal(6, new PetFetchGoal(this, 12.0D, 8));          // its catch / shiny things (tamed), stealing (wild)
        this.goalSelector.addGoal(7, new MicroraptorGoals.Lights(this));         // drawn to lanterns, torches and campfires at night
        this.goalSelector.addGoal(9, new PetPackGoal(this, 8.0D));               // the wild flock keeps together
    }

    /** A climber: its paths may go straight up trunks and walls (like a spider's). */
    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WallClimberNavigation(this, level);
    }

    // =========================================================================== identity & body

    @Override
    public String speciesLabel() {
        return "Microraptor";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.isOnShoulder()) return name + " (on its owner's shoulder)";
        if (this.isGliding()) return name + " (gliding)";
        if (this.roosting) return name + " (roosting)";
        return this.isTame() ? name + " (tamed)" : name;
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
        return MICRO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    /** Tiny and quick: it darts and turns on the spot. */
    @Override
    public float turnAgility() {
        return 2.5F;
    }

    @Override
    public double followStartDistance() {
        return 6.0D;
    }

    @Override
    public double followStopDistance() {
        return 2.0D;
    }

    // =========================================================================== gliding

    /** In the air on its wings (it never flaps up from the ground: it glides down). */
    @Override
    public boolean isFlying() {
        return this.petFlag(FLAG_GLIDING);
    }

    @Override
    public boolean isGliding() {
        return this.petFlag(FLAG_GLIDING);
    }

    /** Falling (off a branch, a ledge, knocked off something): the wings open and it glides instead of dropping. */
    public void catchAir() {
        ModLog.debug("{} spreads its wings and glides ({} blocks)", ModLog.who(this), ModLog.num(this.fallDistance, 1));
        Vec3 v = this.getDeltaMovement();
        Vec3 ahead = v.horizontalDistanceSqr() > 1.0E-3D ? new Vec3(v.x, 0.0D, v.z).normalize() : this.facing();
        this.startGlide(null, null, ahead);
    }

    /** Off it goes: a hop off the branch / ledge / wall into a glide toward {@code where} (after {@code quarry}). */
    public void launchGlide(Vec3 where, @Nullable LivingEntity quarry) {
        Vec3 d = where.subtract(this.position());
        Vec3 dir = new Vec3(d.x, 0.0D, d.z).lengthSqr() > 1.0E-4D ? new Vec3(d.x, 0.0D, d.z).normalize() : this.facing();
        ModLog.debug("{} launches into a glide toward {} ({} blocks down)", ModLog.who(this), quarry != null ? ModLog.who(quarry)
                : ModLog.num(where.x, 0) + "," + ModLog.num(where.z, 0), ModLog.num(this.getY() - where.y, 1));
        this.setWallClimbing(false);
        this.setDeltaMovement(dir.x * 0.3D, 0.32D, dir.z * 0.3D);
        this.hasImpulse = true;
        this.startGlide(where, quarry, dir);
        this.launchCooldown = 60 + this.random.nextInt(60);
    }

    private void startGlide(@Nullable Vec3 where, @Nullable LivingEntity quarry, Vec3 dir) {
        this.getNavigation().stop();
        this.glideTarget = where;
        this.glideQuarry = quarry;
        this.glideTicks = 0;
        this.fallDistance = 0.0F;
        this.setPetFlag(FLAG_GLIDING, true);
        this.turnBodyToward(this.getX() + dir.x, this.getZ() + dir.z, 180.0F);
        this.playSound(ModSounds.TEMP_FLAP.get(), 0.35F, 1.7F + this.random.nextFloat() * 0.2F);
        if (this.getBehaviourState() == IndominusState.SLEEP || this.getBehaviourState() == IndominusState.REST) {
            this.setBehaviourState(IndominusState.IDLE);
        }
    }

    /** Down: the wings fold. */
    public void land() {
        if (!this.isGliding()) return;
        this.setPetFlag(FLAG_GLIDING, false);
        this.glideTarget = null;
        this.glideQuarry = null;
        this.fallDistance = 0.0F;
    }

    private Vec3 facing() {
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0.0D, Mth.cos(yaw));
    }

    /** Server, every tick in the air: steer toward the target, sink slowly, strike the quarry as it arrives. */
    private void tickGlide() {
        if (this.onGround() || this.isInWater() || this.isInLava() || this.isPassenger() || !this.isAlive() || !IndominusConfig.microGliding()) {
            this.land();
            return;
        }
        if (this.horizontalCollision && IndominusConfig.microClimbing()) {          // a trunk in the way: it grabs on
            this.land();
            this.setWallClimbing(true);
            return;
        }
        this.glideTicks++;
        this.getNavigation().stop();
        if (this.glideQuarry != null) {
            if (this.glideQuarry.isAlive()) this.glideTarget = this.glideQuarry.position();
            else this.glideQuarry = null;
        }
        Vec3 v = this.getDeltaMovement();
        Vec3 dir = this.facing();
        double sink = GLIDE_SINK;
        if (this.glideTarget != null) {
            Vec3 d = this.glideTarget.subtract(this.position());
            double h = Math.sqrt(d.x * d.x + d.z * d.z);
            if (h > 0.3D) dir = new Vec3(d.x / h, 0.0D, d.z / h);
            if (h < 2.5D && d.y < -0.5D) sink = 0.3D;                                 // over it: a steep swoop down
            if (h < 0.6D && d.y > -0.5D) this.glideTarget = null;                     // (overshot / arrived: glide on)
        }
        double nx = Mth.lerp(GLIDE_STEER, v.x, dir.x * GLIDE_SPEED);
        double nz = Mth.lerp(GLIDE_STEER, v.z, dir.z * GLIDE_SPEED);
        double ny = Math.max(v.y, -sink);
        if (this.glideTicks < 6 && v.y > 0.0D) ny = v.y;                                // (the hop off the branch)
        this.setDeltaMovement(nx, ny, nz);
        this.fallDistance = 0.0F;
        if (nx * nx + nz * nz > 1.0E-4D) {
            float yaw = (float) (Mth.atan2(nz, nx) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 12.0F));
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
        // the strike: talons first into the quarry as it arrives
        LivingEntity q = this.glideQuarry;
        if (q != null && q.isAlive() && this.getBoundingBox().inflate(0.6D).intersects(q.getBoundingBox()) && !this.isActionLocked()) {
            ModLog.debug("{} strikes {} out of its glide", ModLog.who(this), ModLog.who(q));
            this.playAction(IndominusAction.POUNCE);
            this.hurtOne(q, 1.5F, 0.1F);
            this.glideQuarry = null;
            this.glideTarget = null;
        }
        if (--this.flutterSoundIn <= 0) {
            this.flutterSoundIn = 25 + this.random.nextInt(20);
            this.playSound(ModSounds.TEMP_FLAP.get(), 0.2F, 1.8F + this.random.nextFloat() * 0.3F);
        }
    }

    /** Whether to launch itself off its perch: after its quarry or its owner, well below and within gliding reach. */
    private void tickLaunch() {
        if (this.launchCooldown > 0) {
            this.launchCooldown--;
            return;
        }
        if ((this.tickCount + this.getId()) % 5 != 0 || this.isGliding() || this.isOnShoulder() || this.isBaby() || this.isSitting()
                || !IndominusConfig.microGliding() || this.isInWater() || this.isActionLocked() || this.isSleeping()) return;
        if (!this.onGround() && !this.isWallClimbing()) return;
        LivingEntity quarry = null;
        Vec3 dest = null;
        LivingEntity t = this.getTarget();
        if (t != null && t.isAlive()) {
            quarry = t;
            dest = t.position();
        } else if (this.isFollowing() && this.getOwner() instanceof Player owner && owner.level() == this.level()
                && this.distanceToSqr(owner) > this.followStartDistance() * this.followStartDistance()) {
            dest = owner.position();
        } else if (this.getFleeFrom() != null && this.getY() - this.groundBelow() > 3.0D) {
            dest = this.position().add(this.position().subtract(this.getFleeFrom().position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(10.0D))
                    .add(0.0D, -6.0D, 0.0D);                                            // away from it, off the branch
        }
        if (dest == null) return;
        double drop = this.getY() - dest.y;
        double h = Math.sqrt(Math.pow(dest.x - this.getX(), 2) + Math.pow(dest.z - this.getZ(), 2));
        if (drop < 2.5D || h < 1.5D || h > 4.0D + drop * 2.8D) return;
        // clear air between it and where it is going
        Vec3 from = this.position().add(0.0D, this.getBbHeight() * 0.6D, 0.0D);
        Vec3 to = dest.add(0.0D, 0.5D, 0.0D);
        if (this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) {
            return;
        }
        this.launchGlide(dest, quarry);
    }

    /** Height of the ground (or whatever it would land on) below it. */
    private double groundBelow() {
        BlockPos p = this.blockPosition().below();
        for (int i = 0; i < 24 && p.getY() > this.level().getMinBuildHeight(); i++, p = p.below()) {
            if (!this.level().getBlockState(p).getCollisionShape(this.level(), p).isEmpty()) return p.getY() + 1.0D;
        }
        return this.getY() - 24.0D;
    }

    /** A glider, and a kilogram: no fall ever hurts it. */
    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    // =========================================================================== climbing

    @Override
    public boolean onClimbable() {
        return this.isWallClimbing() || super.onClimbable();
    }

    /** Climbs what it runs into; pressed up under the leaves, it scrambles up through them onto the canopy. */
    private void tickClimb() {
        boolean climb = IndominusConfig.microClimbing() && this.isAlive() && this.horizontalCollision && !this.isInWater()
                && !this.isGliding() && !this.isOnShoulder() && !this.isSitting() && this.getBehaviourState() != IndominusState.SLEEP;
        if (climb != this.isWallClimbing()) this.setWallClimbing(climb);
        if (!this.isWallClimbing() || !this.verticalCollision || this.onGround()) return;
        BlockPos at = this.blockPosition();
        if (!this.level().getBlockState(at.above()).is(BlockTags.LEAVES)) return;
        for (int dy = 2; dy <= 7; dy++) {
            BlockPos p = at.above(dy);
            if (this.level().getBlockState(p).isAir() && this.level().getBlockState(p.above()).isAir()
                    && !this.level().getBlockState(p.below()).getCollisionShape(this.level(), p.below()).isEmpty()) {
                if (this.level() instanceof ServerLevel sl) {
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.level().getBlockState(at.above())),
                            this.getX(), this.getY() + 1.0D, this.getZ(), 8, 0.2D, 0.6D, 0.2D, 0.05D);
                }
                this.setPos(this.getX(), p.getY(), this.getZ());
                this.setDeltaMovement(Vec3.ZERO);
                this.setWallClimbing(false);
                BlockState leaves = this.level().getBlockState(at.above());
                this.playSound(com.prehistoricreborn.platform.Services.PLATFORM.getSoundType(leaves, this.level(), at.above(), this).getStepSound(), 0.4F, 1.4F);
                ModLog.debug("{} scrambles up through the leaves", ModLog.who(this));
                return;
            }
        }
    }

    /** Roosting up a tree for the night (MicroraptorGoals.Roost). */
    public boolean isRoosting() {
        return this.roosting;
    }

    public void setRoosting(boolean roosting) {
        this.roosting = roosting;
    }

    // =========================================================================== the shoulder

    public boolean isOnShoulder() {
        return this.petFlag(FLAG_SHOULDER);
    }

    /** Can it hop up onto its owner's shoulder right now? (MicroraptorGoals.Shoulder) */
    public boolean wantsShoulder(Player owner) {
        if (!IndominusConfig.microShoulder() || this.shoulderCooldown > 0 || !this.isFollowing() || this.isBaby() || this.isCarrying()
                || this.getTarget() != null || this.getFleeFrom() != null || this.isGliding() || this.isSleeping()) return false;
        if (!owner.isAlive() || owner.isSpectator() || owner.level() != this.level() || owner.isShiftKeyDown() || owner.isSleeping()
                || owner.isInWater() || owner.isPassenger() || owner.isFallFlying() || owner.getAbilities().flying) return false;
        if (this.distanceToSqr(owner) > 3.0D * 3.0D) return false;
        // one per shoulder: another of its owner's Microraptors already up there?
        return this.level().getEntitiesOfClass(Microraptor.class, owner.getBoundingBox().inflate(2.0D),
                m -> m != this && m.isOnShoulder() && m.isOwnedBy(owner)).isEmpty();
    }

    public void hopOnShoulder(Player owner) {
        ModLog.debug("{} hops up onto {}'s shoulder", ModLog.who(this), owner.getName().getString());
        this.land();
        this.setWallClimbing(false);
        this.getNavigation().stop();
        this.setPetFlag(FLAG_SHOULDER, true);
        this.setNoGravity(true);
        this.noPhysics = true;
        this.setBehaviourState(IndominusState.IDLE);
        this.playSound(ModSounds.TEMP_FLAP.get(), 0.3F, 1.9F);
        this.playAction(IndominusAction.CHIRP);
        this.moveToShoulder(owner);
    }

    /** Off the shoulder: it drops (and glides) down beside its owner. {@code cooldown}: ticks before it hops back up. */
    public void leaveShoulder(int cooldown, String why) {
        if (!this.isOnShoulder()) return;
        ModLog.debug("{} hops off its owner's shoulder ({})", ModLog.who(this), why);
        this.setPetFlag(FLAG_SHOULDER, false);
        this.setNoGravity(false);
        this.noPhysics = false;
        this.shoulderCooldown = Math.max(this.shoulderCooldown, cooldown);
        this.ownerFallTicks = 0;
        Vec3 side = this.position().subtract(this.getOwner() != null ? this.getOwner().position() : this.position());
        side = side.horizontalDistanceSqr() > 1.0E-4D ? new Vec3(side.x, 0.0D, side.z).normalize() : this.facing();
        this.setDeltaMovement(side.x * 0.25D, 0.2D, side.z * 0.25D);
        this.hasImpulse = true;
    }

    /** Where it sits: on the owner's left shoulder (feet at the top of the shoulder), facing where they face. */
    public static Vec3 shoulderPos(Player p, double x, double y, double z, float bodyYaw) {
        float yaw = bodyYaw * Mth.DEG_TO_RAD;
        double up = p.isCrouching() ? SHOULDER_UP_CROUCHED : SHOULDER_UP;
        return new Vec3(x + Mth.cos(yaw) * SHOULDER_SIDE, y + up, z + Mth.sin(yaw) * SHOULDER_SIDE);
    }

    private void moveToShoulder(Player owner) {
        Vec3 s = shoulderPos(owner, owner.getX(), owner.getY(), owner.getZ(), owner.yBodyRot);
        Vec3 so = shoulderPos(owner, owner.xo, owner.yo, owner.zo, owner.yBodyRotO);
        this.setPos(s.x, s.y, s.z);
        this.xo = so.x;
        this.yo = so.y;
        this.zo = so.z;
        this.xOld = so.x;
        this.yOld = so.y;
        this.zOld = so.z;
        this.setDeltaMovement(Vec3.ZERO);
        this.fallDistance = 0.0F;
        this.yBodyRotO = owner.yBodyRotO;
        this.yBodyRot = owner.yBodyRot;
        this.setYRot(owner.yBodyRot);
    }

    /** Server, every tick on the shoulder: stay put, hop off when it must, and be the owner's parachute. */
    private void tickShoulder() {
        LivingEntity o = this.getOwner();
        if (!(o instanceof Player owner) || !owner.isAlive() || owner.isSpectator() || owner.level() != this.level()) {
            this.leaveShoulder(100, "owner gone");
            return;
        }
        if (owner.isShiftKeyDown() && owner.onGround()) {
            this.leaveShoulder(400, "owner sneaked");
            return;
        }
        if (owner.isInWater() || owner.isSleeping() || owner.isPassenger() || !this.isFollowing() || this.getTarget() != null
                || owner.distanceToSqr(this) > 48.0D * 48.0D) {
            this.leaveShoulder(200, "owner swims / sleeps / rides, or a fight");
            return;
        }
        if (owner.isFallFlying()) {                                                  // elytra: it lets go and glides along
            this.leaveShoulder(200, "owner took off");
            this.catchAir();
            return;
        }
        this.moveToShoulder(owner);
        this.getNavigation().stop();
        // the parachute: its owner falls - it spreads its wings and they float down
        boolean falling = IndominusConfig.microOwnerGlide() && !owner.onGround() && !owner.getAbilities().flying
                && owner.fallDistance > 2.0F && owner.getDeltaMovement().y < -0.25D;
        if (falling || this.ownerFallTicks > 0 && !owner.onGround()) {
            if (this.ownerFallTicks == 0) {
                ModLog.info("{} spreads its wings on {}'s shoulder - a gentle glide down", ModLog.who(this), owner.getName().getString());
                this.playSound(ModSounds.TEMP_FLAP.get(), 0.6F, 1.6F);
            }
            this.ownerFallTicks++;
            owner.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, false, false, true), this);
            owner.fallDistance = 0.0F;
            this.setPetFlag(FLAG_GLIDING, true);
        } else if (this.ownerFallTicks > 0) {
            this.ownerFallTicks = 0;
            this.setPetFlag(FLAG_GLIDING, false);
        }
    }

    /** Client: on the shoulder it ignores the server's position updates (it sits where its owner's shoulder is), so
     *  its legs don't walk as its owner walks. */
    //#if MC >= 260100
    //$$ // (the position updates go through the final moveOrInterpolateTo, which asks the entity's interpolation handler:
    //$$ // a wrapper that takes them and does nothing while it rides the shoulder. 26.x: InterpolationHandler is an
    //$$ // interface - 1.21.5 - 1.21.11 keep the plain behaviour, see below; version unsure)
    //$$ @Override
    //$$ protected net.minecraft.world.entity.InterpolationHandler createInterpolationHandler() {
    //$$     return new ShoulderInterpolation(super.createInterpolationHandler());
    //$$ }
    //$$
    //$$ private final class ShoulderInterpolation implements net.minecraft.world.entity.InterpolationHandler {
    //$$     private final net.minecraft.world.entity.InterpolationHandler inner;
    //$$
    //$$     ShoulderInterpolation(net.minecraft.world.entity.InterpolationHandler inner) {
    //$$         this.inner = inner;
    //$$     }
    //$$
    //$$     @Override
    //$$     public net.minecraft.world.entity.InterpolationTracker interpolationTracker() {
    //$$         return this.inner.interpolationTracker();
    //$$     }
    //$$
    //$$     @Override
    //$$     public net.minecraft.core.PositionAndRotation target() {
    //$$         return this.inner.target();
    //$$     }
    //$$
    //$$     @Override
    //$$     public boolean interpolateTo(net.minecraft.world.entity.PositionPath position, float yRot, float xRot, boolean hasRotation) {
    //$$         if (Microraptor.this.isOnShoulder()) return true;          // taken, and ignored
    //$$         return this.inner.interpolateTo(position, yRot, xRot, hasRotation);
    //$$     }
    //$$
    //$$     @Override
    //$$     public void interpolate() {
    //$$         this.inner.interpolate();
    //$$     }
    //$$
    //$$     @Override
    //$$     public void applyPredictedMovement(Vec3 delta) {
    //$$         this.inner.applyPredictedMovement(delta);
    //$$     }
    //$$
    //$$     @Override
    //$$     public boolean hasActiveInterpolation() {
    //$$         return this.inner.hasActiveInterpolation();
    //$$     }
    //$$
    //$$     @Override
    //$$     public void cancel() {
    //$$         this.inner.cancel();
    //$$     }
    //$$ }
    //#elseif MC >= 12105
    //$$ // (1.21.5: the position updates go through the final moveOrInterpolateTo: not overridable)
    //#elseif MC >= 12003
    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        if (this.isOnShoulder()) return;
        super.lerpTo(x, y, z, yRot, xRot, steps);
    }
    //#else
    //$$ @Override
    //$$ public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
    //$$     if (this.isOnShoulder()) return;
    //$$     super.lerpTo(x, y, z, yRot, xRot, steps, teleport);
    //$$ }
    //#endif

    @Override
    public boolean isPushable() {
        return !this.isOnShoulder() && super.isPushable();
    }

    @Override
    public boolean canBeCollidedWith() {
        return !this.isOnShoulder() && super.canBeCollidedWith();
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (this.isOnShoulder() && (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING))) return true;
        return super.isInvulnerableTo(source);
    }

    // =========================================================================== the pet

    @Override
    public PetDiet diet() {
        return DIET;
    }

    @Override
    protected boolean tamingEnabled() {
        return IndominusConfig.microTaming();
    }

    @Override
    protected IndominusAction feedAction() {
        return IndominusAction.TEAR;
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.MICRO_CALL.get();
    }

    @Override
    protected void onTamed(Player player) {
        this.roosting = false;
        this.shoulderCooldown = 60;
    }

    /** Right-clicked on its owner's shoulder: it hops down first (then takes the order). */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!this.level().isClientSide() && this.isOnShoulder() && this.isOwnedBy(player)) this.leaveShoulder(400, "owner's order");
        return super.mobInteract(player, hand);
    }

    /** Tamed and following: its catch (fish), feathers, and shiny things - unless it is hungry and it's food. */
    @Override
    public boolean wantsToFetch(ItemEntity item) {
        if (!this.isFollowing() || this.isOnShoulder()) return false;
        ItemStack s = item.getItem();
        if (this.isFood(s) && (this.isHungry() || this.needsHealing())) return false;
        return CATCH.contains(s.getItem()) || IndominusConfig.microHoarding() && SHINY.contains(s.getItem());
    }

    /** Wild: shiny things (and fish to eat). */
    @Override
    public boolean wildTakes(ItemEntity item) {
        if (this.isBaby()) return false;
        Item i = item.getItem().getItem();
        return IndominusConfig.microHoarding() && SHINY.contains(i) || (i == Items.COD || i == Items.SALMON) && this.wantsFood();
    }

    @Override
    protected void onPickedUp(ItemStack stack) {
        if (!this.isTame() && this.isFood(stack)) {
            this.eatHeld();
            return;
        }
        if (!this.isTame()) {
            this.playAction(IndominusAction.CHIRP);                                     // off with its prize
            Player p = this.level().getNearestPlayer(this, 10.0D);
            if (p != null && !p.isCreative()) this.flee(p, 80);
        }
    }

    // =========================================================================== the scout (tamed)

    /** On its owner's shoulder (or perched up high near them): it spots monsters hidden from its owner and marks them. */
    @Override
    protected void companionTick(LivingEntity owner) {
        if (this.scoutCooldown > 0) this.scoutCooldown--;
        if (this.scoutCooldown > 0 || (this.tickCount + this.getId()) % 20 != 0 || !IndominusConfig.microScout() || this.isSleeping()) return;
        boolean lookout = this.isOnShoulder() || this.getY() > owner.getY() + 3.0D && !this.isGliding();
        if (!lookout) return;
        Mob hidden = null;
        double best = Double.MAX_VALUE;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(20.0D, 8.0D, 20.0D),
                m -> m.isAlive() && !m.hasEffect(MobEffects.GLOWING) && !this.isFriend(m) && !this.trusts(m))) {
            boolean hostile = m instanceof Enemy || m instanceof IndominusRex rex && !rex.isBaby() && !(rex instanceof SmallPetDinosaur)
                    && (rex.getTarget() == owner || rex.killsOnSight());
            if (!hostile) continue;
            double d = m.distanceToSqr(owner);
            if (d >= best || owner.hasLineOfSight(m)) continue;                         // (only what its owner can't see)
            best = d;
            hidden = m;
        }
        if (hidden == null) return;
        this.scoutCooldown = 200;
        hidden.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0, false, false), this);
        this.getLookControl().setLookAt(hidden, 30.0F, 30.0F);
        this.call(true);
        if (owner instanceof Player p) {
            p.displayClientMessage(Component.translatable("message.prehistoricreborn.microraptor.scout", this.getDisplayName(),
                    hidden.getDisplayName()), true);
        }
        ModLog.debug("{} spots {} hidden from {}", ModLog.who(this), ModLog.who(hidden), owner.getName().getString());
    }

    // =========================================================================== prey, the flock, alarms

    /** Small prey: fish, frogs, rabbits, chicks, bats, silverfish and endermites. */
    public static boolean isSmallPrey(LivingEntity e) {
        return e instanceof AbstractFish || e instanceof Frog || e instanceof Rabbit || e instanceof Chicken c && c.isBaby()
                || e instanceof Bat || e instanceof Silverfish || e instanceof Endermite;
    }

    @Override
    public boolean isPrey(LivingEntity entity) {
        if (!this.canHunt() || !(this.wantsFood() || this.needsHealing()) || this.isOnShoulder()) return false;
        if (entity instanceof AbstractFish && !entity.isInWater()) return true;           // (a fish flapping on the bank)
        if (entity instanceof AbstractFish) {                                            // only in the shallows, near the top
            BlockPos above = entity.blockPosition().above();
            if (!this.level().getFluidState(above).isEmpty() && !this.level().getFluidState(above.above()).isEmpty()) return false;
        }
        return isSmallPrey(entity);
    }

    @Override
    protected boolean extraHuntable(LivingEntity e) {
        return this.isPrey(e) || e instanceof Player p && this.goesForPlayer(p);
    }

    /** Wild Microraptor of its flock about (counted twice a second in tickWary) - the small hunters' rule. */
    private int flockNear = 1;

    /**
     * A wild adult and a player ([aggression] carnivoresAttackPlayers): only a flock (smallCarnivorePackSize) - or any
     * of them once the player is hurt or asleep. Never one holding out a fish to it.
     */
    private boolean goesForPlayer(Player p) {
        if (this.isTame() || this.isBaby() || this.isOnShoulder()) return false;
        if (this.diet().isFavourite(p.getMainHandItem()) || this.diet().isFavourite(p.getOffhandItem())) return false;
        return IndominusRex.smallHunterMayAttack(p, this.flockNear);
    }

    /** Something hurt it: a tamed one's flock-mates help; a wild one's flock flies - or runs - from it. */
    @Override
    protected void onHurtBy(LivingEntity attacker) {
        if (this.isOnShoulder()) this.leaveShoulder(200, "hurt");
        if (this.isTame()) {
            for (Microraptor mate : this.packmates(Microraptor.class, 16.0D)) {
                if (!mate.isSitting() && !mate.isBaby() && !isBigPredator(attacker)) mate.defend(attacker);
            }
            return;
        }
        this.setTarget(null);
        this.flee(attacker, 120);
        this.call(true);
        for (Microraptor mate : this.packmates(Microraptor.class, 12.0D)) if (!mate.isTame()) mate.flee(attacker, 100);
    }

    /** Twice a second: a wild one keeps its distance from players; a big predator close by sends the flock off. */
    private void tickWary() {
        if (this.alarmCooldown > 0) this.alarmCooldown--;
        if ((this.tickCount + this.getId()) % 10 != 0 || this.isBaby() || this.isSleeping() || this.isOnShoulder()) return;
        if (this.alarmCooldown <= 0 && this.tickCount % 20 == 0) {
            IndominusRex rex = this.bigPredatorInSight(12.0D);
            if (rex != null && (rex.getTarget() == this || this.distanceToSqr(rex) < 8.0D * 8.0D)) {
                this.alarmCooldown = 200;
                this.call(true);
                if (!this.isTame() || !this.isSitting()) this.flee(rex, 120);
                for (Microraptor mate : this.packmates(Microraptor.class, 16.0D)) {
                    if (!mate.isTame()) mate.flee(rex, 120);
                    mate.alarmCooldown = Math.max(mate.alarmCooldown, 200);
                }
                return;
            }
        }
        if (this.isTame() || this.getTarget() != null || this.getFleeFrom() != null) return;
        if ((this.tickCount + this.getId()) % 20 < 10) {
            int n = 1;
            for (Microraptor mate : this.packmates(Microraptor.class, 12.0D)) if (!mate.isTame() && !mate.isBaby()) n++;
            this.flockNear = n;
        }
        Player p = this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 12.0D,
                e -> e instanceof Player pl && !pl.isCreative() && !pl.isSpectator() && e.isAlive());
        if (p == null || !this.clearSight(p)) return;
        double d = this.distanceTo(p);
        if (this.goesForPlayer(p) && this.canAttack(p)) {
            // a flock - or a player hurt / asleep: it goes for them (the others join in as they see it themselves)
            ModLog.info("{} (flock of {}) goes for {}", ModLog.who(this), this.flockNear, p.getName().getString());
            this.setTarget(p);
            return;
        }
        boolean holdsFish = this.diet().isFavourite(p.getMainHandItem()) || this.diet().isFavourite(p.getOffhandItem());
        if (holdsFish && !p.isSprinting()) {                                            // fish held out: curious, it stays
            if (!this.isPeering() && this.random.nextInt(3) == 0) this.peerAt(p, 40 + this.random.nextInt(40));
            return;
        }
        Vec3 v = p.getDeltaMovement();
        Vec3 to = this.position().subtract(p.position());
        boolean rushing = v.horizontalDistanceSqr() > 0.02D && v.x * to.x + v.z * to.z > 0.0D;
        if (d < 4.5D || rushing && d < 8.0D) {
            if (this.getFleeFrom() == null) this.playAction(IndominusAction.STARTLE);
            this.flee(p, 60);
        } else if (d < 10.0D && !this.isPeering() && this.random.nextInt(4) == 0) {
            this.peerAt(p, 40 + this.random.nextInt(40));
        }
    }

    /** A call: the contact call, or the shrill alarm. */
    public void call(boolean alarmCall) {
        if (this.callCooldown > 0) return;
        this.callCooldown = 40 + this.random.nextInt(40);
        this.playSound(alarmCall ? ModSounds.MICRO_ALARM.get() : ModSounds.MICRO_CALL.get(), 1.0F, this.getVoicePitch());
        if (!this.isActionLocked() && !this.isOnShoulder()) this.playAction(alarmCall ? IndominusAction.ALERT_SNAP : IndominusAction.CHIRP);
    }

    // =========================================================================== lights (Dominion)

    /** A lantern, a torch or a lit campfire: what draws a wild one at night. */
    public static boolean isLight(BlockState s) {
        return s.is(Blocks.LANTERN) || s.is(Blocks.SOUL_LANTERN) || s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH)
                || s.is(Blocks.SOUL_TORCH) || s.is(Blocks.SOUL_WALL_TORCH)
                || (s.is(Blocks.CAMPFIRE) || s.is(Blocks.SOUL_CAMPFIRE)) && s.getValue(CampfireBlock.LIT);
    }

    /** Pecking at a lantern it peers at: now and then it knocks it down - and what it falls on may catch fire. */
    public void pokeLight(BlockPos pos) {
        BlockState s = this.level().getBlockState(pos);
        this.playAction(IndominusAction.BITE);
        if (!(s.is(Blocks.LANTERN) || s.is(Blocks.SOUL_LANTERN)) || !IndominusConfig.microLanterns()
                || !this.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) || this.random.nextInt(4) != 0) return;
        ModLog.info("{} knocks down the lantern at {}", ModLog.who(this), pos.toShortString());
        this.level().destroyBlock(pos, true, this);
        // where it lands: the first solid block below; if that burns, a fire starts on it
        BlockPos p = pos;
        for (int i = 0; i < 6; i++) {
            BlockPos below = p.below();
            if (!this.level().getBlockState(below).getCollisionShape(this.level(), below).isEmpty()) break;
            p = below;
        }
        BlockPos under = p.below();
        BlockState ground = this.level().getBlockState(under);
        if (this.level().getBlockState(p).isAir() && com.prehistoricreborn.platform.Services.PLATFORM.isFlammable(ground, this.level(), under, Direction.UP) && s.is(Blocks.LANTERN)) {
            this.level().setBlockAndUpdate(p, BaseFireBlock.getState(this.level(), p));
            ModLog.info("{}: the fallen lantern sets the {} alight", ModLog.who(this), ground.getBlock().getName().getString());
        }
        this.playAction(IndominusAction.STARTLE);
        Player near = this.level().getNearestPlayer(this, 12.0D);
        if (near != null && !near.isCreative()) this.flee(near, 80);
    }

    // =========================================================================== fighting

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        return false;                                                                    // (its special is the glide strike)
    }

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.BITE || action == IndominusAction.POUNCE) {
            if (target != null && target.isAlive() && this.distanceTo(target) < 0.9D + target.getBbWidth()) {
                this.hurtOne(target, action == IndominusAction.POUNCE ? 1.2F : 1.0F, 0.05F);
            }
            return;
        }
        super.resolveAttack(action, target);
    }

    /** No long roar from it: a quick call. */
    @Override
    public void playAction(IndominusAction action) {
        if (action == IndominusAction.ROAR && !this.level().isClientSide()) {
            this.call(false);
            this.afterRoar();
            return;
        }
        super.playAction(action);
    }

    @Override
    public boolean canStartThreatDisplay() {
        return false;
    }

    // =========================================================================== ticking

    @Override
    public void tick() {
        super.tick();
        if (this.isOnShoulder() && this.getOwner() instanceof Player owner) {
            // both sides keep it on the shoulder every tick (the renderer also follows the owner's interpolated position)
            this.noPhysics = true;
            this.moveToShoulder(owner);
        }
        if (this.level().isClientSide()) {
            this.noPhysics = this.isOnShoulder();
            this.perchAnimO = this.perchAnim;
            this.perchAnim += Mth.clamp((this.isOnShoulder() ? 1.0F : 0.0F) - this.perchAnim, -0.2F, 0.2F);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.shoulderCooldown > 0) this.shoulderCooldown--;
        if (this.isOnShoulder()) {
            this.tickShoulder();
            return;
        }
        this.noPhysics = false;
        if (this.roosting && !this.isRestTime() && this.getBehaviourState() != IndominusState.SLEEP) this.roosting = false;
        if (this.isGliding()) {
            this.tickGlide();
        } else if (IndominusConfig.microGliding() && !this.onGround() && !this.isInWater() && !this.isPassenger() && !this.isBaby()
                && !this.isWallClimbing() && this.fallDistance > 1.5F && this.getDeltaMovement().y < -0.2D) {
            this.catchAir();
        }
        this.tickClimb();
        this.tickLaunch();
        this.tickWary();
    }

    /** Active by day; at night it roosts (up a tree if there is one). */
    @Override
    public boolean isRestTime() {
        return this.level().isNight();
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
        return IndominusConfig.microNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.microMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.microAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.microArmor();
    }

    // =========================================================================== breeding & saving

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Microraptor other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.MICRORAPTOR_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, colours);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Microraptor baby = ModEntities.MICRORAPTOR.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Microraptor m && this.random.nextBoolean() ? m.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    /** Lab-made only: never spawns on its own (spawn eggs and the hatchery always work). */
    public static boolean checkMicroraptorSpawnRules(EntityType<Microraptor> type, net.minecraft.world.level.ServerLevelAccessor level,
                                                     net.minecraft.world.entity.MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Gliding", this.isGliding() && !this.isOnShoulder());
        tag.putBoolean("Roosting", this.roosting);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setPetFlag(FLAG_GLIDING, tag.getBoolean("Gliding"));
        this.setPetFlag(FLAG_SHOULDER, false);                                            // (never saved on a shoulder)
        this.setNoGravity(false);                                                         // (nor floating, as it rode there)
        this.noPhysics = false;
        this.roosting = tag.getBoolean("Roosting");
    }

    @Override
    public void die(DamageSource source) {
        if (this.isOnShoulder()) {
            this.setPetFlag(FLAG_SHOULDER, false);
            this.setNoGravity(false);
            this.noPhysics = false;
        }
        super.die(source);
    }

    // =========================================================================== sounds

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.MICRO_CALL.get();
            case ALERT_SNAP -> ModSounds.MICRO_ALARM.get();
            case CHIRP -> ModSounds.MICRO_AMBIENT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE -> ModSounds.MICRO_ATTACK.get();
            case HISS, SNARL, STARTLE, FRILL_DISPLAY -> ModSounds.MICRO_THREAT.get();
            case STOMP, STAGGER -> this.stepType().getStepSound();
            case RUMBLE, NUZZLE, EGG_NUDGE, YAWN -> ModSounds.MICRO_AMBIENT.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 1.2F;
            case CHIRP -> 0.6F;
            case ALERT_SNAP -> 1.0F;
            case HISS, SNARL, STARTLE -> 0.8F;
            default -> super.volumeFor(action) * 0.25F;
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        IndominusState s = this.getBehaviourState();
        if (this.isActionLocked() || s == IndominusState.SLEEP) return null;
        return this.getTarget() != null ? ModSounds.MICRO_THREAT.get() : ModSounds.MICRO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.MICRO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.MICRO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.35F : this.isOnShoulder() ? 0.45F : 0.6F;
    }

    @Override
    public float getVoicePitch() {
        return (this.isBaby() ? 1.5F : 1.0F) + (this.random.nextFloat() - 0.5F) * 0.14F;
    }

    // ---- footsteps: the step sound of whatever block it scampers over, very quiet

    private net.minecraft.world.level.block.SoundType stepType() {
        BlockPos pos = this.getOnPos();
        BlockState state = this.level().getBlockState(pos);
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
        return this.stepType().getPitch() * (1.4F + (this.random.nextFloat() - 0.5F) * 0.1F);
    }

    @Override
    protected float footstepVolume() {
        return this.isOnShoulder() ? 0.0F : 0.025F * this.stepType().getVolume();
    }

    @Override
    protected float babyFootstepVolume() {
        return 0.12F * this.stepType().getVolume();
    }
}
