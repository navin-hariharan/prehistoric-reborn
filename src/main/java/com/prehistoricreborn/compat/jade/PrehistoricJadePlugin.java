package com.prehistoricreborn.compat.jade;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.block.IndominusEggBlock;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.genetics.DinoDNA;
import com.prehistoricreborn.genetics.DinosaurGenes;
import com.prehistoricreborn.genetics.Reproduction;
import com.prehistoricreborn.lab.LabMachineBlock;
import com.prehistoricreborn.lab.LabMachineBlockEntity;
import com.prehistoricreborn.lab.MachineKind;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/**
 * Jade support (optional: this class is only loaded by Jade). What the player sees when looking at:
 * <ul>
 *   <li><b>a dinosaur</b> - male / female (or no sex, for the species that lay alone), baby (and how long until it is
 *       grown) or adult, and its inherited genes (size, strength, health, speed); a Velociraptor its colours, who it
 *       imprinted on, and whether it is restless or has turned on its trainer; a Baryonyx its colours, whether it is
 *       fishing, and whose killing of a packmate it is avenging; a Giganotosaurus its colours; a Raphus rex its colours and
 *       whether it is putting on its feather display; a Spinosaurus its colours and whether
 *       it lies in wait under the water; a Spinoraptor its colours, whether it shows its sail or is fishing, and whether
 *       it is content with its kind about, alone, or agitated after too long alone; a Pteranodon its colours, who tamed it, saddle, flight stamina and what it
 *       is carrying off; a Quetzalcoatlus its colours and whether it is stalking, swallowing its prey whole, putting on
 *       its crest display, riding a thermal, soaring or diving at an aircraft; a Dimorphodon its colours, its flight stamina, whether it clings to a perch, is mobbing someone
 *       with its flock or has been knocked out of the sky; a Carnotaurus its colours, whether it has
 *       a hunting partner and whether its skin is camouflaged right now; an Allosaurus its colours, how many others it
 *       is hunting with, whether it is hanging back for its wounded quarry to bleed, and whether it limps; a Ceratosaurus
 *       its colours and whether it lies in wait in the water, is fishing or stampeding; a Smilodon its coat, the size
 *       of its pride, a broken sabre, and whether it lies in wait or has prey pinned; a Herrerasaurus its colours and
 *       whether it lies in wait in cover or has prey in its jaw grip; a Suchomimus its colours and whether it is
 *       fishing or watching from the shallows; a small pet (Oviraptor, Compsognathus...) who
 *       tamed it, its orders (following / sitting / wandering) and what it carries - or, wild, what it likes to eat; a
 *       Compsognathus its colours and, wild, how big its pack is; a Microceratus its colours, its herd and whether it is
 *       hiding or running rings round an attacker; a Microraptor its colours and whether it rides on
 *       its owner's shoulder, glides, climbs or roosts up in a tree; a Protoceratops its colours, its sex (a male's big
 *       frill), whether it is digging and whether it has a raptor locked in its beak; a Hypsilophodon its colours, how big its wild herd
 *       is, whether it is the herd's lookout and whether it is leading its owner home; a herbivore who it imprinted on and whether
 *       it leads its herd; a Triceratops its colours and whether it is sick; a Gallimimus its colours and whether it is stampeding; an Ankylosaurus its colours and whether it is hunkered down, on its back, stampeding or in a club contest; a Pachycephalosaurus its colours, whether it is ramming (a charge, or a door it is battering down), pushing a door open, listening to a loud noise or in a head-butting contest, and whom it holds a grudge against; a Stegosaurus its colours, whether it
 *       is sick and whether its plates are flushed (alarmed); a Sinoceratops its colours, whether it is stampeding, in a
 *       calf ring, curious about a player, calmed (fed) or in a mixed herd, and whether it trusts the player looking at
 *       it; a Styracosaurus its colours, whether it stands in a calf ring
 *       and whether it has joined a mixed herd; a duck-bill (Parasaurolophus...) whether
 *       it is stampeding or worn out and whether it runs with another species' herd, a Parasaurolophus its colours, a
 *       Corythosaurus its colours and whether a male is in his breeding colours, an Edmontosaurus its colours, whether a
 *       male's comb is flushed, whether its herd is in a stand-off or migrating, and how many tail bites it has survived; a Lambeosaurus its colours and whether it is standing sentinel for its herd; a Brachiosaurus its colours; an Apatosaurus its colours and whether it is stampeding, mourning or badly wounded (stroke it); a Camarasaurus its colours, whether it is migrating with its herd and whether a calf is hiding; a Dreadnoughtus its colours, that a grown one fears nothing, whether it is in a feeding bout and whether a male is displaying his throat sac
 *       (any sauropod: whether it is reared up); a Nigersaurus its colours, whether it is mowing and how many rows of teeth it has shed; a Diplodocus its colours and whether a hatchling is hiding in the forest; an Ankylodocus its colours and whether it has squared up side-on to swing its club (or is swinging it); a Mamenchisaurus its colours, whether the herd is stampeding and whether a calf is sheltering under an adult; a Therizinosaurus its colours and whether it has lost track of what it is
 *       after (keep still!); a Dimetrodon (a synapsid, not a dinosaur) its colours, how warm it is (cold and sluggish,
 *       warm, or warmed up and fast), and whether it is basking, huddling, lying in wait or showing its sail; a Mosasaurus its colours; a Dunkleosteus its colours, whether it is lying in wait and whether
 *       it is digesting a meal (it will cough up the bones); any swimmer
 *       (MarineAnimal) what it holds in its jaws, whether it is stranded and how much breath it has left;</li>
 *   <li><b>a dinosaur egg</b> - how far it has cracked and about how long until it hatches, and what the hatchling
 *       will be (male or female, or no sex);</li>
 *   <li><b>a lab machine</b> - what it is doing (or what it needs) and the time left; the incubator lists each egg,
 *       whether its temperature hatches a male or a female, and its time left.</li>
 * </ul>
 * Every number that only the server knows (an animal's age and genes, a machine's progress) is sent by the data
 * providers; the rest is read on the client.
 */
@WailaPlugin
public class PrehistoricJadePlugin implements IWailaPlugin {
    public static final ResourceLocation DINOSAUR = id("dinosaur");
    public static final ResourceLocation EGG = id("egg");
    public static final ResourceLocation MACHINE = id("machine");

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, path);
    }

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(DinosaurProvider.INSTANCE, IndominusRex.class);
        registration.registerBlockDataProvider(MachineProvider.INSTANCE, LabMachineBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(DinosaurProvider.INSTANCE, IndominusRex.class);
        registration.registerBlockComponent(EggProvider.INSTANCE, IndominusEggBlock.class);
        registration.registerBlockComponent(MachineProvider.INSTANCE, LabMachineBlock.class);
    }

    private static MutableComponent key(String key, Object... args) {
        return Component.translatable("jade.prehistoricreborn." + key, args);
    }

    /** m:ss */
    static String time(int ticks) {
        int seconds = Math.max(0, (ticks + 19) / 20);
        return seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
    }

    static Component sexLine(Reproduction reproduction, boolean female) {
        if (!reproduction.hasSexes()) return key("sex.none").withStyle(ChatFormatting.GRAY);
        MutableComponent sex = female ? key("sex.female").withStyle(ChatFormatting.LIGHT_PURPLE) : key("sex.male").withStyle(ChatFormatting.AQUA);
        if (reproduction == Reproduction.SEX_CHANGING) sex.append(key("sex.can_change").withStyle(ChatFormatting.GRAY));
        return sex;
    }

    // =============================================================================================== dinosaurs

    public enum DinosaurProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
        INSTANCE;

        @Override
        public void appendServerData(CompoundTag data, EntityAccessor accessor) {
            if (!(accessor.getEntity() instanceof IndominusRex rex)) return;
            data.putBoolean("Female", rex.isFemale());
            data.putInt("Age", rex.getAge());
            // the hunt: whom it is after, and whether that one has seen it (stealth: stalking vs full-speed chase)
            net.minecraft.world.entity.LivingEntity quarry = rex.getTarget();
            if (quarry != null && !rex.isHerbivore() && quarry.isAlive()) {
                data.putString("HuntQuarry", quarry.getName().getString());
                data.putBoolean("HuntSpotted", rex.quarryAware(quarry));
                if (!rex.getHuntTactic().isEmpty()) data.putString("HuntTactic", rex.getHuntTactic());
            } else if (!rex.isHerbivore() && rex.getSearchQuarry() != null) {
                data.putString("HuntSearching", rex.getSearchQuarry().getName().getString());
            }
            DinosaurGenes genes = rex.getGenes();
            if (genes != null) {
                data.putFloat("GScale", genes.scale());
                data.putFloat("GDamage", genes.damage());
                data.putFloat("GHealth", genes.health());
                data.putFloat("GSpeed", genes.speed());
            }
            if (rex instanceof com.prehistoricreborn.entity.Velociraptor raptor && raptor.isImprinted()) {
                data.putString("Trainer", raptor.trainerName());
                data.putBoolean("Turned", raptor.isTurned());
                data.putBoolean("Restless", raptor.isRestless());
            }
            if (rex instanceof com.prehistoricreborn.entity.Baryonyx bary) {
                if (bary.isAvenging()) data.putString("Avenging", bary.avengeName());
                if (bary.isFishing()) data.putBoolean("Fishing", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Spinoraptor spinor) {
                if (spinor.isFishing()) data.putBoolean("Fishing", true);
                data.putInt("SpinorKin", spinor.companions());
                data.putInt("SpinorAlone", spinor.lonelySeconds());
            }
            if (rex instanceof com.prehistoricreborn.entity.Carnotaurus carno) data.putBoolean("Paired", carno.hasPartner());
            if (rex instanceof com.prehistoricreborn.entity.Allosaurus allo) {
                data.putInt("AlloGroup", allo.huntingGroupSize());
                if (allo.isWaitingForBleed()) data.putBoolean("AlloWaiting", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Ceratosaurus cerato) {
                if (cerato.isLurking()) data.putBoolean("CeratoLurking", true);
                if (cerato.isFishing()) data.putBoolean("CeratoFishing", true);
                if (cerato.isStampeding()) data.putBoolean("CeratoStampede", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Suchomimus sucho) {
                if (sucho.isFishing()) data.putBoolean("SuchoFishing", true);
                else if (sucho.isWading()) data.putBoolean("SuchoWading", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Herrerasaurus herrera) {
                if (herrera.isLurking()) data.putBoolean("HerreraLurking", true);
                if (herrera.isGripping()) data.putBoolean("HerreraGripping", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Smilodon smilo) {
                if (smilo.isLurking()) data.putBoolean("SmiloLurking", true);
                if (smilo.isPinning()) data.putBoolean("SmiloPinning", true);
                data.putInt("SmiloPride", smilo.prideSize());
            }
            if (rex instanceof com.prehistoricreborn.entity.pet.SmallPetDinosaur pet && pet.isTame()) {
                net.minecraft.world.entity.LivingEntity owner = pet.getOwner();
                data.putString("PetOwner", owner != null ? owner.getName().getString() : pet.getOwnerName());
            }
            if (rex instanceof com.prehistoricreborn.entity.Compsognathus compy) data.putInt("Pack", compy.getPackSize());
            if (rex instanceof com.prehistoricreborn.entity.Microceratus mc) data.putInt("Herd", mc.getHerdSize());
            if (rex instanceof com.prehistoricreborn.entity.Microraptor micro) data.putBoolean("MicroRoosting", micro.isRoosting());
            if (rex instanceof com.prehistoricreborn.entity.Protoceratops proto && proto.getRaptorsRepelled() > 0) {
                data.putInt("ProtoRepelled", proto.getRaptorsRepelled());
            }
            if (rex instanceof com.prehistoricreborn.entity.Hypsilophodon hypsi) {
                data.putInt("HypsiHerd", hypsi.getHerdSize());
                if (hypsi.isGuiding()) data.putBoolean("HypsiGuiding", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Pteranodon ptero && ptero.getOwner() != null) {
                data.putString("Owner", ptero.getOwner().getName().getString());
            }
            if (rex instanceof com.prehistoricreborn.entity.Dimorphodon dimo) {
                data.putInt("DimoStamina", Math.round(dimo.getFlightStamina() * 100.0F));
                if (dimo.isStunned()) data.putBoolean("DimoStunned", true);
                if (dimo.getTarget() != null && dimo.isAngryAt(dimo.getTarget())) data.putString("DimoMobbing", dimo.getTarget().getName().getString());
            }
            if (rex instanceof com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur herb) {
                if (herb.hasFriend()) data.putString("Friend", herb.getFriendName());
                if (!herb.isBaby() && herb.herdSize(32.0D) > 1 && herb.getHerdLeader() == null) data.putBoolean("Leader", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Triceratops trike && trike.isSick()) data.putBoolean("Sick", true);
            if (rex instanceof com.prehistoricreborn.entity.Gallimimus galli && galli.isStampeding()) data.putBoolean("Stampede", true);
            if (rex instanceof com.prehistoricreborn.entity.Pachycephalosaurus pachy) {
                int barrier = pachy.getBarrierPhase();
                if (pachy.getContestPartner() != null) data.putBoolean("Contest", true);
                else if (barrier == com.prehistoricreborn.entity.anim.PachyRamAnim.LISTEN) data.putBoolean("Listening", true);
                else if (barrier == com.prehistoricreborn.entity.anim.PachyRamAnim.NUDGE) data.putBoolean("OpeningDoor", true);
                else if (barrier != com.prehistoricreborn.entity.anim.PachyRamAnim.NONE) data.putBoolean("RammingDoor", true);
                else if (pachy.isCharging()) data.putBoolean("Ramming", true);
                if (!pachy.getGrudgeName().isEmpty()) data.putString("Grudge", pachy.getGrudgeName());
            }
            if (rex instanceof com.prehistoricreborn.entity.Therizinosaurus theri && theri.getTarget() != null) {
                data.putBoolean(theri.hasLostTarget() ? "TheriLost" : "TheriFighting", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Stegosaurus stego) {
                if (stego.isSick()) data.putBoolean("Sick", true);
                if (stego.isPlatesFlushed()) data.putBoolean("Flushed", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Styracosaurus styraco) {
                if (styraco.calfRing().isHolding()) data.putBoolean("Ring", true);
                if (styraco.inMixedHerd()) data.putBoolean("StyracoMixed", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Sinoceratops sino) {
                if (sino.isStampeding()) data.putBoolean("SinoStampede", true);
                else if (sino.calfRing().isHolding()) data.putBoolean("Ring", true);
                if (sino.isCurious()) data.putBoolean("SinoCurious", true);
                if (sino.inMixedHerd()) data.putBoolean("SinoMixed", true);
                if (accessor.getPlayer() != null && sino.trusts(accessor.getPlayer())) data.putBoolean("SinoTrusts", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Ankylosaurus anky) {
                if (anky.isFlipped()) data.putBoolean("Flipped", true);
                else if (anky.isHunkered()) data.putBoolean("Hunkered", true);
                if (anky.isStampeding()) data.putBoolean("Stampede", true);
                if (anky.inClubContest()) data.putBoolean("Contest", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Nigersaurus niger) {
                if (niger.isMowing()) data.putBoolean("Mowing", true);
                data.putInt("TeethShed", niger.teethShed());
            }
            if (rex instanceof com.prehistoricreborn.entity.Dreadnoughtus dread && dread.isFeedingBout()) data.putBoolean("FeedingBout", true);
            if (rex instanceof com.prehistoricreborn.entity.Dimetrodon dimetro) {
                if (dimetro.isLurking()) data.putBoolean(dimetro.isLurkingInDark() ? "DimetroDark" : "DimetroLurk", true);
                if (dimetro.isHuddling()) data.putBoolean("DimetroHuddle", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Camarasaurus camara) {
                if (camara.isMigrating()) data.putBoolean("Migrating", true);
                if (camara.isHidden()) data.putBoolean("Hiding", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Apatosaurus apato) {
                if (apato.isStampeding()) data.putBoolean("Stampede", true);
                if (apato.isMourning()) data.putBoolean("Mourning", true);
                if (apato.isBadlyWounded()) data.putBoolean("Wounded", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.herbivore.HadrosaurDinosaur hadro) {
                if (hadro.isFleeing()) data.putBoolean("Stampede", true);
                if (hadro.isExhausted()) data.putBoolean("Winded", true);
                if (hadro.inMixedHerd()) data.putBoolean("Mixed", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Edmontosaurus edmonto) {
                if (edmonto.inStandoff()) data.putBoolean("EdmontoStandoff", true);
                if (edmonto.isMigrating()) data.putBoolean("EdmontoMigrating", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Dunkleosteus dunk) {
                if (dunk.isDigesting()) data.putBoolean("DunkBolus", true);
                if (dunk.isLurking()) data.putBoolean("DunkLurk", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.marine.MarineAnimal sea) {
                data.putFloat("Air", sea.getMaxAirSupply() > 0 ? Math.max(0.0F, (float) sea.getAirSupply() / sea.getMaxAirSupply()) : 1.0F);
                if (sea.getHeldPrey() != null) data.putString("Held", sea.getHeldPrey().getDisplayName().getString());
            }
        }

        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            if (!(accessor.getEntity() instanceof IndominusRex rex)) return;
            CompoundTag data = accessor.getServerData();
            boolean female = data.contains("Female") ? data.getBoolean("Female") : rex.isFemale();
            tooltip.add(sexLine(rex.reproduction(), female));
            if (rex.isBaby()) {
                int age = data.getInt("Age");                     // negative: ticks until grown up
                tooltip.add(age < 0 ? key("age.baby_grows", time(-age)).withStyle(ChatFormatting.GREEN)
                        : key("age.baby").withStyle(ChatFormatting.GREEN));
            } else {
                tooltip.add(key("age.adult").withStyle(ChatFormatting.GRAY));
            }
            if (data.contains("HuntQuarry")) {
                boolean spotted = data.getBoolean("HuntSpotted");
                String tactic = data.getString("HuntTactic");
                if (spotted && !tactic.isEmpty()) {
                    // what it is doing about it: "Hunting Steve (flanking left)"
                    tooltip.add(key("hunt.tactic", data.getString("HuntQuarry"), key("tactic." + tactic)).withStyle(ChatFormatting.RED));
                } else {
                    tooltip.add(key(spotted ? "hunt.spotted" : "hunt.stalking", data.getString("HuntQuarry"))
                            .withStyle(spotted ? ChatFormatting.RED : ChatFormatting.YELLOW));
                }
            } else if (data.contains("HuntSearching")) {
                tooltip.add(key("hunt.searching", data.getString("HuntSearching")).withStyle(ChatFormatting.GOLD));
            }
            if (rex instanceof com.prehistoricreborn.entity.Velociraptor raptor) {
                String colours = com.prehistoricreborn.entity.Velociraptor.VARIANT_NAMES[Math.max(0, Math.min(3, raptor.getVariantId()))];
                tooltip.add(key("raptor.colours", Component.translatable("variant.prehistoricreborn.velociraptor." + colours)).withStyle(ChatFormatting.GRAY));
                if (data.contains("Trainer")) {
                    tooltip.add(key("raptor.imprinted", data.getString("Trainer")).withStyle(ChatFormatting.GOLD));
                    if (data.getBoolean("Turned")) tooltip.add(key("raptor.turned").withStyle(ChatFormatting.RED));
                    else if (data.getBoolean("Restless")) tooltip.add(key("raptor.restless").withStyle(ChatFormatting.YELLOW));
                }
            }
            if (rex instanceof com.prehistoricreborn.entity.Baryonyx bary) {
                String colours = com.prehistoricreborn.entity.Baryonyx.VARIANT_NAMES[Math.max(0, Math.min(3, bary.getVariantId()))];
                tooltip.add(key("baryonyx.colours", Component.translatable("variant.prehistoricreborn.baryonyx." + colours)).withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Fishing")) tooltip.add(key("baryonyx.fishing").withStyle(ChatFormatting.AQUA));
                if (data.contains("Avenging")) tooltip.add(key("baryonyx.avenging", data.getString("Avenging")).withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Spinoraptor spinor) {
                String[] names = com.prehistoricreborn.entity.Spinoraptor.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, spinor.getVariantId()))];
                tooltip.add(key("spinoraptor.colours", Component.translatable("variant.prehistoricreborn.spinoraptor." + colours))
                        .withStyle(ChatFormatting.GRAY));
                tooltip.add(key("spinoraptor.hybrid").withStyle(ChatFormatting.DARK_GRAY));
                if (spinor.isDisplaying()) tooltip.add(key("spinoraptor.display").withStyle(ChatFormatting.RED));
                if (data.getBoolean("Fishing")) tooltip.add(key("spinoraptor.fishing").withStyle(ChatFormatting.AQUA));
                if (!spinor.isBaby()) {
                    if (spinor.isAgitated()) {
                        tooltip.add(key("spinoraptor.agitated", data.getInt("SpinorAlone") / 60).withStyle(ChatFormatting.RED));
                    } else if (data.getInt("SpinorKin") > 0) {
                        tooltip.add(key("spinoraptor.content", data.getInt("SpinorKin")).withStyle(ChatFormatting.GREEN));
                    } else {
                        tooltip.add(key("spinoraptor.alone").withStyle(ChatFormatting.YELLOW));
                    }
                }
            }
            if (rex instanceof com.prehistoricreborn.entity.Giganotosaurus giga) {
                String[] names = com.prehistoricreborn.entity.Giganotosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, giga.getVariantId()))];
                tooltip.add(key("giganotosaurus.colours", Component.translatable("variant.prehistoricreborn.giganotosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
            }
            if (rex instanceof com.prehistoricreborn.entity.RaphusRex raphus) {
                String[] names = com.prehistoricreborn.entity.RaphusRex.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, raphus.getVariantId()))];
                tooltip.add(key("raphus_rex.colours", Component.translatable("variant.prehistoricreborn.raphus_rex." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (raphus.isFrillFlared()) tooltip.add(key("raphus_rex.display").withStyle(ChatFormatting.GOLD));
            }
            if (rex instanceof com.prehistoricreborn.entity.Spinosaurus spino) {
                String colours = com.prehistoricreborn.entity.Spinosaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Spinosaurus.VARIANT_NAMES.length - 1, spino.getVariantId()))];
                tooltip.add(key("spinosaurus.colours", Component.translatable("variant.prehistoricreborn.spinosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (spino.isLurking()) tooltip.add(key("spinosaurus.lurking").withStyle(ChatFormatting.DARK_AQUA));
            }
            if (rex instanceof com.prehistoricreborn.entity.Carnotaurus carno) {
                String colours = com.prehistoricreborn.entity.Carnotaurus.VARIANT_NAMES[Math.max(0, Math.min(3, carno.getVariantId()))];
                tooltip.add(key("carnotaurus.colours", Component.translatable("variant.prehistoricreborn.carnotaurus." + colours)).withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Paired")) tooltip.add(key("carnotaurus.paired").withStyle(ChatFormatting.GOLD));
                if (carno.isCamouflaged()) tooltip.add(key("carnotaurus.camouflaged").withStyle(ChatFormatting.DARK_GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.Allosaurus allo) {
                String colours = com.prehistoricreborn.entity.Allosaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Allosaurus.VARIANT_NAMES.length - 1, allo.getVariantId()))];
                tooltip.add(key("allosaurus.colours", Component.translatable("variant.prehistoricreborn.allosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                int others = data.getInt("AlloGroup");
                if (others > 0) tooltip.add(key("allosaurus.group", others).withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("AlloWaiting")) tooltip.add(key("allosaurus.waiting").withStyle(ChatFormatting.DARK_RED));
                if (allo.isLimping()) tooltip.add(key("allosaurus.limping").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Ceratosaurus cerato) {
                String colours = com.prehistoricreborn.entity.Ceratosaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Ceratosaurus.VARIANT_NAMES.length - 1, cerato.getVariantId()))];
                tooltip.add(key("ceratosaurus.colours", Component.translatable("variant.prehistoricreborn.ceratosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("CeratoLurking")) tooltip.add(key("ceratosaurus.lurking").withStyle(ChatFormatting.DARK_AQUA));
                if (data.getBoolean("CeratoFishing")) tooltip.add(key("ceratosaurus.fishing").withStyle(ChatFormatting.AQUA));
                if (data.getBoolean("CeratoStampede")) tooltip.add(key("ceratosaurus.stampeding").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Suchomimus sucho) {
                String colours = com.prehistoricreborn.entity.Suchomimus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Suchomimus.VARIANT_NAMES.length - 1, sucho.getVariantId()))];
                tooltip.add(key("suchomimus.colours", Component.translatable("variant.prehistoricreborn.suchomimus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("SuchoFishing")) tooltip.add(key("suchomimus.fishing").withStyle(ChatFormatting.AQUA));
                if (data.getBoolean("SuchoWading")) tooltip.add(key("suchomimus.wading").withStyle(ChatFormatting.DARK_AQUA));
            }
            if (rex instanceof com.prehistoricreborn.entity.Herrerasaurus herrera) {
                String colours = com.prehistoricreborn.entity.Herrerasaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Herrerasaurus.VARIANT_NAMES.length - 1, herrera.getVariantId()))];
                tooltip.add(key("herrerasaurus.colours", Component.translatable("variant.prehistoricreborn.herrerasaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("HerreraLurking")) tooltip.add(key("herrerasaurus.lurking").withStyle(ChatFormatting.DARK_GREEN));
                if (data.getBoolean("HerreraGripping")) tooltip.add(key("herrerasaurus.gripping").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Smilodon smilo) {
                String coat = com.prehistoricreborn.entity.Smilodon.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Smilodon.VARIANT_NAMES.length - 1, smilo.getVariantId()))];
                tooltip.add(key("smilodon.coat", Component.translatable("variant.prehistoricreborn.smilodon." + coat))
                        .withStyle(ChatFormatting.GRAY));
                int pride = data.getInt("SmiloPride");
                if (pride > 1) tooltip.add(key("smilodon.pride", pride).withStyle(ChatFormatting.GOLD));
                if (smilo.isHalfTooth()) tooltip.add(key("smilodon.half_tooth").withStyle(ChatFormatting.YELLOW));
                if (data.getBoolean("SmiloLurking")) tooltip.add(key("smilodon.lurking").withStyle(ChatFormatting.DARK_GREEN));
                if (data.getBoolean("SmiloPinning")) tooltip.add(key("smilodon.pinning").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Compsognathus compy) {
                String colours = com.prehistoricreborn.entity.Compsognathus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Compsognathus.VARIANT_NAMES.length - 1, compy.getVariantId()))];
                tooltip.add(key("compsognathus.colours", Component.translatable("variant.prehistoricreborn.compsognathus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (!compy.isTame() && !compy.isBaby() && data.contains("Pack")) {
                    int pack = data.getInt("Pack");
                    tooltip.add((pack >= com.prehistoricreborn.entity.Compsognathus.BOLD_PACK ? key("compsognathus.pack_bold", pack)
                            .withStyle(ChatFormatting.RED) : key("compsognathus.pack_timid", pack).withStyle(ChatFormatting.GRAY)));
                }
            }
            if (rex instanceof com.prehistoricreborn.entity.Microceratus mc) {
                String[] names = com.prehistoricreborn.entity.Microceratus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, mc.getVariantId()))];
                tooltip.add(key("microceratus.colours", Component.translatable("variant.prehistoricreborn.microceratus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (!mc.isTame() && !mc.isBaby() && data.contains("Herd")) tooltip.add(key("microceratus.herd", data.getInt("Herd")).withStyle(ChatFormatting.GRAY));
                if (mc.isHiding()) tooltip.add(key("microceratus.hiding").withStyle(ChatFormatting.DARK_GREEN));
                else if (mc.isDecoying()) tooltip.add(key("microceratus.decoy").withStyle(ChatFormatting.AQUA));
            }
            if (rex instanceof com.prehistoricreborn.entity.Microraptor micro) {
                String colours = com.prehistoricreborn.entity.Microraptor.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Microraptor.VARIANT_NAMES.length - 1, micro.getVariantId()))];
                tooltip.add(key("microraptor.colours", Component.translatable("variant.prehistoricreborn.microraptor." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (micro.isOnShoulder()) tooltip.add(key("microraptor.shoulder").withStyle(ChatFormatting.AQUA));
                else if (micro.isGliding()) tooltip.add(key("microraptor.gliding").withStyle(ChatFormatting.AQUA));
                else if (micro.isWallClimbing()) tooltip.add(key("microraptor.climbing").withStyle(ChatFormatting.DARK_GREEN));
                else if (data.getBoolean("MicroRoosting")) tooltip.add(key("microraptor.roosting").withStyle(ChatFormatting.DARK_GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.Protoceratops proto) {
                String colours = com.prehistoricreborn.entity.Protoceratops.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Protoceratops.VARIANT_NAMES.length - 1, proto.getVariantId()))];
                tooltip.add(key("protoceratops.colours", Component.translatable("variant.prehistoricreborn.protoceratops." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (!proto.isBaby()) {
                    tooltip.add(key(proto.isFemale() ? "protoceratops.female" : "protoceratops.male").withStyle(ChatFormatting.GRAY));
                }
                if (proto.isBeakLocked()) tooltip.add(key("protoceratops.locked").withStyle(ChatFormatting.RED));
                else if (proto.isDigging()) tooltip.add(key("protoceratops.digging").withStyle(ChatFormatting.GOLD));
                if (data.getInt("ProtoRepelled") > 0) {
                    tooltip.add(key("protoceratops.repelled", data.getInt("ProtoRepelled")).withStyle(ChatFormatting.DARK_GREEN));
                }
            }
            if (rex instanceof com.prehistoricreborn.entity.Hypsilophodon hypsi) {
                String colours = com.prehistoricreborn.entity.Hypsilophodon.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Hypsilophodon.VARIANT_NAMES.length - 1, hypsi.getVariantId()))];
                tooltip.add(key("hypsilophodon.colours", Component.translatable("variant.prehistoricreborn.hypsilophodon." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (!hypsi.isTame() && !hypsi.isBaby() && data.getInt("HypsiHerd") > 1) {
                    tooltip.add(key("hypsilophodon.herd", data.getInt("HypsiHerd")).withStyle(ChatFormatting.GRAY));
                }
                if (hypsi.isLookout()) tooltip.add(key("hypsilophodon.lookout").withStyle(ChatFormatting.YELLOW));
                if (data.getBoolean("HypsiGuiding")) tooltip.add(key("hypsilophodon.guiding").withStyle(ChatFormatting.AQUA));
            }
            if (rex instanceof com.prehistoricreborn.entity.pet.SmallPetDinosaur pet) petLines(tooltip, pet, data);
            if (rex instanceof com.prehistoricreborn.entity.Pteranodon ptero) {
                String[] names = com.prehistoricreborn.entity.Pteranodon.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, ptero.getVariantId()))];
                tooltip.add(key("pteranodon.colours", Component.translatable("variant.prehistoricreborn.pteranodon." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (ptero.isTame()) {
                    tooltip.add(data.contains("Owner") ? key("pteranodon.tamed", data.getString("Owner")).withStyle(ChatFormatting.GOLD)
                            : key("pteranodon.tamed_unknown").withStyle(ChatFormatting.GOLD));
                    if (ptero.isSitting()) tooltip.add(key("pteranodon.sitting").withStyle(ChatFormatting.GRAY));
                }
                if (ptero.isSaddled()) tooltip.add(key("pteranodon.saddled").withStyle(ChatFormatting.YELLOW));
                if (ptero.isTame() || ptero.isSaddled()) {
                    tooltip.add(key("pteranodon.stamina", Math.round(ptero.getFlightStamina() * 100.0F)).withStyle(ChatFormatting.AQUA));
                }
            }
            if (rex instanceof com.prehistoricreborn.entity.flight.SnatchingFlier flier) {
                // the snatch (Pteranodon, Quetzalcoatlus, Mutadon, Dimorphodon): what it carries off, or its kill
                if (flier.getCarried() != null) {
                    tooltip.add(key("flier.carrying", flier.getCarried().getName()).withStyle(ChatFormatting.RED));
                } else if (flier.getSnatchPhase() == com.prehistoricreborn.entity.flight.SnatchPhase.FEED) {
                    tooltip.add(key("flier.feeding").withStyle(ChatFormatting.DARK_RED));
                }
            }
            if (rex instanceof com.prehistoricreborn.entity.Quetzalcoatlus quetz) {
                String[] names = com.prehistoricreborn.entity.Quetzalcoatlus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, quetz.getVariantId()))];
                tooltip.add(key("quetzalcoatlus.colours", Component.translatable("variant.prehistoricreborn.quetzalcoatlus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (quetz.isSwallowing()) tooltip.add(key("quetzalcoatlus.swallowing").withStyle(ChatFormatting.RED));
                else if (quetz.isDisplaying()) tooltip.add(key("quetzalcoatlus.display").withStyle(ChatFormatting.GOLD));
                else if (quetz.isDiving()) tooltip.add(key("quetzalcoatlus.diving").withStyle(ChatFormatting.RED));
                else if (quetz.isRidingThermal()) tooltip.add(key("quetzalcoatlus.thermal").withStyle(ChatFormatting.AQUA));
                else if (quetz.isFlying()) tooltip.add(key(quetz.isGliding() ? "quetzalcoatlus.soaring" : "quetzalcoatlus.flying")
                        .withStyle(ChatFormatting.AQUA));
                else if (quetz.isStalking()) tooltip.add(key("quetzalcoatlus.stalking").withStyle(ChatFormatting.YELLOW));
            }
            if (rex instanceof com.prehistoricreborn.entity.Dimorphodon dimo) {
                String[] names = com.prehistoricreborn.entity.Dimorphodon.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, dimo.getVariantId()))];
                tooltip.add(key("dimorphodon.colours", Component.translatable("variant.prehistoricreborn.dimorphodon." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.contains("DimoStamina")) tooltip.add(key("dimorphodon.stamina", data.getInt("DimoStamina")).withStyle(ChatFormatting.AQUA));
                if (data.getBoolean("DimoStunned")) tooltip.add(key("dimorphodon.stunned").withStyle(ChatFormatting.YELLOW));
                else if (dimo.isClinging()) tooltip.add(key("dimorphodon.clinging").withStyle(ChatFormatting.DARK_GREEN));
                if (data.contains("DimoMobbing")) tooltip.add(key("dimorphodon.mobbing", data.getString("DimoMobbing")).withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Triceratops trike) {
                String[] names = com.prehistoricreborn.entity.Triceratops.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, trike.getVariantId()))];
                tooltip.add(key("triceratops.colours", Component.translatable("variant.prehistoricreborn.triceratops." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Sick")) tooltip.add(key("triceratops.sick").withStyle(ChatFormatting.DARK_GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.Gallimimus galli) {
                String[] names = com.prehistoricreborn.entity.Gallimimus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, galli.getVariantId()))];
                tooltip.add(key("gallimimus.colours", Component.translatable("variant.prehistoricreborn.gallimimus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Stampede")) tooltip.add(key("gallimimus.stampede").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Pachycephalosaurus pachy) {
                String[] names = com.prehistoricreborn.entity.Pachycephalosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, pachy.getVariantId()))];
                tooltip.add(key("pachycephalosaurus.colours", Component.translatable("variant.prehistoricreborn.pachycephalosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Ramming")) tooltip.add(key("pachycephalosaurus.ramming").withStyle(ChatFormatting.RED));
                if (data.getBoolean("RammingDoor")) tooltip.add(key("pachycephalosaurus.ramming_door").withStyle(ChatFormatting.RED));
                if (data.getBoolean("OpeningDoor")) tooltip.add(key("pachycephalosaurus.opening_door").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("Listening")) tooltip.add(key("pachycephalosaurus.listening").withStyle(ChatFormatting.YELLOW));
                if (data.getBoolean("Contest")) tooltip.add(key("pachycephalosaurus.contest").withStyle(ChatFormatting.GOLD));
                if (data.contains("Grudge")) tooltip.add(key("pachycephalosaurus.grudge", data.getString("Grudge")).withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Therizinosaurus theri) {
                String[] names = com.prehistoricreborn.entity.Therizinosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, theri.getVariantId()))];
                tooltip.add(key("therizinosaurus.colours", Component.translatable("variant.prehistoricreborn.therizinosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("TheriLost")) tooltip.add(key("therizinosaurus.lost").withStyle(ChatFormatting.YELLOW));
                else if (data.getBoolean("TheriFighting")) tooltip.add(key("therizinosaurus.fighting").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Stegosaurus stego) {
                String[] names = com.prehistoricreborn.entity.Stegosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, stego.getVariantId()))];
                tooltip.add(key("stegosaurus.colours", Component.translatable("variant.prehistoricreborn.stegosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Flushed")) tooltip.add(key("stegosaurus.flushed").withStyle(ChatFormatting.RED));
                if (data.getBoolean("Sick")) tooltip.add(key("stegosaurus.sick").withStyle(ChatFormatting.DARK_GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.Styracosaurus styraco) {
                String[] names = com.prehistoricreborn.entity.Styracosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, styraco.getVariantId()))];
                tooltip.add(key("styracosaurus.colours", Component.translatable("variant.prehistoricreborn.styracosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Ring")) {
                    tooltip.add(key(styraco.isBaby() ? "styracosaurus.ring_calf" : "styracosaurus.ring").withStyle(ChatFormatting.RED));
                }
                if (data.getBoolean("StyracoMixed")) tooltip.add(key("styracosaurus.mixed_herd").withStyle(ChatFormatting.GRAY));
            }
            if (rex instanceof com.prehistoricreborn.entity.Sinoceratops sino) {
                String[] names = com.prehistoricreborn.entity.Sinoceratops.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, sino.getVariantId()))];
                tooltip.add(key("sinoceratops.colours", Component.translatable("variant.prehistoricreborn.sinoceratops." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("SinoStampede")) tooltip.add(key("sinoceratops.stampede").withStyle(ChatFormatting.RED));
                if (data.getBoolean("Ring")) {
                    tooltip.add(key(sino.isBaby() ? "sinoceratops.ring_calf" : "sinoceratops.ring").withStyle(ChatFormatting.RED));
                }
                if (data.getBoolean("SinoCurious")) tooltip.add(key("sinoceratops.curious").withStyle(ChatFormatting.AQUA));
                if (data.getBoolean("SinoTrusts")) tooltip.add(key("sinoceratops.trusts").withStyle(ChatFormatting.GREEN));
                if (data.getBoolean("SinoMixed")) tooltip.add(key("sinoceratops.mixed_herd").withStyle(ChatFormatting.GRAY));
            }
            if (rex instanceof com.prehistoricreborn.entity.Ankylosaurus anky) {
                String[] names = com.prehistoricreborn.entity.Ankylosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, anky.getVariantId()))];
                tooltip.add(key("ankylosaurus.colours", Component.translatable("variant.prehistoricreborn.ankylosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Flipped")) tooltip.add(key("ankylosaurus.flipped").withStyle(ChatFormatting.RED));
                if (data.getBoolean("Hunkered")) tooltip.add(key("ankylosaurus.hunkered").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("Stampede")) tooltip.add(key("ankylosaurus.stampede").withStyle(ChatFormatting.RED));
                if (data.getBoolean("Contest")) tooltip.add(key("ankylosaurus.contest").withStyle(ChatFormatting.YELLOW));
            }
            if (rex instanceof com.prehistoricreborn.entity.Parasaurolophus para) {
                String[] names = com.prehistoricreborn.entity.Parasaurolophus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, para.getVariantId()))];
                tooltip.add(key("parasaurolophus.colours", Component.translatable("variant.prehistoricreborn.parasaurolophus." + colours))
                        .withStyle(ChatFormatting.GRAY));
            }
            if (rex instanceof com.prehistoricreborn.entity.Corythosaurus cory) {
                String[] names = com.prehistoricreborn.entity.Corythosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, cory.getVariantId()))];
                tooltip.add(key("corythosaurus.colours", Component.translatable("variant.prehistoricreborn.corythosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (cory.inBreedingColours()) tooltip.add(key("corythosaurus.breeding").withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            if (rex instanceof com.prehistoricreborn.entity.Edmontosaurus edmonto) {
                String[] names = com.prehistoricreborn.entity.Edmontosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, edmonto.getVariantId()))];
                tooltip.add(key("edmontosaurus.colours", Component.translatable("variant.prehistoricreborn.edmontosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (edmonto.combFlushed()) tooltip.add(key("edmontosaurus.comb").withStyle(ChatFormatting.LIGHT_PURPLE));
                if (data.getBoolean("EdmontoStandoff")) tooltip.add(key("edmontosaurus.standoff").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("EdmontoMigrating")) tooltip.add(key("edmontosaurus.migrating").withStyle(ChatFormatting.DARK_AQUA));
                if (edmonto.getTailScars() > 0) {
                    tooltip.add(key("edmontosaurus.scars", edmonto.getTailScars()).withStyle(ChatFormatting.DARK_RED));
                }
            }
            if (rex instanceof com.prehistoricreborn.entity.Lambeosaurus lambeo) {
                String[] names = com.prehistoricreborn.entity.Lambeosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, lambeo.getVariantId()))];
                tooltip.add(key("lambeosaurus.colours", Component.translatable("variant.prehistoricreborn.lambeosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (lambeo.isSentinel()) tooltip.add(key("lambeosaurus.sentinel").withStyle(ChatFormatting.AQUA));
            }
            if (rex instanceof com.prehistoricreborn.entity.herbivore.HadrosaurDinosaur) {
                if (data.getBoolean("Stampede")) tooltip.add(key("hadrosaur.stampede").withStyle(ChatFormatting.RED));
                if (data.getBoolean("Winded")) tooltip.add(key("hadrosaur.winded").withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Mixed")) tooltip.add(key("hadrosaur.mixed_herd").withStyle(ChatFormatting.DARK_GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur) {
                if (data.contains("Friend")) tooltip.add(key("herbivore.friend", data.getString("Friend")).withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("Leader")) tooltip.add(key("herbivore.leader").withStyle(ChatFormatting.YELLOW));
            }
            if (rex instanceof com.prehistoricreborn.entity.Brachiosaurus brachio) {
                String colours = com.prehistoricreborn.entity.Brachiosaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Brachiosaurus.VARIANT_NAMES.length - 1, brachio.getVariantId()))];
                tooltip.add(key("brachiosaurus.colours", Component.translatable("variant.prehistoricreborn.brachiosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
            }
            if (rex instanceof com.prehistoricreborn.entity.Diplodocus diplo) {
                String colours = com.prehistoricreborn.entity.Diplodocus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Diplodocus.VARIANT_NAMES.length - 1, diplo.getVariantId()))];
                tooltip.add(key("diplodocus.colours", Component.translatable("variant.prehistoricreborn.diplodocus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (diplo.isHidden()) tooltip.add(key("diplodocus.hiding").withStyle(ChatFormatting.DARK_GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.Ankylodocus ankydoc) {
                String colours = com.prehistoricreborn.entity.Ankylodocus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Ankylodocus.VARIANT_NAMES.length - 1, ankydoc.getVariantId()))];
                tooltip.add(key("ankylodocus.colours", Component.translatable("variant.prehistoricreborn.ankylodocus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (ankydoc.isSwingingClub()) tooltip.add(key("ankylodocus.swinging").withStyle(ChatFormatting.RED));
                else if (ankydoc.inClubStance()) tooltip.add(key("ankylodocus.stance").withStyle(ChatFormatting.GOLD));
            }
            if (rex instanceof com.prehistoricreborn.entity.Mamenchisaurus mamen) {
                String colours = com.prehistoricreborn.entity.Mamenchisaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Mamenchisaurus.VARIANT_NAMES.length - 1, mamen.getVariantId()))];
                tooltip.add(key("mamenchisaurus.colours", Component.translatable("variant.prehistoricreborn.mamenchisaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (mamen.isStampeding()) tooltip.add(key("mamenchisaurus.stampede").withStyle(ChatFormatting.RED));
                if (mamen.isSheltered()) tooltip.add(key("mamenchisaurus.sheltered").withStyle(ChatFormatting.DARK_GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.Nigersaurus niger) {
                String colours = com.prehistoricreborn.entity.Nigersaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Nigersaurus.VARIANT_NAMES.length - 1, niger.getVariantId()))];
                tooltip.add(key("nigersaurus.colours", Component.translatable("variant.prehistoricreborn.nigersaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Mowing")) tooltip.add(key("nigersaurus.mowing").withStyle(ChatFormatting.GREEN));
                if (data.getInt("TeethShed") > 0) tooltip.add(key("nigersaurus.teeth", data.getInt("TeethShed")).withStyle(ChatFormatting.GRAY));
            }
            if (rex instanceof com.prehistoricreborn.entity.Dreadnoughtus dread) {
                String colours = com.prehistoricreborn.entity.Dreadnoughtus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Dreadnoughtus.VARIANT_NAMES.length - 1, dread.getVariantId()))];
                tooltip.add(key("dreadnoughtus.colours", Component.translatable("variant.prehistoricreborn.dreadnoughtus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (!dread.isBaby()) tooltip.add(key("dreadnoughtus.fears_nothing").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("FeedingBout")) tooltip.add(key("dreadnoughtus.feeding").withStyle(ChatFormatting.GREEN));
                if (dread.isDisplaying()) tooltip.add(key("dreadnoughtus.display").withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            if (rex instanceof com.prehistoricreborn.entity.Dimetrodon dimetro) {
                String colours = com.prehistoricreborn.entity.Dimetrodon.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Dimetrodon.VARIANT_NAMES.length - 1, dimetro.getVariantId()))];
                tooltip.add(key("dimetrodon.colours", Component.translatable("variant.prehistoricreborn.dimetrodon." + colours))
                        .withStyle(ChatFormatting.GRAY));
                tooltip.add(key("dimetrodon.synapsid").withStyle(ChatFormatting.DARK_GRAY));
                float w = dimetro.getWarmth();
                int pct = Math.round(w * 100.0F);
                if (w < com.prehistoricreborn.entity.Dimetrodon.COLD) tooltip.add(key("dimetrodon.cold", pct).withStyle(ChatFormatting.AQUA));
                else if (w > com.prehistoricreborn.entity.Dimetrodon.HOT) tooltip.add(key("dimetrodon.hot", pct).withStyle(ChatFormatting.GOLD));
                else tooltip.add(key("dimetrodon.warm", pct).withStyle(ChatFormatting.YELLOW));
                if (dimetro.isBasking()) tooltip.add(key("dimetrodon.basking").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("DimetroHuddle")) tooltip.add(key("dimetrodon.huddling").withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("DimetroLurk")) tooltip.add(key("dimetrodon.lurking").withStyle(ChatFormatting.DARK_AQUA));
                if (data.getBoolean("DimetroDark")) tooltip.add(key("dimetrodon.lurking_dark").withStyle(ChatFormatting.DARK_PURPLE));
                if (dimetro.isDisplaying()) tooltip.add(key("dimetrodon.display").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Camarasaurus camara) {
                String colours = com.prehistoricreborn.entity.Camarasaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Camarasaurus.VARIANT_NAMES.length - 1, camara.getVariantId()))];
                tooltip.add(key("camarasaurus.colours", Component.translatable("variant.prehistoricreborn.camarasaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Migrating")) tooltip.add(key("camarasaurus.migrating").withStyle(ChatFormatting.AQUA));
                if (data.getBoolean("Hiding")) tooltip.add(key("camarasaurus.hiding").withStyle(ChatFormatting.DARK_GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.Apatosaurus apato) {
                String colours = com.prehistoricreborn.entity.Apatosaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Apatosaurus.VARIANT_NAMES.length - 1, apato.getVariantId()))];
                tooltip.add(key("apatosaurus.colours", Component.translatable("variant.prehistoricreborn.apatosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Stampede")) tooltip.add(key("apatosaurus.stampede").withStyle(ChatFormatting.RED));
                if (data.getBoolean("Mourning")) tooltip.add(key("apatosaurus.mourning").withStyle(ChatFormatting.DARK_AQUA));
                if (data.getBoolean("Wounded")) tooltip.add(key("apatosaurus.wounded").withStyle(ChatFormatting.GOLD));
            }
            if (rex instanceof com.prehistoricreborn.entity.sauropod.SauropodDinosaur sauropod && sauropod.isRearing()) {
                tooltip.add(key("sauropod.reared").withStyle(ChatFormatting.YELLOW));
            }
            if (rex instanceof com.prehistoricreborn.entity.Mosasaurus mosa) {
                String colours = com.prehistoricreborn.entity.Mosasaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Mosasaurus.VARIANT_NAMES.length - 1, mosa.getVariantId()))];
                tooltip.add(key("mosasaurus.colours", Component.translatable("variant.prehistoricreborn.mosasaurus." + colours)).withStyle(ChatFormatting.GRAY));
            }
            if (rex instanceof com.prehistoricreborn.entity.Dunkleosteus dunk) {
                String colours = com.prehistoricreborn.entity.Dunkleosteus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Dunkleosteus.VARIANT_NAMES.length - 1, dunk.getVariantId()))];
                tooltip.add(key("dunkleosteus.colours", Component.translatable("variant.prehistoricreborn.dunkleosteus." + colours)).withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("DunkLurk")) tooltip.add(key("dunkleosteus.lurking").withStyle(ChatFormatting.DARK_AQUA));
                if (data.getBoolean("DunkBolus")) tooltip.add(key("dunkleosteus.digesting").withStyle(ChatFormatting.GOLD));
            }
            if (rex instanceof com.prehistoricreborn.entity.marine.MarineAnimal sea) {
                if (data.contains("Held")) tooltip.add(key("marine.holding", data.getString("Held")).withStyle(ChatFormatting.RED));
                if (sea.isStranded()) tooltip.add(key("marine.stranded").withStyle(ChatFormatting.GOLD));
                else if (data.contains("Air") && sea.breathesAir() && data.getFloat("Air") < 0.999F)
                    tooltip.add(key("marine.breath", Math.round(data.getFloat("Air") * 100.0F) + "%").withStyle(ChatFormatting.AQUA));
            }
            if (data.contains("GScale")) {
                tooltip.add(key("genes", pct(data.getFloat("GScale")), pct(data.getFloat("GDamage")),
                        pct(data.getFloat("GHealth")), pct(data.getFloat("GSpeed"))).withStyle(ChatFormatting.DARK_AQUA));
            }
        }

        /** A small pet: who tamed it, its orders and what it carries; wild, what it likes to eat (its favourite foods). */
        private static void petLines(ITooltip tooltip, com.prehistoricreborn.entity.pet.SmallPetDinosaur pet, CompoundTag data) {
            if (pet.isTame()) {
                String owner = data.contains("PetOwner") ? data.getString("PetOwner") : pet.getOwnerName();
                tooltip.add(key("pet.tamed_by", owner.isEmpty() ? "?" : owner).withStyle(ChatFormatting.GOLD));
                tooltip.add(key("pet.mode." + pet.getMode().key()).withStyle(ChatFormatting.GRAY));
                if (pet.isCarrying()) tooltip.add(key("pet.carrying", pet.getHeldItem().getHoverName()).withStyle(ChatFormatting.GRAY));
                return;
            }
            java.util.List<net.minecraft.world.item.Item> likes = pet.diet().favourites();
            if (likes.isEmpty()) return;
            MutableComponent names = Component.empty();
            for (int i = 0; i < likes.size(); i++) {
                if (i > 0) names.append(", ");
                names.append(Component.translatable(likes.get(i).getDescriptionId()));
            }
            tooltip.add(key("pet.wild_likes", names).withStyle(ChatFormatting.GREEN));
            if (pet.isCarrying()) tooltip.add(key("pet.carrying", pet.getHeldItem().getHoverName()).withStyle(ChatFormatting.GRAY));
        }

        /** A gene as +/- percent against the species' normal ("+8%", "-5%", "0%"). */
        private static String pct(float multiplier) {
            int p = Math.round((multiplier - 1.0F) * 100.0F);
            return (p > 0 ? "+" : "") + p + "%";
        }

        @Override
        public ResourceLocation getUid() {
            return DINOSAUR;
        }
    }

    // =============================================================================================== eggs

    public enum EggProvider implements IBlockComponentProvider {
        INSTANCE;

        /**
         * An egg cracks one stage on 1 in 4 of its random ticks (three stages, then it hatches). With the default random
         * tick speed (3 per chunk section of 4096 blocks) a block is ticked about every 1365 game ticks: about 4.5
         * minutes a stage on average.
         */
        private static final int TICKS_PER_STAGE = 4 * 4096 / 3;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            BlockState state = accessor.getBlockState();
            if (!(state.getBlock() instanceof IndominusEggBlock) || !state.hasProperty(IndominusEggBlock.HATCH)) return;
            int stage = state.getValue(IndominusEggBlock.HATCH);         // 0, 1, 2 cracks; the next step hatches
            int left = 3 - stage;
            tooltip.add(key("egg.stage", stage, 3).withStyle(ChatFormatting.YELLOW));
            tooltip.add(key("egg.time", Math.max(1, Math.round(left * TICKS_PER_STAGE / 1200.0F))).withStyle(ChatFormatting.GRAY));
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            String path = id.getPath();
            if (path.endsWith("_egg")) {
                Reproduction r = Reproduction.of(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), path.substring(0, path.length() - 4)));
                tooltip.add((r.hasSexes() ? key("egg.sex_random") : key("sex.none")).withStyle(ChatFormatting.GRAY));
            }
        }

        @Override
        public ResourceLocation getUid() {
            return EGG;
        }
    }

    // =============================================================================================== machines

    public enum MachineProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            if (!(accessor.getBlockEntity() instanceof LabMachineBlockEntity be)) return;
            data.putInt("Status", be.data.get(12));
            data.putInt("Max", be.data.get(5));
            ListTag lanes = new ListTag();
            for (int lane = 0; lane < Math.max(1, be.kind.lanes); lane++) {
                CompoundTag l = new CompoundTag();
                l.putInt("Progress", be.data.get(lane));
                l.putInt("Temp", be.data.get(6 + lane));
                lanes.add(l);
            }
            data.put("Lanes", lanes);
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            if (!(accessor.getBlockEntity() instanceof LabMachineBlockEntity be)) return;
            CompoundTag data = accessor.getServerData();
            if (!data.contains("Status")) return;
            int status = data.getInt("Status"), max = data.getInt("Max");
            ListTag lanes = data.getList("Lanes", Tag.TAG_COMPOUND);
            if (be.kind == MachineKind.INCUBATOR) {
                for (int lane = 0; lane < Math.min(5, lanes.size()); lane++) {
                    ItemStack egg = be.shownEgg(lane);
                    if (egg.isEmpty()) continue;
                    CompoundTag l = lanes.getCompound(lane);
                    int progress = l.getInt("Progress"), temp = l.getInt("Temp");
                    MutableComponent line = Component.literal((lane + 1) + ". ").append(egg.getHoverName());
                    DinoDNA dna = DinoDNA.of(egg);
                    ResourceLocation species = dna != null ? dna.species() : speciesOfEgg(egg);
                    if (egg.is(com.prehistoricreborn.registry.ModItems.HATCHED_EGG.get())) {
                        line.append(key("incubator.ready").withStyle(ChatFormatting.GREEN));
                    } else {
                        Reproduction r = species != null ? Reproduction.of(species) : Reproduction.SEXUAL;
                        line.append(" - ").append(r.hasSexes() ? (temp > 50 ? key("sex.male").withStyle(ChatFormatting.AQUA)
                                : key("sex.female").withStyle(ChatFormatting.LIGHT_PURPLE)) : key("sex.none").withStyle(ChatFormatting.GRAY));
                        if (progress > 0 && max > 0) line.append(key("time_left", time(max - progress)).withStyle(ChatFormatting.GRAY));
                    }
                    tooltip.add(line);
                }
            } else if (status == LabMachineBlockEntity.WORKING && max > 0) {
                int longest = 0;
                for (int lane = 0; lane < lanes.size(); lane++) {
                    int p = lanes.getCompound(lane).getInt("Progress");
                    if (p > 0) longest = Math.max(longest, max - p);
                }
                tooltip.add(Component.translatable("gui.prehistoricreborn.lab.screen.working", time(longest)).withStyle(ChatFormatting.GREEN));
                return;
            }
            if (status != LabMachineBlockEntity.WORKING && status >= 0 && status < LabMachineBlockEntity.STATUS_KEYS.length) {
                ChatFormatting colour = status == LabMachineBlockEntity.IDLE ? ChatFormatting.GRAY
                        : status == LabMachineBlockEntity.PAUSED ? ChatFormatting.GOLD : ChatFormatting.RED;
                tooltip.add(Component.translatable("gui.prehistoricreborn.lab.status." + LabMachineBlockEntity.STATUS_KEYS[status]).withStyle(colour));
            }
        }

        /** A nest egg (a dinosaur egg block item): its species from its id ("..._egg"). */
        private static ResourceLocation speciesOfEgg(ItemStack egg) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(egg.getItem());
            String path = id.getPath();
            return path.endsWith("_egg") ? ResourceLocation.fromNamespaceAndPath(id.getNamespace(), path.substring(0, path.length() - 4)) : null;
        }

        @Override
        public ResourceLocation getUid() {
            return MACHINE;
        }
    }
}
