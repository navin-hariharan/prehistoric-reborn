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
import snownee.jade.api.ui.BoxStyle;
//#if MC < 260100
import snownee.jade.api.ui.IElementHelper;
//#endif

/**
 * Jade support (optional: this class is only loaded by Jade). Every animal's lines go through {@link JadeLines}: compact
 * by default (sex and age, owner, one or two pressing states), everything below with Jade's detail key (Shift); every
 * row wrapped at {@link JadeLines#WRAP} px (tools/qa/jade_audit.py checks all 125 animals). What it can tell about:
 * <ul>
 *   <li><b>a dinosaur</b> - male / female (or no sex, for the species that lay alone), baby (and how long until it is
 *       grown) or adult, and its inherited genes (size, strength, health, speed); a Velociraptor its colours, who it
 *       imprinted on, and whether it is restless or has turned on its trainer; a Baryonyx its colours, whether it is
 *       fishing, and whose killing of a packmate it is avenging; a Giganotosaurus its colours; a Carcharodontosaurus its
 *       colours, its Bloodrage, whether it is in a killing frenzy and whether it is following a wounded quarry's blood
 *       trail; a Raphus rex its colours and
 *       whether it is putting on its feather display; a Spinosaurus its colours and whether
 *       it lies in wait under the water; an Achillobator its colours, whether it leads its pack, is in a dominance
 *       fight or shows off its feathers; a Titanis its colours, its hunting partner, its part in the pair's hunt (flushing
 *       the quarry, waiting in ambush, lying in the long grass), whether it shows off its crest and wings, is slamming its
 *       prey or skipping back between flurries; a Chilesaurus its colours, whether it is bluffing a small hunter and how big
 *       its herd is; a Mussaurus its colours, whether it is a hatchling (on all fours), a juvenile or an adult, the size of its
 *       creche, cohort or herd and whether it is rearing up to fight; a Troodon its colours, whether it sleeps the day away, broods its clutch or
 *       backs off while its venom works, and its pack; a Coelurus its colours, whether it is darting away or waiting at a kill, and
 *       how many of its kind are about;  *       how many of its kind are about; an Alvarezsaurus its colours, whether it is bolting or digging for insects, and
 *       the size of its flock; a Spinoraptor its colours, whether it shows its sail or is fishing, and whether
 *       it is content with its kind about, alone, or agitated after too long alone; a Pteranodon its colours, who tamed it, saddle, flight stamina and what it
 *       is carrying off; a Quetzalcoatlus its colours and whether it is stalking, swallowing its prey whole, putting on
 *       its crest display, riding a thermal, soaring or diving at an aircraft; a Zhenyuanopterus its colours, its flight
 *       stamina and whether it is fishing (wading, sweeping its jaws), floating on the water or perched; a Dimorphodon its colours, its flight stamina, whether it clings to a perch, is mobbing someone
 *       with its flock or has been knocked out of the sky; a Ludodactylus its colours, its flight stamina, whether it is
 *       coughing up a leaf, putting on its crest display, perched, soaring, diving or mobbing someone with its colony; a Cearadactylus its colours, its flight stamina, whether it is
 *       perched, skimming for fish or mobbing someone with its colony; a Rugops its colours, whether it shows its face, is stealing a
 *       kill or is sizing up its quarry; a Carnotaurus its colours, whether it has
 *       a hunting partner and whether its skin is camouflaged right now; a Metriacanthosaurus its colours, whether its
 *       ridge is raised or it is in a head-shoving contest, and whether it holds a territory; an Allosaurus its colours, how many others it
 *       is hunting with, whether it is hanging back for its wounded quarry to bleed, and whether it limps; a Ceratosaurus
 *       its colours and whether it lies in wait in the water, is fishing or stampeding; a Smilodon its coat, the size
 *       of its pride, a broken sabre, and whether it lies in wait or has prey pinned; a Hyaenodon its coat, its pack
 *       and its place in the pecking order, and whose kill it is mobbing; a Postosuchus its skin, that it is a croc-line archosaur, its
 *       scent marks, whether it is reared up, fighting a rival for dominance, shaking prey, lying in wait, or parched; a Guanlong its colours, whether it
 *       shows its crest or has cracked it, and how many of its grown family are close; a Majungasaurus its colours, whether
 *       it lies in wait, holds its prey, shows its horn or hunts its own kind; a Herrerasaurus its colours and
 *       whether it lies in wait in cover or has prey in its jaw grip; a Suchomimus its colours and whether it is
 *       fishing or watching from the shallows; a small pet (Oviraptor, Compsognathus...) who
 *       tamed it, its orders (following / sitting / wandering) and what it carries - or, wild, what it likes to eat; a
 *       Compsognathus its colours and, wild, how big its pack is; a Segisaurus its colours, its wild flock, and whether
 *       it is sand-bathing, digging, sheltering from the midday heat or panting in it; a Microceratus its colours, its herd and whether it is
 *       hiding or running rings round an attacker; a Microraptor its colours and whether it rides on
 *       its owner's shoulder, glides, climbs or roosts up in a tree; a Protoceratops its colours, its sex (a male's big
 *       frill), whether it is digging and whether it has a raptor locked in its beak; a Hypsilophodon its colours, how big its wild herd
 *       is, whether it is the herd's lookout and whether it is leading its owner home; an Othnielia its colours, its wild herd,
 *       whether it keeps near the giants, whether it is the herd's sentinel and whether it keeps the night watch; a Leaellynasaura its colours, how
 *       big its wild clan is and whether it is the clan's matriarch or its sentry; a Leptictidium its colours, whether it is up on
 *       its hind legs (watching, or pointing out a hidden danger) and whether it is snuffling in the litter; a Dodo its colours,
 *       its wild flock, whether it is flapping its wings in display, whether it carries something to plant, how much it has
 *       planted and whether a tamed female is well fed (laying); a Kairuku its plumage
 *       and whether it is brooding its egg, huddling or tobogganing; a herbivore who it imprinted on and whether
 *       it leads its herd; a Triceratops its colours and whether it is sick; a Gallimimus its colours and whether it is stampeding; an Ornithomimus its colours, whether it is in its wing display and whether it is fleeing; an Ankylosaurus its colours and whether it is hunkered down, on its back, stampeding or in a club contest; a Pachycephalosaurus its colours, whether it is ramming (a charge, or a door it is battering down), pushing a door open, listening to a loud noise or in a head-butting contest, and whom it holds a grudge against; a Stegosaurus its colours, whether it
 *       is sick and whether its plates are flushed (alarmed); a Sinoceratops its colours, whether it is stampeding, in a
 *       calf ring, curious about a player, calmed (fed) or in a mixed herd, and whether it trusts the player looking at
 *       it; an Arsinoitherium its colours, its horns (a big male's, a male's or a female's smaller ones) and whether it
 *       is in a horn contest, clashing horns, bellowing, wading or wallowing; a Woolly Mammoth its coat, bull or cow, its tusks (small / long / huge), whether it is the herd's matriarch,
 *       its owner (or the friend it imprinted on), saddled, staying, carrying something in its trunk, mourning, sweeping
 *       snow, suffering in the heat, in a calf ring; a Chasmosaurus its colours, its brow horns (short / medium / long) and whether it is displaying (frill
 *       flushed), bluff-charging, in a frill contest or locking horns, courting, in a calf ring or a mixed herd;
 *       a Deinotherium its hide, whether a bull is in musth, whether it wears a coat of mud or dust, and whether it is
 *       stripping bark, pulling down a branch, bathing, warning (ears spread) or ringing its calves;
 *       an Elasmotherium its coat, its horn (a bull's long, a cow's short), whether it is squaring up, charging, in a horn
 *       duel or sweeping snow aside to graze, whether it overheats, and whether it is tamed (by whom; staying; saddled) or
 *       how far its imprinted friend has won its trust;
 *       a Paraceratherium its coat, who tamed it and its orders (and saddled; or its bond with the player it imprinted on), and
 *       whether it is necking with a rival, guarding its calf (a calf: sheltering under its mother), in a mother's
 *       fury or taking a dust bath;
 *       a Megatherium its coat and whether it is reared up (a display, a fight or claiming a carcass), taking a
 *       predator's kill (from whom) and whether it is in its insect rage;
 *       a Styracosaurus its colours, whether it stands in a calf ring
 *       and whether it has joined a mixed herd; a duck-bill (Parasaurolophus...) whether
 *       it is stampeding or worn out and whether it runs with another species' herd, a Parasaurolophus its colours, a
 *       Corythosaurus its colours and whether a male is in his breeding colours, an Edmontosaurus its colours, whether a
 *       male's comb is flushed, whether its herd is in a stand-off or migrating, and how many tail bites it has survived; a Lambeosaurus its colours and whether it is standing sentinel for its herd; a Brachiosaurus its colours; an Apatosaurus its colours and whether it is stampeding, mourning or badly wounded (stroke it); a Camarasaurus its colours, whether it is migrating with its herd and whether a calf is hiding; a Dreadnoughtus its colours, that a grown one fears nothing, whether it is in a feeding bout and whether a male is displaying his throat sac; a Patagotitan its colours, that a grown one is the biggest animal of all, whether its herd is on a trek, whether a calf is hiding under the trees and whether it is giving its infrasound call
 *       (any sauropod: whether it is reared up); a Nigersaurus its colours, whether it is mowing and how many rows of teeth it has shed; a Diplodocus its colours and whether a hatchling is hiding in the forest; an Ankylodocus its colours and whether it has squared up side-on to swing its club (or is swinging it); a Mamenchisaurus its colours, whether the herd is stampeding and whether a calf is sheltering under an adult; a Therizinosaurus its colours and whether it has lost track of what it is
 *       after (keep still!); a Dimetrodon (a synapsid, not a dinosaur) its colours, how warm it is (cold and sluggish,
 *       warm, or warmed up and fast), and whether it is basking, huddling, lying in wait or showing its sail; a
 *       Deinosuchus (a crocodilian, not a dinosaur) its hide, whether it is lying in wait in the water, basking, bellowing,
 *       carrying a hatchling or guarding its nest, what it holds in its jaws and whether it is in a death roll; a Mosasaurus its colours; a Dunkleosteus its colours, whether it is lying in wait and whether
 *       it is digesting a meal (it will cough up the bones); a Livyatan its colours, whether it is echolocating and whether its
 *       clicks have located YOU; any swimmer
 *       (MarineAnimal) what it holds in its jaws, whether it is stranded and how much breath it has left;</li>
 *   <li><b>a dinosaur egg</b> - how far it has cracked and about how long until it hatches, and what the hatchling
 *       will be (male or female, or no sex);</li>
 *   <li><b>a lab machine</b> - what it is doing (or what it needs) and the time left; each lane with its items and a
 *       progress bar (the sequencer's three; the incubator's eggs, each with the sex its temperature gives); then the
 *       icons of everything else in it and of what came out.</li>
 * </ul>
 * Every number that only the server knows (an animal's age and genes, a machine's progress) is sent by the data
 * providers; the rest is read on the client.
 */
@WailaPlugin
public class PrehistoricJadePlugin implements IWailaPlugin {
    public static final ResourceLocation DINOSAUR = id("dinosaur");
    public static final ResourceLocation EGG = id("egg");
    public static final ResourceLocation MACHINE = id("machine");
    public static final ResourceLocation MACHINE_ITEMS = id("machine_items");

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, path);
    }

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerEntityDataProvider(DinosaurProvider.INSTANCE, IndominusRex.class);
        registration.registerBlockDataProvider(MachineProvider.INSTANCE, LabMachineBlockEntity.class);
        // the machine tooltip lists the slots itself (labelled, by lane): no second, generic item list
        registration.registerItemStorage(NoItemStorage.INSTANCE, LabMachineBlockEntity.class);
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

    // =============================================================================================== dinosaurs

    public enum DinosaurProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
        INSTANCE;

        @Override
        public void appendServerData(CompoundTag data, EntityAccessor accessor) {
            if (!(accessor.getEntity() instanceof IndominusRex rex)) return;
            data.putBoolean("Female", rex.isFemale());
            data.putInt("Age", rex.getAge());
            rex.jadeServerData(data);   // the animal's own extras (IndominusRex#jadeServerData)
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
            if (rex instanceof com.prehistoricreborn.entity.Carcharodontosaurus carcha) data.putBoolean("CarchaBlood", carcha.isFollowingBlood());
            if (rex instanceof com.prehistoricreborn.entity.Spinoraptor spinor) {
                if (spinor.isFishing()) data.putBoolean("Fishing", true);
                data.putInt("SpinorKin", spinor.companions());
                data.putInt("SpinorAlone", spinor.lonelySeconds());
            }
            if (rex instanceof com.prehistoricreborn.entity.Carnotaurus carno) data.putBoolean("Paired", carno.hasPartner());
            if (rex instanceof com.prehistoricreborn.entity.Rugops rugops) {
                if (rugops.isStealing()) data.putBoolean("RugopsStealing", true);
                if (rugops.isSizingUp()) data.putBoolean("RugopsSizingUp", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Allosaurus allo) {
                data.putInt("AlloGroup", allo.huntingGroupSize());
                if (allo.isWaitingForBleed()) data.putBoolean("AlloWaiting", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Metriacanthosaurus metria) {
                if (metria.isContesting()) data.putBoolean("MetriaContest", true);
                if (metria.getHome() != null) data.putBoolean("MetriaHome", true);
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
            if (rex instanceof com.prehistoricreborn.entity.Guanlong guan && !guan.isBaby()) data.putInt("GuanFamily", guan.familyNear() - 1);
            if (rex instanceof com.prehistoricreborn.entity.Herrerasaurus herrera) {
                if (herrera.isLurking()) data.putBoolean("HerreraLurking", true);
                if (herrera.isGripping()) data.putBoolean("HerreraGripping", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Proceratosaurus procera) {
                if (procera.isDisplaying()) data.putBoolean("ProceraDisplay", true);
                data.putInt("ProceraGroup", procera.groupSize());
            }
            if (rex instanceof com.prehistoricreborn.entity.Chilesaurus chile) {
                if (chile.isBluffing()) data.putBoolean("ChileBluff", true);
                data.putInt("ChileHerd", chile.herdSize(14.0D));
            }
            if (rex instanceof com.prehistoricreborn.entity.Mussaurus muss) {
                if (muss.isDisplaying()) data.putBoolean("MussRearing", true);
                data.putInt("MussStage", muss.isHatchling() ? 0 : muss.isJuvenile() ? 1 : 2);
                data.putInt("MussGroup", muss.groupSize());
            }
            if (rex instanceof com.prehistoricreborn.entity.Troodon troo) {
                if (troo.isBrooding()) data.putBoolean("TrooBrooding", true);
                if (troo.isBackingOff()) data.putBoolean("TrooBackOff", true);
                data.putInt("TrooGroup", troo.groupSize());
            }
            if (rex instanceof com.prehistoricreborn.entity.Coelurus coel) {
                if (coel.isDarting()) data.putBoolean("CoelDarting", true);
                if (coel.isWaitingAtKill()) data.putBoolean("CoelWaiting", true);
                data.putInt("CoelGroup", coel.groupSize());
            }
            if (rex instanceof com.prehistoricreborn.entity.Majungasaurus majunga) {
                if (majunga.isLurking()) data.putBoolean("MajungaLurking", true);
                if (majunga.isGripping()) data.putBoolean(majunga.isLatched() ? "MajungaLatched" : "MajungaPinning", true);
                if (majunga.isDisplaying()) data.putBoolean("MajungaDisplay", true);
                if (majunga.isHuntingKin()) data.putBoolean("MajungaCannibal", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Alvarezsaurus alva) {
                if (alva.isBolting()) data.putBoolean("AlvaBolting", true);
                if (alva.isDigging()) data.putBoolean("AlvaDigging", true);
                data.putInt("AlvaGroup", alva.groupSize());
            }
            if (rex instanceof com.prehistoricreborn.entity.Smilodon smilo) {
                if (smilo.isLurking()) data.putBoolean("SmiloLurking", true);
                if (smilo.isPinning()) data.putBoolean("SmiloPinning", true);
                data.putInt("SmiloPride", smilo.prideSize());
            }
            if (rex instanceof com.prehistoricreborn.entity.Titanis ti) {
                if (ti.getPartner() != null) data.putBoolean("TitanisPaired", true);
                if (ti.isRetreatingFromQuarry()) data.putBoolean("TitanisBackOff", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Hyaenodon hy) {
                data.putInt("HyaenoPack", hy.packSize());
                data.putInt("HyaenoRank", hy.rankInPack());
                if (hy.getMobbing() != null) data.putString("HyaenoMobbing", hy.getMobbing().speciesLabel());
            }
            if (rex instanceof com.prehistoricreborn.entity.Postosuchus posto) {
                data.putInt("PostoMarks", posto.markCount());
                data.putInt("PostoParched", posto.getParched());
                if (posto.isRearing()) data.putBoolean("PostoRearing", true);
                if (posto.isGripping()) data.putBoolean("PostoGripping", true);
                if (posto.isLurking()) data.putBoolean("PostoLurking", true);
                if (posto.getRival() != null) data.putString("PostoRival", posto.getRival().speciesLabel());
            }
            if (rex instanceof com.prehistoricreborn.entity.pet.SmallPetDinosaur pet && pet.isTame()) {
                net.minecraft.world.entity.LivingEntity owner = pet.getOwner();
                data.putString("PetOwner", owner != null ? owner.getName().getString() : pet.getOwnerName());
            }
            if (rex instanceof com.prehistoricreborn.entity.Compsognathus compy) data.putInt("Pack", compy.getPackSize());
            if (rex instanceof com.prehistoricreborn.entity.Segisaurus segi) {
                data.putInt("SegiFlock", segi.getFlockSize());
                if (segi.isSheltering()) data.putBoolean("SegiShelter", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Microceratus mc) data.putInt("Herd", mc.getHerdSize());
            if (rex instanceof com.prehistoricreborn.entity.Microraptor micro) data.putBoolean("MicroRoosting", micro.isRoosting());
            if (rex instanceof com.prehistoricreborn.entity.Protoceratops proto && proto.getRaptorsRepelled() > 0) {
                data.putInt("ProtoRepelled", proto.getRaptorsRepelled());
            }
            if (rex instanceof com.prehistoricreborn.entity.Hypsilophodon hypsi && rex.getClass() == com.prehistoricreborn.entity.Hypsilophodon.class) {
                data.putInt("HypsiHerd", hypsi.getHerdSize());
                if (hypsi.isGuiding()) data.putBoolean("HypsiGuiding", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Othnielia othn) {
                data.putInt("OthnHerd", othn.getHerdSize());
                if (!othn.isTame() && othn.nearestGiant(16.0D) != null) data.putBoolean("OthnGiants", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Dodo dodo) {
                data.putInt("DodoFlock", dodo.getFlockSize());
                data.putInt("DodoPlanted", dodo.plantedCount());
                if (dodo.isWellFed()) data.putBoolean("DodoWellFed", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Leaellynasaura leael) data.putInt("LeaelClan", leael.getHerdSize());
            if (rex instanceof com.prehistoricreborn.entity.Pteranodon ptero && ptero.getOwner() != null) {
                data.putString("Owner", ptero.getOwner().getName().getString());
            }
            if (rex instanceof com.prehistoricreborn.entity.mount.TamedFlier tf && tf.taming().owner() != null) {
                data.putString("Owner", tf.taming().owner().getName().getString());
            }
            if (rex instanceof com.prehistoricreborn.entity.Zhenyuanopterus zhen) {
                data.putInt("ZhenStamina", Math.round(zhen.getFlightStamina() * 100.0F));
                if (zhen.getPerch() != null) data.putBoolean("ZhenPerched", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Dimorphodon dimo) {
                data.putInt("DimoStamina", Math.round(dimo.getFlightStamina() * 100.0F));
                if (dimo.isStunned()) data.putBoolean("DimoStunned", true);
                if (dimo.getTarget() != null && dimo.isAngryAt(dimo.getTarget())) data.putString("DimoMobbing", dimo.getTarget().getName().getString());
            }
            if (rex instanceof com.prehistoricreborn.entity.Ludodactylus ludo) {
                data.putInt("LudoStamina", Math.round(ludo.getFlightStamina() * 100.0F));
                if (ludo.isPerched()) data.putBoolean("LudoPerched", true);
                if (ludo.getTarget() != null && ludo.isAngryAt(ludo.getTarget())) data.putString("LudoMobbing", ludo.getTarget().getName().getString());
            }
            if (rex instanceof com.prehistoricreborn.entity.Cearadactylus ceara) {
                data.putInt("CearaStamina", Math.round(ceara.getFlightStamina() * 100.0F));
                if (ceara.isPerched()) data.putBoolean("CearaPerched", true);
                if (ceara.getTarget() != null && ceara.isAngryAt(ceara.getTarget())) data.putString("CearaMobbing", ceara.getTarget().getName().getString());
            }
            if (rex instanceof com.prehistoricreborn.entity.herbivore.HerbivoreDinosaur herb) {
                if (herb.hasFriend()) data.putString("Friend", herb.getFriendName());
                if (!herb.isBaby() && herb.herdSize(32.0D) > 1 && herb.getHerdLeader() == null) data.putBoolean("Leader", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Triceratops trike && trike.isSick()) data.putBoolean("Sick", true);
            if (rex instanceof com.prehistoricreborn.entity.Gallimimus galli && galli.isStampeding()) data.putBoolean("Stampede", true);
            if (rex instanceof com.prehistoricreborn.entity.Ornithomimus orni && orni.isDisplaying()) data.putBoolean("OrniDisplay", true);
            if (rex instanceof com.prehistoricreborn.entity.Pachycephalosaurus pachy) {
                int barrier = pachy.getBarrierPhase();
                if (pachy.getContestPartner() != null) data.putBoolean("Contest", true);
                else if (barrier == com.prehistoricreborn.entity.anim.PachyRamAnim.LISTEN) data.putBoolean("Listening", true);
                else if (barrier == com.prehistoricreborn.entity.anim.PachyRamAnim.NUDGE) data.putBoolean("OpeningDoor", true);
                else if (barrier != com.prehistoricreborn.entity.anim.PachyRamAnim.NONE) data.putBoolean("RammingDoor", true);
                else if (pachy.isCharging()) data.putBoolean("Ramming", true);
                if (!pachy.getGrudgeName().isEmpty()) data.putString("Grudge", pachy.getGrudgeName());
                if (pachy instanceof com.prehistoricreborn.entity.Stygimoloch stygi) {
                    if (stygi.isRestless()) data.putBoolean("StygiRestless", true);
                    else if (stygi.isDisplaying()) data.putBoolean("StygiDisplay", true);
                }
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
            if (rex instanceof com.prehistoricreborn.entity.Tarbosaurus tarbo && tarbo.isOnTrail()) data.putBoolean("TarboTrail", true);
            if (rex instanceof com.prehistoricreborn.entity.Iguanodon iguano && iguano.isStandingTogether()) data.putBoolean("IguanoStand", true);
            if (rex instanceof com.prehistoricreborn.entity.Utahraptor utah) {
                if (utah.isTame() && utah.getOwner() != null) data.putString("UtahOwner", utah.getOwner().getName().getString());
                else if (utah.getFriendName() != null) data.putString("UtahFriend", utah.getFriendName());
            }
            if (rex instanceof com.prehistoricreborn.entity.Mammoth mammoth) {
                if (mammoth.isMourning()) data.putBoolean("MammothMourn", true);
                else if (mammoth.calfRing().isHolding()) data.putBoolean("Ring", true);
                else if (mammoth.isSweepingSnow()) data.putBoolean("MammothSweep", true);
                if (mammoth.isHot()) data.putBoolean("MammothHot", true);
                if (mammoth.isMatriarch()) data.putBoolean("MammothMatriarch", true);
                if (mammoth.isTame() && mammoth.getOwner() != null) data.putString("MammothOwner", mammoth.getOwner().getName().getString());
                else if (mammoth.hasFriend()) data.putString("MammothFriend", mammoth.getFriendName());
            }
            if (rex instanceof com.prehistoricreborn.entity.Elasmotherium elasmo) {
                if (elasmo.isWindingUp()) data.putBoolean("ElasmoWind", true);
                else if (elasmo.isCharging()) data.putBoolean("ElasmoCharge", true);
                else if (elasmo.inDuel()) data.putBoolean("ElasmoDuel", true);
                else if (elasmo.isDiggingSnow()) data.putBoolean("ElasmoDig", true);
                if (elasmo.overheated()) data.putBoolean("ElasmoHot", true);
                if (!elasmo.isTame() && elasmo.hasFriend()) {
                    data.putInt("ElasmoTrust", elasmo.getTrust());
                    data.putInt("ElasmoTrustNeeded", elasmo.getTrustNeeded());
                    data.putString("ElasmoFriend", elasmo.getFriendName());
                }
                if (elasmo.isTame()) {
                    net.minecraft.world.entity.player.Player owner = elasmo.getOwner();
                    data.putString("ElasmoOwner", owner != null ? owner.getName().getString() : elasmo.getFriendName());
                }
            }
            if (rex instanceof com.prehistoricreborn.entity.Arsinoitherium arsino) {
                if (arsino.isClashing()) data.putBoolean("ArsinoClash", true);
                else if (arsino.inContest()) data.putBoolean("ArsinoContest", true);
                else if (arsino.isBellowing()) data.putBoolean("ArsinoBellow", true);
                else if (arsino.isWallowing()) data.putBoolean(arsino.isInWater() ? "ArsinoWading" : "ArsinoWallow", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Megatherium mega) {
                data.putByte("MegaRear", mega.getRear());
                if (mega.isStealing()) {
                    data.putBoolean("MegaSteal", true);
                    if (mega.getStealFrom() != null) data.putString("MegaStealFrom", mega.getStealFrom().getName().getString());
                }
            }
            if (rex instanceof com.prehistoricreborn.entity.Chasmosaurus chasmo) {
                if (chasmo.isBluffing()) data.putBoolean("ChasmoBluff", true);
                else if (chasmo.isLockingHorns()) data.putBoolean("ChasmoLocked", true);
                else if (chasmo.inContest()) data.putBoolean("ChasmoContest", true);
                else if (chasmo.isCourting()) data.putBoolean("ChasmoCourt", true);
                else if (chasmo.calfRing().isHolding()) data.putBoolean("Ring", true);
                else if (chasmo.isFrillFlared()) data.putBoolean("ChasmoFlush", true);
                if (chasmo.inMixedHerd()) data.putBoolean("ChasmoMixed", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Deinotherium deino) {
                if (deino.isInMusth()) data.putBoolean("DeinoMusth", true);
                if (deino.isCoated()) data.putBoolean(deino.hasDustCoat() ? "DeinoDust" : "DeinoMud", true);
                byte task = deino.getTask();
                if (task == com.prehistoricreborn.entity.Deinotherium.TASK_STRIP) data.putBoolean("DeinoStrip", true);
                else if (task == com.prehistoricreborn.entity.Deinotherium.TASK_PULL) data.putBoolean("DeinoPull", true);
                else if (task == com.prehistoricreborn.entity.Deinotherium.TASK_BATHE) data.putBoolean("DeinoBathe", true);
                else if (deino.calfRing().isHolding()) data.putBoolean("Ring", true);
                else if (deino.isFrillFlared()) data.putBoolean("DeinoWarn", true);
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
            if (rex instanceof com.prehistoricreborn.entity.Paraceratherium paracer) {
                if (paracer.isNecking()) data.putBoolean("ParacerNecking", true);
                else if (paracer.isDustBathing()) data.putBoolean("ParacerDust", true);
                else if (paracer.isGuarding()) data.putBoolean("ParacerGuard", true);
                if (paracer.inFury()) data.putBoolean("ParacerFury", true);
                data.putInt("ParacerBond", paracer.getBond());
                net.minecraft.world.entity.player.Player owner = paracer.getOwnerPlayer();
                if (owner != null) data.putString("ParacerOwner", owner.getName().getString());
            }
            if (rex instanceof com.prehistoricreborn.entity.Vectipelta vecti) {
                if (vecti.isFlipped()) data.putBoolean("VectiFlipped", true);
                else if (vecti.isCrouched()) data.putBoolean("VectiCrouched", true);
                if (vecti.isFlankSwinging()) data.putBoolean("VectiSwing", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Nigersaurus niger) {
                if (niger.isMowing()) data.putBoolean("Mowing", true);
                data.putInt("TeethShed", niger.teethShed());
            }
            if (rex instanceof com.prehistoricreborn.entity.Dreadnoughtus dread && dread.isFeedingBout()) data.putBoolean("FeedingBout", true);
            if (rex instanceof com.prehistoricreborn.entity.Patagotitan patago) {
                if (patago.isMigrating()) data.putBoolean("PatagoTrek", true);
                if (patago.isHidden()) data.putBoolean("PatagoHidden", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Deinosuchus dsuch) {
                if (dsuch.getHeldPrey() != null) data.putString("DsuchHeld", dsuch.getHeldPrey().getName().getString());
                if (dsuch.getNestPos() != null) data.putBoolean("DsuchNest", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.Beelzebufo frog) {
                data.putInt("BeelzGroup", frog.groupSize());
                data.putInt("BeelzGrowth", Math.round(frog.growth() * 100.0F));
            }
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
                if (apato instanceof com.prehistoricreborn.entity.Brontosaurus bronto && bronto.isSparring()) data.putBoolean("Sparring", true);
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
            if (rex instanceof com.prehistoricreborn.entity.Livyatan livy) {
                if (livy.isEchoLocating()) data.putBoolean("LivyEcho", true);
                if (livy.isEchoContact(accessor.getPlayer())) data.putBoolean("LivyLocated", true);
            }
            if (rex instanceof com.prehistoricreborn.entity.marine.MarineAnimal sea) {
                data.putFloat("Air", sea.getMaxAirSupply() > 0 ? Math.max(0.0F, (float) sea.getAirSupply() / sea.getMaxAirSupply()) : 1.0F);
                if (sea.getHeldPrey() != null) data.putString("Held", sea.getHeldPrey().getDisplayName().getString());
            }
        }

        /**
         * Client: the sex and age row, then every line the animal has (collected below, in one list) laid out by
         * {@link JadeLines}: compact by default, the rest with Jade's detail key (Shift).
         */
        @Override
        public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
            if (!(accessor.getEntity() instanceof IndominusRex rex)) return;
            CompoundTag data = accessor.getServerData();
            java.util.List<Component> lines = new java.util.ArrayList<>();
            collect(lines::add, rex, data);
            JadeLines.emit(tooltip, head(rex, data), lines, accessor.showDetails());
        }

        /** "♀ Female · Adult", "♂ Male · Baby ⌛4:20", "No sex · Adult". */
        static MutableComponent head(IndominusRex rex, CompoundTag data) {
            boolean female = data.contains("Female") ? data.getBoolean("Female") : rex.isFemale();
            MutableComponent sex = !rex.reproduction().hasSexes() ? key("sex.none").withStyle(ChatFormatting.GRAY)
                    : female ? Component.literal("\u2640 ").append(key("sex.female")).withStyle(ChatFormatting.LIGHT_PURPLE)
                    : Component.literal("\u2642 ").append(key("sex.male")).withStyle(ChatFormatting.AQUA);
            MutableComponent age;
            if (rex.isBaby()) {
                int ticks = data.getInt("Age");                   // negative: ticks until grown up
                age = (ticks < 0 ? key("age.baby_grows", time(-ticks)) : key("age.baby")).withStyle(ChatFormatting.GREEN);
            } else {
                age = key("age.adult").withStyle(ChatFormatting.GRAY);
            }
            return Component.empty().append(sex).append(Component.literal(" \u00b7 ").withStyle(ChatFormatting.DARK_GRAY)).append(age);
        }

        /** Where {@link #collect} puts the lines (a plain list: {@link JadeLines} decides which show and where). */
        interface Out {
            void add(Component line);
        }

        /** Every line the animal has to say besides its sex and age, in its own order. */
        static void collect(Out tooltip, IndominusRex rex, CompoundTag data) {
            if (rex.reproduction() == Reproduction.SEX_CHANGING) tooltip.add(key("sex.can_change").withStyle(ChatFormatting.GRAY));
            {   // the animal's own lines (IndominusRex#jadeLines: the animals added from tools/new_species)
                java.util.List<Component> extra = new java.util.ArrayList<>();
                rex.jadeLines(data, extra);
                extra.forEach(tooltip::add);
            }
            if (data.contains("HuntQuarry")) {
                boolean spotted = data.getBoolean("HuntSpotted");
                String tactic = data.getString("HuntTactic");
                // "Chasing Steve" / "Stalking Steve"; with Jade's detail key also what it is doing about it ("Tactic: flanking left")
                tooltip.add(key(spotted ? "hunt.spotted" : "hunt.stalking", data.getString("HuntQuarry"))
                        .withStyle(spotted ? ChatFormatting.RED : ChatFormatting.YELLOW));
                if (spotted && !tactic.isEmpty()) tooltip.add(key("hunt.tactic", key("tactic." + tactic)).withStyle(ChatFormatting.RED));
            } else if (data.contains("HuntSearching")) {
                tooltip.add(key("hunt.searching", data.getString("HuntSearching")).withStyle(ChatFormatting.GOLD));
            }
            if (rex instanceof com.prehistoricreborn.entity.Velociraptor raptor) {
                if (rex.getClass() == com.prehistoricreborn.entity.Velociraptor.class) {   // (a raptor built on it: its own colours line)
                    String colours = com.prehistoricreborn.entity.Velociraptor.VARIANT_NAMES[Math.max(0, Math.min(3, raptor.getVariantId()))];
                    tooltip.add(key("raptor.colours", Component.translatable("variant.prehistoricreborn.velociraptor." + colours)).withStyle(ChatFormatting.GRAY));
                }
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
            if (rex instanceof com.prehistoricreborn.entity.Titanis ti) {
                String[] names = com.prehistoricreborn.entity.Titanis.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, ti.getVariantId()))];
                tooltip.add(key("titanis.colours", Component.translatable("variant.prehistoricreborn.titanis." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("TitanisPaired")) tooltip.add(key("titanis.paired").withStyle(ChatFormatting.GRAY));
                switch (ti.getRole()) {
                    case com.prehistoricreborn.entity.Titanis.ROLE_FLUSHER -> tooltip.add(key("titanis.flushing").withStyle(ChatFormatting.RED));
                    case com.prehistoricreborn.entity.Titanis.ROLE_AMBUSHER -> tooltip.add(key("titanis.ambushing").withStyle(ChatFormatting.GOLD));
                    case com.prehistoricreborn.entity.Titanis.ROLE_LURKING -> tooltip.add(key("titanis.lurking").withStyle(ChatFormatting.DARK_GREEN));
                    default -> { }
                }
                if (ti.isDisplaying()) tooltip.add(key("titanis.display").withStyle(ChatFormatting.RED));
                if (ti.isHoldingPrey()) tooltip.add(key("titanis.slamming").withStyle(ChatFormatting.YELLOW));
                if (data.getBoolean("TitanisBackOff")) tooltip.add(key("titanis.backing_off").withStyle(ChatFormatting.YELLOW));
            }
            if (rex instanceof com.prehistoricreborn.entity.Achillobator achillo) {
                String[] names = com.prehistoricreborn.entity.Achillobator.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, achillo.getVariantId()))];
                tooltip.add(key("achillobator.colours", Component.translatable("variant.prehistoricreborn.achillobator." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (achillo.isLeader()) tooltip.add(key("achillobator.leader").withStyle(ChatFormatting.GOLD));
                if (achillo.isFighting()) tooltip.add(key("achillobator.fighting").withStyle(ChatFormatting.YELLOW));
                else if (achillo.isDisplaying()) tooltip.add(key("achillobator.display").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Tarbosaurus tarbo) {
                String[] names = com.prehistoricreborn.entity.Tarbosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, tarbo.getVariantId()))];
                tooltip.add(key("tarbosaurus.colours", Component.translatable("variant.prehistoricreborn.tarbosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (tarbo.isGripping()) tooltip.add(key("tarbosaurus.gripping").withStyle(ChatFormatting.RED));
                else if (data.getBoolean("TarboTrail")) tooltip.add(key("tarbosaurus.trail").withStyle(ChatFormatting.DARK_RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Utahraptor utah) {
                String[] names = com.prehistoricreborn.entity.Utahraptor.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, utah.getVariantId()))];
                tooltip.add(key("utahraptor.colours", Component.translatable("variant.prehistoricreborn.utahraptor." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.contains("UtahOwner")) tooltip.add(key("utahraptor.owner", data.getString("UtahOwner")).withStyle(ChatFormatting.GREEN));
                else if (data.contains("UtahFriend")) tooltip.add(key("utahraptor.friend", data.getString("UtahFriend")).withStyle(ChatFormatting.AQUA));
                if (utah.isSaddled()) tooltip.add(key("utahraptor.saddled").withStyle(ChatFormatting.GRAY));
                if (utah.isSitting()) tooltip.add(key("utahraptor.staying").withStyle(ChatFormatting.GRAY));
                if (utah.isLeader()) tooltip.add(key("utahraptor.leader").withStyle(ChatFormatting.GOLD));
                if (utah.isPinning()) tooltip.add(key("utahraptor.pinning").withStyle(ChatFormatting.RED));
                else if (utah.isFighting()) tooltip.add(key("utahraptor.fighting").withStyle(ChatFormatting.YELLOW));
                else if (utah.isDisplaying()) tooltip.add(key("utahraptor.display").withStyle(ChatFormatting.RED));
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
            if (rex instanceof com.prehistoricreborn.entity.Carcharodontosaurus carcha) {
                String[] names = com.prehistoricreborn.entity.Carcharodontosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, carcha.getVariantId()))];
                tooltip.add(key("carcharodontosaurus.colours", Component.translatable("variant.prehistoricreborn.carcharodontosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (carcha.getBloodrage() > 0) {
                    tooltip.add(key("carcharodontosaurus.bloodrage", carcha.getBloodrage(), com.prehistoricreborn.entity.Carcharodontosaurus.MAX_RAGE)
                            .withStyle(ChatFormatting.DARK_RED));
                }
                if (carcha.isFrenzied()) tooltip.add(key("carcharodontosaurus.frenzy").withStyle(ChatFormatting.RED));
                if (data.getBoolean("CarchaBlood")) tooltip.add(key("carcharodontosaurus.following").withStyle(ChatFormatting.GOLD));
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
            if (rex instanceof com.prehistoricreborn.entity.Rugops rugops) {
                String[] names = com.prehistoricreborn.entity.Rugops.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, rugops.getVariantId()))];
                tooltip.add(key("rugops.colours", Component.translatable("variant.prehistoricreborn.rugops." + colours)).withStyle(ChatFormatting.GRAY));
                if (rugops.isFrillFlared()) tooltip.add(key("rugops.display").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("RugopsStealing")) tooltip.add(key("rugops.stealing").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("RugopsSizingUp")) tooltip.add(key("rugops.sizing_up").withStyle(ChatFormatting.RED));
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
            if (rex instanceof com.prehistoricreborn.entity.Metriacanthosaurus metria) {
                String[] names = com.prehistoricreborn.entity.Metriacanthosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, metria.getVariantId()))];
                tooltip.add(key("metriacanthosaurus.colours", Component.translatable("variant.prehistoricreborn.metriacanthosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("MetriaContest")) tooltip.add(key("metriacanthosaurus.contest").withStyle(ChatFormatting.GOLD));
                else if (metria.isFrillFlared()) tooltip.add(key("metriacanthosaurus.display").withStyle(ChatFormatting.RED));
                if (data.getBoolean("MetriaHome")) tooltip.add(key("metriacanthosaurus.territory").withStyle(ChatFormatting.GRAY));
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
            if (rex instanceof com.prehistoricreborn.entity.Guanlong guan) {
                String[] names = com.prehistoricreborn.entity.Guanlong.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, guan.getVariantId()))];
                tooltip.add(key("guanlong.colours", Component.translatable("variant.prehistoricreborn.guanlong." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (guan.isDisplaying()) tooltip.add(key("guanlong.display").withStyle(ChatFormatting.GOLD));
                if (guan.isCrestCracked()) tooltip.add(key("guanlong.cracked").withStyle(ChatFormatting.RED));
                if (data.getInt("GuanFamily") > 0) tooltip.add(key("guanlong.family", data.getInt("GuanFamily")).withStyle(ChatFormatting.GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.Herrerasaurus herrera) {
                String colours = com.prehistoricreborn.entity.Herrerasaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Herrerasaurus.VARIANT_NAMES.length - 1, herrera.getVariantId()))];
                tooltip.add(key("herrerasaurus.colours", Component.translatable("variant.prehistoricreborn.herrerasaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("HerreraLurking")) tooltip.add(key("herrerasaurus.lurking").withStyle(ChatFormatting.DARK_GREEN));
                if (data.getBoolean("HerreraGripping")) tooltip.add(key("herrerasaurus.gripping").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Proceratosaurus procera) {
                String colours = com.prehistoricreborn.entity.Proceratosaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Proceratosaurus.VARIANT_NAMES.length - 1, procera.getVariantId()))];
                tooltip.add(key("proceratosaurus.colours", Component.translatable("variant.prehistoricreborn.proceratosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getInt("ProceraGroup") > 1) tooltip.add(key("proceratosaurus.group", data.getInt("ProceraGroup")).withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("ProceraDisplay")) tooltip.add(key("proceratosaurus.display").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Chilesaurus chile) {
                String colours = com.prehistoricreborn.entity.Chilesaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Chilesaurus.VARIANT_NAMES.length - 1, chile.getVariantId()))];
                tooltip.add(key("chilesaurus.colours", Component.translatable("variant.prehistoricreborn.chilesaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("ChileBluff")) tooltip.add(key("chilesaurus.bluffing").withStyle(ChatFormatting.GOLD));
                if (data.getInt("ChileHerd") > 1) tooltip.add(key("chilesaurus.herd", data.getInt("ChileHerd")).withStyle(ChatFormatting.GRAY));
            }
            if (rex instanceof com.prehistoricreborn.entity.Mussaurus muss && rex.getClass() == com.prehistoricreborn.entity.Mussaurus.class) {
                String colours = com.prehistoricreborn.entity.Mussaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Mussaurus.VARIANT_NAMES.length - 1, muss.getVariantId()))];
                tooltip.add(key("mussaurus.colours", Component.translatable("variant.prehistoricreborn.mussaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                int stage = data.getInt("MussStage");
                tooltip.add(key(stage == 0 ? "mussaurus.hatchling" : stage == 1 ? "mussaurus.juvenile" : "mussaurus.adult").withStyle(ChatFormatting.GRAY));
                int group = data.getInt("MussGroup");
                if (group > 1) tooltip.add(key(stage == 0 ? "mussaurus.creche" : stage == 1 ? "mussaurus.cohort" : "mussaurus.herd", group)
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("MussRearing")) tooltip.add(key("mussaurus.rearing").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Troodon troo) {
                if (rex.getClass() == com.prehistoricreborn.entity.Troodon.class) {   // (an animal built on it: its own colours line)
                    String colours = com.prehistoricreborn.entity.Troodon.VARIANT_NAMES[Math.max(0, Math.min(
                            com.prehistoricreborn.entity.Troodon.VARIANT_NAMES.length - 1, troo.getVariantId()))];
                    tooltip.add(key("troodon.colours", Component.translatable("variant.prehistoricreborn.troodon." + colours))
                            .withStyle(ChatFormatting.GRAY));
                }
                if (troo.isSleeping()) tooltip.add(key("troodon.nocturnal").withStyle(ChatFormatting.DARK_GRAY));
                if (data.getBoolean("TrooBrooding")) tooltip.add(key("troodon.brooding").withStyle(ChatFormatting.DARK_GREEN));
                if (data.getBoolean("TrooBackOff")) tooltip.add(key("troodon.backing_off").withStyle(ChatFormatting.YELLOW));
                if (!troo.isTame() && data.getInt("TrooGroup") > 1) tooltip.add(key("troodon.pack", data.getInt("TrooGroup")).withStyle(ChatFormatting.GRAY));
            }
            if (rex instanceof com.prehistoricreborn.entity.Coelurus coel) {
                String colours = com.prehistoricreborn.entity.Coelurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Coelurus.VARIANT_NAMES.length - 1, coel.getVariantId()))];
                tooltip.add(key("coelurus.colours", Component.translatable("variant.prehistoricreborn.coelurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("CoelDarting")) tooltip.add(key("coelurus.darting").withStyle(ChatFormatting.YELLOW));
                if (data.getBoolean("CoelWaiting")) tooltip.add(key("coelurus.waiting").withStyle(ChatFormatting.DARK_GREEN));
                if (data.getInt("CoelGroup") > 1) tooltip.add(key("coelurus.group", data.getInt("CoelGroup")).withStyle(ChatFormatting.GRAY));
            }
            if (rex instanceof com.prehistoricreborn.entity.Majungasaurus majunga) {
                String colours = com.prehistoricreborn.entity.Majungasaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Majungasaurus.VARIANT_NAMES.length - 1, majunga.getVariantId()))];
                tooltip.add(key("majungasaurus.colours", Component.translatable("variant.prehistoricreborn.majungasaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("MajungaLurking")) tooltip.add(key("majungasaurus.lurking").withStyle(ChatFormatting.DARK_GREEN));
                if (data.getBoolean("MajungaPinning")) tooltip.add(key("majungasaurus.pinning").withStyle(ChatFormatting.RED));
                if (data.getBoolean("MajungaLatched")) tooltip.add(key("majungasaurus.latched").withStyle(ChatFormatting.RED));
                if (data.getBoolean("MajungaDisplay")) tooltip.add(key("majungasaurus.display").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("MajungaCannibal")) tooltip.add(key("majungasaurus.cannibal").withStyle(ChatFormatting.DARK_RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Alvarezsaurus alva) {
                String colours = com.prehistoricreborn.entity.Alvarezsaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Alvarezsaurus.VARIANT_NAMES.length - 1, alva.getVariantId()))];
                tooltip.add(key("alvarezsaurus.colours", Component.translatable("variant.prehistoricreborn.alvarezsaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("AlvaBolting")) tooltip.add(key("alvarezsaurus.bolting").withStyle(ChatFormatting.YELLOW));
                if (data.getBoolean("AlvaDigging")) tooltip.add(key("alvarezsaurus.digging").withStyle(ChatFormatting.DARK_GREEN));
                if (data.getInt("AlvaGroup") > 1) tooltip.add(key("alvarezsaurus.group", data.getInt("AlvaGroup")).withStyle(ChatFormatting.GRAY));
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
            if (rex instanceof com.prehistoricreborn.entity.Hyaenodon hy) {
                String coat = com.prehistoricreborn.entity.Hyaenodon.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Hyaenodon.VARIANT_NAMES.length - 1, hy.getVariantId()))];
                tooltip.add(key("hyaenodon.coat", Component.translatable("variant.prehistoricreborn.hyaenodon." + coat))
                        .withStyle(ChatFormatting.GRAY));
                int pack = data.getInt("HyaenoPack");
                if (pack > 1) tooltip.add(key("hyaenodon.pack", pack, data.getInt("HyaenoRank")).withStyle(ChatFormatting.GOLD));
                if (data.contains("HyaenoMobbing")) tooltip.add(key("hyaenodon.mobbing", data.getString("HyaenoMobbing")).withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Postosuchus posto) {
                String skin = com.prehistoricreborn.entity.Postosuchus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Postosuchus.VARIANT_NAMES.length - 1, posto.getVariantId()))];
                tooltip.add(key("postosuchus.skin", Component.translatable("variant.prehistoricreborn.postosuchus." + skin))
                        .withStyle(ChatFormatting.GRAY));
                tooltip.add(key("postosuchus.archosaur").withStyle(ChatFormatting.DARK_GRAY));
                int marks = data.getInt("PostoMarks");
                if (marks > 0) tooltip.add(key("postosuchus.marks", marks).withStyle(ChatFormatting.GOLD));
                if (data.contains("PostoRival")) tooltip.add(key("postosuchus.fighting", data.getString("PostoRival")).withStyle(ChatFormatting.RED));
                else if (data.getBoolean("PostoRearing")) tooltip.add(key("postosuchus.rearing").withStyle(ChatFormatting.YELLOW));
                if (data.getBoolean("PostoGripping")) tooltip.add(key("postosuchus.gripping").withStyle(ChatFormatting.RED));
                if (data.getBoolean("PostoLurking")) tooltip.add(key("postosuchus.lurking").withStyle(ChatFormatting.DARK_GREEN));
                int parched = data.getInt("PostoParched");
                if (parched >= 3600) tooltip.add(key("postosuchus.dying").withStyle(ChatFormatting.DARK_RED));
                else if (parched >= 1200) tooltip.add(key("postosuchus.parched").withStyle(ChatFormatting.GOLD));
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
            if (rex instanceof com.prehistoricreborn.entity.Segisaurus segi) {
                String colours = com.prehistoricreborn.entity.Segisaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Segisaurus.VARIANT_NAMES.length - 1, segi.getVariantId()))];
                tooltip.add(key("segisaurus.colours", Component.translatable("variant.prehistoricreborn.segisaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (!segi.isTame() && !segi.isBaby() && data.getInt("SegiFlock") > 1) {
                    tooltip.add(key("segisaurus.flock", data.getInt("SegiFlock")).withStyle(ChatFormatting.GRAY));
                }
                if (segi.isSandBathing()) tooltip.add(key("segisaurus.bathing").withStyle(ChatFormatting.YELLOW));
                if (segi.isDigging()) tooltip.add(key("segisaurus.digging").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("SegiShelter")) tooltip.add(key("segisaurus.sheltering").withStyle(ChatFormatting.DARK_GREEN));
                if (segi.isPanting()) tooltip.add(key("segisaurus.panting").withStyle(ChatFormatting.RED));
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
                if (rex.getClass() == com.prehistoricreborn.entity.Protoceratops.class) {   // (an animal built on it: its own colours line)
                    tooltip.add(key("protoceratops.colours", Component.translatable("variant.prehistoricreborn.protoceratops." + colours))
                            .withStyle(ChatFormatting.GRAY));
                }
                if (!proto.isBaby()) {
                    tooltip.add(key(proto.isFemale() ? "protoceratops.female" : "protoceratops.male").withStyle(ChatFormatting.GRAY));
                }
                if (proto.isBeakLocked()) tooltip.add(key("protoceratops.locked").withStyle(ChatFormatting.RED));
                else if (proto.isDigging()) tooltip.add(key("protoceratops.digging").withStyle(ChatFormatting.GOLD));
                if (data.getInt("ProtoRepelled") > 0) {
                    tooltip.add(key("protoceratops.repelled", data.getInt("ProtoRepelled")).withStyle(ChatFormatting.DARK_GREEN));
                }
            }
            if (rex instanceof com.prehistoricreborn.entity.Hypsilophodon hypsi && rex.getClass() == com.prehistoricreborn.entity.Hypsilophodon.class) {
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
            if (rex instanceof com.prehistoricreborn.entity.Othnielia othn) {
                String colours = com.prehistoricreborn.entity.Othnielia.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Othnielia.VARIANT_NAMES.length - 1, othn.getVariantId()))];
                tooltip.add(key("othnielia.colours", Component.translatable("variant.prehistoricreborn.othnielia." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (!othn.isTame() && !othn.isBaby() && data.getInt("OthnHerd") > 1) {
                    tooltip.add(key("othnielia.herd", data.getInt("OthnHerd")).withStyle(ChatFormatting.GRAY));
                }
                if (data.getBoolean("OthnGiants")) tooltip.add(key("othnielia.giants").withStyle(ChatFormatting.DARK_GREEN));
                if (othn.isSentinel()) tooltip.add(key("othnielia.sentinel").withStyle(ChatFormatting.YELLOW));
                if (othn.isOnNightWatch()) tooltip.add(key("othnielia.night_watch").withStyle(ChatFormatting.AQUA));
            }
            if (rex instanceof com.prehistoricreborn.entity.Leaellynasaura leael) {
                String colours = com.prehistoricreborn.entity.Leaellynasaura.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Leaellynasaura.VARIANT_NAMES.length - 1, leael.getVariantId()))];
                tooltip.add(key("leaellynasaura.colours", Component.translatable("variant.prehistoricreborn.leaellynasaura." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (!leael.isTame() && !leael.isBaby() && data.getInt("LeaelClan") > 1) {
                    tooltip.add(key("leaellynasaura.clan", data.getInt("LeaelClan")).withStyle(ChatFormatting.GRAY));
                }
                if (leael.isMatriarch()) tooltip.add(key("leaellynasaura.matriarch").withStyle(ChatFormatting.GOLD));
                if (leael.isSentry()) tooltip.add(key("leaellynasaura.sentry").withStyle(ChatFormatting.YELLOW));
            }
            if (rex instanceof com.prehistoricreborn.entity.Leptictidium lepti) {
                String colours = com.prehistoricreborn.entity.Leptictidium.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Leptictidium.VARIANT_NAMES.length - 1, lepti.getVariantId()))];
                tooltip.add(key("leptictidium.colours", Component.translatable("variant.prehistoricreborn.leptictidium." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (lepti.isUpright()) tooltip.add(key(lepti.isTame() ? "leptictidium.pointing" : "leptictidium.upright").withStyle(ChatFormatting.YELLOW));
                if (lepti.isSnuffling()) tooltip.add(key("leptictidium.snuffling").withStyle(ChatFormatting.DARK_GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.Dodo dodo) {
                String colours = com.prehistoricreborn.entity.Dodo.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Dodo.VARIANT_NAMES.length - 1, dodo.getVariantId()))];
                tooltip.add(key("dodo.colours", Component.translatable("variant.prehistoricreborn.dodo." + colours)).withStyle(ChatFormatting.GRAY));
                if (!dodo.isTame() && !dodo.isBaby() && data.getInt("DodoFlock") > 1) {
                    tooltip.add(key("dodo.flock", data.getInt("DodoFlock")).withStyle(ChatFormatting.GRAY));
                }
                if (dodo.isDisplaying()) tooltip.add(key("dodo.display").withStyle(ChatFormatting.YELLOW));
                if (dodo.isPlanting()) tooltip.add(key("dodo.planting").withStyle(ChatFormatting.DARK_GREEN));
                if (dodo.isTame() && data.getInt("DodoPlanted") > 0) {
                    tooltip.add(key("dodo.planted", data.getInt("DodoPlanted")).withStyle(ChatFormatting.GREEN));
                }
                if (data.getBoolean("DodoWellFed") && dodo.isFemale()) tooltip.add(key("dodo.laying").withStyle(ChatFormatting.AQUA));
            }
            if (rex instanceof com.prehistoricreborn.entity.Kairuku kairu) {
                String plumage = com.prehistoricreborn.entity.Kairuku.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Kairuku.VARIANT_NAMES.length - 1, kairu.getVariantId()))];
                tooltip.add(key("kairuku.plumage", Component.translatable("variant.prehistoricreborn.kairuku." + plumage))
                        .withStyle(ChatFormatting.GRAY));
                if (kairu.isBrooding()) tooltip.add(key("kairuku.brooding").withStyle(ChatFormatting.YELLOW));
                else if (kairu.isHuddling()) tooltip.add(key("kairuku.huddling").withStyle(ChatFormatting.AQUA));
                if (kairu.isSliding()) tooltip.add(key("kairuku.sliding").withStyle(ChatFormatting.AQUA));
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
            if (rex instanceof com.prehistoricreborn.entity.mount.TamedFlier tf) {
                // a tamed big pterosaur (FlierTaming): who tamed it, sitting, saddled, its flight stamina
                com.prehistoricreborn.entity.mount.FlierTaming t = tf.taming();
                if (t.isTame()) {
                    tooltip.add(data.contains("Owner") ? key("pteranodon.tamed", data.getString("Owner")).withStyle(ChatFormatting.GOLD)
                            : key("pteranodon.tamed_unknown").withStyle(ChatFormatting.GOLD));
                    if (t.isSitting()) tooltip.add(key("pteranodon.sitting").withStyle(ChatFormatting.GRAY));
                    tooltip.add(key("pteranodon.stamina", Math.round(tf.getFlightStamina() * 100.0F)).withStyle(ChatFormatting.AQUA));
                }
                if (t.isSaddled()) tooltip.add(key("pteranodon.saddled").withStyle(ChatFormatting.YELLOW));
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
            if (rex instanceof com.prehistoricreborn.entity.Zhenyuanopterus zhen) {
                String[] names = com.prehistoricreborn.entity.Zhenyuanopterus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, zhen.getVariantId()))];
                tooltip.add(key("zhenyuanopterus.colours", Component.translatable("variant.prehistoricreborn.zhenyuanopterus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.contains("ZhenStamina")) tooltip.add(key("zhenyuanopterus.stamina", data.getInt("ZhenStamina")).withStyle(ChatFormatting.AQUA));
                if (zhen.isSweeping() || zhen.isWading()) tooltip.add(key("zhenyuanopterus.fishing").withStyle(ChatFormatting.DARK_AQUA));
                else if (zhen.isInWater() && !zhen.isFlying()) tooltip.add(key("zhenyuanopterus.floating").withStyle(ChatFormatting.DARK_AQUA));
                else if (data.getBoolean("ZhenPerched")) tooltip.add(key("zhenyuanopterus.perched").withStyle(ChatFormatting.DARK_GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.Moganopterus moga) {
                String[] names = com.prehistoricreborn.entity.Moganopterus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, moga.getVariantId()))];
                tooltip.add(key("moganopterus.colours", Component.translatable("variant.prehistoricreborn.moganopterus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (moga.isGaping()) tooltip.add(key("moganopterus.gaping").withStyle(ChatFormatting.RED));
                else if (moga.isSkimming()) tooltip.add(key("moganopterus.skimming").withStyle(ChatFormatting.AQUA));
                else if (moga.isFishingStance()) tooltip.add(key("moganopterus.fishing").withStyle(ChatFormatting.DARK_AQUA));
                else if (moga.isDiving()) tooltip.add(key("moganopterus.diving").withStyle(ChatFormatting.RED));
                else if (moga.isRidingThermal()) tooltip.add(key("moganopterus.thermal").withStyle(ChatFormatting.AQUA));
                else if (moga.isFlying()) tooltip.add(key(moga.isGliding() ? "moganopterus.soaring" : "moganopterus.flying")
                        .withStyle(ChatFormatting.AQUA));
            }
            if (rex instanceof com.prehistoricreborn.entity.Tropeognathus tropeo) {
                // a Tropeognathus: its colours, its breeding colour, and what it is up to (the lek, fishing, soaring, a voyage)
                String[] names = com.prehistoricreborn.entity.Tropeognathus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, tropeo.getVariantId()))];
                tooltip.add(key("tropeognathus.colours", Component.translatable("variant.prehistoricreborn.tropeognathus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (tropeo.isInColour()) tooltip.add(key("tropeognathus.in_colour").withStyle(ChatFormatting.RED));
                if (tropeo.isDueling()) tooltip.add(key("tropeognathus.duel").withStyle(ChatFormatting.GOLD));
                else if (tropeo.isDisplaying()) tooltip.add(key("tropeognathus.display").withStyle(ChatFormatting.GOLD));
                else if (tropeo.isSkimming()) tooltip.add(key("tropeognathus.skimming").withStyle(ChatFormatting.AQUA));
                else if (tropeo.isSheltering()) tooltip.add(key("tropeognathus.storm").withStyle(ChatFormatting.DARK_GRAY));
                else if (tropeo.isFloating()) tooltip.add(key("tropeognathus.floating").withStyle(ChatFormatting.AQUA));
                else if (tropeo.isVoyaging()) tooltip.add(key("tropeognathus.voyage").withStyle(ChatFormatting.AQUA));
                else if (tropeo.isSoaring()) tooltip.add(key("tropeognathus.soaring").withStyle(ChatFormatting.AQUA));
                else if (tropeo.isFlying()) tooltip.add(key(tropeo.isGliding() ? "tropeognathus.gliding" : "tropeognathus.flying")
                        .withStyle(ChatFormatting.AQUA));
            }
            if (rex instanceof com.prehistoricreborn.entity.Dimorphodon dimo) {
                String[] names = com.prehistoricreborn.entity.Dimorphodon.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, dimo.getVariantId()))];
                if (rex.getClass() == com.prehistoricreborn.entity.Dimorphodon.class) {   // (an animal built on it: its own colours line)
                    tooltip.add(key("dimorphodon.colours", Component.translatable("variant.prehistoricreborn.dimorphodon." + colours))
                            .withStyle(ChatFormatting.GRAY));
                }
                if (data.contains("DimoStamina")) tooltip.add(key("dimorphodon.stamina", data.getInt("DimoStamina")).withStyle(ChatFormatting.AQUA));
                if (data.getBoolean("DimoStunned")) tooltip.add(key("dimorphodon.stunned").withStyle(ChatFormatting.YELLOW));
                else if (dimo.isClinging()) tooltip.add(key("dimorphodon.clinging").withStyle(ChatFormatting.DARK_GREEN));
                if (data.contains("DimoMobbing")) tooltip.add(key("dimorphodon.mobbing", data.getString("DimoMobbing")).withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Ludodactylus ludo) {
                String[] names = com.prehistoricreborn.entity.Ludodactylus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, ludo.getVariantId()))];
                tooltip.add(key("ludodactylus.colours", Component.translatable("variant.prehistoricreborn.ludodactylus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.contains("LudoStamina")) tooltip.add(key("ludodactylus.stamina", data.getInt("LudoStamina")).withStyle(ChatFormatting.AQUA));
                if (ludo.isCoughing()) tooltip.add(key("ludodactylus.coughing").withStyle(ChatFormatting.GREEN));
                else if (ludo.isDisplaying()) tooltip.add(key("ludodactylus.display").withStyle(ChatFormatting.GOLD));
                else if (ludo.isDiving()) tooltip.add(key("ludodactylus.diving").withStyle(ChatFormatting.RED));
                else if (ludo.isFlying()) tooltip.add(key(ludo.isGliding() ? "ludodactylus.soaring" : "ludodactylus.flying").withStyle(ChatFormatting.AQUA));
                else if (data.getBoolean("LudoPerched")) tooltip.add(key("ludodactylus.perched").withStyle(ChatFormatting.DARK_GREEN));
                if (data.contains("LudoMobbing")) tooltip.add(key("ludodactylus.mobbing", data.getString("LudoMobbing")).withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Cearadactylus ceara) {
                String[] names = com.prehistoricreborn.entity.Cearadactylus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, ceara.getVariantId()))];
                tooltip.add(key("cearadactylus.colours", Component.translatable("variant.prehistoricreborn.cearadactylus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.contains("CearaStamina")) tooltip.add(key("cearadactylus.stamina", data.getInt("CearaStamina")).withStyle(ChatFormatting.AQUA));
                if (ceara.isSkimming()) tooltip.add(key("cearadactylus.skimming").withStyle(ChatFormatting.AQUA));
                else if (data.getBoolean("CearaPerched")) tooltip.add(key("cearadactylus.perched").withStyle(ChatFormatting.DARK_GREEN));
                if (data.contains("CearaMobbing")) tooltip.add(key("cearadactylus.mobbing", data.getString("CearaMobbing")).withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Triceratops trike && rex.getClass() == com.prehistoricreborn.entity.Triceratops.class) {
                String[] names = com.prehistoricreborn.entity.Triceratops.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, trike.getVariantId()))];
                tooltip.add(key("triceratops.colours", Component.translatable("variant.prehistoricreborn.triceratops." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Sick")) tooltip.add(key("triceratops.sick").withStyle(ChatFormatting.DARK_GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.Ornithomimus orni) {
                String[] names = com.prehistoricreborn.entity.Ornithomimus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, orni.getVariantId()))];
                tooltip.add(key("ornithomimus.colours", Component.translatable("variant.prehistoricreborn.ornithomimus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("OrniDisplay")) tooltip.add(key("ornithomimus.display").withStyle(ChatFormatting.LIGHT_PURPLE));
                if (data.getBoolean("Stampede")) tooltip.add(key("ornithomimus.fleeing").withStyle(ChatFormatting.RED));
            } else if (rex instanceof com.prehistoricreborn.entity.Gallimimus galli && rex.getClass() == com.prehistoricreborn.entity.Gallimimus.class) {
                String[] names = com.prehistoricreborn.entity.Gallimimus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, galli.getVariantId()))];
                tooltip.add(key("gallimimus.colours", Component.translatable("variant.prehistoricreborn.gallimimus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Stampede")) tooltip.add(key("gallimimus.stampede").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Pachycephalosaurus pachy) {
                boolean stygi = pachy instanceof com.prehistoricreborn.entity.Stygimoloch;
                String species = stygi ? "stygimoloch" : "pachycephalosaurus";
                String[] names = stygi ? com.prehistoricreborn.entity.Stygimoloch.VARIANT_NAMES : com.prehistoricreborn.entity.Pachycephalosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, pachy.getVariantId()))];
                tooltip.add(key(species + ".colours", Component.translatable("variant.prehistoricreborn." + species + "." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("StygiRestless")) tooltip.add(key("stygimoloch.restless").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("StygiDisplay")) tooltip.add(key("stygimoloch.display").withStyle(ChatFormatting.RED));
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
            if (rex instanceof com.prehistoricreborn.entity.Stegosaurus stego && rex.getClass() == com.prehistoricreborn.entity.Stegosaurus.class) {
                String[] names = com.prehistoricreborn.entity.Stegosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, stego.getVariantId()))];
                tooltip.add(key("stegosaurus.colours", Component.translatable("variant.prehistoricreborn.stegosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Flushed")) tooltip.add(key("stegosaurus.flushed").withStyle(ChatFormatting.RED));
                if (data.getBoolean("Sick")) tooltip.add(key("stegosaurus.sick").withStyle(ChatFormatting.DARK_GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.Styracosaurus styraco && rex.getClass() == com.prehistoricreborn.entity.Styracosaurus.class) {
                String[] names = com.prehistoricreborn.entity.Styracosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, styraco.getVariantId()))];
                tooltip.add(key("styracosaurus.colours", Component.translatable("variant.prehistoricreborn.styracosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Ring")) {
                    tooltip.add(key(styraco.isBaby() ? "styracosaurus.ring_calf" : "styracosaurus.ring").withStyle(ChatFormatting.RED));
                }
                if (data.getBoolean("StyracoMixed")) tooltip.add(key("styracosaurus.mixed_herd").withStyle(ChatFormatting.GRAY));
            }
            if (rex instanceof com.prehistoricreborn.entity.Mammoth mammoth) {
                String[] names = com.prehistoricreborn.entity.Mammoth.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, mammoth.getVariantId()))];
                tooltip.add(key("mammoth.coat", Component.translatable("variant.prehistoricreborn.mammoth." + colours)).withStyle(ChatFormatting.GRAY));
                tooltip.add(key(mammoth.isFemale() ? "mammoth.cow" : "mammoth.bull").withStyle(ChatFormatting.GRAY));
                if (!mammoth.isBaby()) {
                    tooltip.add(key("mammoth.tusks_" + com.prehistoricreborn.entity.Mammoth.tuskWord(mammoth.getUUID(), mammoth.isFemale()))
                            .withStyle(ChatFormatting.GRAY));
                }
                if (data.getBoolean("MammothMatriarch")) tooltip.add(key("mammoth.matriarch").withStyle(ChatFormatting.GOLD));
                if (data.contains("MammothOwner")) tooltip.add(key("mammoth.owner", data.getString("MammothOwner")).withStyle(ChatFormatting.GREEN));
                else if (data.contains("MammothFriend")) tooltip.add(key("mammoth.friend", data.getString("MammothFriend")).withStyle(ChatFormatting.AQUA));
                if (mammoth.isSaddled()) tooltip.add(key("mammoth.saddled").withStyle(ChatFormatting.GRAY));
                if (mammoth.isSitting()) tooltip.add(key("mammoth.staying").withStyle(ChatFormatting.GRAY));
                if (mammoth.isHoldingItem()) tooltip.add(key("mammoth.carrying").withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("MammothMourn")) tooltip.add(key("mammoth.mourning").withStyle(ChatFormatting.DARK_PURPLE));
                if (data.getBoolean("MammothSweep")) tooltip.add(key("mammoth.sweeping").withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("MammothHot")) tooltip.add(key("mammoth.hot").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("Ring")) tooltip.add(key(mammoth.isBaby() ? "mammoth.ring_calf" : "mammoth.ring").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Elasmotherium elasmo) {
                String[] names = com.prehistoricreborn.entity.Elasmotherium.VARIANT_NAMES;
                String coat = names[Math.max(0, Math.min(names.length - 1, elasmo.getVariantId()))];
                tooltip.add(key("elasmotherium.coat", Component.translatable("variant.prehistoricreborn.elasmotherium." + coat))
                        .withStyle(ChatFormatting.GRAY));
                if (!elasmo.isBaby()) {
                    tooltip.add(key("elasmotherium.horn_" + com.prehistoricreborn.entity.Elasmotherium.hornWord(elasmo.getUUID(), elasmo.isFemale()))
                            .withStyle(ChatFormatting.GRAY));
                }
                if (data.getBoolean("ElasmoWind")) tooltip.add(key("elasmotherium.winding_up").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("ElasmoCharge")) tooltip.add(key("elasmotherium.charging").withStyle(ChatFormatting.RED));
                if (data.getBoolean("ElasmoDuel")) tooltip.add(key("elasmotherium.duel").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("ElasmoDig")) tooltip.add(key("elasmotherium.digging").withStyle(ChatFormatting.AQUA));
                if (data.getBoolean("ElasmoHot")) tooltip.add(key("elasmotherium.overheated").withStyle(ChatFormatting.GOLD));
                if (data.contains("ElasmoOwner")) {
                    tooltip.add(key("elasmotherium.tamed", data.getString("ElasmoOwner")).withStyle(ChatFormatting.GREEN));
                    if (elasmo.isStaying()) tooltip.add(key("order.staying").withStyle(ChatFormatting.GRAY));
                } else if (data.contains("ElasmoTrust")) {
                    tooltip.add(key("elasmotherium.trust", data.getString("ElasmoFriend"), data.getInt("ElasmoTrust"),
                            data.getInt("ElasmoTrustNeeded")).withStyle(ChatFormatting.GREEN));
                }
                if (elasmo.isSaddled()) tooltip.add(key("elasmotherium.saddled").withStyle(ChatFormatting.GRAY));
            }
            if (rex instanceof com.prehistoricreborn.entity.Arsinoitherium arsino) {
                String[] names = com.prehistoricreborn.entity.Arsinoitherium.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, arsino.getVariantId()))];
                tooltip.add(key("arsinoitherium.colours", Component.translatable("variant.prehistoricreborn.arsinoitherium." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (!arsino.isBaby()) {
                    float hs = com.prehistoricreborn.entity.Arsinoitherium.hornScale(arsino.getUUID(), arsino.isFemale());
                    tooltip.add(key(arsino.isFemale() ? "arsinoitherium.horns_female" : hs >= 1.05F ? "arsinoitherium.horns_big"
                            : "arsinoitherium.horns_male").withStyle(ChatFormatting.GRAY));
                }
                if (data.getBoolean("ArsinoClash")) tooltip.add(key("arsinoitherium.clash").withStyle(ChatFormatting.RED));
                if (data.getBoolean("ArsinoContest")) tooltip.add(key("arsinoitherium.contest").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("ArsinoBellow")) tooltip.add(key("arsinoitherium.bellow").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("ArsinoWading")) tooltip.add(key("arsinoitherium.wading").withStyle(ChatFormatting.AQUA));
                if (data.getBoolean("ArsinoWallow")) tooltip.add(key("arsinoitherium.wallowing").withStyle(ChatFormatting.AQUA));
            }
            if (rex instanceof com.prehistoricreborn.entity.Megatherium mega) {
                String[] names = com.prehistoricreborn.entity.Megatherium.VARIANT_NAMES;
                String coat = names[Math.max(0, Math.min(names.length - 1, mega.getVariantId()))];
                tooltip.add(key("megatherium.coat", Component.translatable("variant.prehistoricreborn.megatherium." + coat))
                        .withStyle(ChatFormatting.GRAY));
                byte rear = data.getByte("MegaRear");
                if (rear == com.prehistoricreborn.entity.Megatherium.REAR_THREAT) tooltip.add(key("megatherium.rearing").withStyle(ChatFormatting.GOLD));
                else if (rear == com.prehistoricreborn.entity.Megatherium.REAR_FIGHT) tooltip.add(key("megatherium.fighting").withStyle(ChatFormatting.RED));
                else if (rear == com.prehistoricreborn.entity.Megatherium.REAR_CLAIM) tooltip.add(key("megatherium.claiming").withStyle(ChatFormatting.RED));
                if (data.getBoolean("MegaSteal")) {
                    tooltip.add(data.contains("MegaStealFrom") ? key("megatherium.stealing", data.getString("MegaStealFrom")).withStyle(ChatFormatting.GOLD)
                            : key("megatherium.scavenging").withStyle(ChatFormatting.GRAY));
                }
                if (mega.isRaging()) tooltip.add(key("megatherium.rage").withStyle(ChatFormatting.DARK_RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Chasmosaurus chasmo) {
                String[] names = com.prehistoricreborn.entity.Chasmosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, chasmo.getVariantId()))];
                tooltip.add(key("chasmosaurus.colours", Component.translatable("variant.prehistoricreborn.chasmosaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (!chasmo.isBaby()) {
                    tooltip.add(key("chasmosaurus.horns_" + com.prehistoricreborn.entity.Chasmosaurus.browHornWord(chasmo.getUUID()))
                            .withStyle(ChatFormatting.GRAY));
                }
                if (data.getBoolean("ChasmoBluff")) tooltip.add(key("chasmosaurus.bluff").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("ChasmoLocked")) tooltip.add(key("chasmosaurus.locked").withStyle(ChatFormatting.RED));
                if (data.getBoolean("ChasmoContest")) tooltip.add(key("chasmosaurus.contest").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("ChasmoCourt")) tooltip.add(key("chasmosaurus.courting").withStyle(ChatFormatting.LIGHT_PURPLE));
                if (data.getBoolean("ChasmoFlush")) tooltip.add(key("chasmosaurus.display").withStyle(ChatFormatting.RED));
                if (data.getBoolean("Ring")) {
                    tooltip.add(key(chasmo.isBaby() ? "chasmosaurus.ring_calf" : "chasmosaurus.ring").withStyle(ChatFormatting.RED));
                }
                if (data.getBoolean("ChasmoMixed")) tooltip.add(key("chasmosaurus.mixed_herd").withStyle(ChatFormatting.GRAY));
            }
            if (rex instanceof com.prehistoricreborn.entity.Deinotherium deino) {
                String[] names = com.prehistoricreborn.entity.Deinotherium.VARIANT_NAMES;
                String hide = names[Math.max(0, Math.min(names.length - 1, deino.getVariantId()))];
                tooltip.add(key("deinotherium.hide", Component.translatable("variant.prehistoricreborn.deinotherium." + hide))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("DeinoMusth")) tooltip.add(key("deinotherium.musth").withStyle(ChatFormatting.RED));
                if (data.getBoolean("DeinoMud")) tooltip.add(key("deinotherium.mud_coat").withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("DeinoDust")) tooltip.add(key("deinotherium.dust_coat").withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("DeinoStrip")) tooltip.add(key("deinotherium.strip").withStyle(ChatFormatting.GREEN));
                if (data.getBoolean("DeinoPull")) tooltip.add(key("deinotherium.pull").withStyle(ChatFormatting.GREEN));
                if (data.getBoolean("DeinoBathe")) tooltip.add(key("deinotherium.bathe").withStyle(ChatFormatting.AQUA));
                if (data.getBoolean("DeinoWarn")) tooltip.add(key("deinotherium.warning").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("Ring")) {
                    tooltip.add(key(deino.isBaby() ? "deinotherium.ring_calf" : "deinotherium.ring").withStyle(ChatFormatting.RED));
                }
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
            if (rex instanceof com.prehistoricreborn.entity.Paraceratherium paracer) {
                String[] names = com.prehistoricreborn.entity.Paraceratherium.VARIANT_NAMES;
                String coat = names[Math.max(0, Math.min(names.length - 1, paracer.getVariantId()))];
                tooltip.add(key("paraceratherium.coat", Component.translatable("variant.prehistoricreborn.paraceratherium." + coat))
                        .withStyle(ChatFormatting.GRAY));
                if (paracer.isTame()) {
                    String owner = data.getString("ParacerOwner");
                    tooltip.add((owner.isEmpty() ? key("paraceratherium.tamed") : key("paraceratherium.tamed_by", owner)).withStyle(ChatFormatting.GREEN));
                    byte c = paracer.getCommand();
                    tooltip.add(key(c == com.prehistoricreborn.entity.Paraceratherium.COMMAND_STAY ? "paraceratherium.staying"
                            : c == com.prehistoricreborn.entity.Paraceratherium.COMMAND_WANDER ? "paraceratherium.wandering"
                            : "paraceratherium.following").withStyle(ChatFormatting.GRAY));
                    if (paracer.isSaddled()) tooltip.add(key("paraceratherium.saddled").withStyle(ChatFormatting.GRAY));
                } else if (paracer.hasFriend() && com.prehistoricreborn.IndominusConfig.paracerTaming()) {
                    tooltip.add(key("paraceratherium.bond", data.getInt("ParacerBond"), com.prehistoricreborn.IndominusConfig.paracerTameFeedings())
                            .withStyle(ChatFormatting.YELLOW));
                }
                if (data.getBoolean("ParacerNecking")) tooltip.add(key("paraceratherium.necking").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("ParacerDust")) tooltip.add(key("paraceratherium.dust_bath").withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("ParacerGuard")) {
                    tooltip.add(key(paracer.isBaby() ? "paraceratherium.sheltering" : "paraceratherium.guarding").withStyle(ChatFormatting.RED));
                }
                if (data.getBoolean("ParacerFury")) tooltip.add(key("paraceratherium.fury").withStyle(ChatFormatting.DARK_RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Vectipelta vecti) {
                String[] names = com.prehistoricreborn.entity.Vectipelta.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, vecti.getVariantId()))];
                tooltip.add(key("vectipelta.colours", Component.translatable("variant.prehistoricreborn.vectipelta." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("VectiFlipped")) tooltip.add(key("vectipelta.flipped").withStyle(ChatFormatting.RED));
                if (data.getBoolean("VectiCrouched")) tooltip.add(key("vectipelta.crouched").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("VectiSwing")) tooltip.add(key("vectipelta.swing").withStyle(ChatFormatting.RED));
            }
            if (rex instanceof com.prehistoricreborn.entity.Iguanodon iguano && rex.getClass() == com.prehistoricreborn.entity.Iguanodon.class) {
                String[] names = com.prehistoricreborn.entity.Iguanodon.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, iguano.getVariantId()))];
                tooltip.add(key("iguanodon.colours", Component.translatable("variant.prehistoricreborn.iguanodon." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("IguanoStand")) tooltip.add(key("iguanodon.standing").withStyle(ChatFormatting.GOLD));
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
            if (rex instanceof com.prehistoricreborn.entity.Maiasaura maia) {
                String[] names = com.prehistoricreborn.entity.Maiasaura.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, maia.getVariantId()))];
                tooltip.add(key("maiasaura.colours", Component.translatable("variant.prehistoricreborn.maiasaura." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (maia.isNestling()) tooltip.add(key("maiasaura.nestling").withStyle(ChatFormatting.YELLOW));
                if (maia.isGuardingNests()) tooltip.add(key("maiasaura.guarding").withStyle(ChatFormatting.AQUA));
                if (maia.isCarryingFood()) tooltip.add(key("maiasaura.carrying").withStyle(ChatFormatting.DARK_GREEN));
                if (maia.isFeedingYoung()) tooltip.add(key("maiasaura.feeding").withStyle(ChatFormatting.GREEN));
                if (maia.isMobbing()) tooltip.add(key("maiasaura.mobbing").withStyle(ChatFormatting.RED));
                if (maia.isMigrating()) tooltip.add(key("maiasaura.migrating").withStyle(ChatFormatting.DARK_AQUA));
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
            if (rex instanceof com.prehistoricreborn.entity.Diplodocus diplo && rex.getClass() == com.prehistoricreborn.entity.Diplodocus.class) {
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
            if (rex instanceof com.prehistoricreborn.entity.Patagotitan patago && rex.getClass() == com.prehistoricreborn.entity.Patagotitan.class) {
                String colours = com.prehistoricreborn.entity.Patagotitan.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Patagotitan.VARIANT_NAMES.length - 1, patago.getVariantId()))];
                tooltip.add(key("patagotitan.colours", Component.translatable("variant.prehistoricreborn.patagotitan." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (!patago.isBaby()) tooltip.add(key("patagotitan.biggest").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("PatagoTrek")) tooltip.add(key("patagotitan.trek").withStyle(ChatFormatting.AQUA));
                if (data.getBoolean("PatagoHidden")) tooltip.add(key("patagotitan.hidden").withStyle(ChatFormatting.DARK_GREEN));
                if (patago.isRumbling()) tooltip.add(key("patagotitan.rumble").withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            if (rex instanceof com.prehistoricreborn.entity.Deinosuchus dsuch) {
                String hide = com.prehistoricreborn.entity.Deinosuchus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Deinosuchus.VARIANT_NAMES.length - 1, dsuch.getVariantId()))];
                tooltip.add(key("deinosuchus.hide", Component.translatable("variant.prehistoricreborn.deinosuchus." + hide))
                        .withStyle(ChatFormatting.GRAY));
                tooltip.add(key("deinosuchus.crocodilian").withStyle(ChatFormatting.DARK_GRAY));
                if (dsuch.isDeathRolling()) tooltip.add(key("deinosuchus.death_roll").withStyle(ChatFormatting.DARK_RED));
                if (data.contains("DsuchHeld")) tooltip.add(key("deinosuchus.holding", data.getString("DsuchHeld")).withStyle(ChatFormatting.RED));
                if (dsuch.isLurking()) tooltip.add(key("deinosuchus.lurking").withStyle(ChatFormatting.DARK_AQUA));
                if (dsuch.isBasking()) tooltip.add(key("deinosuchus.basking").withStyle(ChatFormatting.GOLD));
                if (dsuch.isBellowing()) tooltip.add(key("deinosuchus.bellowing").withStyle(ChatFormatting.LIGHT_PURPLE));
                if (dsuch.isCarryingHatchling()) tooltip.add(key("deinosuchus.carrying").withStyle(ChatFormatting.GREEN));
                if (data.getBoolean("DsuchNest") && dsuch.isFemale()) tooltip.add(key("deinosuchus.nest").withStyle(ChatFormatting.YELLOW));
            }
            if (rex instanceof com.prehistoricreborn.entity.Beelzebufo frog) {
                String skin = com.prehistoricreborn.entity.Beelzebufo.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Beelzebufo.VARIANT_NAMES.length - 1, frog.getVariantId()))];
                tooltip.add(key("beelzebufo.skin", Component.translatable("variant.prehistoricreborn.beelzebufo." + skin)).withStyle(ChatFormatting.GRAY));
                tooltip.add(key("beelzebufo.amphibian").withStyle(ChatFormatting.DARK_GRAY));
                if (frog.isTadpole()) tooltip.add(key("beelzebufo.tadpole", data.getInt("BeelzGrowth")).withStyle(ChatFormatting.AQUA));
                else if (frog.isBaby()) tooltip.add(key("beelzebufo.froglet", data.getInt("BeelzGrowth")).withStyle(ChatFormatting.GREEN));
                if (frog.isBuried()) tooltip.add(key(frog.isLuring() ? "beelzebufo.luring" : "beelzebufo.buried").withStyle(ChatFormatting.DARK_GREEN));
                if (frog.isInflated()) tooltip.add(key("beelzebufo.inflated").withStyle(ChatFormatting.RED));
                int group = data.getInt("BeelzGroup");
                if (group > 1) tooltip.add(key("beelzebufo.group", group).withStyle(ChatFormatting.GOLD));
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
            if (rex instanceof com.prehistoricreborn.entity.Camarasaurus camara && rex.getClass() == com.prehistoricreborn.entity.Camarasaurus.class) {
                String colours = com.prehistoricreborn.entity.Camarasaurus.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Camarasaurus.VARIANT_NAMES.length - 1, camara.getVariantId()))];
                tooltip.add(key("camarasaurus.colours", Component.translatable("variant.prehistoricreborn.camarasaurus." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Migrating")) tooltip.add(key("camarasaurus.migrating").withStyle(ChatFormatting.AQUA));
                if (data.getBoolean("Hiding")) tooltip.add(key("camarasaurus.hiding").withStyle(ChatFormatting.DARK_GREEN));
            }
            if (rex instanceof com.prehistoricreborn.entity.Apatosaurus apato) {
                boolean bronto = apato instanceof com.prehistoricreborn.entity.Brontosaurus;
                String species = bronto ? "brontosaurus" : "apatosaurus";
                String[] names = bronto ? com.prehistoricreborn.entity.Brontosaurus.VARIANT_NAMES : com.prehistoricreborn.entity.Apatosaurus.VARIANT_NAMES;
                String colours = names[Math.max(0, Math.min(names.length - 1, apato.getVariantId()))];
                tooltip.add(key(species + ".colours", Component.translatable("variant.prehistoricreborn." + species + "." + colours))
                        .withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("Sparring")) tooltip.add(key("brontosaurus.sparring").withStyle(ChatFormatting.GOLD));
                if (data.getBoolean("Stampede")) tooltip.add(key("apatosaurus.stampede").withStyle(ChatFormatting.RED));
                if (data.getBoolean("Mourning")) tooltip.add(key("apatosaurus.mourning").withStyle(ChatFormatting.DARK_AQUA));
                if (data.getBoolean("Wounded")) tooltip.add(key("apatosaurus.wounded").withStyle(ChatFormatting.GOLD));
            }
            if (rex instanceof com.prehistoricreborn.entity.sauropod.SauropodDinosaur sauropod && sauropod.isRearing()) {
                tooltip.add(key("sauropod.reared").withStyle(ChatFormatting.YELLOW));
            }
            if (rex instanceof com.prehistoricreborn.entity.Mosasaurus mosa && rex.getClass() == com.prehistoricreborn.entity.Mosasaurus.class) {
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
            if (rex instanceof com.prehistoricreborn.entity.Livyatan livy) {
                String colours = com.prehistoricreborn.entity.Livyatan.VARIANT_NAMES[Math.max(0, Math.min(
                        com.prehistoricreborn.entity.Livyatan.VARIANT_NAMES.length - 1, livy.getVariantId()))];
                tooltip.add(key("livyatan.colours", Component.translatable("variant.prehistoricreborn.livyatan." + colours)).withStyle(ChatFormatting.GRAY));
                if (data.getBoolean("LivyEcho")) tooltip.add(key("livyatan.echolocating").withStyle(ChatFormatting.DARK_AQUA));
                if (data.getBoolean("LivyLocated")) tooltip.add(key("livyatan.located").withStyle(ChatFormatting.RED));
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
        private static void petLines(Out tooltip, com.prehistoricreborn.entity.pet.SmallPetDinosaur pet, CompoundTag data) {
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
            // "Cracked 1/3 · Hatches in ~9 min"; with Jade's detail key also what it hatches as
            JadeLines.addWrapped(tooltip, key("egg.stage", stage, 3).withStyle(ChatFormatting.YELLOW)
                    .append(Component.literal(" \u00b7 ").withStyle(ChatFormatting.DARK_GRAY))
                    .append(key("egg.time", Math.max(1, Math.round(left * TICKS_PER_STAGE / 1200.0F))).withStyle(ChatFormatting.GRAY)));
            ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            String path = id.getPath();
            if (accessor.showDetails() && path.endsWith("_egg")) {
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

    /** Hides Jade's generic item list for the lab machines (their own tooltip shows the slots, labelled). */
    //#if MC >= 12005
    public enum NoItemStorage implements snownee.jade.api.view.IServerExtensionProvider<ItemStack> {
        INSTANCE;

        @Override
        public java.util.List<snownee.jade.api.view.ViewGroup<ItemStack>> getGroups(snownee.jade.api.Accessor<?> accessor) {
            return java.util.List.of();
        }
    //#else
    //$$ // (Jade 11: providers are typed by what they read, the lab machine)
    //$$ public enum NoItemStorage implements snownee.jade.api.view.IServerExtensionProvider<LabMachineBlockEntity, ItemStack> {
    //$$     INSTANCE;
    //$$
    //$$     @Override
    //$$     public java.util.List<snownee.jade.api.view.ViewGroup<ItemStack>> getGroups(net.minecraft.server.level.ServerPlayer player,
    //$$             net.minecraft.server.level.ServerLevel level, LabMachineBlockEntity target, boolean showDetails) {
    //$$         return java.util.List.of();
    //$$     }
    //#endif

        @Override
        public ResourceLocation getUid() {
            return MACHINE_ITEMS;
        }
    }

    public enum MachineProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
        INSTANCE;

        /**
         * Server: the status, the job length, per lane its progress and temperature, and every slot's item (with its
         * components: the DNA tooltips need them).
         */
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
            ListTag items = new ListTag();
            net.minecraft.core.HolderLookup.Provider registries = accessor.getLevel().registryAccess();
            for (int i = 0; i < be.items().getSlots(); i++) {
                ItemStack s = be.items().getStackInSlot(i);
                if (s.isEmpty()) continue;
                CompoundTag e = com.prehistoricreborn.platform.version.VersionCompat.saveItem(s, registries);
                e.putByte("Slot", (byte) i);
                items.add(e);
            }
            data.put("Items", items);
        }

        /**
         * Client: what the machine is doing (or what it needs), each lane with its items and a progress bar (time
         * left), then what is in it and what came out - with the items' icons.
         */
        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            if (!(accessor.getBlockEntity() instanceof LabMachineBlockEntity be)) return;
            CompoundTag data = accessor.getServerData();
            if (!data.contains("Status")) return;
            int status = data.getInt("Status"), max = data.getInt("Max");
            ListTag lanes = data.getList("Lanes", Tag.TAG_COMPOUND);
            MachineKind kind = be.kind;
            ItemStack[] items = new ItemStack[kind.slotCount()];
            java.util.Arrays.fill(items, ItemStack.EMPTY);
            ListTag list = data.getList("Items", Tag.TAG_COMPOUND);
            net.minecraft.core.HolderLookup.Provider registries = accessor.getLevel().registryAccess();
            for (int k = 0; k < list.size(); k++) {
                CompoundTag e = list.getCompound(k);
                int slot = e.getByte("Slot") & 255;
                if (slot < items.length) items[slot] = com.prehistoricreborn.platform.version.VersionCompat.loadItem(registries, e);
            }
            IElementHelper h = IElementHelper.get();
            boolean details = accessor.showDetails();
            // the state
            if (status == LabMachineBlockEntity.WORKING && max > 0) {
                int longest = 0;
                for (int lane = 0; lane < lanes.size(); lane++) {
                    int p = lanes.getCompound(lane).getInt("Progress");
                    if (p > 0) longest = Math.max(longest, max - p);
                }
                JadeLines.addWrapped(tooltip, Component.translatable("gui.prehistoricreborn.lab.screen.working", time(longest)).withStyle(ChatFormatting.GREEN));
            } else if (status >= 0 && status < LabMachineBlockEntity.STATUS_KEYS.length) {
                ChatFormatting colour = status == LabMachineBlockEntity.IDLE ? ChatFormatting.GRAY
                        : status == LabMachineBlockEntity.PAUSED ? ChatFormatting.GOLD : ChatFormatting.RED;
                JadeLines.addWrapped(tooltip, Component.translatable("gui.prehistoricreborn.lab.status." + LabMachineBlockEntity.STATUS_KEYS[status]).withStyle(colour));
            }
            boolean[] listed = new boolean[items.length];
            if (kind == MachineKind.INCUBATOR) {
                // each egg on one row: its icon and a bar with the sex its temperature gives, the share done, the time
                // left (with Jade's detail key, a row with its name above)
                for (int lane = 0; lane < Math.min(5, lanes.size()); lane++) {
                    ItemStack egg = items[lane];
                    listed[lane] = true;
                    if (egg.isEmpty()) continue;
                    CompoundTag l = lanes.getCompound(lane);
                    int progress = l.getInt("Progress"), temp = l.getInt("Temp");
                    DinoDNA dna = DinoDNA.of(egg);
                    ResourceLocation species = dna != null ? dna.species() : speciesOfEgg(egg);
                    boolean hatched = egg.is(com.prehistoricreborn.registry.ModItems.HATCHED_EGG.get());
                    if (details) JadeLines.addWrapped(tooltip, Component.literal((lane + 1) + ". ").append(egg.getHoverName()).withStyle(ChatFormatting.GRAY));
                    tooltip.add(h.item(egg, 0.75F));
                    if (hatched) {
                        tooltip.append(h.text(key("incubator.ready").withStyle(ChatFormatting.GREEN)));
                    } else {
                        Reproduction r = species != null ? Reproduction.of(species) : Reproduction.SEXUAL;
                        MutableComponent sex = r.hasSexes() ? (temp > 50 ? Component.literal("\u2642 ").withStyle(ChatFormatting.AQUA)
                                : Component.literal("\u2640 ").withStyle(ChatFormatting.LIGHT_PURPLE)) : Component.empty();
                        if (max > 0) tooltip.append(bar(h, progress, max, sex));
                        else tooltip.append(h.text(sex));
                    }
                }
            } else if (kind.lanes > 1) {
                // the sequencer's lanes: sample and disc, the progress of each
                for (int lane = 0; lane < Math.min(kind.lanes, lanes.size()); lane++) {
                    ItemStack sample = items[lane * 2], disc = items[lane * 2 + 1];
                    listed[lane * 2] = listed[lane * 2 + 1] = true;
                    if (sample.isEmpty() && disc.isEmpty()) continue;
                    tooltip.add(h.text(key("machine.lane", lane + 1)));
                    if (!sample.isEmpty()) tooltip.append(h.item(sample, 0.75F));
                    if (!disc.isEmpty()) tooltip.append(h.item(disc, 0.75F));
                    int progress = lanes.getCompound(lane).getInt("Progress");
                    if (progress > 0 && max > 0) tooltip.append(bar(h, progress, max, Component.empty()));
                }
            } else if (status == LabMachineBlockEntity.WORKING && max > 0 && !lanes.isEmpty()) {
                tooltip.add(bar(h, lanes.getCompound(0).getInt("Progress"), max, Component.empty()));
            }
            // what came out (and, with Jade's detail key, what else is in it)
            if (details) row(tooltip, h, items, listed, kind, false, "machine.inputs");
            row(tooltip, h, items, listed, kind, true, "machine.outputs");
        }

        /** One line of item icons (inputs or outputs) not listed yet; nothing if there are none. */
        private static void row(ITooltip tooltip, IElementHelper h, ItemStack[] items, boolean[] listed, MachineKind kind, boolean outputs, String label) {
            boolean first = true;
            for (int i = 0; i < items.length; i++) {
                if (listed[i] || items[i].isEmpty() || kind.isOutput(i) != outputs) continue;
                if (first) tooltip.add(h.text(key(label).withStyle(ChatFormatting.GRAY)));
                first = false;
                tooltip.append(h.item(items[i], 0.75F));
            }
        }

        /** A progress bar with the share done and the time left ("45% · ⌛3:20"), after a short prefix (the egg's sex). */
        //#if MC >= 260100
        //$$ /** Jade 26 (Minecraft 26.x) has no element helper any more (JadeUI): the bits of it this plugin uses. */
        //$$ private static final class IElementHelper {
        //$$     private static final IElementHelper INSTANCE = new IElementHelper();
        //$$
        //$$     static IElementHelper get() {
        //$$         return INSTANCE;
        //$$     }
        //$$
        //$$     // (returning the plain layout element: the server loads this provider's class, which must not need Jade's client types)
        //$$     net.minecraft.client.gui.layouts.LayoutElement text(Component text) {   // side-ok: an interface return type is never loaded by the verifier (Jade's Element class would be: it crashed the server)
        //$$         return snownee.jade.api.ui.JadeUI.text(text);
        //$$     }
        //$$
        //$$     net.minecraft.client.gui.layouts.LayoutElement item(ItemStack stack, float scale) {   // side-ok: as text()
        //$$         return snownee.jade.api.ui.JadeUI.item(stack, scale);
        //$$     }
        //$$
        //$$     /** A progress bar: one part (the lab's teal) in a nested box. (Here, not in the provider: turning Jade's element
        //$$      *  into the layout element made the verifier load that client-only interface with the provider on a server.) */
        //$$     net.minecraft.client.gui.layouts.LayoutElement progress(float f, Component text) {   // side-ok: as text()
        //$$         return snownee.jade.api.ui.JadeUI.progress(new snownee.jade.api.view.ProgressView(snownee.jade.api.view.ProgressView.Part.of(f, 0xFF3DFFE0),
        //$$                 text, snownee.jade.api.ui.JadeUI.progressStyle(), BoxStyle.nestedBox()));
        //$$     }
        //$$ }
        //$$
        //$$ /** Jade 26: the bar is a progress view (one part, the lab's teal) in a nested box. */
        //$$ private static net.minecraft.client.gui.layouts.LayoutElement bar(IElementHelper h, int progress, int max, MutableComponent prefix) {   // side-ok: as text()
        //$$     float f = Math.max(0.0F, Math.min(1.0F, progress / (float) max));
        //$$     Component text = prefix.append(key("machine.progress", Math.round(f * 100), time(max - progress)).withStyle(ChatFormatting.WHITE));
        //$$     return h.progress(f, text);
        //$$ }
        //#else
        private static snownee.jade.api.ui.IElement bar(IElementHelper h, int progress, int max, MutableComponent prefix) {
            float f = Math.max(0.0F, Math.min(1.0F, progress / (float) max));
            Component text = prefix.append(key("machine.progress", Math.round(f * 100), time(max - progress)).withStyle(ChatFormatting.WHITE));
            return h.progress(f, text, h.progressStyle().color(0xFF3DFFE0, 0xFF0B8F86), 
                    //#if MC >= 12005
                    BoxStyle.getNestedBox(),
                    //#else
                    //$$ BoxStyle.DEFAULT,
                    //#endif
                    true);
        }
        //#endif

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
