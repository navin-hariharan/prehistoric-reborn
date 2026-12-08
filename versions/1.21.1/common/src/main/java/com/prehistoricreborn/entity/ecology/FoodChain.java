package com.prehistoricreborn.entity.ecology;

import com.prehistoricreborn.IndominusConfig;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.ecology.FoodChainRules.PreyTier;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.marine.MarineAnimal;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * The food chain: who eats whom, who fights whom and who runs from whom, for every creature in the game - this mod's
 * animals, every vanilla mob and (by their size) other mods' mobs. Data-driven: the entity type tags in
 * {@code data/prehistoricreborn/tags/entity_type/} say what each mob IS (a datapack or another mod adds its own mobs to
 * them); the size rules ({@link FoodChainRules}) say which predator takes it. A mob in none of the tags falls back on its
 * class and size (an {@code Animal} is prey by its size; an {@code Enemy} that isn't neutral is a foe, a heavy one a big
 * foe).
 * <table>
 *   <tr><th>tag</th><th>meaning</th></tr>
 *   <tr><td>small_prey / medium_prey / large_prey</td><td>food, by size class (see {@link FoodChainRules#preyFits})</td></tr>
 *   <tr><td>fish_prey</td><td>food for the fishers, in or at the water</td></tr>
 *   <tr><td>marine_prey</td><td>food for the big marine reptiles only (dolphins, turtles, squid)</td></tr>
 *   <tr><td>inedible</td><td>killed, never eaten (the undead, slimes, golems, constructs, pufferfish)</td></tr>
 *   <tr><td>hostile_foes</td><td>monsters: predators fight them when they come close or go for them</td></tr>
 *   <tr><td>apex_foes</td><td>big foes (iron golem, ravager, hoglin, zoglin): only the big predators take them on</td></tr>
 *   <tr><td>neutral_mobs</td><td>only fought when they attack first (endermen, piglins, bees, llamas...)</td></tr>
 *   <tr><td>avoid</td><td>everyone keeps away (creepers: they run from a fizzing one)</td></tr>
 *   <tr><td>dangerous</td><td>wild animals never pick a fight and run (the warden, the wither, the dragon, bosses)</td></tr>
 *   <tr><td>never_target</td><td>ignored by every natural animal (allays, snow golems, shulkers, the giant)</td></tr>
 *   <tr><td>dino_hunters</td><td>vanilla hunters that go for the smallest dinosaurs and hatchlings (wolf, fox, cats, polar bear)</td></tr>
 *   <tr><td>flier_snatchable / flier_unsnatchable</td><td>what the fliers may carry off (always only smaller than themselves)</td></tr>
 * </table>
 * The lab hybrids (Indominus, Indoraptor, Scorpios, Distortus, V-Rex, Mutadon: {@link IndominusRex#killsOnSight()})
 * keep their rule: they attack everything they see.
 * <p>
 * Hooks: IndominusRex#canAttack ({@link #mayTarget}), #provokedBy ({@link #menaces}), #isPrey ({@link #preyFits}),
 * and DangerAvoidGoal (added to every dinosaur on joining); HearingRules#isFoodAnimal ({@link #isEdible}); HerbivoreDinosaur#isPredator
 * ({@link #herbivoreThreat}); PetDefendOwnerGoal; FlightSnatch (the carry rule); and {@link VanillaMobReactions} for the
 * vanilla side. The marine animals can use {@link #isEdible}, {@link #isMarinePrey}, {@link #isHostileFoe}.
 */
public final class FoodChain {
    private FoodChain() {}

    public static final TagKey<EntityType<?>> SMALL_PREY = tag("small_prey");
    public static final TagKey<EntityType<?>> MEDIUM_PREY = tag("medium_prey");
    public static final TagKey<EntityType<?>> LARGE_PREY = tag("large_prey");
    public static final TagKey<EntityType<?>> FISH_PREY = tag("fish_prey");
    public static final TagKey<EntityType<?>> MARINE_PREY = tag("marine_prey");
    public static final TagKey<EntityType<?>> INEDIBLE = tag("inedible");
    public static final TagKey<EntityType<?>> HOSTILE_FOES = tag("hostile_foes");
    public static final TagKey<EntityType<?>> APEX_FOES = tag("apex_foes");
    public static final TagKey<EntityType<?>> NEUTRAL_MOBS = tag("neutral_mobs");
    public static final TagKey<EntityType<?>> AVOID = tag("avoid");
    public static final TagKey<EntityType<?>> DANGEROUS = tag("dangerous");
    public static final TagKey<EntityType<?>> NEVER_TARGET = tag("never_target");
    public static final TagKey<EntityType<?>> DINO_HUNTERS = tag("dino_hunters");
    public static final TagKey<EntityType<?>> FLIER_SNATCHABLE = tag("flier_snatchable");
    public static final TagKey<EntityType<?>> FLIER_UNSNATCHABLE = tag("flier_unsnatchable");

    private static TagKey<EntityType<?>> tag(String name) {
        return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, name));
    }

    // =========================================================================== config

    public static boolean enabled() {
        return IndominusConfig.foodChainEnabled();
    }

    public static boolean huntVanillaAnimals() {
        return enabled() && IndominusConfig.huntVanillaAnimals();
    }

    public static boolean fightHostileMobs() {
        return enabled() && IndominusConfig.fightHostileMobs();
    }

    public static boolean vanillaMobsReact() {
        return enabled() && IndominusConfig.vanillaMobsReact();
    }

    public static boolean villagersArePrey() {
        return !enabled() || IndominusConfig.villagersArePrey();
    }

    public static boolean fliersSnatchMonsters() {
        return enabled() && IndominusConfig.fliersSnatchMonsters();
    }

    // =========================================================================== what a mob is

    private static boolean is(@Nullable Entity e, TagKey<EntityType<?>> tag) {
        return e != null && e.getType().is(tag);
    }

    private static boolean ours(Entity e) {
        return PrehistoricReborn.MODID.equals(EntityType.getKey(e.getType()).getNamespace());
    }

    private static boolean vanilla(Entity e) {
        return "minecraft".equals(EntityType.getKey(e.getType()).getNamespace());
    }

    /** In any of the classification tags (else it falls back on its class and size). */
    private static boolean tagged(Entity e) {
        return is(e, SMALL_PREY) || is(e, MEDIUM_PREY) || is(e, LARGE_PREY) || is(e, FISH_PREY) || is(e, MARINE_PREY)
                || is(e, INEDIBLE) || is(e, HOSTILE_FOES) || is(e, APEX_FOES) || is(e, NEUTRAL_MOBS) || is(e, AVOID)
                || is(e, DANGEROUS) || is(e, NEVER_TARGET);
    }

    /** Untagged modded monster heavier than this: a big foe, not a plain one. */
    private static final float BIG_FOE_WEIGHT = 3.0F;

    public static boolean isHostileFoe(@Nullable Entity e) {
        if (e == null || e instanceof IndominusRex || e instanceof Player) return false;
        if (is(e, HOSTILE_FOES)) return true;
        return !tagged(e) && e instanceof Enemy && !(e instanceof NeutralMob)
                && FoodChainRules.weight(e.getBbWidth(), e.getBbHeight()) < BIG_FOE_WEIGHT;
    }

    public static boolean isApexFoe(@Nullable Entity e) {
        if (e == null || e instanceof IndominusRex || e instanceof Player) return false;
        if (is(e, APEX_FOES)) return true;
        return !tagged(e) && e instanceof Enemy && !(e instanceof NeutralMob)
                && FoodChainRules.weight(e.getBbWidth(), e.getBbHeight()) >= BIG_FOE_WEIGHT;
    }

    public static boolean isNeutral(@Nullable Entity e) {
        return is(e, NEUTRAL_MOBS) || e != null && !tagged(e) && e instanceof NeutralMob;
    }

    /** Creepers (and whatever a datapack adds): kept away from. */
    public static boolean isAvoided(@Nullable Entity e) {
        return is(e, AVOID) || e instanceof Creeper && !tagged(e);
    }

    public static boolean isDangerous(@Nullable Entity e) {
        return is(e, DANGEROUS);
    }

    public static boolean isNeverTarget(@Nullable Entity e) {
        return is(e, NEVER_TARGET);
    }

    public static boolean isDinoHunter(@Nullable Entity e) {
        return is(e, DINO_HUNTERS);
    }

    /**
     * Food (HearingRules#isFoodAnimal delegates here): this mod's animals, and every prey-tagged vanilla mob - or, for
     * other mods' mobs in none of the tags, any non-flying {@code Animal} (by its size). Never the undead, slimes,
     * golems and the rest of the {@code inedible} tag, never anything that flies.
     */
    public static boolean isEdible(@Nullable Entity e) {
        if (e == null) return false;
        if (!enabled()) return legacyFood(e);
        if (e instanceof FlyingAnimal) return false;                       // bees, parrots, bats: nothing it could catch
        if (ours(e)) return true;
        if (e instanceof Player || e instanceof AbstractVillager || is(e, INEDIBLE)) return false;
        if (vanilla(e) && !huntVanillaAnimals()) return false;
        if (is(e, SMALL_PREY) || is(e, MEDIUM_PREY) || is(e, LARGE_PREY) || is(e, FISH_PREY) || is(e, MARINE_PREY)) return true;
        return !tagged(e) && e instanceof Animal;                         // another mod's animal: by its size
    }

    /** The rule before the food chain: vanilla animals and this mod's animals. */
    private static boolean legacyFood(Entity e) {
        if (e instanceof FlyingAnimal) return false;
        return e instanceof Animal && vanilla(e) || ours(e);
    }

    /** Its size class as prey (tags first, then its size). */
    public static PreyTier preyTier(LivingEntity e) {
        if (is(e, SMALL_PREY)) return PreyTier.SMALL;
        if (is(e, MEDIUM_PREY)) return PreyTier.MEDIUM;
        if (is(e, LARGE_PREY)) return PreyTier.LARGE;
        if (is(e, FISH_PREY) || is(e, MARINE_PREY)) return PreyTier.FISH;
        if (e.isBaby()) return PreyTier.SMALL;
        return tagged(e) || vanilla(e) ? PreyTier.NONE : FoodChainRules.tierBySize(e.getBbWidth(), e.getBbHeight());
    }

    /**
     * IndominusRex#isPrey's size test for a non-dinosaur: is it the right size for this hunter? A young vanilla animal
     * counts as small prey whatever its kind (a calf, a foal, a piglet).
     */
    public static boolean preyFits(IndominusRex predator, LivingEntity prey) {
        if (!enabled()) {
            return prey.getBbWidth() < 2.5F && prey.getBbWidth() * prey.getBbHeight() < predator.getBbWidth() * predator.getBbHeight() * 0.6F;
        }
        PreyTier tier = prey.isBaby() ? PreyTier.SMALL : preyTier(prey);
        return FoodChainRules.preyFits(tier, predator.getBbWidth(), predator.getBbHeight(), prey.getBbWidth(), prey.getBbHeight());
    }

    // =========================================================================== ownership

    @Nullable
    public static UUID ownerOf(@Nullable Entity e) {
        return e instanceof OwnableEntity o ? o.getOwnerUUID() : null;
    }

    public static boolean isOwned(@Nullable Entity e) {
        return ownerOf(e) != null;
    }

    // =========================================================================== the dinosaur side

    /**
     * IndominusRex#canAttack: things it never goes for. A tamed / imprinted animal never attacks its owner's pets and
     * tamed animals, nor villagers. The lab hybrids keep attacking everything else; every other animal leaves creepers,
     * the warden / wither / dragon / bosses and the never_target mobs alone, and villagers if {@code villagersArePrey} is off.
     */
    public static boolean mayTarget(IndominusRex rex, LivingEntity t) {
        UUID owner = ownerOf(rex);
        // loyalty, food chain or not: never the owner (a cornered pet hit by them), never the owner's other pets
        if (owner != null && (owner.equals(t.getUUID()) || owner.equals(ownerOf(t)))) return false;
        if (!enabled()) return true;
        if (owner != null && t instanceof AbstractVillager) return false;
        if (rex instanceof HerbivoreDinosaur h && h.hasFriend()) {
            Player friend = h.getFriend();
            if (friend != null && friend.getUUID().equals(ownerOf(t))) return false;   // its friend's pets
        }
        if (t instanceof IndominusRex || t instanceof Player) return true;
        if (rex.killsOnSight() && owner == null) return true;              // a lab hybrid: everything
        if (isAvoided(t) || isDangerous(t) || isNeverTarget(t)) return false;
        return !(t instanceof AbstractVillager) || villagersArePrey();
    }

    /**
     * IndominusRex#provokedBy: a monster near it, or one going for it, its family or its owner, is a fight - if it is
     * the right size for it (a raptor takes on a zombie, a Compsognathus only a silverfish; only the big predators take
     * on an iron golem or a ravager). Plant-eaters have their own watch (HerbivoreDinosaur), hatchlings run.
     */
    public static boolean menaces(IndominusRex rex, LivingEntity e) {
        if (!fightHostileMobs() || e instanceof IndominusRex || e instanceof Player || e instanceof AbstractVillager) return false;
        if (rex.isHerbivore() || rex.isBaby() || !(e instanceof Mob m) || !e.isAlive()) return false;
        // anything going for one of its hatchlings (a wolf, a fox...): the parents defend it, whatever its kind
        if (m.getTarget() instanceof IndominusRex young && young.isBaby() && young != rex && rex.isSameSpecies(young)
                && !isDangerous(e) && !isAvoided(e) && rex.distanceToSqr(young) < 24.0D * 24.0D) {
            return true;
        }
        boolean apex = isApexFoe(e);
        if (!apex && !isHostileFoe(e)) return false;
        if (isAvoided(e) || isDangerous(e) || isNeverTarget(e)) return false;
        LivingEntity t = m.getTarget();
        UUID owner = ownerOf(rex);
        boolean comingForIt = t == rex
                || t instanceof IndominusRex kin && kin != rex && (rex.isAlly(kin) || rex.isSameSpecies(kin) && kin.isBaby())
                || owner != null && t instanceof Player p && owner.equals(p.getUUID());
        double near = 6.0D + rex.getBbWidth() * 2.0D;
        boolean close = rex.distanceToSqr(e) < near * near;
        return FoodChainRules.takesOnFoe(apex, comingForIt, close, rex.getBbWidth(), rex.getBbHeight(), e.getBbWidth(), e.getBbHeight());
    }

    /**
     * HerbivoreDinosaur#isPredator, for a creature that isn't hunting its herd: a monster right next to it (8 blocks).
     * Creepers, the warden and the like are not fought - DangerAvoidGoal takes it away from them; neutral mobs
     * only when they attack.
     */
    public static boolean herbivoreThreat(HerbivoreDinosaur h, LivingEntity e) {
        boolean near = h.distanceToSqr(e) < 8.0D * 8.0D;
        if (!enabled()) return e instanceof Enemy && near;
        if (e instanceof IndominusRex || e instanceof Player || isAvoided(e) || isDangerous(e) || isNeverTarget(e)) return false;
        if (isNeutral(e)) return e instanceof Mob m && m.getTarget() == h && near;
        return (isHostileFoe(e) || isApexFoe(e) || e instanceof Enemy) && near;
    }

    /**
     * Whether this animal keeps away from creepers and the dangerous mobs at all (DangerAvoidGoal): not the lab hybrids
     * (they go for them), not the swimmers or anything in the air, riding or asleep.
     */
    public static boolean avoidsDangers(IndominusRex rex) {
        if (!enabled() || !rex.isAlive() || rex.killsOnSight() && !isOwned(rex) || rex instanceof MarineAnimal) return false;
        return !rex.isFlying() && !rex.isPassenger() && !rex.isVehicle() && !rex.isSleeping();
    }

    /** How far it keeps from this danger (0: not a danger): a fizzing creeper 7, one beside it 3.5, the warden ~18. */
    public static double dangerRadius(IndominusRex rex, LivingEntity e) {
        double r;
        if (isDangerous(e)) {
            r = 12.0D + 2.0D * Math.max(e.getBbWidth(), e.getBbHeight());     // a warden ~18, the wither ~19
        } else if (e instanceof Creeper c) {
            r = c.getSwellDir() > 0 || c.isIgnited() ? 7.0D : 3.5D;         // fizzing: everyone scatters
        } else if (isAvoided(e)) {
            r = 4.0D;
        } else {
            return 0.0D;
        }
        return r + rex.getBbWidth() * 0.5D;
    }

    /** The nearest creeper / dangerous mob inside its keep-away radius, or null. */
    @Nullable
    public static LivingEntity nearestDanger(IndominusRex rex) {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : rex.level().getEntitiesOfClass(LivingEntity.class, rex.getBoundingBox().inflate(24.0D, 10.0D, 24.0D),
                c -> c != rex && c.isAlive() && (isAvoided(c) || isDangerous(c)))) {
            double d = rex.distanceToSqr(e);
            double r = dangerRadius(rex, e);
            if (d < r * r && d < bestD) {
                bestD = d;
                best = e;
            }
        }
        return best;
    }

    /** A pet defending its owner: never villagers, creepers, bosses, never_target mobs - nor anything far too big for it. */
    public static boolean petMayDefendAgainst(SmallPetDinosaur pet, LivingEntity t) {
        if (!enabled()) return true;
        if (t instanceof AbstractVillager || isAvoided(t) || isDangerous(t) || isNeverTarget(t)) return false;
        if (t instanceof Player || t instanceof IndominusRex) return true;
        if (isHostileFoe(t) || isApexFoe(t)) {
            return FoodChainRules.takesOnFoe(isApexFoe(t), true, true, pet.getBbWidth(), pet.getBbHeight(), t.getBbWidth(), t.getBbHeight());
        }
        return true;
    }

    // =========================================================================== the vanilla side (VanillaMobReactions)

    /**
     * Would this mob run from this dinosaur? A wild adult meat-eater (awake) that is hunting it, a lab hybrid, or one big
     * enough to eat it; fish only from a hunter in the water; villagers from any wild hunter of about their size or more.
     */
    public static boolean scares(IndominusRex rex, LivingEntity mob) {
        if (!vanillaMobsReact() || !rex.isAlive() || rex.isHerbivore() || rex.isBaby() || isOwned(rex) || rex.isSleeping()) return false;
        // a hunter creeping up unseen scares nothing: its quarry keeps grazing until it has seen it (stealth memory) - but
        // not right under its nose, and not once it charges: then it bolts
        if (rex.isStalking() && !rex.quarryAware(mob) && !rex.isCharging()
                && rex.distanceToSqr(mob) > STARTLE_RANGE * STARTLE_RANGE) {
            return false;
        }
        if (rex.getTarget() == mob) return true;
        if (mob instanceof AbstractVillager) {
            return rex.killsOnSight() || villagersArePrey()
                    && FoodChainRules.area(rex.getBbWidth(), rex.getBbHeight()) >= 0.6F * FoodChainRules.area(mob.getBbWidth(), mob.getBbHeight());
        }
        if (mob instanceof WaterAnimal) {
            return rex.isInWater() && (rex.killsOnSight() || FoodChainRules.preyFits(PreyTier.FISH, rex.getBbWidth(), rex.getBbHeight(),
                    mob.getBbWidth(), mob.getBbHeight()));
        }
        if (rex.killsOnSight()) return true;
        return isEdible(mob) && preyFits(rex, mob);
    }

    /** How close a stalking hunter gets before its quarry notices it anyway (blocks). */
    public static final double STARTLE_RANGE = 5.0D;
    /** How close a big meat-eater that would not eat it gets before an animal moves out of its way (blocks). */
    public static final double WARY_RANGE = 7.0D;

    /**
     * Does this animal keep out of this dinosaur's way? Every one that {@link #scares} it; and, within {@link #WARY_RANGE},
     * any wild adult meat-eater (awake) bigger than itself - a horse or a cow moves off from a Velociraptor too, it just
     * doesn't flee across the plain from it. (Before, an animal the hunter would not eat walked right up to it.)
     */
    public static boolean frightens(IndominusRex rex, LivingEntity mob) {
        if (scares(rex, mob)) return true;
        if (!vanillaMobsReact() || !rex.isAlive() || rex.isHerbivore() || rex.isBaby() || isOwned(rex) || rex.isSleeping()) return false;
        if (rex.isStalking() && !rex.quarryAware(mob) && !rex.isCharging()) return false;
        if (mob instanceof AbstractVillager || mob instanceof WaterAnimal) return false;
        return rex.distanceToSqr(mob) <= WARY_RANGE * WARY_RANGE
                && FoodChainRules.area(rex.getBbWidth(), rex.getBbHeight()) >= FoodChainRules.area(mob.getBbWidth(), mob.getBbHeight());
    }

    /** A vanilla hunter (wolf, fox, cat, polar bear) going for this dinosaur: a wild one under half its size. */
    public static boolean huntedBy(LivingEntity hunter, LivingEntity dino) {
        if (!vanillaMobsReact() || !(dino instanceof IndominusRex r) || !r.isAlive() || isOwned(r) || hunter.isBaby()) return false;
        if (r instanceof HerbivoreDinosaur h && h.hasFriend() || isOwned(hunter)) return false;   // a player's imprinted calf; tamed hunters
        if (r.isInWater() || r.isFlying() || r.isPassenger()) return false;
        return FoodChainRules.hunterTakes(hunter.getBbWidth(), hunter.getBbHeight(), r.getBbWidth(), r.getBbHeight());
    }

    /** An iron golem goes for a wild meat-eater that is attacking a villager. */
    public static boolean threatensVillage(LivingEntity e) {
        return vanillaMobsReact() && e instanceof IndominusRex r && r.isAlive() && !r.isHerbivore() && !r.isBaby() && !isOwned(r)
                && r.getTarget() instanceof AbstractVillager;
    }

    // =========================================================================== the fliers' carry rule

    /** What the fliers may carry by kind (the size rule comes on top): the tag, or any young animal; never the unsnatchable. */
    public static boolean isFlierSnatchable(LivingEntity e) {
        if (is(e, FLIER_UNSNATCHABLE) || isDangerous(e) || isAvoided(e) || isNeverTarget(e)) return false;
        if (is(e, FLIER_SNATCHABLE)) return true;
        if (e instanceof Animal a && a.isBaby()) return true;
        return !tagged(e) && !vanilla(e) && e instanceof Animal;        // another mod's animal: by its size
    }

    /**
     * The carry rule: strictly smaller than the flier itself (under 3/4 of its body volume, from both real scaled
     * hitboxes) and within the lift {@code capacity} it has at its size. For players, animals, monsters and dinosaurs alike.
     */
    public static boolean flierMayCarry(LivingEntity flier, LivingEntity victim, float capacity) {
        return FoodChainRules.flierCanCarry(flier.getBbWidth(), flier.getBbHeight(), capacity, victim.getBbWidth(), victim.getBbHeight());
    }
}
