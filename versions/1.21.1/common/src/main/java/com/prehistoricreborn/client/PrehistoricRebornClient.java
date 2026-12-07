package com.prehistoricreborn.client;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.client.platform.ClientRegistrars;
import com.prehistoricreborn.client.model.IndominusRexModel;
import com.prehistoricreborn.client.renderer.IndominusRexRenderer;
import com.prehistoricreborn.client.model.TyrannosaurusRexModel;
import com.prehistoricreborn.client.renderer.TyrannosaurusRexRenderer;
import com.prehistoricreborn.client.model.ScorpiosRexModel;
import com.prehistoricreborn.client.renderer.ScorpiosRexRenderer;
import com.prehistoricreborn.client.renderer.ScorpiosQuillRenderer;
import com.prehistoricreborn.client.model.DistortusRexModel;
import com.prehistoricreborn.client.renderer.DistortusRexRenderer;
import com.prehistoricreborn.client.model.VastatosaurusRexModel;
import com.prehistoricreborn.client.renderer.VastatosaurusRexRenderer;
import com.prehistoricreborn.client.model.IndoraptorModel;
import com.prehistoricreborn.client.renderer.IndoraptorRenderer;
import com.prehistoricreborn.client.model.DilophosaurusModel;
import com.prehistoricreborn.client.model.VelociraptorModel;
import com.prehistoricreborn.client.model.BaryonyxModel;
import com.prehistoricreborn.client.model.GiganotosaurusModel;
import com.prehistoricreborn.client.model.CarnotaurusModel;
import com.prehistoricreborn.client.model.AllosaurusModel;
import com.prehistoricreborn.client.model.CeratosaurusModel;
import com.prehistoricreborn.client.model.HerrerasaurusModel;
import com.prehistoricreborn.client.model.SmilodonModel;
import com.prehistoricreborn.client.model.SuchomimusModel;
import com.prehistoricreborn.client.model.CompsognathusModel;
import com.prehistoricreborn.client.model.MicroceratusModel;
import com.prehistoricreborn.client.model.MicroraptorModel;
import com.prehistoricreborn.client.model.PteranodonModel;
import com.prehistoricreborn.client.model.DimorphodonModel;
import com.prehistoricreborn.client.model.CearadactylusModel;
import com.prehistoricreborn.client.model.OviraptorModel;
import com.prehistoricreborn.client.renderer.DilophosaurusRenderer;
import com.prehistoricreborn.client.renderer.VelociraptorRenderer;
import com.prehistoricreborn.client.renderer.BaryonyxRenderer;
import com.prehistoricreborn.client.renderer.GiganotosaurusRenderer;
import com.prehistoricreborn.client.model.SpinosaurusModel;
import com.prehistoricreborn.client.renderer.SpinosaurusRenderer;
import com.prehistoricreborn.client.renderer.CarnotaurusRenderer;
import com.prehistoricreborn.client.renderer.AllosaurusRenderer;
import com.prehistoricreborn.client.renderer.CeratosaurusRenderer;
import com.prehistoricreborn.client.renderer.HerrerasaurusRenderer;
import com.prehistoricreborn.client.renderer.SmilodonRenderer;
import com.prehistoricreborn.client.renderer.SuchomimusRenderer;
import com.prehistoricreborn.client.renderer.CompsognathusRenderer;
import com.prehistoricreborn.client.renderer.MicroceratusRenderer;
import com.prehistoricreborn.client.renderer.MicroraptorRenderer;
import com.prehistoricreborn.client.renderer.PteranodonRenderer;
import com.prehistoricreborn.client.renderer.DimorphodonRenderer;
import com.prehistoricreborn.client.renderer.CearadactylusRenderer;
import com.prehistoricreborn.client.model.MosasaurusModel;
import com.prehistoricreborn.client.renderer.MosasaurusRenderer;
import com.prehistoricreborn.client.renderer.OviraptorRenderer;
import com.prehistoricreborn.client.model.MutadonModel;
import com.prehistoricreborn.client.renderer.MutadonRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import com.prehistoricreborn.client.sound.IndominusHeartbeatSound;
import com.prehistoricreborn.entity.IndominusRex;
import com.prehistoricreborn.registry.ModEntities;

/**
 * Client-only setup (never loaded on dedicated servers), called by each loader's client entry point (neoforge/, fabric/,
 * forge/ modules), which first calls {@link #registerConfig()} (the client config, the mod's own config code). The loaders
 * also register, through their own APIs: the model layers and renderers below, the lab's screens / item renderer (client.lab.LabClientEvents), the venom
 * overlay (DilophosaurusVenomOverlay), the creative tab's banners (CreativeTabSections) and the camera shake
 * (SauropodThudShake).
 */
public final class PrehistoricRebornClient {
    private PrehistoricRebornClient() {}

    /** The client config (config/prehistoricreborn-client.toml): visual-only settings. Each loader's client setup calls this first. */
    public static void registerConfig() {
        com.prehistoricreborn.config.ConfigFile.register(PrehistoricClientConfig.SPEC, com.prehistoricreborn.platform.Services.PLATFORM.getConfigDir(),
                com.prehistoricreborn.PrehistoricReborn.MODID + "-client.toml");
    }

    public static void init() {
        // client-side hooks of the (common) entity class: camouflage colour sampling and the heartbeat sound
        IndominusRex.camoSampler = CamoSampler::sample;
        IndominusRex.heartbeatStarter = IndominusHeartbeatSound::start;
        com.prehistoricreborn.item.HandbookItem.openScreen = HandbookScreen::open;   // the handbook's book screen
        com.prehistoricreborn.client.lab.LabClientEvents.init();     // genetics lab: DNA tooltips, shift-key hint
        SauropodThudShake.init();                // a sauropod landing from a rear-up shakes the camera
        FootstepFX.init();                       // footfalls: the step, the ground, the far layer, the giants' tremor
    }

    public static void registerLayers(ClientRegistrars.LayerDefinitions event) {
        event.registerLayerDefinition(IndominusRexModel.LAYER_LOCATION, IndominusRexModel::createBodyLayer);
        event.registerLayerDefinition(TyrannosaurusRexModel.LAYER_LOCATION, TyrannosaurusRexModel::createBodyLayer);
        event.registerLayerDefinition(ScorpiosRexModel.LAYER_LOCATION, ScorpiosRexModel::createBodyLayer);
        event.registerLayerDefinition(DistortusRexModel.LAYER_LOCATION, DistortusRexModel::createBodyLayer);
        event.registerLayerDefinition(VastatosaurusRexModel.LAYER_LOCATION, VastatosaurusRexModel::createBodyLayer);
        event.registerLayerDefinition(IndoraptorModel.LAYER_LOCATION, IndoraptorModel::createBodyLayer);
        event.registerLayerDefinition(DilophosaurusModel.LAYER_LOCATION, DilophosaurusModel::createBodyLayer);
        event.registerLayerDefinition(VelociraptorModel.LAYER_LOCATION, VelociraptorModel::createBodyLayer);
        event.registerLayerDefinition(BaryonyxModel.LAYER_LOCATION, BaryonyxModel::createBodyLayer);
        event.registerLayerDefinition(GiganotosaurusModel.LAYER_LOCATION, GiganotosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.CarcharodontosaurusModel.LAYER_LOCATION, com.prehistoricreborn.client.model.CarcharodontosaurusModel::createBodyLayer);
        event.registerLayerDefinition(SpinosaurusModel.LAYER_LOCATION, SpinosaurusModel::createBodyLayer);
        event.registerLayerDefinition(CarnotaurusModel.LAYER_LOCATION, CarnotaurusModel::createBodyLayer);
        event.registerLayerDefinition(AllosaurusModel.LAYER_LOCATION, AllosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.MetriacanthosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.MetriacanthosaurusModel::createBodyLayer);
        event.registerLayerDefinition(CeratosaurusModel.LAYER_LOCATION, CeratosaurusModel::createBodyLayer);
        event.registerLayerDefinition(HerrerasaurusModel.LAYER_LOCATION, HerrerasaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.ProceratosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.ProceratosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.GuanlongModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.GuanlongModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.MajungasaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.MajungasaurusModel::createBodyLayer);
        event.registerLayerDefinition(SmilodonModel.LAYER_LOCATION, SmilodonModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.HyaenodonModel.LAYER_LOCATION, com.prehistoricreborn.client.model.HyaenodonModel::createBodyLayer);
        event.registerLayerDefinition(SuchomimusModel.LAYER_LOCATION, SuchomimusModel::createBodyLayer);
        event.registerLayerDefinition(CompsognathusModel.LAYER_LOCATION, CompsognathusModel::createBodyLayer);
        event.registerLayerDefinition(MicroceratusModel.LAYER_LOCATION, MicroceratusModel::createBodyLayer);
        event.registerLayerDefinition(MicroraptorModel.LAYER_LOCATION, MicroraptorModel::createBodyLayer);
        event.registerLayerDefinition(PteranodonModel.LAYER_LOCATION, PteranodonModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.QuetzalcoatlusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.QuetzalcoatlusModel::createBodyLayer);
        event.registerLayerDefinition(DimorphodonModel.LAYER_LOCATION, DimorphodonModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.ZhenyuanopterusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.ZhenyuanopterusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.LudodactylusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.LudodactylusModel::createBodyLayer);
        event.registerLayerDefinition(CearadactylusModel.LAYER_LOCATION, CearadactylusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.TriceratopsModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.TriceratopsModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.StyracosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.StyracosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.SinoceratopsModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.SinoceratopsModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.ChasmosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.ChasmosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.MammothModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.MammothModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.DeinotheriumModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.DeinotheriumModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.ElasmotheriumModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.ElasmotheriumModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.ArsinoitheriumModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.ArsinoitheriumModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.MegatheriumModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.MegatheriumModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.ProtoceratopsModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.ProtoceratopsModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.GallimimusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.GallimimusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.KairukuModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.KairukuModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.HypsilophodonModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.HypsilophodonModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.OthnieliaModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.OthnieliaModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.LeptictidiumModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.LeptictidiumModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.DodoModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.DodoModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.LeaellynasauraModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.LeaellynasauraModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.PachycephalosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.PachycephalosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.TherizinosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.TherizinosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.StegosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.StegosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.AnkylosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.AnkylosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.VectipeltaModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.VectipeltaModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.ParaceratheriumModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.ParaceratheriumModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.ParasaurolophusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.ParasaurolophusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.CorythosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.CorythosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.EdmontosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.EdmontosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.LambeosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.LambeosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.MaiasauraModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.MaiasauraModel::createBodyLayer);
        event.registerLayerDefinition(MosasaurusModel.LAYER_LOCATION, MosasaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.DunkleosteusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.DunkleosteusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.LivyatanModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.LivyatanModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.BrachiosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.BrachiosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.DiplodocusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.DiplodocusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.AnkylodocusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.AnkylodocusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.MamenchisaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.MamenchisaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.ApatosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.ApatosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.CamarasaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.CamarasaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.NigersaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.NigersaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.DreadnoughtusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.DreadnoughtusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.PatagotitanModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.PatagotitanModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.DimetrodonModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.DimetrodonModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.DeinosuchusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.DeinosuchusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.PostosuchusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.PostosuchusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.BeelzebufoModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.BeelzebufoModel::createBodyLayer);
        event.registerLayerDefinition(MutadonModel.LAYER_LOCATION, MutadonModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.SpinoraptorModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.SpinoraptorModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.RaphusRexModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.RaphusRexModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.RugopsModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.RugopsModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.AchillobatorModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.AchillobatorModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.UtahraptorModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.UtahraptorModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.IguanodonModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.IguanodonModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.TarbosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.TarbosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.BrontosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.BrontosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.StygimolochModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.StygimolochModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.TitanisModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.TitanisModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.OrnithomimusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.OrnithomimusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.CoelurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.CoelurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.SegisaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.SegisaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.ChilesaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.ChilesaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.MussaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.MussaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.TroodonModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.TroodonModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.MoganopterusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.MoganopterusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.TropeognathusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.TropeognathusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.AlvarezsaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.AlvarezsaurusModel::createBodyLayer);
        event.registerLayerDefinition(OviraptorModel.LAYER_LOCATION, OviraptorModel::createBodyLayer);
        // >>> new-species:layers (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
        event.registerLayerDefinition(com.prehistoricreborn.client.model.AbelisaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.AbelisaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.AlamosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.AlamosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.AmargasaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.AmargasaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.AquilopsModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.AquilopsModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.AtrociraptorModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.AtrociraptorModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.BecklespinaxModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.BecklespinaxModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.ElaphrosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.ElaphrosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.IchthyosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.IchthyosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.KentrosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.KentrosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.MegalosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.MegalosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.MonolophosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.MonolophosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.MorosModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.MorosModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.NasutoceratopsModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.NasutoceratopsModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.OuranosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.OuranosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.PachyrhinosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.PachyrhinosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.PlateosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.PlateosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.PlesiosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.PlesiosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.PterodactylusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.PterodactylusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.PyroraptorModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.PyroraptorModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.ShunosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.ShunosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.StenonychosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.StenonychosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.TitanosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.TitanosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.TorosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.TorosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.HeterodontosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.HeterodontosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.LesothosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.LesothosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.LiopleurodonModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.LiopleurodonModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.LystrosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.LystrosaurusModel::createBodyLayer);
        event.registerLayerDefinition(com.prehistoricreborn.client.model.NothosaurusModel.LAYER_LOCATION,
                com.prehistoricreborn.client.model.NothosaurusModel::createBodyLayer);
        // <<< new-species:layers
    }

    public static void registerRenderers(ClientRegistrars.Renderers event) {
        event.registerEntityRenderer(ModEntities.INDOMINUS_REX.get(), IndominusRexRenderer::new);
        event.registerEntityRenderer(ModEntities.TYRANNOSAURUS_REX.get(), TyrannosaurusRexRenderer::new);
        event.registerEntityRenderer(ModEntities.TARBOSAURUS.get(), com.prehistoricreborn.client.renderer.TarbosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.SCORPIOS_REX.get(), ScorpiosRexRenderer::new);
        event.registerEntityRenderer(ModEntities.SCORPIOS_QUILL.get(), ScorpiosQuillRenderer::new);
        event.registerEntityRenderer(ModEntities.DISTORTUS_REX.get(), DistortusRexRenderer::new);
        event.registerEntityRenderer(ModEntities.VASTATOSAURUS_REX.get(), VastatosaurusRexRenderer::new);
        event.registerEntityRenderer(ModEntities.INDORAPTOR.get(), IndoraptorRenderer::new);
        event.registerEntityRenderer(ModEntities.DILOPHOSAURUS.get(), DilophosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.VELOCIRAPTOR.get(), VelociraptorRenderer::new);
        event.registerEntityRenderer(ModEntities.ACHILLOBATOR.get(), com.prehistoricreborn.client.renderer.AchillobatorRenderer::new);
        event.registerEntityRenderer(ModEntities.UTAHRAPTOR.get(), com.prehistoricreborn.client.renderer.UtahraptorRenderer::new);
        event.registerEntityRenderer(ModEntities.TITANIS.get(), com.prehistoricreborn.client.renderer.TitanisRenderer::new);
        event.registerEntityRenderer(ModEntities.BARYONYX.get(), BaryonyxRenderer::new);
        event.registerEntityRenderer(ModEntities.GIGANOTOSAURUS.get(), GiganotosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.CARCHARODONTOSAURUS.get(), com.prehistoricreborn.client.renderer.CarcharodontosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.SPINOSAURUS.get(), SpinosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.CARNOTAURUS.get(), CarnotaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.ALLOSAURUS.get(), AllosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.METRIACANTHOSAURUS.get(), com.prehistoricreborn.client.renderer.MetriacanthosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.CERATOSAURUS.get(), CeratosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.HERRERASAURUS.get(), HerrerasaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.PROCERATOSAURUS.get(), com.prehistoricreborn.client.renderer.ProceratosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.GUANLONG.get(), com.prehistoricreborn.client.renderer.GuanlongRenderer::new);
        event.registerEntityRenderer(ModEntities.MAJUNGASAURUS.get(), com.prehistoricreborn.client.renderer.MajungasaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.SMILODON.get(), SmilodonRenderer::new);
        event.registerEntityRenderer(ModEntities.HYAENODON.get(), com.prehistoricreborn.client.renderer.HyaenodonRenderer::new);
        event.registerEntityRenderer(ModEntities.SUCHOMIMUS.get(), SuchomimusRenderer::new);
        event.registerEntityRenderer(ModEntities.COMPSOGNATHUS.get(), CompsognathusRenderer::new);
        event.registerEntityRenderer(ModEntities.MICROCERATUS.get(), MicroceratusRenderer::new);
        event.registerEntityRenderer(ModEntities.MICRORAPTOR.get(), MicroraptorRenderer::new);
        event.registerEntityRenderer(ModEntities.PTERANODON.get(), PteranodonRenderer::new);
        event.registerEntityRenderer(ModEntities.QUETZALCOATLUS.get(), com.prehistoricreborn.client.renderer.QuetzalcoatlusRenderer::new);
        event.registerEntityRenderer(ModEntities.DIMORPHODON.get(), DimorphodonRenderer::new);
        event.registerEntityRenderer(ModEntities.ZHENYUANOPTERUS.get(), com.prehistoricreborn.client.renderer.ZhenyuanopterusRenderer::new);
        event.registerEntityRenderer(ModEntities.MOGANOPTERUS.get(), com.prehistoricreborn.client.renderer.MoganopterusRenderer::new);
        event.registerEntityRenderer(ModEntities.LUDODACTYLUS.get(), com.prehistoricreborn.client.renderer.LudodactylusRenderer::new);
        event.registerEntityRenderer(ModEntities.CEARADACTYLUS.get(), CearadactylusRenderer::new);
        event.registerEntityRenderer(ModEntities.TRICERATOPS.get(), com.prehistoricreborn.client.renderer.TriceratopsRenderer::new);
        event.registerEntityRenderer(ModEntities.STYRACOSAURUS.get(), com.prehistoricreborn.client.renderer.StyracosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.SINOCERATOPS.get(), com.prehistoricreborn.client.renderer.SinoceratopsRenderer::new);
        event.registerEntityRenderer(ModEntities.CHASMOSAURUS.get(), com.prehistoricreborn.client.renderer.ChasmosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.MAMMOTH.get(), com.prehistoricreborn.client.renderer.MammothRenderer::new);
        event.registerEntityRenderer(ModEntities.DEINOTHERIUM.get(), com.prehistoricreborn.client.renderer.DeinotheriumRenderer::new);
        event.registerEntityRenderer(ModEntities.ELASMOTHERIUM.get(), com.prehistoricreborn.client.renderer.ElasmotheriumRenderer::new);
        event.registerEntityRenderer(ModEntities.ARSINOITHERIUM.get(), com.prehistoricreborn.client.renderer.ArsinoitheriumRenderer::new);
        event.registerEntityRenderer(ModEntities.MEGATHERIUM.get(), com.prehistoricreborn.client.renderer.MegatheriumRenderer::new);
        event.registerEntityRenderer(ModEntities.PROTOCERATOPS.get(), com.prehistoricreborn.client.renderer.ProtoceratopsRenderer::new);
        event.registerEntityRenderer(ModEntities.GALLIMIMUS.get(), com.prehistoricreborn.client.renderer.GallimimusRenderer::new);
        event.registerEntityRenderer(ModEntities.KAIRUKU.get(), com.prehistoricreborn.client.renderer.KairukuRenderer::new);
        event.registerEntityRenderer(ModEntities.ORNITHOMIMUS.get(), com.prehistoricreborn.client.renderer.OrnithomimusRenderer::new);
        event.registerEntityRenderer(ModEntities.HYPSILOPHODON.get(), com.prehistoricreborn.client.renderer.HypsilophodonRenderer::new);
        event.registerEntityRenderer(ModEntities.OTHNIELIA.get(), com.prehistoricreborn.client.renderer.OthnieliaRenderer::new);
        event.registerEntityRenderer(ModEntities.LEAELLYNASAURA.get(), com.prehistoricreborn.client.renderer.LeaellynasauraRenderer::new);
        event.registerEntityRenderer(ModEntities.LEPTICTIDIUM.get(), com.prehistoricreborn.client.renderer.LeptictidiumRenderer::new);
        event.registerEntityRenderer(ModEntities.DODO.get(), com.prehistoricreborn.client.renderer.DodoRenderer::new);
        event.registerEntityRenderer(ModEntities.PACHYCEPHALOSAURUS.get(), com.prehistoricreborn.client.renderer.PachycephalosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.STYGIMOLOCH.get(), com.prehistoricreborn.client.renderer.StygimolochRenderer::new);
        event.registerEntityRenderer(ModEntities.STEGOSAURUS.get(), com.prehistoricreborn.client.renderer.StegosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.ANKYLOSAURUS.get(), com.prehistoricreborn.client.renderer.AnkylosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.VECTIPELTA.get(), com.prehistoricreborn.client.renderer.VectipeltaRenderer::new);
        event.registerEntityRenderer(ModEntities.PARACERATHERIUM.get(), com.prehistoricreborn.client.renderer.ParaceratheriumRenderer::new);
        event.registerEntityRenderer(ModEntities.IGUANODON.get(), com.prehistoricreborn.client.renderer.IguanodonRenderer::new);
        event.registerEntityRenderer(ModEntities.PARASAUROLOPHUS.get(), com.prehistoricreborn.client.renderer.ParasaurolophusRenderer::new);
        event.registerEntityRenderer(ModEntities.CORYTHOSAURUS.get(), com.prehistoricreborn.client.renderer.CorythosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.EDMONTOSAURUS.get(), com.prehistoricreborn.client.renderer.EdmontosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.LAMBEOSAURUS.get(), com.prehistoricreborn.client.renderer.LambeosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.MAIASAURA.get(), com.prehistoricreborn.client.renderer.MaiasauraRenderer::new);
        event.registerEntityRenderer(ModEntities.MOSASAURUS.get(), MosasaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.DUNKLEOSTEUS.get(), com.prehistoricreborn.client.renderer.DunkleosteusRenderer::new);
        event.registerEntityRenderer(ModEntities.LIVYATAN.get(), com.prehistoricreborn.client.renderer.LivyatanRenderer::new);
        event.registerEntityRenderer(ModEntities.BRACHIOSAURUS.get(), com.prehistoricreborn.client.renderer.BrachiosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.DIPLODOCUS.get(), com.prehistoricreborn.client.renderer.DiplodocusRenderer::new);
        event.registerEntityRenderer(ModEntities.ANKYLODOCUS.get(), com.prehistoricreborn.client.renderer.AnkylodocusRenderer::new);
        event.registerEntityRenderer(ModEntities.MAMENCHISAURUS.get(), com.prehistoricreborn.client.renderer.MamenchisaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.APATOSAURUS.get(), com.prehistoricreborn.client.renderer.ApatosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.BRONTOSAURUS.get(), com.prehistoricreborn.client.renderer.BrontosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.CAMARASAURUS.get(), com.prehistoricreborn.client.renderer.CamarasaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.NIGERSAURUS.get(), com.prehistoricreborn.client.renderer.NigersaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.DREADNOUGHTUS.get(), com.prehistoricreborn.client.renderer.DreadnoughtusRenderer::new);
        event.registerEntityRenderer(ModEntities.PATAGOTITAN.get(), com.prehistoricreborn.client.renderer.PatagotitanRenderer::new);
        event.registerEntityRenderer(ModEntities.DIMETRODON.get(), com.prehistoricreborn.client.renderer.DimetrodonRenderer::new);
        event.registerEntityRenderer(ModEntities.DEINOSUCHUS.get(), com.prehistoricreborn.client.renderer.DeinosuchusRenderer::new);
        event.registerEntityRenderer(ModEntities.POSTOSUCHUS.get(), com.prehistoricreborn.client.renderer.PostosuchusRenderer::new);
        event.registerEntityRenderer(ModEntities.BEELZEBUFO.get(), com.prehistoricreborn.client.renderer.BeelzebufoRenderer::new);
        event.registerEntityRenderer(ModEntities.THERIZINOSAURUS.get(), com.prehistoricreborn.client.renderer.TherizinosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.MUTADON.get(), MutadonRenderer::new);
        event.registerEntityRenderer(ModEntities.SPINORAPTOR.get(), com.prehistoricreborn.client.renderer.SpinoraptorRenderer::new);
        event.registerEntityRenderer(ModEntities.RAPHUS_REX.get(), com.prehistoricreborn.client.renderer.RaphusRexRenderer::new);
        event.registerEntityRenderer(ModEntities.RUGOPS.get(), com.prehistoricreborn.client.renderer.RugopsRenderer::new);
        event.registerEntityRenderer(ModEntities.COELURUS.get(), com.prehistoricreborn.client.renderer.CoelurusRenderer::new);
        event.registerEntityRenderer(ModEntities.SEGISAURUS.get(), com.prehistoricreborn.client.renderer.SegisaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.CHILESAURUS.get(), com.prehistoricreborn.client.renderer.ChilesaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.MUSSAURUS.get(), com.prehistoricreborn.client.renderer.MussaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.TROODON.get(), com.prehistoricreborn.client.renderer.TroodonRenderer::new);
        event.registerEntityRenderer(ModEntities.TROPEOGNATHUS.get(), com.prehistoricreborn.client.renderer.TropeognathusRenderer::new);
        event.registerEntityRenderer(ModEntities.ALVAREZSAURUS.get(), com.prehistoricreborn.client.renderer.AlvarezsaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.OVIRAPTOR.get(), OviraptorRenderer::new);
        event.registerEntityRenderer(ModEntities.VENOM_SPIT.get(), NoopRenderer::new);          // (it is drawn with particles)
        // >>> new-species:renderers (generated by tools/new_species/apply.py from tools/new_species/specs - do not edit)
        event.registerEntityRenderer(ModEntities.ABELISAURUS.get(), com.prehistoricreborn.client.renderer.AbelisaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.ALAMOSAURUS.get(), com.prehistoricreborn.client.renderer.AlamosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.AMARGASAURUS.get(), com.prehistoricreborn.client.renderer.AmargasaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.AQUILOPS.get(), com.prehistoricreborn.client.renderer.AquilopsRenderer::new);
        event.registerEntityRenderer(ModEntities.ATROCIRAPTOR.get(), com.prehistoricreborn.client.renderer.AtrociraptorRenderer::new);
        event.registerEntityRenderer(ModEntities.BECKLESPINAX.get(), com.prehistoricreborn.client.renderer.BecklespinaxRenderer::new);
        event.registerEntityRenderer(ModEntities.ELAPHROSAURUS.get(), com.prehistoricreborn.client.renderer.ElaphrosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.ICHTHYOSAURUS.get(), com.prehistoricreborn.client.renderer.IchthyosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.KENTROSAURUS.get(), com.prehistoricreborn.client.renderer.KentrosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.MEGALOSAURUS.get(), com.prehistoricreborn.client.renderer.MegalosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.MONOLOPHOSAURUS.get(), com.prehistoricreborn.client.renderer.MonolophosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.MOROS.get(), com.prehistoricreborn.client.renderer.MorosRenderer::new);
        event.registerEntityRenderer(ModEntities.NASUTOCERATOPS.get(), com.prehistoricreborn.client.renderer.NasutoceratopsRenderer::new);
        event.registerEntityRenderer(ModEntities.OURANOSAURUS.get(), com.prehistoricreborn.client.renderer.OuranosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.PACHYRHINOSAURUS.get(), com.prehistoricreborn.client.renderer.PachyrhinosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.PLATEOSAURUS.get(), com.prehistoricreborn.client.renderer.PlateosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.PLESIOSAURUS.get(), com.prehistoricreborn.client.renderer.PlesiosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.PTERODACTYLUS.get(), com.prehistoricreborn.client.renderer.PterodactylusRenderer::new);
        event.registerEntityRenderer(ModEntities.PYRORAPTOR.get(), com.prehistoricreborn.client.renderer.PyroraptorRenderer::new);
        event.registerEntityRenderer(ModEntities.SHUNOSAURUS.get(), com.prehistoricreborn.client.renderer.ShunosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.STENONYCHOSAURUS.get(), com.prehistoricreborn.client.renderer.StenonychosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.TITANOSAURUS.get(), com.prehistoricreborn.client.renderer.TitanosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.TOROSAURUS.get(), com.prehistoricreborn.client.renderer.TorosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.HETERODONTOSAURUS.get(), com.prehistoricreborn.client.renderer.HeterodontosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.LESOTHOSAURUS.get(), com.prehistoricreborn.client.renderer.LesothosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.LIOPLEURODON.get(), com.prehistoricreborn.client.renderer.LiopleurodonRenderer::new);
        event.registerEntityRenderer(ModEntities.LYSTROSAURUS.get(), com.prehistoricreborn.client.renderer.LystrosaurusRenderer::new);
        event.registerEntityRenderer(ModEntities.NOTHOSAURUS.get(), com.prehistoricreborn.client.renderer.NothosaurusRenderer::new);
        // <<< new-species:renderers
    }
}
