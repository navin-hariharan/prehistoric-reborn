package com.prehistoricreborn.compat.jei;

import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.client.lab.LabMachineScreen;
import com.prehistoricreborn.genetics.DinoDNA;
import com.prehistoricreborn.genetics.HybridFormulas;
import com.prehistoricreborn.lab.LabMachineBlockEntity;
import com.prehistoricreborn.lab.MachineKind;
import com.prehistoricreborn.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Just Enough Items integration (optional: JEI finds this class by its annotation; nothing else in the mod refers to
 * it).
 * <ul>
 *   <li>a category per job of the genetics lab (extraction, sequencing, combining, hybridizing, synthesis, embryos,
 *       calcification, incubation), with every species that can go through it; the hybridizer shows every formula;</li>
 *   <li>each machine as the catalyst of its categories; clicking a machine's progress bar opens them;</li>
 *   <li>an information page for every item that has text for it ({@code jei.prehistoricreborn.info.<item>.1}, .2 ...).</li>
 * </ul>
 */
@JeiPlugin
public class PrehistoricJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "jei_plugin");

    /** Category id -> the machine that runs it. */
    private static final Map<String, MachineKind> CATEGORIES = new LinkedHashMap<>();
    private static final Map<String, RecipeType<LabJeiRecipe>> TYPES = new LinkedHashMap<>();

    static {
        CATEGORIES.put("extraction", MachineKind.DNA_EXTRACTOR);
        CATEGORIES.put("sequencing", MachineKind.DNA_SEQUENCER);
        CATEGORIES.put("combining", MachineKind.DNA_COMBINATOR_HYBRIDIZER);
        CATEGORIES.put("hybridizing", MachineKind.DNA_COMBINATOR_HYBRIDIZER);
        CATEGORIES.put("synthesis", MachineKind.DNA_SYNTHESIZER);
        CATEGORIES.put("embryo", MachineKind.EMBRYONIC_MACHINE);
        CATEGORIES.put("calcification", MachineKind.EMBRYO_CALCIFICATION_MACHINE);
        CATEGORIES.put("incubation", MachineKind.INCUBATOR);
        for (String id : CATEGORIES.keySet()) TYPES.put(id, RecipeType.create(PrehistoricReborn.MODID, id, LabJeiRecipe.class));
    }

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        CATEGORIES.forEach((id, machine) -> registration.addRecipeCategories(new LabJeiCategory(gui, id, TYPES.get(id), machine)));
    }

    // ------------------------------------------------------------------------------------------------ recipes

    private static ItemStack with(Item item, DinoDNA dna) {
        return DinoDNA.put(new ItemStack(item), dna);
    }

    private static List<ItemStack> one(ItemStack stack) {
        return List.of(stack);
    }

    private static String time(MachineKind kind) {
        return (kind.processTime / 20) + " s";
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Set<ResourceLocation> dinosaurs = new LinkedHashSet<>();
        Set<ResourceLocation> all = new LinkedHashSet<>();
        for (HybridFormulas.Formula f : HybridFormulas.ALL) {
            dinosaurs.add(f.result());
            all.addAll(f.parents());
            all.add(f.result());
        }
        List<LabJeiRecipe> extraction = new ArrayList<>(), sequencing = new ArrayList<>(), combining = new ArrayList<>(),
                hybridizing = new ArrayList<>(), synthesis = new ArrayList<>(), embryo = new ArrayList<>(),
                calcification = new ArrayList<>(), incubation = new ArrayList<>();
        for (ResourceLocation s : all) {
            DinoDNA sample = DinoDNA.sample(s, "");
            extraction.add(new LabJeiRecipe(List.of(one(with(ModItems.BLOOD_SAMPLE.get(), sample)), one(new ItemStack(ModItems.STORAGE_DISC.get()))),
                    List.of(with(ModItems.STORAGE_DISC.get(), sample.withQuality(75)), new ItemStack(ModItems.EMPTY_TEST_TUBE.get())),
                    Component.translatable("jei.prehistoricreborn.note.extraction", time(MachineKind.DNA_EXTRACTOR))));
            sequencing.add(new LabJeiRecipe(List.of(one(with(ModItems.BLOOD_SAMPLE.get(), sample)), one(with(ModItems.STORAGE_DISC.get(), sample.withQuality(60)))),
                    List.of(with(ModItems.STORAGE_DISC.get(), sample.withQuality(78))),
                    Component.translatable("jei.prehistoricreborn.note.sequencing", time(MachineKind.DNA_SEQUENCER))));
            combining.add(new LabJeiRecipe(List.of(one(with(ModItems.STORAGE_DISC.get(), sample.withQuality(50))),
                    one(with(ModItems.STORAGE_DISC.get(), sample.withQuality(50)))),
                    List.of(with(ModItems.STORAGE_DISC.get(), sample.withQuality(100))),
                    Component.translatable("jei.prehistoricreborn.note.combining", time(MachineKind.DNA_COMBINATOR_HYBRIDIZER))));
        }
        for (HybridFormulas.Formula f : HybridFormulas.ALL) {
            List<List<ItemStack>> in = new ArrayList<>();
            for (ResourceLocation p : f.parents()) in.add(one(with(ModItems.STORAGE_DISC.get(), DinoDNA.sample(p, "").withQuality(75))));
            hybridizing.add(new LabJeiRecipe(in, List.of(with(ModItems.STORAGE_DISC.get(), DinoDNA.sample(f.result(), "").withQuality(75))),
                    Component.translatable("jei.prehistoricreborn.note.hybridizing." + HybridFormulas.TIER_KEYS.get(f.tier()),
                            time(MachineKind.DNA_COMBINATOR_HYBRIDIZER))));
        }
        for (ResourceLocation s : dinosaurs) {                 // the synthesizer only takes dinosaur DNA
            DinoDNA full = DinoDNA.sample(s, "").withQuality(100);
            synthesis.add(new LabJeiRecipe(List.of(one(with(ModItems.STORAGE_DISC.get(), full)), one(new ItemStack(ModItems.EMPTY_TEST_TUBE.get())),
                    one(new ItemStack(ModItems.DNA_NUCLEOTIDES.get()))), List.of(with(ModItems.DNA.get(), full)),
                    Component.translatable("jei.prehistoricreborn.note.synthesis", time(MachineKind.DNA_SYNTHESIZER))));
        }
        for (ResourceLocation s : dinosaurs) {
            Item egg = LabMachineBlockEntity.eggOf(s);
            if (egg == null) continue;
            DinoDNA full = DinoDNA.sample(s, "").withQuality(100);
            embryo.add(new LabJeiRecipe(List.of(one(with(ModItems.DNA.get(), full)), one(new ItemStack(ModItems.PETRI_DISH.get())),
                    one(new ItemStack(ModItems.EMPTY_SYRINGE.get()))), List.of(with(ModItems.EMBRYO_SYRINGE.get(), full)),
                    Component.translatable("jei.prehistoricreborn.note.embryo", time(MachineKind.EMBRYONIC_MACHINE))));
            calcification.add(new LabJeiRecipe(List.of(one(with(ModItems.EMBRYO_SYRINGE.get(), full)), one(new ItemStack(Items.EGG))),
                    List.of(with(egg, full)), Component.translatable("jei.prehistoricreborn.note.calcification", time(MachineKind.EMBRYO_CALCIFICATION_MACHINE))));
            incubation.add(new LabJeiRecipe(List.of(one(new ItemStack(egg)), one(new ItemStack(ModItems.PEAT_MOSS.get()))),
                    List.of(with(ModItems.HATCHED_EGG.get(), full)),
                    Component.translatable("jei.prehistoricreborn.note.incubation", time(MachineKind.INCUBATOR))));
        }
        registration.addRecipes(TYPES.get("extraction"), extraction);
        registration.addRecipes(TYPES.get("sequencing"), sequencing);
        registration.addRecipes(TYPES.get("combining"), combining);
        registration.addRecipes(TYPES.get("hybridizing"), hybridizing);
        registration.addRecipes(TYPES.get("synthesis"), synthesis);
        registration.addRecipes(TYPES.get("embryo"), embryo);
        registration.addRecipes(TYPES.get("calcification"), calcification);
        registration.addRecipes(TYPES.get("incubation"), incubation);

        // information pages
        Language language = Language.getInstance();
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (!PrehistoricReborn.MODID.equals(id.getNamespace())) continue;
            List<Component> lines = new ArrayList<>();
            for (int i = 1; ; i++) {
                String key = "jei." + PrehistoricReborn.MODID + ".info." + id.getPath() + "." + i;
                if (!language.has(key)) break;
                if (i > 1) lines.add(Component.empty());
                lines.add(Component.translatable(key));
            }
            if (!lines.isEmpty()) registration.addItemStackInfo(new ItemStack(item), lines.toArray(Component[]::new));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        CATEGORIES.forEach((id, machine) -> registration.addRecipeCatalysts(TYPES.get(id), new ItemStack(ModItems.machine(machine))));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(LabMachineScreen.class, new IGuiContainerHandler<LabMachineScreen>() {
            @Override
            public Collection<IGuiClickableArea> getGuiClickableAreas(LabMachineScreen screen, double mouseX, double mouseY) {
                MachineKind kind = screen.getMenu().kind;
                List<RecipeType<?>> types = new ArrayList<>();
                CATEGORIES.forEach((id, machine) -> {
                    if (machine == kind) types.add(TYPES.get(id));
                });
                List<IGuiClickableArea> areas = new ArrayList<>();
                for (int[] a : screen.progressAreasForJei()) {
                    areas.add(IGuiClickableArea.createBasic(a[0], a[1], a[2], a[3], types.toArray(RecipeType[]::new)));
                }
                return areas;
            }
        });
    }
}
