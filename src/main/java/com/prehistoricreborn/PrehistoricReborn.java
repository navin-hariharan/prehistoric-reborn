package com.prehistoricreborn;

import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.entity.TyrannosaurusRex;
import com.prehistoricreborn.entity.ScorpiosRex;
import com.prehistoricreborn.entity.DistortusRex;
import com.prehistoricreborn.entity.VastatosaurusRex;
import com.prehistoricreborn.entity.Dilophosaurus;
import com.prehistoricreborn.entity.Velociraptor;
import com.prehistoricreborn.entity.Baryonyx;
import com.prehistoricreborn.entity.Giganotosaurus;
import com.prehistoricreborn.entity.Spinosaurus;
import com.prehistoricreborn.entity.Carnotaurus;
import com.prehistoricreborn.entity.Allosaurus;
import com.prehistoricreborn.entity.Ceratosaurus;
import com.prehistoricreborn.entity.Herrerasaurus;
import com.prehistoricreborn.entity.Smilodon;
import com.prehistoricreborn.entity.Suchomimus;
import com.prehistoricreborn.entity.Compsognathus;
import com.prehistoricreborn.entity.Microceratus;
import com.prehistoricreborn.entity.Microraptor;
import com.prehistoricreborn.entity.Protoceratops;
import com.prehistoricreborn.entity.Hypsilophodon;
import com.prehistoricreborn.entity.Leaellynasaura;
import com.prehistoricreborn.entity.Pteranodon;
import com.prehistoricreborn.entity.Dimorphodon;
import com.prehistoricreborn.entity.Mosasaurus;
import com.prehistoricreborn.entity.Indoraptor;
import com.prehistoricreborn.entity.Mutadon;
import com.prehistoricreborn.entity.Oviraptor;
import com.prehistoricreborn.entity.IndoraptorEvents;
import com.prehistoricreborn.entity.VastatosaurusEvents;
import com.prehistoricreborn.entity.ScorpiosEvents;
import com.prehistoricreborn.registry.ModEffects;
import com.prehistoricreborn.entity.sound.IndominusSoundBus;
import com.prehistoricreborn.registry.ModBlocks;
import com.prehistoricreborn.registry.ModCreativeTabs;
import com.prehistoricreborn.registry.ModEntities;
import com.prehistoricreborn.registry.ModItems;
import com.prehistoricreborn.registry.ModSounds;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import com.prehistoricreborn.util.ModLog;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

@Mod(PrehistoricReborn.MODID)
public class PrehistoricReborn {
    public static final String MODID = "prehistoricreborn";

    public PrehistoricReborn(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        ModEffects.MOB_EFFECTS.register(modEventBus);
        ModCreativeTabs.TABS.register(modEventBus);
        com.prehistoricreborn.registry.ModDataComponents.COMPONENTS.register(modEventBus);
        com.prehistoricreborn.registry.ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        com.prehistoricreborn.registry.ModMenus.MENUS.register(modEventBus);
        com.prehistoricreborn.lab.LabEvents.register(modEventBus);       // genetics lab: machine item access (mod bus), the syringe (game bus)
        modContainer.registerConfig(ModConfig.Type.COMMON, IndominusConfig.SPEC);

        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::registerSpawnPlacements);
        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::onConfigLoad);
        modEventBus.addListener(this::onConfigReload);
        ModLog.info("Prehistoric Reborn loading: blocks, items, entities and sounds registered; hearing system on the game bus");
        IndominusSoundBus.register();          // hearing of every sound the server plays (game bus)
        ScorpiosEvents.register();             // Scorpios rex: drawn to lightning strikes (game bus)
        VastatosaurusEvents.register();        // Vastatosaurus rex: smells fresh kills and comes to scavenge (game bus)
        com.prehistoricreborn.entity.RugopsEvents.register();   // Rugops: smells fresh blood and comes to scavenge (game bus)
        com.prehistoricreborn.entity.mount.FlyingMountEvents.register();   // flying mounts: no falling off by sneaking mid-air (game bus)
        com.prehistoricreborn.entity.flight.SnatchEvents.register();       // fliers' snatch: struggling free, a drop is never fatal (game bus)
        IndoraptorEvents.register();           // Indoraptor: no sleeping with one hunting nearby - it comes for the bed (game bus)
        com.prehistoricreborn.entity.ecology.VanillaMobReactions.register();   // food chain: vanilla prey runs, villagers panic, wolves/foxes hunt small dinos (game bus)
        com.prehistoricreborn.entity.PachycephalosaurusEvents.register();   // Pachycephalosaurus: anything thrown or shot at it is a taunt (game bus)
        com.prehistoricreborn.item.HandbookItem.register();   // the Paleontologist's Handbook on first join (game bus)
        com.prehistoricreborn.command.DnaCommand.register();  // /prehistoricreborn dna | formula (operators; game bus)
    }

    private void onConfigLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == IndominusConfig.SPEC) logConfig("loaded");
    }

    private void onConfigReload(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == IndominusConfig.SPEC) logConfig("reloaded");
    }

    private static void logConfig(String what) {
        ModLog.info("Config {}: attackPlayers={} attackVillagers={} breakLeaves={} smashBlocks={} naturalBreeding={} hearingRange={} "
                        + "explosionHearingRange={} maxHealth={} attackDamage={} armor={} verboseLogging={} debugToLatestLog={}", what,
                IndominusConfig.attackPlayers(), IndominusConfig.attackVillagers(), IndominusConfig.breakLeaves(), IndominusConfig.smashBlocks(),
                IndominusConfig.naturalBreeding(), IndominusConfig.hearingRange(), IndominusConfig.explosionHearingRange(),
                IndominusConfig.maxHealth(), IndominusConfig.attackDamage(), IndominusConfig.armor(), IndominusConfig.verboseLogging(),
                IndominusConfig.debugToLatestLog());
        ModLog.info("Config {} [tyrannosaurus_rex]: attackPlayers={} attackVillagers={} naturalBreeding={} maxHealth={} attackDamage={} armor={}",
                what, IndominusConfig.trexAttackPlayers(), IndominusConfig.trexAttackVillagers(), IndominusConfig.trexNaturalBreeding(),
                IndominusConfig.trexMaxHealth(), IndominusConfig.trexAttackDamage(), IndominusConfig.trexArmor());
        ModLog.info("Config {} [scorpios_rex]: attackPlayers={} attackVillagers={} parthenogenesis={} climbing={} spineStrike={} maxHealth={} "
                        + "attackDamage={} armor={}", what, IndominusConfig.scorpAttackPlayers(), IndominusConfig.scorpAttackVillagers(),
                IndominusConfig.scorpParthenogenesis(), IndominusConfig.scorpClimbing(), IndominusConfig.scorpSpineStrike(),
                IndominusConfig.scorpMaxHealth(), IndominusConfig.scorpAttackDamage(), IndominusConfig.scorpArmor());
        ModLog.info("Config {} [distortus_rex]: attackPlayers={} attackVillagers={} naturalBreeding={} lightAttraction={} grab={} maxHealth={} "
                        + "attackDamage={} armor={}", what, IndominusConfig.distortusAttackPlayers(), IndominusConfig.distortusAttackVillagers(),
                IndominusConfig.distortusNaturalBreeding(), IndominusConfig.distortusLightAttraction(), IndominusConfig.distortusGrab(),
                IndominusConfig.distortusMaxHealth(), IndominusConfig.distortusAttackDamage(), IndominusConfig.distortusArmor());
        ModLog.info("Config {} [rugops]: attackPlayers={} attackVillagers={} naturalBreeding={} scavenging={} killStealing={} "
                        + "faceDisplay={} opportunist={} maxHealth={} attackDamage={} armor={}", what, IndominusConfig.rugopsAttackPlayers(),
                IndominusConfig.rugopsAttackVillagers(), IndominusConfig.rugopsNaturalBreeding(), IndominusConfig.rugopsScavenging(),
                IndominusConfig.rugopsKillStealing(), IndominusConfig.rugopsFaceDisplay(), IndominusConfig.rugopsOpportunist(),
                IndominusConfig.rugopsMaxHealth(), IndominusConfig.rugopsAttackDamage(), IndominusConfig.rugopsArmor());
        ModLog.info("Config {} [raphus_rex]: attackPlayers={} attackVillagers={} naturalBreeding={} beakCrush={} hookAndToss={} "
                        + "featherDisplay={} clumsyCharge={} fruitLure={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.raphusAttackPlayers(), IndominusConfig.raphusAttackVillagers(), IndominusConfig.raphusNaturalBreeding(),
                IndominusConfig.raphusBeakCrush(), IndominusConfig.raphusHookToss(), IndominusConfig.raphusFeatherDisplay(),
                IndominusConfig.raphusClumsyCharge(), IndominusConfig.raphusFruitLure(), IndominusConfig.raphusMaxHealth(),
                IndominusConfig.raphusAttackDamage(), IndominusConfig.raphusArmor());
        ModLog.info("Config {} [vastatosaurus_rex]: attackPlayers={} attackVillagers={} naturalBreeding={} lurking={} jawGrab={} "
                        + "scentTracking={} maxHealth={} attackDamage={} armor={}", what, IndominusConfig.vrexAttackPlayers(),
                IndominusConfig.vrexAttackVillagers(), IndominusConfig.vrexNaturalBreeding(), IndominusConfig.vrexLurking(),
                IndominusConfig.vrexJawGrab(), IndominusConfig.vrexScentTracking(), IndominusConfig.vrexMaxHealth(),
                IndominusConfig.vrexAttackDamage(), IndominusConfig.vrexArmor());
        ModLog.info("Config {} [indoraptor]: attackPlayers={} attackVillagers={} naturalBreeding={} opensDoors={} tricks={} feignDeath={} "
                        + "laserTargeting={} preventSleep={} maxHealth={} attackDamage={} armor={}", what, IndominusConfig.indoAttackPlayers(),
                IndominusConfig.indoAttackVillagers(), IndominusConfig.indoNaturalBreeding(), IndominusConfig.indoOpensDoors(),
                IndominusConfig.indoTricks(), IndominusConfig.indoFeignDeath(), IndominusConfig.indoLaserTargeting(),
                IndominusConfig.indoPreventSleep(), IndominusConfig.indoMaxHealth(), IndominusConfig.indoAttackDamage(),
                IndominusConfig.indoArmor());
        ModLog.info("Config {} [baryonyx]: attackPlayers={} attackVillagers={} naturalBreeding={} fishing={} siblingPack={} maxHealth={} "
                        + "attackDamage={} armor={}", what, IndominusConfig.baryAttackPlayers(), IndominusConfig.baryAttackVillagers(),
                IndominusConfig.baryNaturalBreeding(), IndominusConfig.baryFishing(), IndominusConfig.barySiblingPack(),
                IndominusConfig.baryMaxHealth(), IndominusConfig.baryAttackDamage(), IndominusConfig.baryArmor());
        ModLog.info("Config {} [giganotosaurus]: attackPlayers={} attackVillagers={} naturalBreeding={} territorial={} rivalry={} "
                        + "laceration={} scentTracking={} stompShockwave={} flareDistraction={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.gigaAttackPlayers(), IndominusConfig.gigaAttackVillagers(), IndominusConfig.gigaNaturalBreeding(),
                IndominusConfig.gigaTerritorial(), IndominusConfig.gigaRivalry(), IndominusConfig.gigaLaceration(),
                IndominusConfig.gigaScentTracking(), IndominusConfig.gigaStompShockwave(), IndominusConfig.gigaFlareDistraction(),
                IndominusConfig.gigaMaxHealth(), IndominusConfig.gigaAttackDamage(), IndominusConfig.gigaArmor());
        ModLog.info("Config {} [carcharodontosaurus]: attackPlayers={} attackVillagers={} naturalBreeding={} laceration={} bloodrage={} "
                        + "warCry={} tailSweep={} woundAndFollow={} scentTracking={} motionVision={} rivalry={} pairHunting={} maxHealth={} "
                        + "attackDamage={} armor={}", what, IndominusConfig.carchaAttackPlayers(), IndominusConfig.carchaAttackVillagers(),
                IndominusConfig.carchaNaturalBreeding(), IndominusConfig.carchaLaceration(), IndominusConfig.carchaBloodrage(),
                IndominusConfig.carchaWarCry(), IndominusConfig.carchaTailSweep(), IndominusConfig.carchaWoundAndFollow(),
                IndominusConfig.carchaScentTracking(), IndominusConfig.carchaMotionVision(), IndominusConfig.carchaRivalry(),
                IndominusConfig.carchaPairHunting(), IndominusConfig.carchaMaxHealth(), IndominusConfig.carchaAttackDamage(),
                IndominusConfig.carchaArmor());
        ModLog.info("Config {} [spinosaurus]: attackPlayers={} attackVillagers={} naturalBreeding={} rexRivalry={} waterAmbush={} "
                        + "fishing={} maxHealth={} attackDamage={} armor={}", what, IndominusConfig.spinoAttackPlayers(),
                IndominusConfig.spinoAttackVillagers(), IndominusConfig.spinoNaturalBreeding(), IndominusConfig.spinoRexRivalry(),
                IndominusConfig.spinoWaterAmbush(), IndominusConfig.spinoFishing(), IndominusConfig.spinoMaxHealth(),
                IndominusConfig.spinoAttackDamage(), IndominusConfig.spinoArmor());
        ModLog.info("Config {} [allosaurus]: attackPlayers={} attackVillagers={} naturalBreeding={} hatchetBite={} groupHunting={} "
                        + "campRaids={} stampede={} maxHealth={} attackDamage={} armor={}", what, IndominusConfig.alloAttackPlayers(),
                IndominusConfig.alloAttackVillagers(), IndominusConfig.alloNaturalBreeding(), IndominusConfig.alloHatchetBite(),
                IndominusConfig.alloGroupHunting(), IndominusConfig.alloCampRaids(), IndominusConfig.alloStampede(),
                IndominusConfig.alloMaxHealth(), IndominusConfig.alloAttackDamage(), IndominusConfig.alloArmor());
        ModLog.info("Config {} [metriacanthosaurus]: attackPlayers={} attackVillagers={} naturalBreeding={} ridgeDisplay={} territorial={} "
                        + "forestLeap={} nightStalker={} maxHealth={} attackDamage={} armor={}", what, IndominusConfig.metriaAttackPlayers(),
                IndominusConfig.metriaAttackVillagers(), IndominusConfig.metriaNaturalBreeding(), IndominusConfig.metriaRidgeDisplay(),
                IndominusConfig.metriaTerritorial(), IndominusConfig.metriaForestLeap(), IndominusConfig.metriaNightStalker(),
                IndominusConfig.metriaMaxHealth(), IndominusConfig.metriaAttackDamage(), IndominusConfig.metriaArmor());
        ModLog.info("Config {} [ceratosaurus]: attackPlayers={} attackVillagers={} naturalBreeding={} waterAmbush={} fishing={} "
                        + "bladeTeeth={} osteoderms={} rivalry={} fearsSpinosaurus={} fearsLava={} stampede={} calmWhenFed={} maxHealth={} "
                        + "attackDamage={} armor={}", what, IndominusConfig.ceratoAttackPlayers(), IndominusConfig.ceratoAttackVillagers(),
                IndominusConfig.ceratoNaturalBreeding(), IndominusConfig.ceratoWaterAmbush(), IndominusConfig.ceratoFishing(),
                IndominusConfig.ceratoBladeTeeth(), IndominusConfig.ceratoOsteoderms(), IndominusConfig.ceratoRivalry(),
                IndominusConfig.ceratoFearsSpinosaurus(), IndominusConfig.ceratoFearsLava(), IndominusConfig.ceratoStampede(),
                IndominusConfig.ceratoCalmWhenFed(), IndominusConfig.ceratoMaxHealth(), IndominusConfig.ceratoAttackDamage(),
                IndominusConfig.ceratoArmor());
        ModLog.info("Config {} [herrerasaurus]: attackPlayers={} attackVillagers={} naturalBreeding={} pounce={} jawGrip={} handClaws={} "
                        + "coverAmbush={} nightHunter={} solitary={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.herreraAttackPlayers(), IndominusConfig.herreraAttackVillagers(), IndominusConfig.herreraNaturalBreeding(),
                IndominusConfig.herreraPounce(), IndominusConfig.herreraJawGrip(), IndominusConfig.herreraHandClaws(),
                IndominusConfig.herreraCoverAmbush(), IndominusConfig.herreraNightHunter(), IndominusConfig.herreraSolitary(),
                IndominusConfig.herreraMaxHealth(), IndominusConfig.herreraAttackDamage(), IndominusConfig.herreraArmor());
        ModLog.info("Config {} [proceratosaurus]: attackPlayers={} attackVillagers={} naturalBreeding={} scissorBite={} pounce={} "
                        + "groupHunting={} crestDisplay={} wary={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.proceraAttackPlayers(), IndominusConfig.proceraAttackVillagers(), IndominusConfig.proceraNaturalBreeding(),
                IndominusConfig.proceraScissorBite(), IndominusConfig.proceraPounce(), IndominusConfig.proceraGroupHunting(),
                IndominusConfig.proceraCrestDisplay(), IndominusConfig.proceraWary(),
                IndominusConfig.proceraMaxHealth(), IndominusConfig.proceraAttackDamage(), IndominusConfig.proceraArmor());
        ModLog.info("Config {} [majungasaurus]: attackPlayers={} attackVillagers={} naturalBreeding={} biteAndHold={} cannibalism={} "
                        + "hornDisplay={} coverAmbush={} sauropodHunter={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.majungaAttackPlayers(), IndominusConfig.majungaAttackVillagers(), IndominusConfig.majungaNaturalBreeding(),
                IndominusConfig.majungaBiteAndHold(), IndominusConfig.majungaCannibalism(), IndominusConfig.majungaHornDisplay(),
                IndominusConfig.majungaCoverAmbush(), IndominusConfig.majungaSauropodHunter(), IndominusConfig.majungaMaxHealth(),
                IndominusConfig.majungaAttackDamage(), IndominusConfig.majungaArmor());
        ModLog.info("Config {} [smilodon]: attackPlayers={} attackVillagers={} naturalBreeding={} pounce={} pinAndStab={} sabreBleeding={} "
                        + "brokenSabres={} coverAmbush={} prides={} prideHunting={} prideCare={} coldAdapted={} maxHealth={} attackDamage={} armor={}",
                what, IndominusConfig.smiloAttackPlayers(), IndominusConfig.smiloAttackVillagers(), IndominusConfig.smiloNaturalBreeding(),
                IndominusConfig.smiloPounce(), IndominusConfig.smiloPinAndStab(), IndominusConfig.smiloSabreBleeding(),
                IndominusConfig.smiloBrokenSabres(), IndominusConfig.smiloCoverAmbush(), IndominusConfig.smiloPrides(),
                IndominusConfig.smiloPrideHunting(), IndominusConfig.smiloPrideCare(), IndominusConfig.smiloColdAdapted(),
                IndominusConfig.smiloMaxHealth(), IndominusConfig.smiloAttackDamage(), IndominusConfig.smiloArmor());
        ModLog.info("Config {} [hyaenodon]: attackPlayers={} attackVillagers={} naturalBreeding={} packSizeForPlayers={} packHunting={} "
                        + "lunge={} boneCrusher={} scavenging={} mobbing={} peckingOrder={} whoops={} maxHealth={} attackDamage={} armor={}",
                what, IndominusConfig.hyaenoAttackPlayers(), IndominusConfig.hyaenoAttackVillagers(), IndominusConfig.hyaenoNaturalBreeding(),
                IndominusConfig.hyaenoPackSizeForPlayers(), IndominusConfig.hyaenoPackHunting(), IndominusConfig.hyaenoLunge(),
                IndominusConfig.hyaenoBoneCrusher(), IndominusConfig.hyaenoScavenging(), IndominusConfig.hyaenoMobbing(),
                IndominusConfig.hyaenoPeckingOrder(), IndominusConfig.hyaenoWhoops(), IndominusConfig.hyaenoMaxHealth(),
                IndominusConfig.hyaenoAttackDamage(), IndominusConfig.hyaenoArmor());
        ModLog.info("Config {} [suchomimus]: attackPlayers={} attackVillagers={} naturalBreeding={} fishing={} waterSnap={} thumbClaws={} "
                        + "givesWayToSpinosaurus={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.suchoAttackPlayers(), IndominusConfig.suchoAttackVillagers(), IndominusConfig.suchoNaturalBreeding(),
                IndominusConfig.suchoFishing(), IndominusConfig.suchoWaterSnap(), IndominusConfig.suchoThumbClaws(),
                IndominusConfig.suchoGivesWay(), IndominusConfig.suchoMaxHealth(), IndominusConfig.suchoAttackDamage(),
                IndominusConfig.suchoArmor());
        ModLog.info("Config {} [compsognathus]: attackPlayers={} naturalBreeding={} taming={} venom={} fetch={} sentinel={} hoarding={} "
                        + "maxHealth={} attackDamage={} armor={}", what, IndominusConfig.compyAttackPlayers(),
                IndominusConfig.compyNaturalBreeding(), IndominusConfig.compyTaming(), IndominusConfig.compyVenom(),
                IndominusConfig.compyFetch(), IndominusConfig.compySentinel(), IndominusConfig.compyHoarding(),
                IndominusConfig.compyMaxHealth(), IndominusConfig.compyAttackDamage(), IndominusConfig.compyArmor());
        ModLog.info("Config {} [segisaurus]: attackPlayers={} naturalBreeding={} taming={} scout={} excavating={} digging={} digMinutes={} "
                        + "heatShelter={} sandBath={} maxHealth={} attackDamage={} armor={}", what, IndominusConfig.segiAttackPlayers(),
                IndominusConfig.segiNaturalBreeding(), IndominusConfig.segiTaming(), IndominusConfig.segiScout(),
                IndominusConfig.segiExcavating(), IndominusConfig.segiDigging(), IndominusConfig.segiDigMinutes(),
                IndominusConfig.segiHeatShelter(), IndominusConfig.segiSandBath(), IndominusConfig.segiMaxHealth(),
                IndominusConfig.segiAttackDamage(), IndominusConfig.segiArmor());
        ModLog.info("Config {} [chilesaurus]: bluff={} bluffChance={} swipe={} herdSize={} naturalBreeding={} maxHealth={} attackDamage={} armor={}",
                what, IndominusConfig.chileBluff(), IndominusConfig.chileBluffChance(), IndominusConfig.chileSwipe(), IndominusConfig.chileHerdSize(),
                IndominusConfig.chileNaturalBreeding(), IndominusConfig.chileMaxHealth(), IndominusConfig.chileAttackDamage(), IndominusConfig.chileArmor());
        ModLog.info("Config {} [mussaurus]: naturalBreeding={} herdSize={} crecheRadius={} colonyNesting={} rearingDisplay={} thumbClawBleeds={} hatchlingSpeed={} maxHealth={} attackDamage={} armor={}",
                what, IndominusConfig.mussNaturalBreeding(), IndominusConfig.mussHerdSize(), IndominusConfig.mussCrecheRadius(), IndominusConfig.mussColonyNesting(),
                IndominusConfig.mussRearingDisplay(), IndominusConfig.mussThumbClawBleeds(), IndominusConfig.mussHatchlingSpeed(), IndominusConfig.mussMaxHealth(),
                IndominusConfig.mussAttackDamage(), IndominusConfig.mussArmor());
        ModLog.info("Config {} [maiasaura]: naturalBreeding={} colonyNesting={} buildNests={} nestlingTicks={} parentFeeding={} "
                        + "nestDefence={} colonyMobbing={} migration={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.maiaNaturalBreeding(), IndominusConfig.maiaColonyNesting(), IndominusConfig.maiaBuildNests(),
                IndominusConfig.maiaNestlingTicks(), IndominusConfig.maiaParentFeeding(), IndominusConfig.maiaNestDefence(),
                IndominusConfig.maiaColonyMobbing(), IndominusConfig.maiaMigration(), IndominusConfig.maiaMaxHealth(),
                IndominusConfig.maiaAttackDamage(), IndominusConfig.maiaArmor());
        ModLog.info("Config {} [chasmosaurus]: territorial={} warnRadius={} calfRing={} frillFlush={} intimidation={} bluffCharge={} "
                        + "displayContests={} courtship={} beakBite={} mixedHerds={} naturalBreeding={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.chasmoTerritorial(), IndominusConfig.chasmoWarnRadius(), IndominusConfig.chasmoCalfRing(),
                IndominusConfig.chasmoFrillFlush(), IndominusConfig.chasmoIntimidation(), IndominusConfig.chasmoBluffCharge(),
                IndominusConfig.chasmoDisplayContests(), IndominusConfig.chasmoCourtship(), IndominusConfig.chasmoBeakBite(),
                IndominusConfig.chasmoMixedHerds(), IndominusConfig.chasmoNaturalBreeding(), IndominusConfig.chasmoMaxHealth(),
                IndominusConfig.chasmoAttackDamage(), IndominusConfig.chasmoArmor());
        ModLog.info("Config {} [mammoth]: territorial={} warnRadius={} naturalBreeding={} calfRing={} riding={} taming={} trunkFetch={} "
                        + "snowSweep={} trunkSpray={} mourning={} contactRumbles={} heatStress={} chargeKnockAside={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.mammothTerritorial(), IndominusConfig.mammothWarnRadius(), IndominusConfig.mammothNaturalBreeding(),
                IndominusConfig.mammothCalfRing(), IndominusConfig.mammothRiding(), IndominusConfig.mammothTaming(), IndominusConfig.mammothTrunkFetch(),
                IndominusConfig.mammothSnowSweep(), IndominusConfig.mammothTrunkSpray(), IndominusConfig.mammothMourning(),
                IndominusConfig.mammothContactRumbles(), IndominusConfig.mammothHeatStress(), IndominusConfig.mammothChargeKnock(),
                IndominusConfig.mammothMaxHealth(), IndominusConfig.mammothAttackDamage(), IndominusConfig.mammothArmor());
        ModLog.info("Config {} [deinotherium]: territorial={} warnRadius={} calfRing={} barkStripping={} branchPulling={} bathing={} musth={} "
                        + "musthIntervalDays={} waterholeDominance={} rallyCall={} tuskHook={} solitaryBulls={} naturalBreeding={} maxHealth={} "
                        + "attackDamage={} armor={}", what,
                IndominusConfig.deinoTerritorial(), IndominusConfig.deinoWarnRadius(), IndominusConfig.deinoCalfRing(),
                IndominusConfig.deinoBarkStripping(), IndominusConfig.deinoBranchPulling(), IndominusConfig.deinoBathing(),
                IndominusConfig.deinoMusth(), IndominusConfig.deinoMusthIntervalDays(), IndominusConfig.deinoWaterholeDominance(),
                IndominusConfig.deinoRallyCall(), IndominusConfig.deinoTuskHook(), IndominusConfig.deinoSolitaryBulls(),
                IndominusConfig.deinoNaturalBreeding(), IndominusConfig.deinoMaxHealth(), IndominusConfig.deinoAttackDamage(),
                IndominusConfig.deinoArmor());
        ModLog.info("Config {} [elasmotherium]: territorial={} warnRadius={} chargeMultiplier={} chargeSmashes={} motherCharges={} hornDuels={} "
                        + "snowDigging={} coldAdapted={} overheats={} taming={} naturalBreeding={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.elasmoTerritorial(), IndominusConfig.elasmoWarnRadius(), IndominusConfig.elasmoChargeMultiplier(),
                IndominusConfig.elasmoChargeSmashes(), IndominusConfig.elasmoMotherCharges(), IndominusConfig.elasmoHornDuels(),
                IndominusConfig.elasmoSnowDigging(), IndominusConfig.elasmoColdAdapted(), IndominusConfig.elasmoOverheats(),
                IndominusConfig.elasmoTaming(), IndominusConfig.elasmoNaturalBreeding(), IndominusConfig.elasmoMaxHealth(),
                IndominusConfig.elasmoAttackDamage(), IndominusConfig.elasmoArmor());
        ModLog.info("Config {} [arsinoitherium]: territorial={} warnRadius={} hornContests={} territorialBellow={} bellowRadius={} "
                        + "footDrumAlarm={} shove={} wading={} waterRefuge={} naturalBreeding={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.arsinoTerritorial(), IndominusConfig.arsinoWarnRadius(), IndominusConfig.arsinoHornContests(),
                IndominusConfig.arsinoBellow(), IndominusConfig.arsinoBellowRadius(), IndominusConfig.arsinoFootDrum(),
                IndominusConfig.arsinoShove(), IndominusConfig.arsinoWading(), IndominusConfig.arsinoWaterRefuge(),
                IndominusConfig.arsinoNaturalBreeding(), IndominusConfig.arsinoMaxHealth(), IndominusConfig.arsinoAttackDamage(),
                IndominusConfig.arsinoArmor());
        ModLog.info("Config {} [megatherium]: territorial={} warnRadius={} rearingDisplay={} clawsBleed={} clawStab={} ossicleHide={} "
                        + "killThief={} insectHater={} branchPulling={} naturalBreeding={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.megaTerritorial(), IndominusConfig.megaWarnRadius(), IndominusConfig.megaRearingDisplay(),
                IndominusConfig.megaClawsBleed(), IndominusConfig.megaClawStab(), IndominusConfig.megaOssicleHide(),
                IndominusConfig.megaKillThief(), IndominusConfig.megaInsectHater(), IndominusConfig.megaBranchPulling(),
                IndominusConfig.megaNaturalBreeding(), IndominusConfig.megaMaxHealth(), IndominusConfig.megaAttackDamage(),
                IndominusConfig.megaArmor());
        ModLog.info("Config {} [coelurus]: attackPlayers={} attackVillagers={} naturalBreeding={} dartEscape={} snatch={} scavenging={} "
                        + "insectForaging={} maxHealth={} attackDamage={} armor={}", what, IndominusConfig.coelAttackPlayers(),
                IndominusConfig.coelAttackVillagers(), IndominusConfig.coelNaturalBreeding(), IndominusConfig.coelDartEscape(),
                IndominusConfig.coelSnatch(), IndominusConfig.coelScavenging(), IndominusConfig.coelForaging(),
                IndominusConfig.coelMaxHealth(), IndominusConfig.coelAttackDamage(), IndominusConfig.coelArmor());
        ModLog.info("Config {} [troodon]: attackPlayers={} naturalBreeding={} taming={} nocturnal={} venom={} paralysisTicks={} "
                        + "hitAndRun={} lightShy={} brooding={} nightWatcher={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.troodonAttackPlayers(), IndominusConfig.troodonNaturalBreeding(), IndominusConfig.troodonTaming(),
                IndominusConfig.troodonNocturnal(), IndominusConfig.troodonVenom(), IndominusConfig.troodonParalysisTicks(),
                IndominusConfig.troodonHitAndRun(), IndominusConfig.troodonLightShy(), IndominusConfig.troodonBrooding(),
                IndominusConfig.troodonNightWatcher(), IndominusConfig.troodonMaxHealth(), IndominusConfig.troodonAttackDamage(),
                IndominusConfig.troodonArmor());
        ModLog.info("Config {} [ornithomimus]: naturalBreeding={} swerve={} wingDisplay={} corneredKick={} foraging={} maxHealth={} "
                        + "attackDamage={} armor={}", what, IndominusConfig.orniNaturalBreeding(), IndominusConfig.orniSwerve(),
                IndominusConfig.orniWingDisplay(), IndominusConfig.orniCorneredKick(), IndominusConfig.orniForaging(),
                IndominusConfig.orniMaxHealth(), IndominusConfig.orniAttackDamage(), IndominusConfig.orniArmor());
        ModLog.info("Config {} [zhenyuanopterus]: naturalBreeding={} fishing={} sweepChance={} flight={} snatch={} fightsBack={} "
                        + "staminaCost={} maxHealth={} attackDamage={} armor={}", what, IndominusConfig.zhenNaturalBreeding(),
                IndominusConfig.zhenFishing(), IndominusConfig.zhenSweepChance(), IndominusConfig.zhenFlight(), IndominusConfig.zhenSnatch(),
                IndominusConfig.zhenFightsBack(), IndominusConfig.zhenStaminaCost(), IndominusConfig.zhenMaxHealth(),
                IndominusConfig.zhenAttackDamage(), IndominusConfig.zhenArmor());
        ModLog.info("Config {} [moganopterus]: naturalBreeding={} wadeFishing={} skimFishing={} snatchSmallPrey={} colony={} nestDefence={} "
                        + "soaringRange={} maxHealth={} attackDamage={} armor={}", what, IndominusConfig.mogaNaturalBreeding(),
                IndominusConfig.mogaWadeFishing(), IndominusConfig.mogaSkimFishing(), IndominusConfig.mogaSnatch(), IndominusConfig.mogaColony(),
                IndominusConfig.mogaNestDefence(), IndominusConfig.mogaSoaringRange(), IndominusConfig.mogaMaxHealth(),
                IndominusConfig.mogaAttackDamage(), IndominusConfig.mogaArmor());
        ModLog.info("Config {} [tropeognathus]: naturalBreeding={} skimFishing={} dynamicSoaring={} voyages={} voyageRange={} lek={} "
                        + "crestDuels={} stormShelter={} snatch={} defendsItself={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.tropeoNaturalBreeding(), IndominusConfig.tropeoSkimFishing(), IndominusConfig.tropeoDynamicSoaring(),
                IndominusConfig.tropeoVoyages(), IndominusConfig.tropeoVoyageRange(), IndominusConfig.tropeoLek(), IndominusConfig.tropeoCrestDuels(),
                IndominusConfig.tropeoStormShelter(), IndominusConfig.tropeoSnatch(), IndominusConfig.tropeoDefendsItself(),
                IndominusConfig.tropeoMaxHealth(), IndominusConfig.tropeoAttackDamage(), IndominusConfig.tropeoArmor());
        ModLog.info("Config {} [alvarezsaurus]: naturalBreeding={} insectDigging={} silverfishDigging={} nocturnal={} keenEars={} "
                        + "flockAlarm={} fightsBackCornered={} maxHealth={} attackDamage={} armor={}", what, IndominusConfig.alvaNaturalBreeding(),
                IndominusConfig.alvaDigging(), IndominusConfig.alvaSilverfishDigging(), IndominusConfig.alvaNocturnal(),
                IndominusConfig.alvaKeenEars(), IndominusConfig.alvaFlockAlarm(), IndominusConfig.alvaFightsBack(),
                IndominusConfig.alvaMaxHealth(), IndominusConfig.alvaAttackDamage(), IndominusConfig.alvaArmor());
        ModLog.info("Config {} [hypsilophodon]: naturalBreeding={} taming={} zigzagEscape={} herdAlarm={} runningMate={} foraging={} "
                        + "pathfinder={} cropRaiding={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.hypsiNaturalBreeding(), IndominusConfig.hypsiTaming(), IndominusConfig.hypsiZigzag(),
                IndominusConfig.hypsiHerdAlarm(), IndominusConfig.hypsiRunningMate(), IndominusConfig.hypsiForaging(),
                IndominusConfig.hypsiPathfinder(), IndominusConfig.hypsiCropRaiding(), IndominusConfig.hypsiMaxHealth(),
                IndominusConfig.hypsiAttackDamage(), IndominusConfig.hypsiArmor());
        ModLog.info("Config {} [othnielia]: naturalBreeding={} taming={} zigzagEscape={} giantFollower={} footDodge={} sentinel={} "
                        + "lookout={} rallyGiants={} nightWatch={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.othnNaturalBreeding(), IndominusConfig.othnTaming(), IndominusConfig.othnZigzag(),
                IndominusConfig.othnGiantFollower(), IndominusConfig.othnFootDodge(), IndominusConfig.othnSentinel(),
                IndominusConfig.othnLookout(), IndominusConfig.othnRallyGiants(), IndominusConfig.othnNightWatch(),
                IndominusConfig.othnMaxHealth(), IndominusConfig.othnAttackDamage(), IndominusConfig.othnArmor());
        ModLog.info("Config {} [dodo]: naturalBreeding={} taming={} naive={} clumsy={} melonCraze={} wingDisplay={} laysEggs={} "
                        + "gardener={} gizzardSown={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.dodoNaturalBreeding(), IndominusConfig.dodoTaming(), IndominusConfig.dodoNaive(),
                IndominusConfig.dodoClumsy(), IndominusConfig.dodoMelonCraze(), IndominusConfig.dodoWingDisplay(),
                IndominusConfig.dodoLaysEggs(), IndominusConfig.dodoGardener(), IndominusConfig.dodoGizzardSown(),
                IndominusConfig.dodoMaxHealth(), IndominusConfig.dodoAttackDamage(), IndominusConfig.dodoArmor());
        ModLog.info("Config {} [leptictidium]: naturalBreeding={} taming={} skittish={} foraging={} dodge={} snuffler={} "
                        + "snuffleRange={} pestControl={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.leptiNaturalBreeding(), IndominusConfig.leptiTaming(), IndominusConfig.leptiSkittish(),
                IndominusConfig.leptiForaging(), IndominusConfig.leptiDodge(), IndominusConfig.leptiSnuffler(),
                IndominusConfig.leptiSnuffleRange(), IndominusConfig.leptiPestControl(), IndominusConfig.leptiMaxHealth(),
                IndominusConfig.leptiAttackDamage(), IndominusConfig.leptiArmor());
        ModLog.info("Config {} [kairuku]: naturalBreeding={} swimming={} porpoising={} sliding={} fishing={} colony={} brooding={} "
                        + "warmth={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.kairuNaturalBreeding(), IndominusConfig.kairuSwimming(), IndominusConfig.kairuPorpoising(),
                IndominusConfig.kairuSliding(), IndominusConfig.kairuFishing(), IndominusConfig.kairuColony(),
                IndominusConfig.kairuBrooding(), IndominusConfig.kairuWarmth(), IndominusConfig.kairuMaxHealth(),
                IndominusConfig.kairuAttackDamage(), IndominusConfig.kairuArmor());
        ModLog.info("Config {} [leaellynasaura]: naturalBreeding={} taming={} coldResistant={} nightEyes={} clanAlarm={} dodge={} "
                        + "snowGrazing={} stormRest={} warmth={} nightWatch={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.leaellynNaturalBreeding(), IndominusConfig.leaellynTaming(), IndominusConfig.leaellynColdResistant(),
                IndominusConfig.leaellynNightEyes(), IndominusConfig.leaellynClanAlarm(), IndominusConfig.leaellynDodge(),
                IndominusConfig.leaellynSnowGrazing(), IndominusConfig.leaellynStormRest(), IndominusConfig.leaellynWarmth(),
                IndominusConfig.leaellynNightWatch(), IndominusConfig.leaellynMaxHealth(), IndominusConfig.leaellynAttackDamage(),
                IndominusConfig.leaellynArmor());
        ModLog.info("Config {} [microraptor]: naturalBreeding={} taming={} gliding={} climbing={} shoulderRiding={} ownerGlide={} "
                        + "scout={} hoarding={} lanternMischief={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.microNaturalBreeding(), IndominusConfig.microTaming(), IndominusConfig.microGliding(),
                IndominusConfig.microClimbing(), IndominusConfig.microShoulder(), IndominusConfig.microOwnerGlide(),
                IndominusConfig.microScout(), IndominusConfig.microHoarding(), IndominusConfig.microLanterns(),
                IndominusConfig.microMaxHealth(), IndominusConfig.microAttackDamage(), IndominusConfig.microArmor());
        ModLog.info("Config {} [protoceratops]: naturalBreeding={} taming={} beakLock={} guard={} digging={} excavating={} grazing={} "
                        + "maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.protoNaturalBreeding(), IndominusConfig.protoTaming(), IndominusConfig.protoBeakLock(),
                IndominusConfig.protoGuard(), IndominusConfig.protoDigging(), IndominusConfig.protoExcavating(),
                IndominusConfig.protoGrazing(), IndominusConfig.protoMaxHealth(), IndominusConfig.protoAttackDamage(),
                IndominusConfig.protoArmor());
        ModLog.info("Config {} [microceratus]: naturalBreeding={} taming={} scatter={} eatsLitter={} foraging={} pickFlowers={} "
                        + "earlyWarning={} decoy={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.microceraNaturalBreeding(), IndominusConfig.microceraTaming(), IndominusConfig.microceraScatter(),
                IndominusConfig.microceraLitter(), IndominusConfig.microceraForaging(), IndominusConfig.microceraPickFlowers(),
                IndominusConfig.microceraEarlyWarning(), IndominusConfig.microceraDecoy(), IndominusConfig.microceraMaxHealth(),
                IndominusConfig.microceraAttackDamage(), IndominusConfig.microceraArmor());
        ModLog.info("Config {} [dimorphodon]: attackPlayers={} flockMobbing={} tackle={} flight={} climbing={} fishing={} "
                        + "staminaCost={} naturalBreeding={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.dimorphAttackPlayers(), IndominusConfig.dimorphFlockMobbing(), IndominusConfig.dimorphTackle(),
                IndominusConfig.dimorphFlight(), IndominusConfig.dimorphClimbing(), IndominusConfig.dimorphFishing(),
                IndominusConfig.dimorphStaminaCost(), IndominusConfig.dimorphNaturalBreeding(), IndominusConfig.dimorphMaxHealth(),
                IndominusConfig.dimorphAttackDamage(), IndominusConfig.dimorphArmor());
        ModLog.info("Config {} [ludodactylus]: nestDefence={} colonyMobbing={} flight={} fishing={} snatch={} crestDisplay={} "
                        + "leafCough={} naturalBreeding={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.ludoNestDefence(), IndominusConfig.ludoColonyMobbing(), IndominusConfig.ludoFlight(),
                IndominusConfig.ludoFishing(), IndominusConfig.ludoSnatch(), IndominusConfig.ludoCrestDisplay(),
                IndominusConfig.ludoLeafCough(), IndominusConfig.ludoNaturalBreeding(), IndominusConfig.ludoMaxHealth(),
                IndominusConfig.ludoAttackDamage(), IndominusConfig.ludoArmor());
        ModLog.info("Config {} [cearadactylus]: attackPlayers={} colonyMobbing={} flight={} fishing={} snatch={} staminaCost={} "
                        + "naturalBreeding={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.cearaAttackPlayers(), IndominusConfig.cearaColonyMobbing(), IndominusConfig.cearaFlight(),
                IndominusConfig.cearaFishing(), IndominusConfig.cearaSnatch(), IndominusConfig.cearaStaminaCost(),
                IndominusConfig.cearaNaturalBreeding(), IndominusConfig.cearaMaxHealth(), IndominusConfig.cearaAttackDamage(),
                IndominusConfig.cearaArmor());
        ModLog.info("Config {} [mosasaurus]: attackPlayers={} attackVillagers={} naturalBreeding={} breach={} dragUnder={} "
                        + "capsizeBoats={} breakBoats={} bloodScent={} strandingDamage={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.mosaAttackPlayers(), IndominusConfig.mosaAttackVillagers(), IndominusConfig.mosaNaturalBreeding(),
                IndominusConfig.mosaBreach(), IndominusConfig.mosaDragUnder(), IndominusConfig.mosaBoats(), IndominusConfig.mosaBreakBoats(),
                IndominusConfig.mosaBloodScent(), IndominusConfig.mosaStranding(), IndominusConfig.mosaMaxHealth(),
                IndominusConfig.mosaAttackDamage(), IndominusConfig.mosaArmor());
        ModLog.info("Config {} [dunkleosteus]: attackPlayers={} attackVillagers={} naturalBreeding={} armourCrushingBite={} "
                        + "shieldBreakingBite={} suctionBite={} armouredHead={} biteBoats={} regurgitateBoluses={} cannibalism={} "
                        + "suffocatesOnLand={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.dunkAttackPlayers(), IndominusConfig.dunkAttackVillagers(), IndominusConfig.dunkNaturalBreeding(),
                IndominusConfig.dunkArmourCrush(), IndominusConfig.dunkShieldBreak(), IndominusConfig.dunkSuction(),
                IndominusConfig.dunkArmouredHead(), IndominusConfig.dunkBiteBoats(), IndominusConfig.dunkBoluses(),
                IndominusConfig.dunkCannibalism(), IndominusConfig.dunkSuffocates(), IndominusConfig.dunkMaxHealth(),
                IndominusConfig.dunkAttackDamage(), IndominusConfig.dunkArmor());
        ModLog.info("Config {} [livyatan]: attackPlayers={} attackVillagers={} naturalBreeding={} echolocation={} echoRange={} echoReveal={} "
                        + "stunClick={} headRam={} breakBoats={} dragUnder={} tearingBite={} pods={} fightsMosasaurus={} breaching={} "
                        + "breathSeconds={} stranding={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.livyAttackPlayers(), IndominusConfig.livyAttackVillagers(), IndominusConfig.livyNaturalBreeding(),
                IndominusConfig.livyEcholocation(), IndominusConfig.livyEchoRange(), IndominusConfig.livyEchoReveal(),
                IndominusConfig.livyStunClick(), IndominusConfig.livyHeadRam(), IndominusConfig.livyBreakBoats(), IndominusConfig.livyDragUnder(),
                IndominusConfig.livyTearingBite(), IndominusConfig.livyPods(), IndominusConfig.livyFightsMosasaurus(), IndominusConfig.livyBreaching(),
                IndominusConfig.livyBreathSeconds(), IndominusConfig.livyStranding(), IndominusConfig.livyMaxHealth(),
                IndominusConfig.livyAttackDamage(), IndominusConfig.livyArmor());
        ModLog.info("Config {} [sauropods]: rearing={} sneeze={} trample={} | [brachiosaurus]: naturalBreeding={} maxHealth={} "
                        + "attackDamage={} armor={}", what, IndominusConfig.sauropodRearing(), IndominusConfig.sauropodSneeze(),
                IndominusConfig.sauropodTrample(), IndominusConfig.brachioNaturalBreeding(), IndominusConfig.brachioMaxHealth(),
                IndominusConfig.brachioAttackDamage(), IndominusConfig.brachioArmor());
        ModLog.info("Config {} [diplodocus]: naturalBreeding={} maxHealth={} attackDamage={} armor={} whipCrack={} warningCrack={} "
                        + "sweepFeeding={} hatchlingsHide={}", what, IndominusConfig.diploNaturalBreeding(), IndominusConfig.diploMaxHealth(),
                IndominusConfig.diploAttackDamage(), IndominusConfig.diploArmor(), IndominusConfig.diploWhipCrack(),
                IndominusConfig.diploWarningCrack(), IndominusConfig.diploSweepFeeding(), IndominusConfig.diploHatchlingsHide());
        ModLog.info("Config {} [ankylodocus]: naturalBreeding={} maxHealth={} attackDamage={} armor={} clubBreaksBones={} spikes={} "
                        + "spikeDamage={} warningSwing={} groundShake={}", what, IndominusConfig.ankydocNaturalBreeding(),
                IndominusConfig.ankydocMaxHealth(), IndominusConfig.ankydocAttackDamage(), IndominusConfig.ankydocArmor(),
                IndominusConfig.ankydocClubBreaksBones(), IndominusConfig.ankydocSpikes(), IndominusConfig.ankydocSpikeDamage(),
                IndominusConfig.ankydocWarningSwing(), IndominusConfig.ankydocGroundShake());
        ModLog.info("Config {} [paraceratherium]: naturalBreeding={} protectiveMothers={} warnRadius={} calfShelter={} neckFights={} "
                        + "stompAndKick={} dustBaths={} droughtHardy={} taming={} tameFeedings={} calfGrowthDays={} maxHealth={} attackDamage={} "
                        + "armor={}", what, IndominusConfig.paracerNaturalBreeding(), IndominusConfig.paracerProtectiveMothers(),
                IndominusConfig.paracerWarnRadius(), IndominusConfig.paracerCalfShelter(), IndominusConfig.paracerNeckFights(),
                IndominusConfig.paracerStompAndKick(), IndominusConfig.paracerDustBaths(), IndominusConfig.paracerDroughtHardy(),
                IndominusConfig.paracerTaming(), IndominusConfig.paracerTameFeedings(), IndominusConfig.paracerCalfGrowthDays(),
                IndominusConfig.paracerMaxHealth(), IndominusConfig.paracerAttackDamage(), IndominusConfig.paracerArmor());
        ModLog.info("Config {} [vectipelta]: naturalBreeding={} crouch={} canBeFlipped={} spikes={} spikeDamage={} flankSwing={} "
                        + "spikesBleed={} groupSize={} maxHealth={} attackDamage={} armor={}", what, IndominusConfig.vectiNaturalBreeding(),
                IndominusConfig.vectiCrouch(), IndominusConfig.vectiCanBeFlipped(), IndominusConfig.vectiSpikes(),
                IndominusConfig.vectiSpikeDamage(), IndominusConfig.vectiFlankSwing(), IndominusConfig.vectiSpikesBleed(),
                IndominusConfig.vectiGroupSize(), IndominusConfig.vectiMaxHealth(), IndominusConfig.vectiAttackDamage(),
                IndominusConfig.vectiArmor());
        ModLog.info("Config {} [mamenchisaurus]: naturalBreeding={} maxHealth={} attackDamage={} armor={} reachFeeding={} tailClub={} "
                        + "sentinel={} roundupPanic={} calvesShelter={}", what, IndominusConfig.mamenNaturalBreeding(), IndominusConfig.mamenMaxHealth(),
                IndominusConfig.mamenAttackDamage(), IndominusConfig.mamenArmor(), IndominusConfig.mamenReachFeeding(), IndominusConfig.mamenTailClub(),
                IndominusConfig.mamenSentinel(), IndominusConfig.mamenRoundupPanic(), IndominusConfig.mamenCalvesShelter());
        ModLog.info("Config {} [apatosaurus]: naturalBreeding={} maxHealth={} attackDamage={} armor={} tailCrack={} mourning={} "
                        + "stampede={} calfRing={}", what, IndominusConfig.apatoNaturalBreeding(), IndominusConfig.apatoMaxHealth(),
                IndominusConfig.apatoAttackDamage(), IndominusConfig.apatoArmor(), IndominusConfig.apatoTailCrack(),
                IndominusConfig.apatoMourning(), IndominusConfig.apatoStampede(), IndominusConfig.apatoCalfRing());
        ModLog.info("Config {} [camarasaurus]: naturalBreeding={} maxHealth={} attackDamage={} armor={} migration={} toughDiet={} "
                        + "hatchlingsHide={} calfRing={} stompBreaksBones={}", what, IndominusConfig.camaraNaturalBreeding(),
                IndominusConfig.camaraMaxHealth(), IndominusConfig.camaraAttackDamage(), IndominusConfig.camaraArmor(),
                IndominusConfig.camaraMigration(), IndominusConfig.camaraToughDiet(), IndominusConfig.camaraHatchlingsHide(),
                IndominusConfig.camaraCalfRing(), IndominusConfig.camaraStompBreaksBones());
        ModLog.info("Config {} [nigersaurus]: naturalBreeding={} maxHealth={} attackDamage={} armor={} mowing={} shedsTeeth={} "
                        + "waterRefuge={}", what, IndominusConfig.nigerNaturalBreeding(), IndominusConfig.nigerMaxHealth(),
                IndominusConfig.nigerAttackDamage(), IndominusConfig.nigerArmor(), IndominusConfig.nigerMowing(),
                IndominusConfig.nigerShedsTeeth(), IndominusConfig.nigerWaterRefuge());
        ModLog.info("Config {} [dreadnoughtus]: naturalBreeding={} maxHealth={} attackDamage={} armor={} fearsNothing={} osteoderms={} "
                        + "tailSwipe={} groundShake={} forestTrampling={} bigAppetite={} throatDisplay={} warmNests={}", what,
                IndominusConfig.dreadNaturalBreeding(), IndominusConfig.dreadMaxHealth(), IndominusConfig.dreadAttackDamage(),
                IndominusConfig.dreadArmor(), IndominusConfig.dreadFearsNothing(), IndominusConfig.dreadOsteoderms(),
                IndominusConfig.dreadTailSwipe(), IndominusConfig.dreadGroundShake(), IndominusConfig.dreadForestTrampling(),
                IndominusConfig.dreadBigAppetite(), IndominusConfig.dreadThroatDisplay(), IndominusConfig.dreadWarmNests());
        ModLog.info("Config {} [patagotitan]: naturalBreeding={} maxHealth={} attackDamage={} armor={} infrasound={} infrasoundRange={} "
                        + "migration={} titanicStomp={} groundShake={} forestTrampling={} hatchlingsHide={} guardianParents={} tailSwipe={} "
                        + "longLived={}", what, IndominusConfig.patagoNaturalBreeding(), IndominusConfig.patagoMaxHealth(),
                IndominusConfig.patagoAttackDamage(), IndominusConfig.patagoArmor(), IndominusConfig.patagoInfrasound(),
                IndominusConfig.patagoInfrasoundRange(), IndominusConfig.patagoMigration(), IndominusConfig.patagoTitanicStomp(),
                IndominusConfig.patagoGroundShake(), IndominusConfig.patagoForestTrampling(), IndominusConfig.patagoHatchlingsHide(),
                IndominusConfig.patagoGuardianParents(), IndominusConfig.patagoTailSwipe(), IndominusConfig.patagoLongLived());
        ModLog.info("Config {} [dimetrodon]: attackPlayers={} attackVillagers={} naturalBreeding={} sunWarmth={} sailDisplay={} "
                        + "territoryRadius={} ambush={} fishing={} twoKindsOfTeeth={} cannibalism={} huddle={} maxHealth={} attackDamage={} "
                        + "armor={}", what, IndominusConfig.dimetroAttackPlayers(), IndominusConfig.dimetroAttackVillagers(),
                IndominusConfig.dimetroNaturalBreeding(), IndominusConfig.dimetroSunWarmth(), IndominusConfig.dimetroSailDisplay(),
                IndominusConfig.dimetroTerritoryRadius(), IndominusConfig.dimetroAmbush(), IndominusConfig.dimetroFishing(),
                IndominusConfig.dimetroTwoKindsOfTeeth(), IndominusConfig.dimetroCannibalism(), IndominusConfig.dimetroHuddle(),
                IndominusConfig.dimetroMaxHealth(), IndominusConfig.dimetroAttackDamage(), IndominusConfig.dimetroArmor());
        ModLog.info("Config {} [deinosuchus]: attackPlayers={} attackVillagers={} naturalBreeding={} ambush={} deathRoll={} drownPrey={} "
                        + "shellCrusher={} basking={} bellow={} nestGuard={} nestMound={} fishing={} maxHealth={} attackDamage={} armor={}",
                what, IndominusConfig.dsuchAttackPlayers(), IndominusConfig.dsuchAttackVillagers(), IndominusConfig.dsuchNaturalBreeding(),
                IndominusConfig.dsuchAmbush(), IndominusConfig.dsuchDeathRoll(), IndominusConfig.dsuchDrownPrey(),
                IndominusConfig.dsuchShellCrusher(), IndominusConfig.dsuchBasking(), IndominusConfig.dsuchBellow(),
                IndominusConfig.dsuchNestGuard(), IndominusConfig.dsuchNestMound(), IndominusConfig.dsuchFishing(),
                IndominusConfig.dsuchMaxHealth(), IndominusConfig.dsuchAttackDamage(), IndominusConfig.dsuchArmor());
        ModLog.info("Config {} [postosuchus]: attackPlayers={} attackVillagers={} naturalBreeding={} coverAmbush={} grabAndShake={} "
                        + "rearing={} dominanceFights={} scentMarking={} territoryRadius={} scattersPacks={} herdStragglers={} drought={} "
                        + "maxHealth={} attackDamage={} armor={}", what, IndominusConfig.postoAttackPlayers(), IndominusConfig.postoAttackVillagers(),
                IndominusConfig.postoNaturalBreeding(), IndominusConfig.postoCoverAmbush(), IndominusConfig.postoGrabAndShake(),
                IndominusConfig.postoRearing(), IndominusConfig.postoDominanceFights(), IndominusConfig.postoScentMarking(),
                IndominusConfig.postoTerritoryRadius(), IndominusConfig.postoScattersPacks(), IndominusConfig.postoHerdStragglers(),
                IndominusConfig.postoDrought(), IndominusConfig.postoMaxHealth(), IndominusConfig.postoAttackDamage(), IndominusConfig.postoArmor());
        ModLog.info("Config {} [beelzebufo]: attackPlayers={} attackVillagers={} naturalBreeding={} groupSizeForPlayers={} ambush={} "
                        + "lure={} tongue={} cementingPaste={} swallowWhole={} inflate={} headShield={} chorus={} biteWhenHandled={} "
                        + "tadpoles={} maxHealth={} attackDamage={} armor={}", what, IndominusConfig.beelzAttackPlayers(),
                IndominusConfig.beelzAttackVillagers(), IndominusConfig.beelzNaturalBreeding(), IndominusConfig.beelzGroupForPlayers(),
                IndominusConfig.beelzAmbush(), IndominusConfig.beelzLure(), IndominusConfig.beelzTongue(), IndominusConfig.beelzCementingPaste(),
                IndominusConfig.beelzSwallowWhole(), IndominusConfig.beelzInflate(), IndominusConfig.beelzHeadShield(),
                IndominusConfig.beelzChorus(), IndominusConfig.beelzBiteWhenHandled(), IndominusConfig.beelzTadpoles(),
                IndominusConfig.beelzMaxHealth(), IndominusConfig.beelzAttackDamage(), IndominusConfig.beelzArmor());
        ModLog.info("Config {} [achillobator]: attackPlayers={} attackVillagers={} naturalBreeding={} packCalls={} leadsRaptors={} "
                        + "heavyPounce={} sickleClaws={} dominanceFights={} mateDisplay={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.achilloAttackPlayers(), IndominusConfig.achilloAttackVillagers(), IndominusConfig.achilloNaturalBreeding(),
                IndominusConfig.achilloPackCalls(), IndominusConfig.achilloLeadsRaptors(), IndominusConfig.achilloHeavyPounce(),
                IndominusConfig.achilloSickleClaws(), IndominusConfig.achilloDominanceFights(), IndominusConfig.achilloMateDisplay(),
                IndominusConfig.achilloMaxHealth(), IndominusConfig.achilloAttackDamage(), IndominusConfig.achilloArmor());
        ModLog.info("Config {} [titanis]: attackPlayers={} attackVillagers={} naturalBreeding={} hatchetStrikes={} grabAndSlam={} "
                        + "talonKick={} grassAmbush={} pairHunting={} display={} killThief={} dustBath={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.titanisAttackPlayers(), IndominusConfig.titanisAttackVillagers(), IndominusConfig.titanisNaturalBreeding(),
                IndominusConfig.titanisHatchetStrikes(), IndominusConfig.titanisGrabAndSlam(), IndominusConfig.titanisTalonKick(),
                IndominusConfig.titanisGrassAmbush(), IndominusConfig.titanisPairHunting(), IndominusConfig.titanisDisplay(),
                IndominusConfig.titanisKillThief(), IndominusConfig.titanisDustBath(), IndominusConfig.titanisMaxHealth(),
                IndominusConfig.titanisAttackDamage(), IndominusConfig.titanisArmor());
        ModLog.info("Config {} [spinoraptor]: attackPlayers={} attackVillagers={} naturalBreeding={} packCalls={} fishing={} sailDisplay={} "
                        + "sickleClaws={} toughHide={} socialNeeds={} lonelyMinutes={} breakOut={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.spinorAttackPlayers(), IndominusConfig.spinorAttackVillagers(), IndominusConfig.spinorNaturalBreeding(),
                IndominusConfig.spinorPackCalls(), IndominusConfig.spinorFishing(), IndominusConfig.spinorSailDisplay(),
                IndominusConfig.spinorSickleClaws(), IndominusConfig.spinorToughHide(), IndominusConfig.spinorSocialNeeds(),
                IndominusConfig.spinorLonelyTicks() / 1200.0D, IndominusConfig.spinorBreakOut(), IndominusConfig.spinorMaxHealth(),
                IndominusConfig.spinorAttackDamage(), IndominusConfig.spinorArmor());
        ModLog.info("Config {} [guanlong]: attackPlayers={} attackVillagers={} naturalBreeding={} crestDisplay={} fragileCrest={} "
                        + "familyCalls={} pounce={} sauropodWary={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.guanAttackPlayers(), IndominusConfig.guanAttackVillagers(), IndominusConfig.guanNaturalBreeding(),
                IndominusConfig.guanCrestDisplay(), IndominusConfig.guanFragileCrest(), IndominusConfig.guanFamilyCalls(),
                IndominusConfig.guanPounce(), IndominusConfig.guanSauropodWary(), IndominusConfig.guanMaxHealth(),
                IndominusConfig.guanAttackDamage(), IndominusConfig.guanArmor());
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        ModLog.debug("Registering every prehistoric animal's attributes");
        event.put(ModEntities.INDOMINUS_REX.get(), IndominusRex.createAttributes().build());
        event.put(ModEntities.TYRANNOSAURUS_REX.get(), TyrannosaurusRex.createTyrannosaurusAttributes().build());
        event.put(ModEntities.SCORPIOS_REX.get(), ScorpiosRex.createScorpiosAttributes().build());
        event.put(ModEntities.DISTORTUS_REX.get(), DistortusRex.createDistortusAttributes().build());
        event.put(ModEntities.RAPHUS_REX.get(), com.prehistoricreborn.entity.RaphusRex.createRaphusAttributes().build());
        event.put(ModEntities.RUGOPS.get(), com.prehistoricreborn.entity.Rugops.createRugopsAttributes().build());
        event.put(ModEntities.VASTATOSAURUS_REX.get(), VastatosaurusRex.createVastatosaurusAttributes().build());
        event.put(ModEntities.INDORAPTOR.get(), Indoraptor.createIndoraptorAttributes().build());
        event.put(ModEntities.DILOPHOSAURUS.get(), Dilophosaurus.createDilophosaurusAttributes().build());
        event.put(ModEntities.MUTADON.get(), Mutadon.createMutadonAttributes().build());
        event.put(ModEntities.SPINORAPTOR.get(), com.prehistoricreborn.entity.Spinoraptor.createSpinoraptorAttributes().build());
        event.put(ModEntities.GUANLONG.get(), com.prehistoricreborn.entity.Guanlong.createGuanlongAttributes().build());
        event.put(ModEntities.OVIRAPTOR.get(), Oviraptor.createOviraptorAttributes().build());
        event.put(ModEntities.ACHILLOBATOR.get(), com.prehistoricreborn.entity.Achillobator.createAchillobatorAttributes().build());
        event.put(ModEntities.TITANIS.get(), com.prehistoricreborn.entity.Titanis.createTitanisAttributes().build());
        event.put(ModEntities.VELOCIRAPTOR.get(), Velociraptor.createVelociraptorAttributes().build());
        event.put(ModEntities.BARYONYX.get(), Baryonyx.createBaryonyxAttributes().build());
        event.put(ModEntities.GIGANOTOSAURUS.get(), Giganotosaurus.createGiganotosaurusAttributes().build());
        event.put(ModEntities.CARCHARODONTOSAURUS.get(), com.prehistoricreborn.entity.Carcharodontosaurus.createCarcharodontosaurusAttributes().build());
        event.put(ModEntities.SPINOSAURUS.get(), Spinosaurus.createSpinosaurusAttributes().build());
        event.put(ModEntities.CARNOTAURUS.get(), Carnotaurus.createCarnotaurusAttributes().build());
        event.put(ModEntities.ALLOSAURUS.get(), Allosaurus.createAllosaurusAttributes().build());
        event.put(ModEntities.METRIACANTHOSAURUS.get(), com.prehistoricreborn.entity.Metriacanthosaurus.createMetriacanthosaurusAttributes().build());
        event.put(ModEntities.CERATOSAURUS.get(), Ceratosaurus.createCeratosaurusAttributes().build());
        event.put(ModEntities.HERRERASAURUS.get(), Herrerasaurus.createHerrerasaurusAttributes().build());
        event.put(ModEntities.PROCERATOSAURUS.get(), com.prehistoricreborn.entity.Proceratosaurus.createProceratosaurusAttributes().build());
        event.put(ModEntities.MAJUNGASAURUS.get(), com.prehistoricreborn.entity.Majungasaurus.createMajungasaurusAttributes().build());
        event.put(ModEntities.SMILODON.get(), Smilodon.createSmilodonAttributes().build());
        event.put(ModEntities.HYAENODON.get(), com.prehistoricreborn.entity.Hyaenodon.createHyaenodonAttributes().build());
        event.put(ModEntities.SUCHOMIMUS.get(), Suchomimus.createSuchomimusAttributes().build());
        event.put(ModEntities.COMPSOGNATHUS.get(), Compsognathus.createCompsognathusAttributes().build());
        event.put(ModEntities.COELURUS.get(), com.prehistoricreborn.entity.Coelurus.createCoelurusAttributes().build());
        event.put(ModEntities.SEGISAURUS.get(), com.prehistoricreborn.entity.Segisaurus.createSegisaurusAttributes().build());
        event.put(ModEntities.TROODON.get(), com.prehistoricreborn.entity.Troodon.createTroodonAttributes().build());
        event.put(ModEntities.TROPEOGNATHUS.get(), com.prehistoricreborn.entity.Tropeognathus.createTropeognathusAttributes().build());
        event.put(ModEntities.ALVAREZSAURUS.get(), com.prehistoricreborn.entity.Alvarezsaurus.createAlvarezsaurusAttributes().build());
        event.put(ModEntities.MICRORAPTOR.get(), Microraptor.createMicroraptorAttributes().build());
        event.put(ModEntities.PROTOCERATOPS.get(), Protoceratops.createProtoceratopsAttributes().build());
        event.put(ModEntities.HYPSILOPHODON.get(), Hypsilophodon.createHypsilophodonAttributes().build());
        event.put(ModEntities.OTHNIELIA.get(), com.prehistoricreborn.entity.Othnielia.createOthnieliaAttributes().build());
        event.put(ModEntities.LEAELLYNASAURA.get(), Leaellynasaura.createLeaellynasauraAttributes().build());
        event.put(ModEntities.LEPTICTIDIUM.get(), com.prehistoricreborn.entity.Leptictidium.createLeptictidiumAttributes().build());
        event.put(ModEntities.DODO.get(), com.prehistoricreborn.entity.Dodo.createDodoAttributes().build());
        event.put(ModEntities.MICROCERATUS.get(), Microceratus.createMicroceratusAttributes().build());
        event.put(ModEntities.PTERANODON.get(), Pteranodon.createPteranodonAttributes().build());
        event.put(ModEntities.QUETZALCOATLUS.get(), com.prehistoricreborn.entity.Quetzalcoatlus.createQuetzalcoatlusAttributes().build());
        event.put(ModEntities.DIMORPHODON.get(), Dimorphodon.createDimorphodonAttributes().build());
        event.put(ModEntities.ZHENYUANOPTERUS.get(), com.prehistoricreborn.entity.Zhenyuanopterus.createZhenyuanopterusAttributes().build());
        event.put(ModEntities.MOGANOPTERUS.get(), com.prehistoricreborn.entity.Moganopterus.createMoganopterusAttributes().build());
        event.put(ModEntities.LUDODACTYLUS.get(), com.prehistoricreborn.entity.Ludodactylus.createLudodactylusAttributes().build());
        event.put(ModEntities.CEARADACTYLUS.get(), com.prehistoricreborn.entity.Cearadactylus.createCearadactylusAttributes().build());
        event.put(ModEntities.TRICERATOPS.get(), com.prehistoricreborn.entity.Triceratops.createTriceratopsAttributes().build());
        event.put(ModEntities.STYRACOSAURUS.get(), com.prehistoricreborn.entity.Styracosaurus.createStyracosaurusAttributes().build());
        event.put(ModEntities.SINOCERATOPS.get(), com.prehistoricreborn.entity.Sinoceratops.createSinoceratopsAttributes().build());
        event.put(ModEntities.CHASMOSAURUS.get(), com.prehistoricreborn.entity.Chasmosaurus.createChasmosaurusAttributes().build());
        event.put(ModEntities.MAMMOTH.get(), com.prehistoricreborn.entity.Mammoth.createMammothAttributes().build());
        event.put(ModEntities.DEINOTHERIUM.get(), com.prehistoricreborn.entity.Deinotherium.createDeinotheriumAttributes().build());
        event.put(ModEntities.ELASMOTHERIUM.get(), com.prehistoricreborn.entity.Elasmotherium.createElasmotheriumAttributes().build());
        event.put(ModEntities.ARSINOITHERIUM.get(), com.prehistoricreborn.entity.Arsinoitherium.createArsinoitheriumAttributes().build());
        event.put(ModEntities.MEGATHERIUM.get(), com.prehistoricreborn.entity.Megatherium.createMegatheriumAttributes().build());
        event.put(ModEntities.GALLIMIMUS.get(), com.prehistoricreborn.entity.Gallimimus.createGallimimusAttributes().build());
        event.put(ModEntities.KAIRUKU.get(), com.prehistoricreborn.entity.Kairuku.createKairukuAttributes().build());
        event.put(ModEntities.ORNITHOMIMUS.get(), com.prehistoricreborn.entity.Ornithomimus.createOrnithomimusAttributes().build());
        event.put(ModEntities.PACHYCEPHALOSAURUS.get(), com.prehistoricreborn.entity.Pachycephalosaurus.createPachycephalosaurusAttributes().build());
        event.put(ModEntities.STEGOSAURUS.get(), com.prehistoricreborn.entity.Stegosaurus.createStegosaurusAttributes().build());
        event.put(ModEntities.ANKYLOSAURUS.get(), com.prehistoricreborn.entity.Ankylosaurus.createAnkylosaurusAttributes().build());
        event.put(ModEntities.VECTIPELTA.get(), com.prehistoricreborn.entity.Vectipelta.createVectipeltaAttributes().build());
        event.put(ModEntities.PARACERATHERIUM.get(), com.prehistoricreborn.entity.Paraceratherium.createParaceratheriumAttributes().build());
        event.put(ModEntities.PARASAUROLOPHUS.get(), com.prehistoricreborn.entity.Parasaurolophus.createParasaurolophusAttributes().build());
        event.put(ModEntities.CORYTHOSAURUS.get(), com.prehistoricreborn.entity.Corythosaurus.createCorythosaurusAttributes().build());
        event.put(ModEntities.EDMONTOSAURUS.get(), com.prehistoricreborn.entity.Edmontosaurus.createEdmontosaurusAttributes().build());
        event.put(ModEntities.LAMBEOSAURUS.get(), com.prehistoricreborn.entity.Lambeosaurus.createLambeosaurusAttributes().build());
        event.put(ModEntities.MAIASAURA.get(), com.prehistoricreborn.entity.Maiasaura.createMaiasauraAttributes().build());
        event.put(ModEntities.MOSASAURUS.get(), Mosasaurus.createMosasaurusAttributes().build());
        event.put(ModEntities.DUNKLEOSTEUS.get(), com.prehistoricreborn.entity.Dunkleosteus.createDunkleosteusAttributes().build());
        event.put(ModEntities.LIVYATAN.get(), com.prehistoricreborn.entity.Livyatan.createLivyatanAttributes().build());
        event.put(ModEntities.BRACHIOSAURUS.get(), com.prehistoricreborn.entity.Brachiosaurus.createBrachiosaurusAttributes().build());
        event.put(ModEntities.DIPLODOCUS.get(), com.prehistoricreborn.entity.Diplodocus.createDiplodocusAttributes().build());
        event.put(ModEntities.ANKYLODOCUS.get(), com.prehistoricreborn.entity.Ankylodocus.createAnkylodocusAttributes().build());
        event.put(ModEntities.MAMENCHISAURUS.get(), com.prehistoricreborn.entity.Mamenchisaurus.createMamenchisaurusAttributes().build());
        event.put(ModEntities.APATOSAURUS.get(), com.prehistoricreborn.entity.Apatosaurus.createApatosaurusAttributes().build());
        event.put(ModEntities.CAMARASAURUS.get(), com.prehistoricreborn.entity.Camarasaurus.createCamarasaurusAttributes().build());
        event.put(ModEntities.NIGERSAURUS.get(), com.prehistoricreborn.entity.Nigersaurus.createNigersaurusAttributes().build());
        event.put(ModEntities.DREADNOUGHTUS.get(), com.prehistoricreborn.entity.Dreadnoughtus.createDreadnoughtusAttributes().build());
        event.put(ModEntities.PATAGOTITAN.get(), com.prehistoricreborn.entity.Patagotitan.createPatagotitanAttributes().build());
        event.put(ModEntities.DIMETRODON.get(), com.prehistoricreborn.entity.Dimetrodon.createDimetrodonAttributes().build());
        event.put(ModEntities.DEINOSUCHUS.get(), com.prehistoricreborn.entity.Deinosuchus.createDeinosuchusAttributes().build());
        event.put(ModEntities.POSTOSUCHUS.get(), com.prehistoricreborn.entity.Postosuchus.createPostosuchusAttributes().build());
        event.put(ModEntities.BEELZEBUFO.get(), com.prehistoricreborn.entity.Beelzebufo.createBeelzebufoAttributes().build());
        event.put(ModEntities.THERIZINOSAURUS.get(), com.prehistoricreborn.entity.Therizinosaurus.createTherizinosaurusAttributes().build());
        event.put(ModEntities.CHILESAURUS.get(), com.prehistoricreborn.entity.Chilesaurus.createChilesaurusAttributes().build());
        event.put(ModEntities.MUSSAURUS.get(), com.prehistoricreborn.entity.Mussaurus.createMussaurusAttributes().build());
    }

    /** Natural spawning: biomes come from the biome modifier + biome tag (data/prehistoricreborn/...), editable by datapack. */
    private void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
        ModLog.debug("Registering Indominus rex spawn placement (ON_GROUND, MOTION_BLOCKING_NO_LEAVES)");
        event.register(ModEntities.INDOMINUS_REX.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                IndominusRex::checkIndominusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.TYRANNOSAURUS_REX.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                TyrannosaurusRex::checkTyrannosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SCORPIOS_REX.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ScorpiosRex::checkScorpiosSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.DISTORTUS_REX.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                DistortusRex::checkDistortusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.RAPHUS_REX.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.RaphusRex::checkRaphusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.RUGOPS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Rugops::checkRugopsSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.VASTATOSAURUS_REX.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                VastatosaurusRex::checkVastatosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.INDORAPTOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Indoraptor::checkIndoraptorSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.DILOPHOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Dilophosaurus::checkDilophosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MUTADON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mutadon::checkMutadonSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SPINORAPTOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Spinoraptor::checkSpinoraptorSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.GUANLONG.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Guanlong::checkGuanlongSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.OVIRAPTOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Oviraptor::checkOviraptorSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ACHILLOBATOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Achillobator::checkAchillobatorSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.TITANIS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Titanis::checkTitanisSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.VELOCIRAPTOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Velociraptor::checkVelociraptorSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.BARYONYX.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Baryonyx::checkBaryonyxSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.GIGANOTOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Giganotosaurus::checkGiganotosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.CARCHARODONTOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Carcharodontosaurus::checkCarcharodontosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.THERIZINOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Therizinosaurus::checkTherizinosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.CHILESAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Chilesaurus::checkChilesaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MUSSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Mussaurus::checkMussaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SPINOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Spinosaurus::checkSpinosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.CARNOTAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Carnotaurus::checkCarnotaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ALLOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Allosaurus::checkAllosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.METRIACANTHOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Metriacanthosaurus::checkMetriacanthosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.CERATOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Ceratosaurus::checkCeratosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.HERRERASAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Herrerasaurus::checkHerrerasaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PROCERATOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Proceratosaurus::checkProceratosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MAJUNGASAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Majungasaurus::checkMajungasaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SMILODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Smilodon::checkSmilodonSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.HYAENODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Hyaenodon::checkHyaenodonSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SUCHOMIMUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Suchomimus::checkSuchomimusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.COMPSOGNATHUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Compsognathus::checkCompsognathusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.COELURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Coelurus::checkCoelurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SEGISAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Segisaurus::checkSegisaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.TROODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Troodon::checkTroodonSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.TROPEOGNATHUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Tropeognathus::checkTropeognathusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ALVAREZSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Alvarezsaurus::checkAlvarezsaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MICRORAPTOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Microraptor::checkMicroraptorSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PROTOCERATOPS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Protoceratops::checkProtoceratopsSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.HYPSILOPHODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Hypsilophodon::checkHypsilophodonSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.OTHNIELIA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Othnielia::checkOthnieliaSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.LEAELLYNASAURA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Leaellynasaura::checkLeaellynasauraSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.LEPTICTIDIUM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Leptictidium::checkLeptictidiumSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.DODO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Dodo::checkDodoSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MICROCERATUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Microceratus::checkMicroceratusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PTERANODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Pteranodon::checkPteranodonSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.QUETZALCOATLUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Quetzalcoatlus::checkQuetzalcoatlusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.DIMORPHODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Dimorphodon::checkDimorphodonSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ZHENYUANOPTERUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Zhenyuanopterus::checkZhenyuanopterusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MOGANOPTERUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Moganopterus::checkMoganopterusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.LUDODACTYLUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Ludodactylus::checkLudodactylusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.CEARADACTYLUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Cearadactylus::checkCearadactylusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.TRICERATOPS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Triceratops::checkTriceratopsSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.STYRACOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Styracosaurus::checkStyracosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SINOCERATOPS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Sinoceratops::checkSinoceratopsSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.CHASMOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Chasmosaurus::checkChasmosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MAMMOTH.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Mammoth::checkMammothSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.DEINOTHERIUM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Deinotherium::checkDeinotheriumSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ELASMOTHERIUM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Elasmotherium::checkElasmotheriumSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ARSINOITHERIUM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Arsinoitherium::checkArsinoitheriumSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MEGATHERIUM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Megatherium::checkMegatheriumSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.GALLIMIMUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Gallimimus::checkGallimimusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.KAIRUKU.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Kairuku::checkKairukuSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ORNITHOMIMUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Ornithomimus::checkOrnithomimusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PACHYCEPHALOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Pachycephalosaurus::checkPachycephalosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.STEGOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Stegosaurus::checkStegosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ANKYLOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Ankylosaurus::checkAnkylosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.VECTIPELTA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Vectipelta::checkVectipeltaSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PARACERATHERIUM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Paraceratherium::checkParaceratheriumSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PARASAUROLOPHUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Parasaurolophus::checkParasaurolophusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.CORYTHOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Corythosaurus::checkCorythosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.EDMONTOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Edmontosaurus::checkEdmontosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.LAMBEOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Lambeosaurus::checkLambeosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MAIASAURA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Maiasaura::checkMaiasauraSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        // (a swimmer: placed in water, on the sea floor heightmap)
        event.register(ModEntities.BRACHIOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Brachiosaurus::checkBrachiosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.DIPLODOCUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Diplodocus::checkDiplodocusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ANKYLODOCUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Ankylodocus::checkAnkylodocusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MAMENCHISAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Mamenchisaurus::checkMamenchisaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.APATOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Apatosaurus::checkApatosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.CAMARASAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Camarasaurus::checkCamarasaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.NIGERSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Nigersaurus::checkNigersaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.DREADNOUGHTUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Dreadnoughtus::checkDreadnoughtusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PATAGOTITAN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Patagotitan::checkPatagotitanSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.DIMETRODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Dimetrodon::checkDimetrodonSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.DEINOSUCHUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Deinosuchus::checkDeinosuchusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.POSTOSUCHUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Postosuchus::checkPostosuchusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.BEELZEBUFO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Beelzebufo::checkBeelzebufoSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MOSASAURUS.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                Mosasaurus::checkMosasaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.DUNKLEOSTEUS.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                com.prehistoricreborn.entity.Dunkleosteus::checkDunkleosteusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.LIVYATAN.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                com.prehistoricreborn.entity.Livyatan::checkLivyatanSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    /** One spawn egg: the colour is picked by the biome it is used in (see IndominusVariant#forBiome). */
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.INDOMINUS_REX_SPAWN_EGG.get());
            event.accept(ModItems.TYRANNOSAURUS_REX_SPAWN_EGG.get());
            event.accept(ModItems.SCORPIOS_REX_SPAWN_EGG.get());
            event.accept(ModItems.DISTORTUS_REX_SPAWN_EGG.get());
            event.accept(ModItems.VASTATOSAURUS_REX_SPAWN_EGG.get());
            event.accept(ModItems.INDORAPTOR_SPAWN_EGG.get());
            event.accept(ModItems.DILOPHOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.MUTADON_SPAWN_EGG.get());
            event.accept(ModItems.SPINORAPTOR_SPAWN_EGG.get());
            event.accept(ModItems.GUANLONG_SPAWN_EGG.get());
            event.accept(ModItems.RAPHUS_REX_SPAWN_EGG.get());
            event.accept(ModItems.RUGOPS_SPAWN_EGG.get());
            event.accept(ModItems.OVIRAPTOR_SPAWN_EGG.get());
            event.accept(ModItems.VELOCIRAPTOR_SPAWN_EGG.get());
            event.accept(ModItems.ACHILLOBATOR_SPAWN_EGG.get());
            event.accept(ModItems.TITANIS_SPAWN_EGG.get());
            event.accept(ModItems.BARYONYX_SPAWN_EGG.get());
            event.accept(ModItems.GIGANOTOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.CARCHARODONTOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.SPINOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.CARNOTAURUS_SPAWN_EGG.get());
            event.accept(ModItems.ALLOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.METRIACANTHOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.CERATOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.HERRERASAURUS_SPAWN_EGG.get());
            event.accept(ModItems.PROCERATOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.MAJUNGASAURUS_SPAWN_EGG.get());
            event.accept(ModItems.SMILODON_SPAWN_EGG.get());
            event.accept(ModItems.HYAENODON_SPAWN_EGG.get());
            event.accept(ModItems.SUCHOMIMUS_SPAWN_EGG.get());
            event.accept(ModItems.COMPSOGNATHUS_SPAWN_EGG.get());
            event.accept(ModItems.COELURUS_SPAWN_EGG.get());
            event.accept(ModItems.SEGISAURUS_SPAWN_EGG.get());
            event.accept(ModItems.TROODON_SPAWN_EGG.get());
            event.accept(ModItems.TROPEOGNATHUS_SPAWN_EGG.get());
            event.accept(ModItems.ALVAREZSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.MICRORAPTOR_SPAWN_EGG.get());
            event.accept(ModItems.PROTOCERATOPS_SPAWN_EGG.get());
            event.accept(ModItems.HYPSILOPHODON_SPAWN_EGG.get());
            event.accept(ModItems.OTHNIELIA_SPAWN_EGG.get());
            event.accept(ModItems.LEAELLYNASAURA_SPAWN_EGG.get());
            event.accept(ModItems.LEPTICTIDIUM_SPAWN_EGG.get());
            event.accept(ModItems.DODO_SPAWN_EGG.get());
            event.accept(ModItems.MICROCERATUS_SPAWN_EGG.get());
            event.accept(ModItems.PTERANODON_SPAWN_EGG.get());
            event.accept(ModItems.QUETZALCOATLUS_SPAWN_EGG.get());
            event.accept(ModItems.DIMORPHODON_SPAWN_EGG.get());
            event.accept(ModItems.ZHENYUANOPTERUS_SPAWN_EGG.get());
            event.accept(ModItems.MOGANOPTERUS_SPAWN_EGG.get());
            event.accept(ModItems.LUDODACTYLUS_SPAWN_EGG.get());
            event.accept(ModItems.CEARADACTYLUS_SPAWN_EGG.get());
            event.accept(ModItems.TRICERATOPS_SPAWN_EGG.get());
            event.accept(ModItems.STYRACOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.SINOCERATOPS_SPAWN_EGG.get());
            event.accept(ModItems.CHASMOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.MAMMOTH_SPAWN_EGG.get());
            event.accept(ModItems.DEINOTHERIUM_SPAWN_EGG.get());
            event.accept(ModItems.ELASMOTHERIUM_SPAWN_EGG.get());
            event.accept(ModItems.ARSINOITHERIUM_SPAWN_EGG.get());
            event.accept(ModItems.MEGATHERIUM_SPAWN_EGG.get());
            event.accept(ModItems.GALLIMIMUS_SPAWN_EGG.get());
            event.accept(ModItems.KAIRUKU_SPAWN_EGG.get());
            event.accept(ModItems.ORNITHOMIMUS_SPAWN_EGG.get());
            event.accept(ModItems.PACHYCEPHALOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.STEGOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.ANKYLOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.VECTIPELTA_SPAWN_EGG.get());
            event.accept(ModItems.PARACERATHERIUM_SPAWN_EGG.get());
            event.accept(ModItems.PARASAUROLOPHUS_SPAWN_EGG.get());
            event.accept(ModItems.CORYTHOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.EDMONTOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.LAMBEOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.MAIASAURA_SPAWN_EGG.get());
            event.accept(ModItems.MOSASAURUS_SPAWN_EGG.get());
            event.accept(ModItems.DUNKLEOSTEUS_SPAWN_EGG.get());
            event.accept(ModItems.LIVYATAN_SPAWN_EGG.get());
            event.accept(ModItems.BRACHIOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.DIPLODOCUS_SPAWN_EGG.get());
            event.accept(ModItems.ANKYLODOCUS_SPAWN_EGG.get());
            event.accept(ModItems.MAMENCHISAURUS_SPAWN_EGG.get());
            event.accept(ModItems.APATOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.CAMARASAURUS_SPAWN_EGG.get());
            event.accept(ModItems.NIGERSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.DREADNOUGHTUS_SPAWN_EGG.get());
            event.accept(ModItems.PATAGOTITAN_SPAWN_EGG.get());
            event.accept(ModItems.DIMETRODON_SPAWN_EGG.get());
            event.accept(ModItems.DEINOSUCHUS_SPAWN_EGG.get());
            event.accept(ModItems.POSTOSUCHUS_SPAWN_EGG.get());
            event.accept(ModItems.BEELZEBUFO_SPAWN_EGG.get());
            event.accept(ModItems.THERIZINOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.CHILESAURUS_SPAWN_EGG.get());
            event.accept(ModItems.MUSSAURUS_SPAWN_EGG.get());
        } else if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ModItems.INDOMINUS_REX_EGG.get());
            event.accept(ModItems.TYRANNOSAURUS_REX_EGG.get());
            event.accept(ModItems.SCORPIOS_REX_EGG.get());
            event.accept(ModItems.DISTORTUS_REX_EGG.get());
            event.accept(ModItems.VASTATOSAURUS_REX_EGG.get());
            event.accept(ModItems.INDORAPTOR_EGG.get());
            event.accept(ModItems.DILOPHOSAURUS_EGG.get());
            event.accept(ModItems.MUTADON_EGG.get());
            event.accept(ModItems.SPINORAPTOR_EGG.get());
            event.accept(ModItems.GUANLONG_EGG.get());
            event.accept(ModItems.RAPHUS_REX_EGG.get());
            event.accept(ModItems.RUGOPS_EGG.get());
            event.accept(ModItems.OVIRAPTOR_EGG.get());
            event.accept(ModItems.VELOCIRAPTOR_EGG.get());
            event.accept(ModItems.ACHILLOBATOR_EGG.get());
            event.accept(ModItems.TITANIS_EGG.get());
            event.accept(ModItems.BARYONYX_EGG.get());
            event.accept(ModItems.GIGANOTOSAURUS_EGG.get());
            event.accept(ModItems.CARCHARODONTOSAURUS_EGG.get());
            event.accept(ModItems.SPINOSAURUS_EGG.get());
            event.accept(ModItems.CARNOTAURUS_EGG.get());
            event.accept(ModItems.ALLOSAURUS_EGG.get());
            event.accept(ModItems.METRIACANTHOSAURUS_EGG.get());
            event.accept(ModItems.CERATOSAURUS_EGG.get());
            event.accept(ModItems.HERRERASAURUS_EGG.get());
            event.accept(ModItems.PROCERATOSAURUS_EGG.get());
            event.accept(ModItems.MAJUNGASAURUS_EGG.get());
            event.accept(ModItems.SMILODON_EGG.get());
            event.accept(ModItems.HYAENODON_EGG.get());
            event.accept(ModItems.SUCHOMIMUS_EGG.get());
            event.accept(ModItems.COMPSOGNATHUS_EGG.get());
            event.accept(ModItems.COELURUS_EGG.get());
            event.accept(ModItems.SEGISAURUS_EGG.get());
            event.accept(ModItems.TROODON_EGG.get());
            event.accept(ModItems.TROPEOGNATHUS_EGG.get());
            event.accept(ModItems.ALVAREZSAURUS_EGG.get());
            event.accept(ModItems.MICRORAPTOR_EGG.get());
            event.accept(ModItems.PROTOCERATOPS_EGG.get());
            event.accept(ModItems.HYPSILOPHODON_EGG.get());
            event.accept(ModItems.OTHNIELIA_EGG.get());
            event.accept(ModItems.LEAELLYNASAURA_EGG.get());
            event.accept(ModItems.LEPTICTIDIUM_EGG.get());
            event.accept(ModItems.DODO_EGG.get());
            event.accept(ModItems.MICROCERATUS_EGG.get());
            event.accept(ModItems.PTERANODON_EGG.get());
            event.accept(ModItems.QUETZALCOATLUS_EGG.get());
            event.accept(ModItems.DIMORPHODON_EGG.get());
            event.accept(ModItems.ZHENYUANOPTERUS_EGG.get());
            event.accept(ModItems.MOGANOPTERUS_EGG.get());
            event.accept(ModItems.LUDODACTYLUS_EGG.get());
            event.accept(ModItems.CEARADACTYLUS_EGG.get());
            event.accept(ModItems.TRICERATOPS_EGG.get());
            event.accept(ModItems.STYRACOSAURUS_EGG.get());
            event.accept(ModItems.SINOCERATOPS_EGG.get());
            event.accept(ModItems.CHASMOSAURUS_EGG.get());
            event.accept(ModItems.MAMMOTH_EGG.get());
            event.accept(ModItems.DEINOTHERIUM_EGG.get());
            event.accept(ModItems.ELASMOTHERIUM_EGG.get());
            event.accept(ModItems.ARSINOITHERIUM_EGG.get());
            event.accept(ModItems.MEGATHERIUM_EGG.get());
            event.accept(ModItems.GALLIMIMUS_EGG.get());
            event.accept(ModItems.KAIRUKU_EGG.get());
            event.accept(ModItems.ORNITHOMIMUS_EGG.get());
            event.accept(ModItems.PACHYCEPHALOSAURUS_EGG.get());
            event.accept(ModItems.STEGOSAURUS_EGG.get());
            event.accept(ModItems.ANKYLOSAURUS_EGG.get());
            event.accept(ModItems.VECTIPELTA_EGG.get());
            event.accept(ModItems.PARACERATHERIUM_EGG.get());
            event.accept(ModItems.PARASAUROLOPHUS_EGG.get());
            event.accept(ModItems.CORYTHOSAURUS_EGG.get());
            event.accept(ModItems.EDMONTOSAURUS_EGG.get());
            event.accept(ModItems.LAMBEOSAURUS_EGG.get());
            event.accept(ModItems.MAIASAURA_EGG.get());
            event.accept(ModItems.MOSASAURUS_EGG.get());
            event.accept(ModItems.DUNKLEOSTEUS_EGG.get());
            event.accept(ModItems.LIVYATAN_EGG.get());
            event.accept(ModItems.BRACHIOSAURUS_EGG.get());
            event.accept(ModItems.DIPLODOCUS_EGG.get());
            event.accept(ModItems.ANKYLODOCUS_EGG.get());
            event.accept(ModItems.MAMENCHISAURUS_EGG.get());
            event.accept(ModItems.APATOSAURUS_EGG.get());
            event.accept(ModItems.CAMARASAURUS_EGG.get());
            event.accept(ModItems.NIGERSAURUS_EGG.get());
            event.accept(ModItems.DREADNOUGHTUS_EGG.get());
            event.accept(ModItems.PATAGOTITAN_EGG.get());
            event.accept(ModItems.DIMETRODON_EGG.get());
            event.accept(ModItems.DEINOSUCHUS_EGG.get());
            event.accept(ModItems.POSTOSUCHUS_EGG.get());
            event.accept(ModItems.BEELZEBUFO_EGG.get());
            event.accept(ModItems.THERIZINOSAURUS_EGG.get());
            event.accept(ModItems.CHILESAURUS_EGG.get());
            event.accept(ModItems.MUSSAURUS_EGG.get());
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.TARGETING_LASER.get());
            event.accept(ModItems.RAPTOR_CLICKER.get());
        }
    }
}
