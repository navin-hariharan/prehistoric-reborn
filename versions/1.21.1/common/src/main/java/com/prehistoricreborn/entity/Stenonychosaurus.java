package com.prehistoricreborn.entity;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.config.species.StenonychosaurusConfig;
import com.prehistoricreborn.entity.pet.PetDiet;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.registry.VanillaSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stenonychosaurus inequalis - the troodontid of the Dinosaur Park Formation, Alberta (Late Cretaceous, ~76 million
 * years ago; Sternberg 1932): long lumped into Troodon, named apart again by van der Reest &amp; Currie (2017). About 2.5
 * m long, long-legged and feathered, with one of the largest brains for its size of any dinosaur and huge,
 * forward-facing eyes. It is the animal behind Dale Russell and Ron Seguin's "dinosauroid" (1982) - their thought
 * experiment of what a big-brained Stenonychosaurus might have become had the dinosaurs lived on. Built on the Troodon
 * (night hunting, the pack's soft clicks, remembering who hurt it, shying from torchlight, the brooding male, taming by
 * trust and the night watcher as a pet), but without the games' venom (a config switch brings it back), and its own:
 * <ul>
 *   <li><b>Clever hands</b>: it opens fence gates, wooden trapdoors and doors in its way, works out the lever or button
 *       beside an iron door, and shuts the gates it opened behind it.</li>
 *   <li><b>Mimicry</b>: it remembers the calls of the animals and villagers it meets and repeats them.</li>
 *   <li><b>The lure</b>: a hungry wild one calls with its prey's own voice - the animals it imitates come to
 *       investigate.</li>
 *   <li><b>Its huge eyes</b>: at night nothing invisible hides from it; as a pet it marks the invisible round its
 *       owner.</li>
 *   <li><b>The dinosauroid</b>: name one "Dinosauroid" and it wears Russell and Seguin's smooth green skin.</li>
 * </ul>
 */
public class Stenonychosaurus extends Troodon {

    /** Renderer scale: a little bigger than the Troodon (0.27). */
    public static final float STENO_MODEL_SCALE = 0.3F;
    /** The colour schemes, by variant id (textures/entity/stenonychosaurus/<name>.png); the last, the dinosauroid, is
     *  never born: it is worn by one named "Dinosauroid". Saved to NBT and eggs: never reorder. */
    public static final String[] VARIANT_NAMES = {"provincial", "owl", "badlands", "raven", "dinosauroid"};
    public static final int NATURAL_VARIANTS = 4;
    public static final int DINOSAUROID = 4;
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    /** The calls it can imitate, by the creature it heard them from. */
    private static final Map<EntityType<?>, String> CALLS = new LinkedHashMap<>();

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/stenonychosaurus/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/stenonychosaurus/" + VARIANT_NAMES[i] + "_glow.png");
        }
        CALLS.put(EntityType.CHICKEN, "entity.chicken.ambient");
        CALLS.put(EntityType.RABBIT, "entity.rabbit.ambient");
        CALLS.put(EntityType.PIG, "entity.pig.ambient");
        CALLS.put(EntityType.SHEEP, "entity.sheep.ambient");
        CALLS.put(EntityType.COW, "entity.cow.ambient");
        CALLS.put(EntityType.GOAT, "entity.goat.ambient");
        CALLS.put(EntityType.FROG, "entity.frog.ambient");
        CALLS.put(EntityType.FOX, "entity.fox.ambient");
        CALLS.put(EntityType.CAT, "entity.cat.ambient");
        CALLS.put(EntityType.WOLF, "entity.wolf.ambient");
        CALLS.put(EntityType.PARROT, "entity.parrot.ambient");
        CALLS.put(EntityType.VILLAGER, "entity.villager.ambient");
        CALLS.put(EntityType.HORSE, "entity.horse.ambient");
        CALLS.put(EntityType.LLAMA, "entity.llama.ambient");
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** The skin it wears: its own, or the dinosauroid's if it is named "Dinosauroid". */
    public int skin() {
        if (this.hasCustomName() && this.getCustomName() != null
                && "dinosauroid".equalsIgnoreCase(this.getCustomName().getString().trim())) return DINOSAUROID;
        return Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1);
    }

    /** The dinosauroid skin is scaly: no feather coat on the model. */
    public static boolean featheredSkin(int skin) {
        return skin != DINOSAUROID;
    }

    /**
     * Feeding preferences (the Troodon's, a little broader: a bigger-brained omnivore): raw rabbit, chicken and cod tame it
     * best; other raw meat, fish, eggs and bugs less often; cooked food rarely; berries and melon it nibbles but they never
     * win it over.
     */
    public static final PetDiet DIET = PetDiet.builder()
            .favourite(0.25F, 3.0F, Items.RABBIT, Items.CHICKEN, Items.COD)
            .food(0.12F, 2.5F, Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.SALMON, Items.TROPICAL_FISH, Items.EGG, Items.SPIDER_EYE)
            .food(0.05F, 2.0F, Items.COOKED_RABBIT, Items.COOKED_CHICKEN, Items.COOKED_COD, Items.COOKED_BEEF, Items.COOKED_PORKCHOP,
                    Items.COOKED_MUTTON, Items.COOKED_SALMON)
            .treat(1.0F, Items.SWEET_BERRIES, Items.GLOW_BERRIES, Items.MELON_SLICE)
            .build();

    @Override
    public PetDiet diet() {
        return DIET;
    }

    // ---- clever hands
    private int handsCheck;
    private final List<BlockPos> opened = new ArrayList<>();
    private int closeCheck;
    // ---- mimicry
    private final List<EntityType<?>> heard = new ArrayList<>();
    private int listenCheck;
    private int lureCooldown = 200;
    private int mimicCooldown = 100;
    // ---- the eyes
    private int eyesCooldown = 40;

    public Stenonychosaurus(EntityType<? extends Stenonychosaurus> type, Level level) {
        super(type, level);
        this.xpReward = 6;
        if (this.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation ground) {
            ground.setCanOpenDoors(true);                       // its paths may go through wooden doors (it opens them)
        }
    }

    public static AttributeSupplier.Builder createStenonychosaurusAttributes() {
        return Troodon.createTroodonAttributes()
                .add(Attributes.MAX_HEALTH, 18.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.5D)
                .add(Attributes.MOVEMENT_SPEED, 0.38D);
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Stenonychosaurus";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[this.skin()];
        if (this.isBrooding()) return name + " (brooding)";
        return this.isTame() ? name + " (tamed)" : name + " (pack of " + this.groupSize() + ")";
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, NATURAL_VARIANTS - 1);
    }

    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        this.setVariantId(this.random.nextInt(NATURAL_VARIANTS));
    }

    @Override
    public float modelScale() {
        return STENO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    protected boolean tamingEnabled() {
        return StenonychosaurusConfig.taming();
    }

    @Override
    protected SoundEvent tamedSound() {
        return ModSounds.STENO_CALL.get();
    }

    /** No venom (the games' Troodon has it; the real animal did not) - unless the config says so. */
    @Override
    public boolean envenom(LivingEntity target) {
        return StenonychosaurusConfig.venom() && super.envenom(target);
    }

    // =========================================================================== its huge eyes

    /** At night nothing invisible hides from it. */
    @Override
    public double sightRange(LivingEntity e) {
        double range = super.sightRange(e);
        if (StenonychosaurusConfig.seesInvisible() && e.isInvisible() && this.darkness() > 0.4F) {
            range = Math.max(range, VISION_RANGE * 0.8D);
        }
        return range;
    }

    @Override
    protected void companionTick(LivingEntity owner) {
        super.companionTick(owner);
        if (!StenonychosaurusConfig.seesInvisible() || this.isSleeping() || --this.eyesCooldown > 0) return;
        this.eyesCooldown = 40;
        if (this.darkness() < 0.4F) return;
        int marked = 0;
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, owner.getBoundingBox().inflate(16.0D, 6.0D, 16.0D),
                e -> e != owner && e != this && e.isAlive() && e.isInvisible() && !e.hasEffect(MobEffects.GLOWING) && !this.isFriend(e)
                        && !(e instanceof Player p && (p.isSpectator() || p.isCreative())))) {
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false), this);
            marked++;
        }
        if (marked > 0) {
            this.click();
            ModLog.debug("{} marks {} invisible creature(s) round {}", ModLog.who(this), marked, owner.getName().getString());
        }
    }

    // =========================================================================== clever hands

    /** Where it is trying to get to: its quarry, its owner, or the end of its path. */
    @Nullable
    private Vec3 goal() {
        LivingEntity t = this.getTarget();
        if (t != null) return t.position();
        if (this.isTame() && this.isFollowing() && this.getOwnerUUID() != null) {
            Player owner = this.level().getPlayerByUUID(this.getOwnerUUID());
            if (owner != null && owner.distanceToSqr(this) > 9.0D) return owner.position();
        }
        Path path = this.getNavigation().getPath();
        if (path != null && path.getTarget() != null) return Vec3.atBottomCenterOf(path.getTarget());
        return null;
    }

    private void tickHands() {
        if (!StenonychosaurusConfig.cleverHands() || this.isBaby() || this.isSleeping() || this.isActionLocked()) return;
        if (++this.handsCheck < 10) return;
        this.handsCheck = 0;
        Vec3 goal = this.goal();
        if (goal == null || goal.distanceToSqr(this.position()) < 4.0D) return;
        Vec3 toGoal = goal.subtract(this.position()).multiply(1.0D, 0.0D, 1.0D).normalize();
        BlockPos me = this.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(me.offset(-2, -1, -2), me.offset(2, 1, 2))) {
            Vec3 to = Vec3.atBottomCenterOf(p).subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
            if (to.lengthSqr() > 0.01D && to.normalize().dot(toGoal) < 0.3D) continue;    // only what lies toward its goal
            BlockState s = this.level().getBlockState(p);
            if (this.openIfClosed(p.immutable(), s)) return;
        }
    }

    /** Opens a closed gate, wooden trapdoor or wooden door - or works the lever / button of an iron one. */
    private boolean openIfClosed(BlockPos p, BlockState s) {
        Level level = this.level();
        if (s.getBlock() instanceof FenceGateBlock && !s.getValue(BlockStateProperties.OPEN)) {
            level.setBlock(p, s.setValue(BlockStateProperties.OPEN, true), 10);
            level.playSound(null, p, VanillaSounds.get("block.fence_gate.open"), SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(this, GameEvent.BLOCK_OPEN, p);
            this.remember(p, "a gate");
            return true;
        }
        if (s.getBlock() instanceof TrapDoorBlock && !s.getValue(BlockStateProperties.OPEN)) {
            if (s.is(BlockTags.WOODEN_TRAPDOORS)) {
                level.setBlock(p, s.setValue(BlockStateProperties.OPEN, true), 10);
                level.playSound(null, p, VanillaSounds.get("block.wooden_trapdoor.open"), SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(this, GameEvent.BLOCK_OPEN, p);
                this.remember(p, "a trapdoor");
                return true;
            }
            return this.workSwitchNear(p, "an iron trapdoor");
        }
        if (s.getBlock() instanceof DoorBlock door && !door.isOpen(s)) {
            if (DoorBlock.isWoodenDoor(level, p)) {
                door.setOpen(this, level, s, p, true);
                this.remember(p, "a door");
                return true;
            }
            return this.workSwitchNear(p, "an iron door");
        }
        return false;
    }

    /** Not before this tick may it work a lever or button again (no button spam at a door it cannot get through). */
    private int nextSwitchTick;

    /** An iron door / trapdoor in its way: it works out the lever or button beside it. */
    private boolean workSwitchNear(BlockPos door, String what) {
        if (!StenonychosaurusConfig.levers() || this.tickCount < this.nextSwitchTick) return false;
        Level level = this.level();
        for (BlockPos q : BlockPos.betweenClosed(door.offset(-2, -1, -2), door.offset(2, 2, 2))) {
            BlockState s = level.getBlockState(q);
            if (this.distanceToSqr(Vec3.atCenterOf(q)) > 3.5D * 3.5D) continue;            // within reach of its hands
            if (s.getBlock() instanceof LeverBlock lever && !s.getValue(BlockStateProperties.POWERED)) {
                lever.pull(s, level, q.immutable(), null);
                this.nextSwitchTick = this.tickCount + 100;   // (a few seconds before it tries a switch again)
                this.hands(q, "pulls a lever to open " + what);
                return true;
            }
            if (s.getBlock() instanceof ButtonBlock button && !s.getValue(BlockStateProperties.POWERED)) {
                button.press(s, level, q.immutable(), null);
                this.nextSwitchTick = this.tickCount + 100;
                this.hands(q, "presses a button to open " + what);
                return true;
            }
        }
        return false;
    }

    private void remember(BlockPos p, String what) {
        if (!this.opened.contains(p)) this.opened.add(p);
        this.hands(p, "opens " + what);
    }

    private void hands(BlockPos p, String what) {
        Vec3 c = Vec3.atCenterOf(p);
        this.getLookControl().setLookAt(c.x, c.y, c.z, 30.0F, 30.0F);
        if (!this.isActionLocked()) this.playAction(IndominusAction.CLAW_TAP);
        ModLog.info("{} {} at {}", ModLog.who(this), what, p.toShortString());
    }

    /** It shuts the gates and trapdoors it opened once it is through (and nothing stands in them). */
    private void tickCloseBehind() {
        if (this.opened.isEmpty() || ++this.closeCheck < 20) return;
        this.closeCheck = 0;
        Level level = this.level();
        this.opened.removeIf(p -> {
            BlockState s = level.getBlockState(p);
            boolean gate = s.getBlock() instanceof FenceGateBlock, trap = s.getBlock() instanceof TrapDoorBlock && s.is(BlockTags.WOODEN_TRAPDOORS);
            if (!(gate || trap) || !s.getValue(BlockStateProperties.OPEN)) return true;     // gone, or shut already
            if (!StenonychosaurusConfig.closesBehind()) return true;
            double d = this.distanceToSqr(Vec3.atCenterOf(p));
            if (d < 2.5D * 2.5D) return false;                                         // not through yet
            if (d > 10.0D * 10.0D) return true;                                        // too far now: leave it
            if (!level.getEntitiesOfClass(LivingEntity.class, new AABB(p)).isEmpty()) return false;
            level.setBlock(p, s.setValue(BlockStateProperties.OPEN, false), 10);
            level.playSound(null, p, VanillaSounds.get(gate ? "block.fence_gate.close" : "block.wooden_trapdoor.close"), SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(this, GameEvent.BLOCK_CLOSE, p);
            ModLog.info("{} shuts {} behind it", ModLog.who(this), gate ? "a gate" : "a trapdoor");
            return true;
        });
    }

    // =========================================================================== mimicry and the lure

    private void tickListen() {
        if (!StenonychosaurusConfig.mimicry() || ++this.listenCheck < 60) return;
        this.listenCheck = 0;
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(16.0D), m -> CALLS.containsKey(m.getType()))) {
            EntityType<?> t = m.getType();
            if (this.heard.contains(t)) continue;
            this.heard.add(t);
            if (this.heard.size() > 4) this.heard.remove(0);
            ModLog.debug("{} learns the call of {}", ModLog.who(this), t.toShortString());
        }
    }

    /** Repeats a call it has learnt, a little off-key. */
    private void mimic(EntityType<?> who) {
        String id = CALLS.get(who);
        if (id == null) return;
        this.playSound(VanillaSounds.get(id), 1.0F, 0.95F + this.random.nextFloat() * 0.15F);
        this.mimicCooldown = 160 + this.random.nextInt(200);
    }

    /** A hungry wild one calls with its prey's own voice: the animals it imitates come to see. */
    private void tickLure() {
        if (this.lureCooldown > 0) {
            this.lureCooldown--;
            return;
        }
        this.lureCooldown = 100;
        if (!StenonychosaurusConfig.mimicry() || !StenonychosaurusConfig.lure() || this.isTame() || this.isBaby() || this.getTarget() != null
                || this.isSleeping() || !this.isHungry() || this.heard.isEmpty()) return;
        for (EntityType<?> t : this.heard) {
            List<PathfinderMob> prey = this.level().getEntitiesOfClass(PathfinderMob.class, this.getBoundingBox().inflate(24.0D, 6.0D, 24.0D),
                    m -> m.getType() == t && m.isAlive() && this.isPrey(m) && m.distanceToSqr(this) > 6.0D * 6.0D && !m.isPassenger());
            if (prey.isEmpty()) continue;
            this.mimic(t);
            for (PathfinderMob m : prey) {
                m.getNavigation().moveTo(this.getX(), this.getY(), this.getZ(), 1.0D);
            }
            this.lureCooldown = 400 + this.random.nextInt(200);
            ModLog.info("{} LURES {} {} with their own call", ModLog.who(this), prey.size(), t.toShortString());
            return;
        }
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.mimicCooldown > 0) this.mimicCooldown--;
        this.tickHands();
        this.tickCloseBehind();
        this.tickListen();
        this.tickLure();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return StenonychosaurusConfig.attackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return StenonychosaurusConfig.attackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return StenonychosaurusConfig.naturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return StenonychosaurusConfig.maxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return StenonychosaurusConfig.attackDamage();
    }

    @Override
    protected double armorConfig() {
        return StenonychosaurusConfig.armor();
    }

    // =========================================================================== breeding

    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int colours = mate instanceof Stenonychosaurus other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.STENONYCHOSAURUS_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT,
                Mth.clamp(colours, 0, NATURAL_VARIANTS - 1));
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Stenonychosaurus baby = ModEntities.STENONYCHOSAURUS.get().create(level);
        if (baby != null) {
            baby.markVariantDecided();
            baby.setVariantId(otherParent instanceof Stenonychosaurus t && this.random.nextBoolean() ? t.getVariantId() : this.getVariantId());
            baby.setClan(this.getClan());
            this.raiseAsOwn(baby);
        }
        return baby;
    }

    public static boolean checkStenonychosaurusSpawnRules(EntityType<Stenonychosaurus> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                          BlockPos pos, RandomSource random) {
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        if (random.nextInt(2) != 0) return false;
        if (!Mob.checkMobSpawnRules(type, level, spawnType, pos, random)) return false;
        return level.getEntitiesOfClass(Stenonychosaurus.class, new AABB(pos).inflate(64.0D)).size() < 6;
    }

    // =========================================================================== sounds

    @Override
    public void click() {
        this.playSound(ModSounds.STENO_CLICK.get(), 0.6F, this.getVoicePitch());
    }

    private int ownCallCooldown;

    @Override
    public void call(boolean alarmCall) {
        if (this.ownCallCooldown > this.tickCount) return;
        this.ownCallCooldown = this.tickCount + 40 + this.random.nextInt(40);
        this.playSound(alarmCall ? ModSounds.STENO_ALARM.get() : ModSounds.STENO_CALL.get(), 1.2F, this.getVoicePitch());
        if (!this.isActionLocked()) super.playAction(alarmCall ? IndominusAction.ALERT_SNAP : IndominusAction.CHIRP);
    }

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> this.isBaby() ? ModSounds.STENO_CHIRP.get() : ModSounds.STENO_CALL.get();
            case ALERT_SNAP, STARTLE -> ModSounds.STENO_ALARM.get();
            case CHIRP, NUZZLE, EGG_NUDGE -> this.isBaby() ? ModSounds.STENO_CHIRP.get() : ModSounds.STENO_AMBIENT.get();
            case BITE, HEADBUTT, CLAW_SWIPE, TAIL_WHIP, POUNCE, GRAB -> ModSounds.STENO_ATTACK.get();
            case HISS, SNARL, FRILL_DISPLAY -> ModSounds.STENO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.STENO_STEP.get();
            case RUMBLE, YAWN -> ModSounds.STENO_AMBIENT.get();
            case CLAW_TAP -> null;                                // (the gate / the lever makes the sound)
            default -> super.soundFor(action);
        };
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent s = super.getAmbientSound();
        if (s == null) return null;                                    // (asleep, on the stalk, busy)
        if (this.isBaby()) return ModSounds.STENO_CHIRP.get();
        if (this.getTarget() != null) return ModSounds.STENO_THREAT.get();
        // now and then one of the calls it has learnt
        if (StenonychosaurusConfig.mimicry() && !this.heard.isEmpty() && this.mimicCooldown <= 0 && this.random.nextInt(3) == 0) {
            EntityType<?> t = this.heard.get(this.random.nextInt(this.heard.size()));
            this.mimicCooldown = 160 + this.random.nextInt(200);
            String id = CALLS.get(t);
            if (id != null) return VanillaSounds.get(id);
        }
        return this.random.nextInt(6) == 0 ? ModSounds.STENO_CALL.get() : ModSounds.STENO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.STENO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.STENO_DEATH.get();
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.STENO_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.STENO_STEP_RUN.get() : ModSounds.STENO_STEP.get();
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.1F + (this.isBaby() ? 1.35F : 0.96F);
    }

    // =========================================================================== save / Jade

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        net.minecraft.nbt.ListTag calls = new net.minecraft.nbt.ListTag();
        for (EntityType<?> t : this.heard) calls.add(net.minecraft.nbt.StringTag.valueOf(EntityType.getKey(t).toString()));
        tag.put("StenoCalls", calls);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.heard.clear();
        net.minecraft.nbt.ListTag calls = tag.getList("StenoCalls", net.minecraft.nbt.Tag.TAG_STRING);
        for (int i = 0; i < calls.size(); i++) {
            EntityType.byString(calls.getString(i)).filter(CALLS::containsKey).ifPresent(this.heard::add);
        }
    }

    @Override
    public void jadeServerData(CompoundTag data) {
        data.putInt("StenoCalls", this.heard.size());
    }

    @Override
    public void jadeLines(CompoundTag data, List<Component> lines) {
        lines.add(Component.translatable("jade.prehistoricreborn.stenonychosaurus.colours",
                Component.translatable("variant.prehistoricreborn.stenonychosaurus." + VARIANT_NAMES[this.skin()])).withStyle(ChatFormatting.GRAY));
        int n = data.getInt("StenoCalls");
        if (n > 0) lines.add(Component.translatable("jade.prehistoricreborn.stenonychosaurus.calls", n).withStyle(ChatFormatting.DARK_AQUA));
    }
}
