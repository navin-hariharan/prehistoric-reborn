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
        ModLog.info("Config {} [smilodon]: attackPlayers={} attackVillagers={} naturalBreeding={} pounce={} pinAndStab={} sabreBleeding={} "
                        + "brokenSabres={} coverAmbush={} prides={} prideHunting={} prideCare={} coldAdapted={} maxHealth={} attackDamage={} armor={}",
                what, IndominusConfig.smiloAttackPlayers(), IndominusConfig.smiloAttackVillagers(), IndominusConfig.smiloNaturalBreeding(),
                IndominusConfig.smiloPounce(), IndominusConfig.smiloPinAndStab(), IndominusConfig.smiloSabreBleeding(),
                IndominusConfig.smiloBrokenSabres(), IndominusConfig.smiloCoverAmbush(), IndominusConfig.smiloPrides(),
                IndominusConfig.smiloPrideHunting(), IndominusConfig.smiloPrideCare(), IndominusConfig.smiloColdAdapted(),
                IndominusConfig.smiloMaxHealth(), IndominusConfig.smiloAttackDamage(), IndominusConfig.smiloArmor());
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
        ModLog.info("Config {} [hypsilophodon]: naturalBreeding={} taming={} zigzagEscape={} herdAlarm={} runningMate={} foraging={} "
                        + "pathfinder={} cropRaiding={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.hypsiNaturalBreeding(), IndominusConfig.hypsiTaming(), IndominusConfig.hypsiZigzag(),
                IndominusConfig.hypsiHerdAlarm(), IndominusConfig.hypsiRunningMate(), IndominusConfig.hypsiForaging(),
                IndominusConfig.hypsiPathfinder(), IndominusConfig.hypsiCropRaiding(), IndominusConfig.hypsiMaxHealth(),
                IndominusConfig.hypsiAttackDamage(), IndominusConfig.hypsiArmor());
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
        ModLog.info("Config {} [dimetrodon]: attackPlayers={} attackVillagers={} naturalBreeding={} sunWarmth={} sailDisplay={} "
                        + "territoryRadius={} ambush={} fishing={} twoKindsOfTeeth={} cannibalism={} huddle={} maxHealth={} attackDamage={} "
                        + "armor={}", what, IndominusConfig.dimetroAttackPlayers(), IndominusConfig.dimetroAttackVillagers(),
                IndominusConfig.dimetroNaturalBreeding(), IndominusConfig.dimetroSunWarmth(), IndominusConfig.dimetroSailDisplay(),
                IndominusConfig.dimetroTerritoryRadius(), IndominusConfig.dimetroAmbush(), IndominusConfig.dimetroFishing(),
                IndominusConfig.dimetroTwoKindsOfTeeth(), IndominusConfig.dimetroCannibalism(), IndominusConfig.dimetroHuddle(),
                IndominusConfig.dimetroMaxHealth(), IndominusConfig.dimetroAttackDamage(), IndominusConfig.dimetroArmor());
        ModLog.info("Config {} [spinoraptor]: attackPlayers={} attackVillagers={} naturalBreeding={} packCalls={} fishing={} sailDisplay={} "
                        + "sickleClaws={} toughHide={} socialNeeds={} lonelyMinutes={} breakOut={} maxHealth={} attackDamage={} armor={}", what,
                IndominusConfig.spinorAttackPlayers(), IndominusConfig.spinorAttackVillagers(), IndominusConfig.spinorNaturalBreeding(),
                IndominusConfig.spinorPackCalls(), IndominusConfig.spinorFishing(), IndominusConfig.spinorSailDisplay(),
                IndominusConfig.spinorSickleClaws(), IndominusConfig.spinorToughHide(), IndominusConfig.spinorSocialNeeds(),
                IndominusConfig.spinorLonelyTicks() / 1200.0D, IndominusConfig.spinorBreakOut(), IndominusConfig.spinorMaxHealth(),
                IndominusConfig.spinorAttackDamage(), IndominusConfig.spinorArmor());
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        ModLog.debug("Registering every prehistoric animal's attributes");
        event.put(ModEntities.INDOMINUS_REX.get(), IndominusRex.createAttributes().build());
        event.put(ModEntities.TYRANNOSAURUS_REX.get(), TyrannosaurusRex.createTyrannosaurusAttributes().build());
        event.put(ModEntities.SCORPIOS_REX.get(), ScorpiosRex.createScorpiosAttributes().build());
        event.put(ModEntities.DISTORTUS_REX.get(), DistortusRex.createDistortusAttributes().build());
        event.put(ModEntities.RAPHUS_REX.get(), com.prehistoricreborn.entity.RaphusRex.createRaphusAttributes().build());
        event.put(ModEntities.VASTATOSAURUS_REX.get(), VastatosaurusRex.createVastatosaurusAttributes().build());
        event.put(ModEntities.INDORAPTOR.get(), Indoraptor.createIndoraptorAttributes().build());
        event.put(ModEntities.DILOPHOSAURUS.get(), Dilophosaurus.createDilophosaurusAttributes().build());
        event.put(ModEntities.MUTADON.get(), Mutadon.createMutadonAttributes().build());
        event.put(ModEntities.SPINORAPTOR.get(), com.prehistoricreborn.entity.Spinoraptor.createSpinoraptorAttributes().build());
        event.put(ModEntities.OVIRAPTOR.get(), Oviraptor.createOviraptorAttributes().build());
        event.put(ModEntities.VELOCIRAPTOR.get(), Velociraptor.createVelociraptorAttributes().build());
        event.put(ModEntities.BARYONYX.get(), Baryonyx.createBaryonyxAttributes().build());
        event.put(ModEntities.GIGANOTOSAURUS.get(), Giganotosaurus.createGiganotosaurusAttributes().build());
        event.put(ModEntities.SPINOSAURUS.get(), Spinosaurus.createSpinosaurusAttributes().build());
        event.put(ModEntities.CARNOTAURUS.get(), Carnotaurus.createCarnotaurusAttributes().build());
        event.put(ModEntities.ALLOSAURUS.get(), Allosaurus.createAllosaurusAttributes().build());
        event.put(ModEntities.CERATOSAURUS.get(), Ceratosaurus.createCeratosaurusAttributes().build());
        event.put(ModEntities.HERRERASAURUS.get(), Herrerasaurus.createHerrerasaurusAttributes().build());
        event.put(ModEntities.SMILODON.get(), Smilodon.createSmilodonAttributes().build());
        event.put(ModEntities.SUCHOMIMUS.get(), Suchomimus.createSuchomimusAttributes().build());
        event.put(ModEntities.COMPSOGNATHUS.get(), Compsognathus.createCompsognathusAttributes().build());
        event.put(ModEntities.MICRORAPTOR.get(), Microraptor.createMicroraptorAttributes().build());
        event.put(ModEntities.PROTOCERATOPS.get(), Protoceratops.createProtoceratopsAttributes().build());
        event.put(ModEntities.HYPSILOPHODON.get(), Hypsilophodon.createHypsilophodonAttributes().build());
        event.put(ModEntities.MICROCERATUS.get(), Microceratus.createMicroceratusAttributes().build());
        event.put(ModEntities.PTERANODON.get(), Pteranodon.createPteranodonAttributes().build());
        event.put(ModEntities.QUETZALCOATLUS.get(), com.prehistoricreborn.entity.Quetzalcoatlus.createQuetzalcoatlusAttributes().build());
        event.put(ModEntities.DIMORPHODON.get(), Dimorphodon.createDimorphodonAttributes().build());
        event.put(ModEntities.TRICERATOPS.get(), com.prehistoricreborn.entity.Triceratops.createTriceratopsAttributes().build());
        event.put(ModEntities.STYRACOSAURUS.get(), com.prehistoricreborn.entity.Styracosaurus.createStyracosaurusAttributes().build());
        event.put(ModEntities.SINOCERATOPS.get(), com.prehistoricreborn.entity.Sinoceratops.createSinoceratopsAttributes().build());
        event.put(ModEntities.GALLIMIMUS.get(), com.prehistoricreborn.entity.Gallimimus.createGallimimusAttributes().build());
        event.put(ModEntities.PACHYCEPHALOSAURUS.get(), com.prehistoricreborn.entity.Pachycephalosaurus.createPachycephalosaurusAttributes().build());
        event.put(ModEntities.STEGOSAURUS.get(), com.prehistoricreborn.entity.Stegosaurus.createStegosaurusAttributes().build());
        event.put(ModEntities.ANKYLOSAURUS.get(), com.prehistoricreborn.entity.Ankylosaurus.createAnkylosaurusAttributes().build());
        event.put(ModEntities.PARASAUROLOPHUS.get(), com.prehistoricreborn.entity.Parasaurolophus.createParasaurolophusAttributes().build());
        event.put(ModEntities.CORYTHOSAURUS.get(), com.prehistoricreborn.entity.Corythosaurus.createCorythosaurusAttributes().build());
        event.put(ModEntities.EDMONTOSAURUS.get(), com.prehistoricreborn.entity.Edmontosaurus.createEdmontosaurusAttributes().build());
        event.put(ModEntities.LAMBEOSAURUS.get(), com.prehistoricreborn.entity.Lambeosaurus.createLambeosaurusAttributes().build());
        event.put(ModEntities.MOSASAURUS.get(), Mosasaurus.createMosasaurusAttributes().build());
        event.put(ModEntities.DUNKLEOSTEUS.get(), com.prehistoricreborn.entity.Dunkleosteus.createDunkleosteusAttributes().build());
        event.put(ModEntities.BRACHIOSAURUS.get(), com.prehistoricreborn.entity.Brachiosaurus.createBrachiosaurusAttributes().build());
        event.put(ModEntities.DIPLODOCUS.get(), com.prehistoricreborn.entity.Diplodocus.createDiplodocusAttributes().build());
        event.put(ModEntities.ANKYLODOCUS.get(), com.prehistoricreborn.entity.Ankylodocus.createAnkylodocusAttributes().build());
        event.put(ModEntities.MAMENCHISAURUS.get(), com.prehistoricreborn.entity.Mamenchisaurus.createMamenchisaurusAttributes().build());
        event.put(ModEntities.APATOSAURUS.get(), com.prehistoricreborn.entity.Apatosaurus.createApatosaurusAttributes().build());
        event.put(ModEntities.CAMARASAURUS.get(), com.prehistoricreborn.entity.Camarasaurus.createCamarasaurusAttributes().build());
        event.put(ModEntities.NIGERSAURUS.get(), com.prehistoricreborn.entity.Nigersaurus.createNigersaurusAttributes().build());
        event.put(ModEntities.DREADNOUGHTUS.get(), com.prehistoricreborn.entity.Dreadnoughtus.createDreadnoughtusAttributes().build());
        event.put(ModEntities.DIMETRODON.get(), com.prehistoricreborn.entity.Dimetrodon.createDimetrodonAttributes().build());
        event.put(ModEntities.THERIZINOSAURUS.get(), com.prehistoricreborn.entity.Therizinosaurus.createTherizinosaurusAttributes().build());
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
        event.register(ModEntities.OVIRAPTOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Oviraptor::checkOviraptorSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.VELOCIRAPTOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Velociraptor::checkVelociraptorSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.BARYONYX.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Baryonyx::checkBaryonyxSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.GIGANOTOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Giganotosaurus::checkGiganotosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.THERIZINOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Therizinosaurus::checkTherizinosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SPINOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Spinosaurus::checkSpinosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.CARNOTAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Carnotaurus::checkCarnotaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ALLOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Allosaurus::checkAllosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.CERATOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Ceratosaurus::checkCeratosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.HERRERASAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Herrerasaurus::checkHerrerasaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SMILODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Smilodon::checkSmilodonSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SUCHOMIMUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Suchomimus::checkSuchomimusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.COMPSOGNATHUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Compsognathus::checkCompsognathusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MICRORAPTOR.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Microraptor::checkMicroraptorSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PROTOCERATOPS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Protoceratops::checkProtoceratopsSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.HYPSILOPHODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Hypsilophodon::checkHypsilophodonSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MICROCERATUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Microceratus::checkMicroceratusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PTERANODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Pteranodon::checkPteranodonSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.QUETZALCOATLUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Quetzalcoatlus::checkQuetzalcoatlusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.DIMORPHODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Dimorphodon::checkDimorphodonSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.TRICERATOPS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Triceratops::checkTriceratopsSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.STYRACOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Styracosaurus::checkStyracosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.SINOCERATOPS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Sinoceratops::checkSinoceratopsSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.GALLIMIMUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Gallimimus::checkGallimimusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PACHYCEPHALOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Pachycephalosaurus::checkPachycephalosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.STEGOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Stegosaurus::checkStegosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.ANKYLOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Ankylosaurus::checkAnkylosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.PARASAUROLOPHUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Parasaurolophus::checkParasaurolophusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.CORYTHOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Corythosaurus::checkCorythosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.EDMONTOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Edmontosaurus::checkEdmontosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.LAMBEOSAURUS.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Lambeosaurus::checkLambeosaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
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
        event.register(ModEntities.DIMETRODON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.prehistoricreborn.entity.Dimetrodon::checkDimetrodonSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.MOSASAURUS.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                Mosasaurus::checkMosasaurusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ModEntities.DUNKLEOSTEUS.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR,
                com.prehistoricreborn.entity.Dunkleosteus::checkDunkleosteusSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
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
            event.accept(ModItems.RAPHUS_REX_SPAWN_EGG.get());
            event.accept(ModItems.OVIRAPTOR_SPAWN_EGG.get());
            event.accept(ModItems.VELOCIRAPTOR_SPAWN_EGG.get());
            event.accept(ModItems.BARYONYX_SPAWN_EGG.get());
            event.accept(ModItems.GIGANOTOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.SPINOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.CARNOTAURUS_SPAWN_EGG.get());
            event.accept(ModItems.ALLOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.CERATOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.HERRERASAURUS_SPAWN_EGG.get());
            event.accept(ModItems.SMILODON_SPAWN_EGG.get());
            event.accept(ModItems.SUCHOMIMUS_SPAWN_EGG.get());
            event.accept(ModItems.COMPSOGNATHUS_SPAWN_EGG.get());
            event.accept(ModItems.MICRORAPTOR_SPAWN_EGG.get());
            event.accept(ModItems.PROTOCERATOPS_SPAWN_EGG.get());
            event.accept(ModItems.HYPSILOPHODON_SPAWN_EGG.get());
            event.accept(ModItems.MICROCERATUS_SPAWN_EGG.get());
            event.accept(ModItems.PTERANODON_SPAWN_EGG.get());
            event.accept(ModItems.QUETZALCOATLUS_SPAWN_EGG.get());
            event.accept(ModItems.DIMORPHODON_SPAWN_EGG.get());
            event.accept(ModItems.TRICERATOPS_SPAWN_EGG.get());
            event.accept(ModItems.STYRACOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.SINOCERATOPS_SPAWN_EGG.get());
            event.accept(ModItems.GALLIMIMUS_SPAWN_EGG.get());
            event.accept(ModItems.PACHYCEPHALOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.STEGOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.ANKYLOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.PARASAUROLOPHUS_SPAWN_EGG.get());
            event.accept(ModItems.CORYTHOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.EDMONTOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.LAMBEOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.MOSASAURUS_SPAWN_EGG.get());
            event.accept(ModItems.DUNKLEOSTEUS_SPAWN_EGG.get());
            event.accept(ModItems.BRACHIOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.DIPLODOCUS_SPAWN_EGG.get());
            event.accept(ModItems.ANKYLODOCUS_SPAWN_EGG.get());
            event.accept(ModItems.MAMENCHISAURUS_SPAWN_EGG.get());
            event.accept(ModItems.APATOSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.CAMARASAURUS_SPAWN_EGG.get());
            event.accept(ModItems.NIGERSAURUS_SPAWN_EGG.get());
            event.accept(ModItems.DREADNOUGHTUS_SPAWN_EGG.get());
            event.accept(ModItems.DIMETRODON_SPAWN_EGG.get());
            event.accept(ModItems.THERIZINOSAURUS_SPAWN_EGG.get());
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
            event.accept(ModItems.RAPHUS_REX_EGG.get());
            event.accept(ModItems.OVIRAPTOR_EGG.get());
            event.accept(ModItems.VELOCIRAPTOR_EGG.get());
            event.accept(ModItems.BARYONYX_EGG.get());
            event.accept(ModItems.GIGANOTOSAURUS_EGG.get());
            event.accept(ModItems.SPINOSAURUS_EGG.get());
            event.accept(ModItems.CARNOTAURUS_EGG.get());
            event.accept(ModItems.ALLOSAURUS_EGG.get());
            event.accept(ModItems.CERATOSAURUS_EGG.get());
            event.accept(ModItems.HERRERASAURUS_EGG.get());
            event.accept(ModItems.SMILODON_EGG.get());
            event.accept(ModItems.SUCHOMIMUS_EGG.get());
            event.accept(ModItems.COMPSOGNATHUS_EGG.get());
            event.accept(ModItems.MICRORAPTOR_EGG.get());
            event.accept(ModItems.PROTOCERATOPS_EGG.get());
            event.accept(ModItems.HYPSILOPHODON_EGG.get());
            event.accept(ModItems.MICROCERATUS_EGG.get());
            event.accept(ModItems.PTERANODON_EGG.get());
            event.accept(ModItems.QUETZALCOATLUS_EGG.get());
            event.accept(ModItems.DIMORPHODON_EGG.get());
            event.accept(ModItems.TRICERATOPS_EGG.get());
            event.accept(ModItems.STYRACOSAURUS_EGG.get());
            event.accept(ModItems.SINOCERATOPS_EGG.get());
            event.accept(ModItems.GALLIMIMUS_EGG.get());
            event.accept(ModItems.PACHYCEPHALOSAURUS_EGG.get());
            event.accept(ModItems.STEGOSAURUS_EGG.get());
            event.accept(ModItems.ANKYLOSAURUS_EGG.get());
            event.accept(ModItems.PARASAUROLOPHUS_EGG.get());
            event.accept(ModItems.CORYTHOSAURUS_EGG.get());
            event.accept(ModItems.EDMONTOSAURUS_EGG.get());
            event.accept(ModItems.LAMBEOSAURUS_EGG.get());
            event.accept(ModItems.MOSASAURUS_EGG.get());
            event.accept(ModItems.DUNKLEOSTEUS_EGG.get());
            event.accept(ModItems.BRACHIOSAURUS_EGG.get());
            event.accept(ModItems.DIPLODOCUS_EGG.get());
            event.accept(ModItems.ANKYLODOCUS_EGG.get());
            event.accept(ModItems.MAMENCHISAURUS_EGG.get());
            event.accept(ModItems.APATOSAURUS_EGG.get());
            event.accept(ModItems.CAMARASAURUS_EGG.get());
            event.accept(ModItems.NIGERSAURUS_EGG.get());
            event.accept(ModItems.DREADNOUGHTUS_EGG.get());
            event.accept(ModItems.DIMETRODON_EGG.get());
            event.accept(ModItems.THERIZINOSAURUS_EGG.get());
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.TARGETING_LASER.get());
            event.accept(ModItems.RAPTOR_CLICKER.get());
        }
    }
}
