package com.prehistoricreborn.entity;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.ai.StealthRules;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.sound.HearingRules;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModSounds;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BiomeTags;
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
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Hyaenodon gigas - a MAMMAL, but no dog, cat or hyena: a giant hypercarnivorous hyaenodont (the old "creodonts") of
 * the late Eocene and Oligocene of Asia, about a metre at the shoulder with a huge, long skull, as palaeontology,
 * Walking with Beasts ("Land of Giants": the hyaenodonts that circle a newborn Indricotherium calf), ARK (the
 * Hyaenodon pack that turns bold in numbers and on the wounded) and the other games show it. It rides on the shared
 * animal brain (senses, hunting, hunger, breeding - here a lab-grown embryo pod like the Smilodon's), a natural
 * predator ({@link #killsOnSight()} is false), with:
 * <ul>
 *   <li><b>Packs</b>: every Hyaenodon is a packmate. One that starts a hunt whoops and the pack joins in (the
 *       shared pack tactics: one drives, the others run wide to the flanks and cut it off - PackBlackboard), and the
 *       pack shares what it sees. They hunt players only as a PACK (two or more, [hyaenodon] packSizeForPlayers) - or a
 *       player who is hurt or asleep: a lone one keeps its distance from a healthy one (ARK's "bold in numbers").</li>
 *   <li><b>The bone-crushing bite</b>: its jaws crack bone - a bite goes partly THROUGH armour (armour counts for less;
 *       armoured dinosaurs too), wears the armour itself down, and CRACKS A RAISED SHIELD aside (disabled for 5 s, like
 *       an axe blow). It eats bones, too (drop one: it cracks it and swallows it).</li>
 *   <li><b>The lunge</b>: a short leap at its quarry, jaws first (some hyaenodonts were pounce-pursuit hunters).</li>
 *   <li><b>A scavenger that robs the big hunters</b>: hungry, it smells a kill from far off (48 blocks) and comes. A kill
 *       left unguarded it simply takes; one a predator is still guarding, the pack MOBS - circling, yipping, darting in
 *       to bite - until the owner has had enough (it has lost a fifth of its health, or is below half) and slinks off,
 *       leaving the carcass to them. Only predators the pack outweighs, and never a giant (a T. rex is left alone).</li>
 *   <li><b>The pecking order at a kill</b>: each has a rank. Feeding on a carcass, a higher-ranked one snaps at a lower
 *       one that crowds in - the subordinate cringes back and waits its turn; two of close rank squabble (snarls, a nip)
 *       and the winner moves up. Pups are never driven off.</li>
 *   <li><b>Whoops</b>: a kill draws the hungry pack to share it; they whoop together at dusk. Excited, the pack yips.</li>
 *   <li>Four coats: Land of Giants (Walking with Beasts' grizzled grey-brown), White River (spotted, H. horridus of the
 *       badlands), Brindle (a striped hyena's stripes) and Tundra (pale, ARK's H. dirus of the cold steppes). Male and
 *       female; never tamed; never a mount.</li>
 * </ul>
 */
public class Hyaenodon extends IndominusRex {

    /** Renderer scale: ~1.05 blocks at the shoulder, ~2.7 blocks from the nose to the tip of the long tail. */
    public static final float HYAENO_MODEL_SCALE = 0.44F;
    /** The coats, by variant id (textures/entity/hyaenodon/<name>.png). Saved to NBT and pods: never reorder. */
    public static final String[] VARIANT_NAMES = {"land_of_giants", "white_river", "brindle", "tundra"};
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[VARIANT_NAMES.length];
    private static final ResourceLocation[] GLOW_TEXTURES = new ResourceLocation[VARIANT_NAMES.length];

    static {
        for (int i = 0; i < VARIANT_NAMES.length; i++) {
            TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/hyaenodon/" + VARIANT_NAMES[i] + ".png");
            GLOW_TEXTURES[i] = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/entity/hyaenodon/" + VARIANT_NAMES[i] + "_glow.png");
        }
    }

    public static ResourceLocation textureFor(int variant) {
        return TEXTURES[Mth.clamp(variant, 0, TEXTURES.length - 1)];
    }

    public static ResourceLocation glowFor(int variant) {
        return GLOW_TEXTURES[Mth.clamp(variant, 0, GLOW_TEXTURES.length - 1)];
    }

    /** Big game it takes with its pack (vanilla and other mods' big plant-eaters, by entity id path). */
    public static final Set<String> BIG_GAME = Set.of("horse", "donkey", "mule", "cow", "mooshroom", "camel", "llama",
            "trader_llama", "goat", "sheep", "pig", "skeleton_horse", "zombie_horse", "bison", "deer", "moose", "elk");
    private static final float MAX_LONE_PREY = 1.2F;
    private static final float MAX_PACK_PREY = 2.8F;

    public static final double PACK_RANGE = 32.0D;
    /** How far it smells a kill. */
    public static final double SCENT_RANGE = 48.0D;
    /** The biggest predator a pack will mob off its kill (x its own hitbox area); bigger ones are left alone. */
    private static final float MAX_MOB_SIZE = 4.5F;
    /** The mobbed owner gives up once it has lost this much of its health since the mob began (or is below half). */
    private static final float MOB_GIVE_UP = 0.2F;
    /** The bone-crushing bite: the share of the target's armour its jaws go through. */
    private static final float ARMOUR_PIERCE = 0.5F;
    private static final float LUNGE_BITE = 1.15F;
    private static final int RANK_GAP = 8;

    // ---- the lunge
    private int lungeCooldown;
    // ---- the pack
    private int packTick;
    private int packNear = 1;
    private boolean answering;
    private int callCooldown;
    private long lastDuskWhoop = -1L;
    private int answerWhoopIn = -1;
    private int yipCooldown;
    // ---- the pecking order
    private int rank = -1;
    private int squabbleCooldown;
    // ---- scavenging and mobbing
    private int scentTick;
    @Nullable
    private IndominusRex mobbing;
    private float mobStartHealth;
    private int mobTicks;
    private int mobCooldown;

    public Hyaenodon(EntityType<? extends Hyaenodon> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        // the long head on its thick neck, the long tail low at the rump (adult offsets in blocks at the Indominus' scale)
        this.placePart("head", 3.1F, 2.45F);
        this.placePart("neck", 1.8F, 2.25F);
        this.placePart("tail_base", -1.8F, 1.35F);
        this.placePart("tail_mid", -2.5F, 0.95F);
        this.placePart("tail_tip", -3.3F, 0.75F);
    }

    public static AttributeSupplier.Builder createHyaenodonAttributes() {
        return IndominusRex.createAttributes()
                .add(Attributes.MAX_HEALTH, 45.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.ATTACK_DAMAGE, 7.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 0.3D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.25D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.1D)
                .add(Attributes.JUMP_STRENGTH, 0.55D)
                .add(Attributes.SAFE_FALL_DISTANCE, 5.0D);
    }

    // =========================================================================== identity

    @Override
    public String speciesLabel() {
        return "Hyaenodon";
    }

    @Override
    public String variantName() {
        String name = VARIANT_NAMES[Mth.clamp(this.getVariantId(), 0, VARIANT_NAMES.length - 1)];
        if (this.mobbing != null) return name + " (mobbing " + this.mobbing.speciesLabel() + " off its kill)";
        return name;
    }

    @Override
    protected int sanitizeVariantId(int id) {
        return Mth.clamp(id, 0, VARIANT_NAMES.length - 1);
    }

    /** The pale Tundra coat is likelier in the cold, the spotted White River coat in dry badlands and savanna. */
    @Override
    protected void chooseSpawnVariant(Holder<Biome> biome) {
        float t = biome.value().getBaseTemperature();
        if (t < 0.3F && this.random.nextInt(3) != 0) this.setVariantId(3);
        else if ((biome.is(BiomeTags.IS_BADLANDS) || biome.is(BiomeTags.IS_SAVANNA)) && this.random.nextInt(3) != 0) this.setVariantId(1);
        else this.setVariantId(this.random.nextInt(VARIANT_NAMES.length));
    }

    @Override
    public float modelScale() {
        return HYAENO_MODEL_SCALE * (this.isBaby() ? BABY_SCALE : 1.0F);
    }

    @Override
    public void setCamouflaged(boolean camo) {
        super.setCamouflaged(false);
    }

    @Override
    public void setRevealing(boolean revealing) {
        super.setRevealing(false);
    }

    @Override
    protected boolean breaksLeaves() {
        return false;
    }

    /** A long, low tail: no tail swipe. */
    @Override
    public boolean canWhip(LivingEntity target) {
        return false;
    }

    // =========================================================================== temperament

    @Override
    public boolean killsOnSight() {
        return false;
    }

    /** Mid-sized: a meal (or a rival) for the big predators, not a match for them. */
    @Override
    public boolean isSmallDinosaur() {
        return true;
    }

    /** The pack: every other Hyaenodon (loose, fission-fusion packs; they quarrel over food, they don't fight to kill). */
    @Override
    public boolean isAlly(IndominusRex other) {
        if (other instanceof Hyaenodon h && h != this) return true;
        return super.isAlly(other);
    }

    @Override
    public boolean isRival(IndominusRex other) {
        if (other instanceof Hyaenodon) return false;
        return super.isRival(other);
    }

    /**
     * Players: the pack rule - a pack of two or more ([hyaenodon] packSizeForPlayers) hunts a healthy player on sight; a
     * lone one only a hurt (the [aggression] smallCarnivoreHurtFraction) or sleeping one.
     */
    @Override
    public boolean canHuntPlayer(LivingEntity entity) {
        if (!super.canHuntPlayer(entity)) return false;
        if (!(entity instanceof Player p)) return true;
        return StealthRules.smallHunterAttacks(this.packNear, IndominusConfig.hyaenoPackSizeForPlayers(), p.getHealth(), p.getMaxHealth(),
                IndominusConfig.smallCarnivoreHurtFraction(), p.isSleeping());
    }

    /** Adults of its pack near by, itself included (counted every second): the pack rule's group size. */
    public int packSize() {
        return this.packNear;
    }

    /**
     * Food: besides vanilla animals and the small dinosaurs, a hungry one takes sheep, goats and pigs on its own, and -
     * with its pack, or when the quarry is weak or bleeding - horses, cows, camels and the calves and smaller adults of
     * the mod's plant-eaters, up to about three times its size.
     */
    @Override
    public boolean isPrey(LivingEntity e) {
        if (super.isPrey(e)) return true;
        if (!this.canHunt() || this.isBaby() || !(this.wantsFood() || this.needsHealing()) || !HearingRules.isFoodAnimal(e)) return false;
        if (e instanceof FlyingAnimal || !this.canReach(e) || e instanceof Hyaenodon) return false;
        float mine = this.getBbWidth() * this.getBbHeight();
        float theirs = e.getBbWidth() * e.getBbHeight();
        boolean weak = e.getHealth() < e.getMaxHealth() * 0.4F || e.hasEffect(ModEffects.LACERATION.delegate());
        boolean pack = IndominusConfig.hyaenoPackHunting() && this.packNear >= 2;
        if (e instanceof HerbivoreDinosaur h) {
            if (h.isBaby()) return theirs <= mine * MAX_PACK_PREY;
            if (theirs <= mine * MAX_LONE_PREY && (h.smallSpecies() || weak)) return true;
            return theirs <= mine * MAX_PACK_PREY && (pack || weak);
        }
        if (e instanceof IndominusRex) return false;
        if (!(e instanceof Animal)) return false;
        if (BIG_GAME.contains(EntityType.getKey(e.getType()).getPath())) {
            return theirs <= mine * MAX_LONE_PREY * 1.5F || pack || weak;
        }
        return theirs <= mine * MAX_LONE_PREY;
    }

    /** A bone-cracker: bones are food (and raw or rotten meat, as for every meat-eater). */
    @Override
    public boolean isFood(ItemStack stack) {
        return super.isFood(stack) || IndominusConfig.hyaenoBoneCrusher() && stack.is(Items.BONE);
    }

    // =========================================================================== the lunge

    @Override
    public boolean specialAttack(LivingEntity target, boolean sees, double dist) {
        if (!sees || this.isBaby() || this.isInWater() || !IndominusConfig.hyaenoLunge()) return false;
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        if (this.lungeCooldown <= 0 && this.onGround() && h > 2.5D && h < 6.0D && dy < 2.2D && dy > -2.5D
                && this.clearSight(target) && this.random.nextInt(3) == 0) {
            this.lungeAt(target);
            return true;
        }
        return false;
    }

    /** A short, low leap at the quarry, jaws first (lands on the action's hit frame). */
    public void lungeAt(LivingEntity target) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double h = Math.sqrt(dx * dx + dz * dz);
        double dy = target.getY() - this.getY();
        ModLog.info("{} LUNGES at {} ({} blocks)", ModLog.who(this), ModLog.who(target), ModLog.num(h, 1));
        this.turnBodyToward(target.getX(), target.getZ(), 180.0F);
        this.setYRot(this.yBodyRot);
        this.yHeadRot = this.yBodyRot;
        double t = Mth.clamp(h / 0.8D, 4.0D, 9.0D);
        double horizontal = 0.09D / (1.0D - Math.pow(0.91D, t));
        double vy = Mth.clamp((dy + 0.04D * t * t) / t * 0.9D, 0.1D, 0.6D);
        this.setDeltaMovement(dx * horizontal, vy, dz * horizontal);
        this.hasImpulse = true;
        this.startAttack(IndominusAction.POUNCE, target);
        this.lungeCooldown = 50 + this.random.nextInt(50);
    }

    // =========================================================================== attacks: the bone-crushing bite

    @Override
    protected void resolveAttack(IndominusAction action, @Nullable LivingEntity target) {
        if (this.isDeadOrDying()) return;
        if (action == IndominusAction.POUNCE) {
            float s = this.sizeScale() / MODEL_SCALE;
            if (target != null && target.isAlive() && this.distanceTo(target) < 3.0D * s + target.getBbWidth() + 1.0D) {
                this.crackShield(target);
                float before = target.getHealth();
                this.hurtOne(target, LUNGE_BITE, 0.4F);
                if (target.isAlive() && target.getHealth() < before) this.crush(target, LUNGE_BITE);
            } else {
                ModLog.debug("{} lunge missed {}", ModLog.who(this), ModLog.who(target));
            }
            return;
        }
        if (action == IndominusAction.BITE && target != null && target.isAlive() && this.inArc(target, 7.5D, 45.0F, false)) {
            this.crackShield(target);
        }
        float before = target != null ? target.getHealth() : 0.0F;
        super.resolveAttack(action, target);
        if (target == null || this.getLastHurtMob() != target || target.getHealth() >= before || !target.isAlive()) return;
        if (action == IndominusAction.BITE) this.crush(target, 1.0F);
    }

    /** Its jaws crack a raised shield aside (an axe blow's effect): the shield is down for 5 s and takes the damage. */
    private void crackShield(LivingEntity target) {
        if (!IndominusConfig.hyaenoBoneCrusher() || this.isBaby() || !(target instanceof Player p) || !p.isBlocking() || p.isCreative()) return;
        ItemStack shield = p.getUseItem();
        if (!shield.isEmpty() && shield.isDamageableItem()) shield.hurtAndBreak(12, p, LivingEntity.getSlotForHand(p.getUsedItemHand()));
        p.getCooldowns().addCooldown(Items.SHIELD, 100);
        p.stopUsingItem();
        this.level().broadcastEntityEvent(p, (byte) 30);
        ModLog.info("{} CRACKS the shield of {} aside with its jaws", ModLog.who(this), ModLog.who(p));
    }

    /**
     * The bone-crushing bite, after a bite landed: armour counts for less (part of the bite goes on through it - the
     * armour the bite was reduced by, half of it made good), the armour itself is worn down, and now and then the
     * shearing teeth leave a bleeding gash.
     */
    private void crush(LivingEntity target, float mul) {
        if (!IndominusConfig.hyaenoBoneCrusher() || this.isBaby()) return;
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        int armour = target.getArmorValue();
        if (armour > 0) {
            float bite = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * mul;
            float toughness = (float) target.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
            float kept = net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(target, bite, this.damageSources().mobAttack(this), armour, toughness);
            float through = (bite - kept) * ARMOUR_PIERCE;
            if (through > 0.25F) {
                target.invulnerableTime = 0;
                // (a magic-type hit: it is not reduced by the armour again - it is the part of the bite that went THROUGH)
                target.hurt(this.damageSources().indirectMagic(this, this), through);
                ModLog.debug("{} crushes through {}'s armour (+{})", ModLog.who(this), ModLog.who(target), ModLog.num(through, 1));
            }
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = target.getItemBySlot(slot);
                if (!stack.isEmpty() && stack.isDamageableItem() && this.random.nextBoolean()) stack.hurtAndBreak(2 + this.random.nextInt(3), target, slot);
            }
        }
        if (target.isAlive() && this.random.nextInt(4) == 0) {
            MobEffectInstance old = target.getEffect(ModEffects.LACERATION.delegate());
            if (old == null) target.addEffect(new MobEffectInstance(ModEffects.LACERATION.delegate(), 80, 0), this);
        }
    }

    // =========================================================================== damage: the pack defends its own

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (!result || this.level().isClientSide() || !this.isAlive()) return result;
        Entity attacker = source.getEntity();
        if (attacker instanceof LivingEntity le && !(attacker instanceof Hyaenodon) && IndominusConfig.hyaenoPackHunting()) {
            this.callPack(le, true);
        }
        // badly hurt while mobbing: it is not worth it - it breaks off
        if (this.mobbing != null && this.getHealth() < this.getMaxHealth() * 0.4F) this.endMob(false);
        return result;
    }

    // =========================================================================== the pack

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        LivingEntity old = this.getTarget();
        super.setTarget(target);
        if (target == null || target == old || this.level().isClientSide() || this.answering || this.isBaby()) return;
        if (IndominusConfig.hyaenoPackHunting() && !(target instanceof Hyaenodon)) this.callPack(target, false);
    }

    /**
     * A hunt or a fight: the pack near by joins in - a big meal (or a mob on another hunter's kill) draws the hungry
     * ones and most others, a small one only the hungry; a fight (one of them was attacked) every healthy one at once.
     */
    private void callPack(LivingEntity enemy, boolean attacked) {
        if (!enemy.isAlive() || enemy instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        boolean bigMeal = !attacked && (enemy == this.mobbing
                || enemy.getBbWidth() * enemy.getBbHeight() >= this.getBbWidth() * this.getBbHeight() * 0.8F);
        int joined = 0;
        for (Hyaenodon other : this.packAround(PACK_RANGE, true)) {
            if (other.getTarget() != null || other.isRetreating() || other.isFleeing()) continue;
            if (!other.canAttack(enemy) || !other.canReach(enemy)) continue;
            if (enemy instanceof Player p && !attacked && !other.canHuntPlayer(p)) continue;
            boolean joins;
            if (attacked) joins = other.getHealth() > other.getMaxHealth() * 0.4F;
            else if (bigMeal) joins = other.wantsFood() || other.getRandom().nextInt(3) != 0;
            else joins = other.wantsFood() && other.isHuntable(enemy);
            if (!joins) continue;
            if (other.isSleeping()) other.wakeUp();
            other.answering = true;
            try {
                if (enemy == this.mobbing && enemy instanceof IndominusRex owner) other.beginMob(owner);
                other.setTarget(enemy);
            } finally {
                other.answering = false;
            }
            joined++;
            ModLog.info("{} joins {} against {}", ModLog.who(other), ModLog.who(this), ModLog.who(enemy));
        }
        if (joined > 0 && this.callCooldown <= 0) {
            this.callCooldown = 240;
            this.playSound(ModSounds.HYAENO_CALL.get(), 2.2F, this.getVoicePitch());
        }
    }

    /** Its packmates in range (adults only, or pups too). */
    private List<Hyaenodon> packAround(double range, boolean adultsOnly) {
        return this.level().getEntitiesOfClass(Hyaenodon.class, this.getBoundingBox().inflate(range),
                h -> h != this && h.isAlive() && (!adultsOnly || !h.isBaby()));
    }

    /** Packmates chasing the same quarry share what they see. */
    @Override
    public boolean packSees(LivingEntity target) {
        for (Hyaenodon other : this.level().getEntitiesOfClass(Hyaenodon.class, this.getBoundingBox().inflate(24.0D),
                h -> h != this && h.isAlive() && h.getTarget() == target)) {
            if (other.isTargetVisible()) return true;
        }
        return false;
    }

    // =========================================================================== the pecking order

    /** Its rank in the pecking order, 0-100 (decided at birth, changed by the squabbles at kills). */
    public int getRank() {
        if (this.rank < 0) this.rank = 20 + this.random.nextInt(61);
        return this.rank;
    }

    private void setRank(int rank) {
        this.rank = Mth.clamp(rank, 0, 100);
    }

    /** Its place in the pack near by: 1 = the top (Jade). */
    public int rankInPack() {
        int mine = this.getRank();
        int above = 0;
        for (Hyaenodon h : this.packAround(PACK_RANGE, true)) {
            if (h.getRank() > mine || h.getRank() == mine && h.getId() < this.getId()) above++;
        }
        return above + 1;
    }

    /** Is it at a carcass (feeding on it, or right beside it)? */
    private boolean atCarcass(@Nullable Vec3 kill) {
        return kill != null && this.position().distanceToSqr(kill) < 3.5D * 3.5D;
    }

    /**
     * At a kill: a higher-ranked one feeding snaps at a lower-ranked one crowding in on the same carcass - the subordinate
     * cringes back and waits; two of nearly the same rank squabble (snarls, a nip) and the winner moves up. Pups feed
     * unmolested.
     */
    private void tickPeckingOrder(List<Hyaenodon> pack) {
        if (!IndominusConfig.hyaenoPeckingOrder() || this.squabbleCooldown > 0 || this.isBaby()) return;
        Vec3 kill = this.getKillSpot();
        if (!this.atCarcass(kill) && this.getBehaviourState() != IndominusState.FEED) return;
        if (kill == null) return;
        for (Hyaenodon other : pack) {
            if (other.isBaby() || other.squabbleCooldown > 0 || other.getBehaviourState() == IndominusState.SUBMIT) continue;
            Vec3 theirs = other.getKillSpot();
            if (theirs == null || theirs.distanceToSqr(kill) > 3.0D * 3.0D || !other.atCarcass(theirs)) continue;
            int diff = this.getRank() - other.getRank();
            if (diff >= RANK_GAP) {
                // the dominant snaps; the subordinate backs off and waits its turn
                this.turnBodyToward(other.getX(), other.getZ(), 60.0F);
                if (!this.isActionLocked()) this.playAction(IndominusAction.SNARL);
                other.beginSubmit(this, 60 + this.random.nextInt(50), false);
                other.squabbleCooldown = 160;
                this.squabbleCooldown = 80;
                ModLog.info("{} (rank {}) snaps {} (rank {}) off the carcass - it waits its turn", ModLog.who(this), this.getRank(),
                        ModLog.who(other), other.getRank());
                return;
            }
            if (Math.abs(diff) < RANK_GAP) {
                // nearly equals: a squabble - snarls and a nip, the winner moves up the order
                boolean iWin = this.random.nextFloat() < 0.5F + diff * 0.04F + (this.getHealth() / this.getMaxHealth() - other.getHealth() / other.getMaxHealth()) * 0.3F;
                Hyaenodon win = iWin ? this : other;
                Hyaenodon lose = iWin ? other : this;
                if (!this.isActionLocked()) this.playAction(IndominusAction.SNARL);
                if (!other.isActionLocked()) other.playAction(IndominusAction.SNARL);
                if (lose.getHealth() > lose.getMaxHealth() * 0.5F) lose.hurt(this.damageSources().mobAttack(win), 1.0F);
                lose.beginSubmit(win, 80 + this.random.nextInt(40), false);
                win.setRank(win.getRank() + 3);
                lose.setRank(lose.getRank() - 3);
                this.squabbleCooldown = 200;
                other.squabbleCooldown = 200;
                this.playSound(ModSounds.HYAENO_YIP.get(), 1.4F, this.getVoicePitch());
                ModLog.info("{} and {} SQUABBLE over the carcass - {} wins (rank {} / {})", ModLog.who(this), ModLog.who(other),
                        ModLog.who(win), win.getRank(), lose.getRank());
                return;
            }
        }
    }

    /**
     * Every two seconds: share a kill (the hungry pack is called to it, pups too), the pecking order at the carcass, and
     * the dusk whoop chorus.
     */
    private void tickPack() {
        if (this.callCooldown > 0) this.callCooldown--;
        if (this.yipCooldown > 0) this.yipCooldown--;
        if (this.squabbleCooldown > 0) this.squabbleCooldown--;
        if (this.answerWhoopIn > 0 && --this.answerWhoopIn == 0 && !this.isActionLocked() && !this.isSleeping()) {
            this.playAction(IndominusAction.ROAR);
        }
        if ((this.tickCount + this.getId()) % 20 == 0) {
            this.packNear = 1 + this.packAround(24.0D, true).size();
        }
        if (++this.packTick < 40) return;
        this.packTick = 0;
        List<Hyaenodon> pack = this.packAround(PACK_RANGE, false);
        if (pack.isEmpty()) return;
        // sharing the kill: the hungry pack comes to feed (the whoop of a kill carries)
        Vec3 kill = this.getKillSpot();
        if (kill != null && IndominusConfig.hyaenoPackHunting()) {
            int called = 0;
            for (Hyaenodon h : pack) {
                if (h.getKillSpot() != null || h.getTarget() != null || h.isFleeing()) continue;
                if (h.wantsFood() || h.needsHealing() || h.isBaby()) {
                    h.scavengeAt(kill);
                    called++;
                }
            }
            if (called > 0 && this.yipCooldown <= 0) {
                this.yipCooldown = 200;
                this.playSound(ModSounds.HYAENO_YIP.get(), 1.8F, this.getVoicePitch());
                ModLog.debug("{} calls {} packmates to its kill", ModLog.who(this), called);
            }
        }
        this.tickPeckingOrder(pack);
        // the dusk chorus: one whoops as night falls, the others answer
        long day = this.level().getDayTime() / 24000L;
        long t = this.level().getDayTime() % 24000L;
        if (IndominusConfig.hyaenoWhoops() && t > 12300L && t < 13200L && this.lastDuskWhoop != day && !this.isSleeping()
                && this.getTarget() == null && !this.isBaby() && this.random.nextInt(4) == 0) {
            this.lastDuskWhoop = day;
            if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);
            ModLog.info("{} WHOOPS at dusk - its pack answers", ModLog.who(this));
            for (Hyaenodon h : pack) {
                if (h.isBaby() || h.lastDuskWhoop == day) continue;
                h.lastDuskWhoop = day;
                h.answerWhoopIn = 20 + this.random.nextInt(60);
            }
        }
    }

    // =========================================================================== scavenging and mobbing

    /** Mobbing a predator off its kill (Jade: "mobbing X off its kill"). */
    @Nullable
    public IndominusRex getMobbing() {
        return this.mobbing;
    }

    /**
     * Every five seconds, hungry and free: it smells the kills around (48 blocks). An unguarded kill (its owner gone more
     * than 16 blocks off) it just goes and eats; a guarded one the pack takes by mobbing - if the pack outweighs the owner
     * and it is no giant.
     */
    private void tickScent() {
        if (this.mobCooldown > 0) this.mobCooldown--;
        if (++this.scentTick < 100) return;
        this.scentTick = 0;
        if (!IndominusConfig.hyaenoScavenging() || this.isBaby() || this.getTarget() != null || this.mobbing != null || this.isRetreating()
                || this.isSleeping() || this.isFleeing() || !this.canHunt() || this.getKillSpot() != null
                || !(this.wantsFood() || this.needsHealing())) {
            return;
        }
        IndominusRex owner = this.level().getEntitiesOfClass(IndominusRex.class, this.getBoundingBox().inflate(SCENT_RANGE, 16.0D, SCENT_RANGE),
                        o -> o != this && o.isAlive() && !(o instanceof Hyaenodon) && !o.isHerbivore() && o.getKillSpot() != null)
                .stream().min(Comparator.comparingDouble(o -> o.getKillSpot().distanceToSqr(this.position()))).orElse(null);
        if (owner == null) return;
        Vec3 kill = owner.getKillSpot();
        if (owner.position().distanceToSqr(kill) > 16.0D * 16.0D) {
            ModLog.info("{} smells the unguarded kill of {} and comes to eat it", ModLog.who(this), ModLog.who(owner));
            this.scavengeAt(kill);
            return;
        }
        if (!IndominusConfig.hyaenoMobbing() || this.mobCooldown > 0 || owner.isBaby() && owner.isAlly(this)) return;
        float ownerSize = owner.getBbWidth() * owner.getBbHeight();
        float mine = this.getBbWidth() * this.getBbHeight();
        if (ownerSize > mine * MAX_MOB_SIZE) return;                          // a giant: not worth dying for
        List<Hyaenodon> pack = this.packAround(PACK_RANGE, true);
        float packWeight = mine;
        for (Hyaenodon h : pack) {
            if (h.getHealth() > h.getMaxHealth() * 0.5F && h.mobbing == null && h.getTarget() == null) packWeight += h.getBbWidth() * h.getBbHeight();
        }
        if (pack.isEmpty() || packWeight < ownerSize * 1.1F) return;          // it needs the numbers
        ModLog.info("{} leads its pack ({}) to MOB {} off its kill", ModLog.who(this), pack.size() + 1, ModLog.who(owner));
        this.beginMob(owner);
        this.setTarget(owner);                                               // (the pack is called: callPack)
        if (!this.isActionLocked()) this.playAction(IndominusAction.HISS);
    }

    /**
     * A bigger hunter turning on it: a lone one (or a hurt one) runs - but a mobbing pack holds its ground round the
     * owner of the kill (they dart in and out; only a badly hurt one breaks off).
     */
    @Override
    public void fleeFrom(LivingEntity predator, int ticks) {
        if (predator == this.mobbing && this.getHealth() > this.getMaxHealth() * 0.5F && this.packNear >= 2) return;
        if (predator == this.mobbing) this.endMob(false);
        super.fleeFrom(predator, ticks);
    }

    private void beginMob(IndominusRex owner) {
        this.mobbing = owner;
        this.mobStartHealth = owner.getHealth();
        this.mobTicks = 0;
    }

    /** Each tick while mobbing: yips; the owner gives up its kill once it has had enough. */
    private void tickMob() {
        IndominusRex owner = this.mobbing;
        if (owner == null) return;
        if (!owner.isAlive() || owner.getKillSpot() == null || ++this.mobTicks > 900 || this.getTarget() != owner
                && this.getTarget() != null) {
            this.endMob(false);
            return;
        }
        if (this.getTarget() == null) this.setTarget(owner);
        if (this.yipCooldown <= 0 && this.random.nextInt(30) == 0) {
            this.yipCooldown = 60;
            this.playSound(ModSounds.HYAENO_YIP.get(), 1.8F, this.getVoicePitch());      // the excited giggling of the mob
        }
        float lost = (this.mobStartHealth - owner.getHealth()) / owner.getMaxHealth();
        if (lost >= MOB_GIVE_UP || owner.getHealth() < owner.getMaxHealth() * 0.5F) {
            Vec3 kill = owner.getKillSpot();
            ModLog.info("{} has had enough - it ABANDONS its kill to the Hyaenodon pack", ModLog.who(owner));
            owner.abandonKill();
            owner.setTarget(null);
            owner.beginSubmit(this, 160, true);
            for (Hyaenodon h : this.level().getEntitiesOfClass(Hyaenodon.class, this.getBoundingBox().inflate(PACK_RANGE),
                    h -> h.isAlive() && (h.mobbing == owner || h.getTarget() == owner))) {
                owner.ignoreTarget(h, 1200);
                h.endMob(true);
                h.setTarget(null);
                h.ignoreTarget(owner, 1200);
                if (kill != null) h.scavengeAt(kill);
            }
            if (!this.isActionLocked()) this.playAction(IndominusAction.ROAR);    // the victory whoop
        }
    }

    private void endMob(boolean won) {
        if (this.mobbing == null) return;
        if (!won) ModLog.debug("{} breaks off mobbing {}", ModLog.who(this), ModLog.who(this.mobbing));
        this.mobbing = null;
        this.mobTicks = 0;
        this.mobCooldown = won ? 600 : 1200;
    }

    // =========================================================================== ticking

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.lungeCooldown > 0) this.lungeCooldown--;
        this.tickPack();
        this.tickScent();
        this.tickMob();
    }

    // =========================================================================== config

    @Override
    protected boolean attackPlayersConfig() {
        return IndominusConfig.hyaenoAttackPlayers();
    }

    @Override
    protected boolean attackVillagersConfig() {
        return IndominusConfig.hyaenoAttackVillagers();
    }

    @Override
    protected boolean naturalBreeding() {
        return IndominusConfig.hyaenoNaturalBreeding();
    }

    @Override
    protected double maxHealthConfig() {
        return IndominusConfig.hyaenoMaxHealth();
    }

    @Override
    protected double attackDamageConfig() {
        return IndominusConfig.hyaenoAttackDamage();
    }

    @Override
    protected double armorConfig() {
        return IndominusConfig.hyaenoArmor();
    }

    // =========================================================================== breeding: a male and a female

    @Override
    protected boolean breedsWithinClan() {
        return false;
    }

    @Override
    protected boolean canPairWith(IndominusRex other) {
        return other instanceof Hyaenodon && this.oppositeSex(other);
    }

    @Override
    public boolean canMate(Animal other) {
        return super.canMate(other) && other instanceof Hyaenodon;
    }

    /** No egg: the embryo pod (the lab's artificial womb, as for the Smilodon) a breeding pair leaves at its den. */
    @Override
    protected BlockState eggFor(Animal mate, RandomSource random) {
        int coat = mate instanceof Hyaenodon other && random.nextBoolean() ? other.getVariantId() : this.getVariantId();
        return ModBlocks.HYAENODON_EGG.get().defaultBlockState().setValue(com.prehistoricreborn.block.IndominusEggBlock.VARIANT, coat);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        Hyaenodon pup = ModEntities.HYAENODON.get().create(level);
        if (pup != null) {
            pup.markVariantDecided();
            pup.setVariantId(otherParent instanceof Hyaenodon h && this.random.nextBoolean() ? h.getVariantId() : this.getVariantId());
            pup.setClan(this.getClan());
            // a pup inherits something of its parents' standing
            int parents = otherParent instanceof Hyaenodon h ? (this.getRank() + h.getRank()) / 2 : this.getRank();
            pup.setRank(parents + this.random.nextInt(21) - 10);
        }
        return pup;
    }

    // =========================================================================== spawning & saving

    /** Only ever grown in the lab (no natural spawns): the spawn egg and commands still work. */
    public static boolean checkHyaenodonSpawnRules(EntityType<Hyaenodon> type, ServerLevelAccessor level, MobSpawnType spawnType,
                                                   BlockPos pos, RandomSource random) {
        return IndominusRex.checkIndominusSpawnRules(type, level, spawnType, pos, random);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("HyaenoRank", this.getRank());
        tag.putLong("HyaenoDuskWhoop", this.lastDuskWhoop);
        tag.putInt("HyaenoMobCooldown", this.mobCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("HyaenoRank")) this.setRank(tag.getInt("HyaenoRank"));
        if (tag.contains("HyaenoDuskWhoop")) this.lastDuskWhoop = tag.getLong("HyaenoDuskWhoop");
        this.mobCooldown = tag.getInt("HyaenoMobCooldown");
    }

    // =========================================================================== sounds (the Hyaenodon recordings)

    @Override
    @Nullable
    protected SoundEvent soundFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> ModSounds.HYAENO_CALL.get();
            case BITE, CLAW_SWIPE, POUNCE, SHAKE, TAIL_WHIP -> ModSounds.HYAENO_ATTACK.get();
            case HEADBUTT, HISS, SNARL, STARTLE -> ModSounds.HYAENO_THREAT.get();
            case STOMP, STAGGER -> ModSounds.HYAENO_STEP.get();
            case CHIRP, NUZZLE, EGG_NUDGE -> ModSounds.HYAENO_YIP.get();
            case RUMBLE, YAWN -> ModSounds.HYAENO_BREATH.get();
            default -> super.soundFor(action);
        };
    }

    @Override
    protected float volumeFor(IndominusAction action) {
        return switch (action) {
            case ROAR -> 2.6F;
            case HEADBUTT, HISS, SNARL -> 1.4F;
            default -> super.volumeFor(action) * 0.6F;
        };
    }

    /** Its everyday idle sound is mostly its breathing (VoiceGate): the full call only now and then. */
    @Override
    @Nullable
    protected SoundEvent softAmbientSound() {
        return ModSounds.HYAENO_BREATH.get();
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        if (this.isBaby()) return this.getTarget() == null ? ModSounds.HYAENO_PUP.get() : null;
        if (this.mobbing != null) return ModSounds.HYAENO_YIP.get();
        IndominusState s = this.getBehaviourState();
        if (s == IndominusState.REST || s == IndominusState.SLEEP || s == IndominusState.NEST) {
            return this.random.nextInt(3) == 0 ? ModSounds.HYAENO_BREATH.get() : null;
        }
        SoundEvent base = super.getAmbientSound();                 // null while listening, stalking or hunting
        return base == null ? null : ModSounds.HYAENO_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.HYAENO_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.HYAENO_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return this.isBaby() ? 0.6F : 1.3F;
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.08F + (this.isBaby() ? 1.4F : 1.0F);
    }

    @Override
    protected SoundEvent footstepSound() {
        return ModSounds.HYAENO_STEP.get();
    }

    @Override
    protected SoundEvent footstepSound(float strength) {
        return strength > 0.85F ? ModSounds.HYAENO_STEP_RUN.get() : ModSounds.HYAENO_STEP.get();
    }

    @Override
    protected float footstepPitch(float strength) {
        float speed = Mth.clamp((strength - 0.4F) / 0.6F, 0.0F, 1.2F);
        return 1.0F + 0.25F * speed + (this.random.nextFloat() - 0.5F) * 0.1F;
    }

    /** Padded, flat-footed paws: quiet on its feet. */
    @Override
    protected float footstepVolume() {
        return 0.16F;
    }
}
