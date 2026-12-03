package com.prehistoricreborn.entity.ecology;

import com.google.common.collect.ImmutableList;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur;
import com.prehistoricreborn.entity.pet.SmallPetDinosaur;
import com.prehistoricreborn.util.ModLog;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NonTameRandomTargetGoal;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.FlyingAnimal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The vanilla side of the food chain (game bus; every reaction off with {@code vanillaMobsReact}):
 * <ul>
 *   <li><b>Prey runs</b>: goal-driven animals (cows, pigs, sheep, chickens, horses, rabbits, llamas, pandas...), fish and
 *       wandering traders get a {@link FleePredatorGoal}; brain-driven animals (goats, camels, sniffers, armadillos, frogs,
 *       axolotls) are given a walk target away from the hunter (the brain's own MoveToTargetSink walks them there).</li>
 *   <li><b>Villagers panic</b>: a wild meat-eater close by is written into the villager brain's NEAREST_HOSTILE memory
 *       (what its hostiles sensor writes for a zombie) by {@link VillagerFleePredatorBehavior}, a CORE behaviour added
 *       to its brain that runs every tick before the panic trigger and the calm-down, so the villager panics and runs
 *       the vanilla way without flickering, and calms down once it is gone.</li>
 *   <li><b>Hunters</b>: wild wolves, foxes, cats, ocelots and polar bears (the {@code dino_hunters} tag) go for wild
 *       dinosaurs under half their size - a Compsognathus, a Microraptor, a Microceratus, hatchlings (never an owned or
 *       imprinted one); the grown-ups of a hatchling's kind nearby come to its defence. Tamed wolves already defend
 *       their owner against anything (vanilla).</li>
 *   <li><b>Every dinosaur</b> gets a {@link DangerAvoidGoal} (creepers, the warden, bosses).</li>
 *   <li><b>Iron golems</b> go for a wild meat-eater that attacks a villager.</li>
 * </ul>
 */
public final class VanillaMobReactions {
    private VanillaMobReactions() {}

    /** Villager / brain-driven animal -> the hunter it is running from (server thread only). */
    private static final Map<Mob, LivingEntity> THREATS = new WeakHashMap<>();
    /** Mobs already given their goals (an entity object joins a level once, but be safe). */
    private static final Set<Mob> SET_UP = Collections.newSetFromMap(new WeakHashMap<>());
    /** The brain each villager's flee behaviour was added to (refreshBrain makes a new one). */
    private static final Map<Villager, Brain<Villager>> BRAINS = new WeakHashMap<>();

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, false, EntityJoinLevelEvent.class, VanillaMobReactions::onJoin);
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, EntityTickEvent.Post.class, VanillaMobReactions::onTick);
    }

    // =========================================================================== goals for goal-driven mobs

    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !FoodChain.enabled()) return;
        Entity entity = event.getEntity();
        if (entity instanceof IndominusRex rex) {
            // every dinosaur: keep away from fizzing creepers, the warden, bosses - above all its own goals
            if (SET_UP.add(rex) && !has(rex, DangerAvoidGoal.class)) rex.goalSelector.addGoal(DangerAvoidGoal.PRIORITY, new DangerAvoidGoal(rex));
            return;
        }
        if (!(entity instanceof PathfinderMob mob)) return;
        if (!"minecraft".equals(net.minecraft.world.entity.EntityType.getKey(entity.getType()).getNamespace())
                && !FoodChain.isDinoHunter(entity)) {
            return;                                                         // (other mods' mobs: only if they opt in by tag)
        }
        if (!SET_UP.add(mob) || has(mob, FleePredatorGoal.class)) return;  // (already set up)
        boolean brain = usesBrainWalking(mob);
        if (!brain) {
            if (mob instanceof AbstractFish) {
                mob.goalSelector.addGoal(2, new FleePredatorGoal(mob, 8.0F, 1.6D, 1.4D));
            } else if (mob instanceof WanderingTrader) {
                mob.goalSelector.addGoal(1, new FleePredatorGoal(mob, 12.0F, 0.5D, 0.6D));
            } else if (mob instanceof Animal && !(mob instanceof FlyingAnimal) && !FoodChain.isApexFoe(mob)) {
                mob.goalSelector.addGoal(1, new FleePredatorGoal(mob, 12.0F, 1.3D, 1.7D));
            }
        }
        if (FoodChain.isDinoHunter(mob)) {
            if (mob instanceof TamableAnimal tame) {
                mob.targetSelector.addGoal(5, new NonTameRandomTargetGoal<>(tame, IndominusRex.class, false, d -> FoodChain.huntedBy(mob, d)));
            } else {
                mob.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(mob, IndominusRex.class, 10, false, false,
                        d -> FoodChain.huntedBy(mob, d)));
            }
        }
        if (mob instanceof IronGolem golem) {
            golem.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(golem, IndominusRex.class, 5, false, false,
                    FoodChain::threatensVillage));
        }
    }

    private static boolean has(Mob mob, Class<?> kind) {
        for (WrappedGoal g : mob.goalSelector.getAvailableGoals()) {
            if (kind.isInstance(g.getGoal())) return true;
        }
        return false;
    }

    /** A brain-driven mob that walks by WALK_TARGET (villagers, goats, camels...): goals would fight its brain. */
    private static boolean usesBrainWalking(Mob mob) {
        return mob.getBrain().checkMemory(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED);
    }

    // =========================================================================== villagers and brain-driven animals

    /** The predator this villager is running from (VillagerFleePredatorBehavior writes it into its brain), or null. */
    @Nullable
    public static LivingEntity threatOf(Villager villager) {
        LivingEntity t = THREATS.get(villager);
        if (t == null || !t.isAlive() || t.level() != villager.level() || villager.distanceToSqr(t) > 20.0D * 20.0D
                || !FoodChain.vanillaMobsReact()) {
            return null;
        }
        return t;
    }

    /** The villager's brain carries VillagerFleePredatorBehavior (again after refreshBrain replaced the brain). */
    private static void ensureBehavior(Villager v) {
        Brain<Villager> brain = v.getBrain();
        if (BRAINS.get(v) == brain) return;
        BRAINS.put(v, brain);
        brain.addActivity(Activity.CORE, VillagerFleePredatorBehavior.PRIORITY, ImmutableList.of(new VillagerFleePredatorBehavior()));
    }

    private static void onTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof PathfinderMob mob) || mob.level().isClientSide() || !mob.isAlive()) return;
        if (FoodChain.isDinoHunter(mob) && (mob.tickCount + mob.getId()) % 10 == 0) rallyParents(mob);
        boolean villager = mob instanceof Villager;
        if (villager) ensureBehavior((Villager) mob);
        if (!villager && !(mob instanceof Animal)) return;
        if (!villager && (mob.tickCount + mob.getId()) % 10 != 0 && !THREATS.containsKey(mob)) return;   // (cheap path)
        if (!villager && !usesBrainWalking(mob)) return;
        if (!FoodChain.vanillaMobsReact()) {
            THREATS.remove(mob);
            return;
        }
        if ((mob.tickCount + mob.getId()) % 10 == 0) {
            LivingEntity threat = findThreat(mob, villager ? 10.0D : 12.0D);
            if (threat == null) {
                THREATS.remove(mob);
            } else {
                if (!THREATS.containsKey(mob)) ModLog.debug("{} sees {} - runs", ModLog.who(mob), ModLog.who(threat));
                THREATS.put(mob, threat);
            }
        }
        LivingEntity threat = THREATS.get(mob);
        if (threat == null) return;
        if (!threat.isAlive() || threat.level() != mob.level() || mob.distanceToSqr(threat) > 20.0D * 20.0D) {
            THREATS.remove(mob);
            return;
        }
        if (villager) {
            // (its brain does the rest: VillagerFleePredatorBehavior writes NEAREST_HOSTILE every tick, before the panic)
        } else if ((mob.tickCount + mob.getId()) % 10 == 0 && !mob.isVehicle() && !mob.isLeashed()) {
            Vec3 away = DefaultRandomPos.getPosAway(mob, 16, 7, threat.position());
            if (away != null) mob.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(away, 2.0F, 0));
        }
    }

    /**
     * A wolf / fox / cat / polar bear going for a hatchling: the grown-ups of its kind nearby come to its defence - a
     * pack of pets mobs it, a herd engages it, a predator parent goes for it (FoodChain#menaces).
     */
    private static void rallyParents(PathfinderMob hunter) {
        if (!(hunter.getTarget() instanceof IndominusRex young) || !young.isBaby() || !young.isAlive()) return;
        for (IndominusRex adult : hunter.level().getEntitiesOfClass(IndominusRex.class, young.getBoundingBox().inflate(16.0D, 6.0D, 16.0D),
                a -> a != young && a.isAlive() && !a.isBaby() && a.isSameSpecies(young))) {
            if (adult instanceof SmallPetDinosaur pet) {
                pet.provoke(hunter);
            } else if (adult instanceof HerbivoreDinosaur herd) {
                herd.engage(hunter, 600);
            } else if (adult.getTarget() == null && adult.isHuntable(hunter)) {
                adult.setTarget(hunter);
            }
        }
    }

    @Nullable
    private static LivingEntity findThreat(PathfinderMob mob, double range) {
        if (!(mob.level() instanceof ServerLevel level)) return null;
        IndominusRex best = null;
        double bestD = Double.MAX_VALUE;
        for (IndominusRex r : level.getEntitiesOfClass(IndominusRex.class, mob.getBoundingBox().inflate(range, 6.0D, range),
                r -> FoodChain.scares(r, mob))) {
            double d = mob.distanceToSqr(r);
            if (d < bestD && mob.hasLineOfSight(r)) {
                bestD = d;
                best = r;
            }
        }
        return best;
    }
}
