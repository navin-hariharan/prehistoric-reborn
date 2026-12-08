package com.prehistoricreborn.entity.ecology;

import net.minecraft.world.level.Level;
import com.prehistoricreborn.platform.event.CommonEvents;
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
    /** Herd alarm: animal -> the hunter one of its kind bolted from, and until when (game time) it runs from it too. */
    private static final Map<Mob, Alarm> ALARMS = new WeakHashMap<>();
    /** How long a herd alarm lasts (ticks), and how far it carries (blocks). */
    private static final int ALARM_TICKS = 100;
    private static final double ALARM_RANGE = 10.0D;

    private record Alarm(IndominusRex hunter, long until) {}

    /** Mobs already given their goals (an entity object joins a level once, but be safe). */
    private static final Set<Mob> SET_UP = Collections.newSetFromMap(new WeakHashMap<>());
    /** The brain each villager's flee behaviour was added to (refreshBrain makes a new one). */
    private static final Map<Villager, Brain<Villager>> BRAINS = new WeakHashMap<>();

    public static void register() {
        CommonEvents.ENTITY_JOIN.register(VanillaMobReactions::onJoin);
        CommonEvents.ENTITY_TICK.register(VanillaMobReactions::onTick);
    }

    // =========================================================================== goals for goal-driven mobs

    private static void onJoin(Entity entity, Level level) {
        if (level.isClientSide() || !FoodChain.enabled()) return;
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
                mob.goalSelector.addGoal(1, new FleePredatorGoal(mob, 16.0F, 1.3D, 1.7D));
            }
        }
        if (FoodChain.isDinoHunter(mob)) {
            if (mob instanceof TamableAnimal tame) {
                //#if MC >= 12102
                //$$ mob.targetSelector.addGoal(5, new NonTameRandomTargetGoal<>(tame, IndominusRex.class, false, (d, lvl) -> FoodChain.huntedBy(mob, d)));
                //#else
                mob.targetSelector.addGoal(5, new NonTameRandomTargetGoal<>(tame, IndominusRex.class, false, d -> FoodChain.huntedBy(mob, d)));
                //#endif
            } else {
                mob.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(mob, IndominusRex.class, 10, false, false,
                        //#if MC >= 12102
                        //$$ (d, lvl) -> FoodChain.huntedBy(mob, d)));
                        //#else
                        d -> FoodChain.huntedBy(mob, d)));
                        //#endif
            }
        }
        if (mob instanceof IronGolem golem) {
            golem.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(golem, IndominusRex.class, 5, false, false,
                    //#if MC >= 12102
                    //$$ (d, lvl) -> FoodChain.threatensVillage(d)));
                    //#else
                    FoodChain::threatensVillage));
                    //#endif
        }
    }

    // =========================================================================== the herd alarm

    /**
     * One animal bolts from a hunter: the others of its kind within ALARM_RANGE run from it too for a few seconds, seen it
     * or not (a herd scatters as one; before, the rest of it went on grazing while the hunter took one of them).
     */
    public static void alarmHerd(Mob first, IndominusRex hunter) {
        if (!(first.level() instanceof ServerLevel level) || !FoodChain.vanillaMobsReact()) return;
        long until = level.getGameTime() + ALARM_TICKS;
        for (Mob m : level.getEntitiesOfClass(Mob.class, first.getBoundingBox().inflate(ALARM_RANGE, 4.0D, ALARM_RANGE),
                m -> m != first && m.getType() == first.getType() && m.isAlive() && !m.isLeashed() && !m.isVehicle())) {
            Alarm a = ALARMS.get(m);
            if (a == null || a.until() < until - ALARM_TICKS / 2) {
                ALARMS.put(m, new Alarm(hunter, until));
                ModLog.debug("{} takes fright with its herd - runs from {}", ModLog.who(m), ModLog.who(hunter));
            }
        }
    }

    /** The hunter this animal's herd took fright from (still on), or null. */
    @Nullable
    public static IndominusRex alarmedBy(Mob mob) {
        Alarm a = ALARMS.get(mob);
        if (a == null) return null;
        if (a.until() < mob.level().getGameTime() || !a.hunter().isAlive() || a.hunter().level() != mob.level()) {
            ALARMS.remove(mob);
            return null;
        }
        return a.hunter();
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
        //#if MC >= 260300
        //$$ brain.addActivity(Activity.CORE, ImmutableList.of(com.mojang.datafixers.util.Pair.of(VillagerFleePredatorBehavior.PRIORITY, new VillagerFleePredatorBehavior())),
        //$$         java.util.Set.of(), java.util.Set.of());
        //#else
        brain.addActivity(Activity.CORE, VillagerFleePredatorBehavior.PRIORITY, ImmutableList.of(new VillagerFleePredatorBehavior()));
        //#endif
    }

    private static void onTick(Entity entity) {
        if (!(entity instanceof PathfinderMob mob) || mob.level().isClientSide() || !mob.isAlive()) return;
        if ((mob.tickCount + mob.getId()) % 10 == 0 && FoodChain.isDinoHunter(mob)) rallyParents(mob);
        // (the mod's own animals walk by goals, never by a brain's WALK_TARGET: nothing below is for them - done before
        // the per-tick map lookups, as they are most of the mobs this runs for)
        if (mob instanceof IndominusRex) return;
        if (!ALARMS.isEmpty() && (mob.tickCount + mob.getId()) % 10 == 0 && !usesBrainWalking(mob)) runFromAlarm(mob);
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
            LivingEntity threat = findThreat(mob, villager ? 10.0D : 16.0D);
            if (threat == null) {
                THREATS.remove(mob);
            } else {
                if (!THREATS.containsKey(mob)) {
                    ModLog.debug("{} sees {} - runs", ModLog.who(mob), ModLog.who(threat));
                    if (!villager && threat instanceof IndominusRex hunter && FoodChain.scares(hunter, mob)) alarmHerd(mob, hunter);
                }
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

    /** An alarmed goal-driven animal that is not already fleeing (it can't see the hunter): off, away from it. */
    private static void runFromAlarm(PathfinderMob mob) {
        IndominusRex hunter = alarmedBy(mob);
        if (hunter == null || mob.isLeashed() || mob.isVehicle() || mob.isPassenger()) return;
        for (WrappedGoal g : mob.goalSelector.getAvailableGoals()) {
            if (g.isRunning() && g.getGoal() instanceof FleePredatorGoal) return;
        }
        if (mob.distanceToSqr(hunter) > 20.0D * 20.0D) return;
        Vec3 away = DefaultRandomPos.getPosAway(mob, 16, 7, hunter.position());
        if (away != null) mob.getNavigation().moveTo(away.x, away.y, away.z, mob.distanceToSqr(hunter) < 49.0D ? 1.7D : 1.3D);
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
                r -> FoodChain.frightens(r, mob) || alarmedBy(mob) == r)) {
            double d = mob.distanceToSqr(r);
            if (d < bestD && (mob.hasLineOfSight(r) || alarmedBy(mob) == r)) {
                bestD = d;
                best = r;
            }
        }
        return best;
    }
}
