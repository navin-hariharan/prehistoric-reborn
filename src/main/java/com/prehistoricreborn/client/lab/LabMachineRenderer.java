package com.prehistoricreborn.client.lab;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.prehistoricreborn.PrehistoricReborn;
import com.prehistoricreborn.lab.LabMachineBlock;
import com.prehistoricreborn.lab.LabMachineBlockEntity;
import com.prehistoricreborn.lab.MachineKind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Draws the lab machines with Dinopark's models (client.lab.LabMachineModels, generated from its Tabula files by
 * tools/lab_art/tabula.py) and the lab's own textures (textures/block/lab/<model>.png):
 * <ul>
 *   <li>the model variant shows what the machine holds, as in Dinopark (the Combinator's or the Hybridizer's top, the
 *       embryonic machine's Petri dish and test tubes, the calcification machine's egg);</li>
 *   <li>while it works, its moving parts play the motions in LabMachineModels.MOTIONS (tools/lab_art/machine_anim.py:
 *       the extractor's lid lifts over the turning specimen, the sequencer's chambers spin up in turn, the
 *       synthesizer's rollers spin and its lid opens, the embryonic machine's syringe rises and injects, the
 *       calcification machine's syringe arm leans in to the egg, the incubator's egg tray turns); the clock eases up to
 *       speed when the machine starts and runs down when it stops;</li>
 *   <li>the incubator's eggs sit on its tray and turn with it.</li>
 * </ul>
 * Solid parts are drawn first, then the glass parts see-through, so the glass never hides what is inside it.
 * The same models draw the machines in the inventory ({@link ItemRenderer}).
 */
public class LabMachineRenderer implements BlockEntityRenderer<LabMachineBlockEntity> {

    /** A model: its layer, its texture, the Tabula model's scale and the inventory size factor. */
    public record Spec(ModelLayerLocation layer, Supplier<LayerDefinition> definition, ResourceLocation texture, float[] scale, float fit) {}

    public static final Map<String, Spec> SPECS = new LinkedHashMap<>();

    static {
        spec("dna_extractor", LabMachineModels::dnaExtractor, LabMachineModels.SCALE_DNA_EXTRACTOR, LabMachineModels.FIT_DNA_EXTRACTOR);
        spec("dna_sequencer", LabMachineModels::dnaSequencer, LabMachineModels.SCALE_DNA_SEQUENCER, LabMachineModels.FIT_DNA_SEQUENCER);
        spec("dna_combinator", LabMachineModels::dnaCombinator, LabMachineModels.SCALE_DNA_COMBINATOR, LabMachineModels.FIT_DNA_COMBINATOR);
        spec("dna_hybridizer", LabMachineModels::dnaHybridizer, LabMachineModels.SCALE_DNA_HYBRIDIZER, LabMachineModels.FIT_DNA_HYBRIDIZER);
        spec("dna_synthesizer", LabMachineModels::dnaSynthesizer, LabMachineModels.SCALE_DNA_SYNTHESIZER, LabMachineModels.FIT_DNA_SYNTHESIZER);
        spec("embryonic_machine", LabMachineModels::embryonicMachine, LabMachineModels.SCALE_EMBRYONIC_MACHINE, LabMachineModels.FIT_EMBRYONIC_MACHINE);
        spec("embryonic_machine_petri_dish", LabMachineModels::embryonicMachinePetriDish, LabMachineModels.SCALE_EMBRYONIC_MACHINE_PETRI_DISH,
                LabMachineModels.FIT_EMBRYONIC_MACHINE_PETRI_DISH);
        spec("embryonic_machine_test_tubes", LabMachineModels::embryonicMachineTestTubes, LabMachineModels.SCALE_EMBRYONIC_MACHINE_TEST_TUBES,
                LabMachineModels.FIT_EMBRYONIC_MACHINE_TEST_TUBES);
        spec("embryonic_machine_petri_dish_test_tubes", LabMachineModels::embryonicMachinePetriDishTestTubes,
                LabMachineModels.SCALE_EMBRYONIC_MACHINE_PETRI_DISH_TEST_TUBES, LabMachineModels.FIT_EMBRYONIC_MACHINE_PETRI_DISH_TEST_TUBES);
        spec("embryo_calcification_machine", LabMachineModels::embryoCalcificationMachine, LabMachineModels.SCALE_EMBRYO_CALCIFICATION_MACHINE,
                LabMachineModels.FIT_EMBRYO_CALCIFICATION_MACHINE);
        spec("embryo_calcification_machine_egg", LabMachineModels::embryoCalcificationMachineEgg, LabMachineModels.SCALE_EMBRYO_CALCIFICATION_MACHINE_EGG,
                LabMachineModels.FIT_EMBRYO_CALCIFICATION_MACHINE_EGG);
        spec("incubator", LabMachineModels::incubator, LabMachineModels.SCALE_INCUBATOR, LabMachineModels.FIT_INCUBATOR);
    }

    private static void spec(String model, Supplier<LayerDefinition> def, float[] scale, float fit) {
        SPECS.put(model, new Spec(new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "lab/" + model), "main"), def,
                ResourceLocation.fromNamespaceAndPath(PrehistoricReborn.MODID, "textures/block/lab/" + model + ".png"), scale, fit));
    }

    /** The model a machine shows in the inventory (and when it holds nothing special). */
    static String itemModel(MachineKind kind) {
        return kind == MachineKind.DNA_COMBINATOR_HYBRIDIZER ? "dna_hybridizer" : kind.id();
    }

    /** The model variant for what the machine holds (Dinopark's variants). */
    static String modelFor(LabMachineBlockEntity be) {
        return switch (be.kind) {
            case DNA_COMBINATOR_HYBRIDIZER -> be.hybridizerMode() ? "dna_hybridizer" : "dna_combinator";
            case EMBRYONIC_MACHINE -> {
                boolean tubes = be.slotFilled(0), dish = be.slotFilled(1);
                yield tubes && dish ? "embryonic_machine_petri_dish_test_tubes" : dish ? "embryonic_machine_petri_dish"
                        : tubes ? "embryonic_machine_test_tubes" : "embryonic_machine";
            }
            case EMBRYO_CALCIFICATION_MACHINE -> be.slotFilled(1) ? "embryo_calcification_machine_egg" : "embryo_calcification_machine";
            default -> be.kind.id();
        };
    }

    // ------------------------------------------------------------------------------------------------ models

    /** A baked model with its parts found by Dinopark's cube names. */
    static final class Baked {
        final ModelPart root;
        final Map<String, ModelPart> parts = new HashMap<>();
        final java.util.List<ModelPart> glass = new java.util.ArrayList<>();
        final LabMachineModels.Motion[] motions;

        Baked(String model, ModelPart root) {
            this.root = root;
            this.motions = LabMachineModels.MOTIONS.getOrDefault(model, new LabMachineModels.Motion[0]);
            String prefix = model + ":";
            for (Map.Entry<String, String> e : LabMachineModels.PATHS.entrySet()) {
                if (!e.getKey().startsWith(prefix)) continue;
                ModelPart p = root;
                for (String step : e.getValue().split("/")) p = p.getChild(step);
                this.parts.put(e.getKey().substring(prefix.length()), p);
            }
            for (String g : LabMachineModels.GLASS.getOrDefault(model, new String[0])) {
                ModelPart p = this.parts.get(g);
                if (p != null) this.glass.add(p);
            }
        }

        /** Plays the motions at work time t (w: 0..1 how far up to speed), as tools/lab_art/machine_anim.py does. */
        void animate(float t, float w) {
            for (LabMachineModels.Motion m : this.motions) {
                ModelPart p = this.parts.get(m.part());
                if (p == null) continue;
                float v = value(m, t, w);
                switch (m.axis()) {
                    case 0 -> p.xRot += v;
                    case 1 -> p.yRot += v;
                    case 2 -> p.zRot += v;
                    case 3 -> p.x += v;
                    case 4 -> p.y += v;
                    default -> p.z += v;
                }
            }
        }

        /** Solid parts, then glass. */
        void render(ResourceLocation texture, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            for (ModelPart g : this.glass) g.skipDraw = true;
            this.root.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), light, overlay);
            if (this.glass.isEmpty()) return;
            this.root.getAllParts().forEach(p -> p.skipDraw = true);
            for (ModelPart g : this.glass) g.skipDraw = false;
            this.root.render(pose, buffers.getBuffer(RenderType.entityTranslucentCull(texture)), light, overlay);
            this.root.getAllParts().forEach(p -> p.skipDraw = false);
        }

        void reset() {
            this.root.getAllParts().forEach(ModelPart::resetPose);
        }
    }

    private final Map<String, Baked> models = new HashMap<>();

    public LabMachineRenderer(BlockEntityRendererProvider.Context context) {
        SPECS.forEach((name, spec) -> this.models.put(name, new Baked(name, context.bakeLayer(spec.layer()))));
    }

    // ------------------------------------------------------------------------------------------------ drawing

    @Override
    public void render(LabMachineBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(be.getBlockState().getBlock() instanceof LabMachineBlock)) return;
        String name = modelFor(be);
        Baked model = this.models.get(name);
        if (model == null) return;
        // the animation clock: eases up to speed when the machine starts and runs down when it stops
        long now = System.nanoTime();
        float dt = be.animLastFrame == 0L ? 0.0F : Math.min(0.1F, (now - be.animLastFrame) / 1.0E9F);
        be.animLastFrame = now;
        float target = be.getBlockState().getValue(LabMachineBlock.ACTIVE) ? 1.0F : 0.0F;
        be.animSpeed += (target - be.animSpeed) * Math.min(1.0F, dt * 1.5F);
        be.animTime += be.animSpeed * dt;
        model.reset();
        if (be.animSpeed > 0.001F || be.animTime > 0.0F) model.animate(be.animTime, be.animSpeed);
        Direction facing = be.getBlockState().getValue(LabMachineBlock.FACING);
        float yaw = 180.0F - facing.toYRot();
        draw(model, SPECS.get(name), yaw, 1.0F, pose, buffers, light, overlay);
        if (be.kind == MachineKind.INCUBATOR) this.drawEggs(be, yaw, pose, buffers, light, overlay);
    }

    // ------------------------------------------------------------------------------------------------ motion maths

    private static float ease(float x) {
        x = Mth.clamp(x, 0.0F, 1.0F);
        return x * x * x * (x * (6.0F * x - 15.0F) + 10.0F);
    }

    private static float pulse(float f) {
        if (f < 0.3F) return ease(f / 0.3F);
        if (f > 0.7F) return ease((1.0F - f) / 0.3F);
        return 1.0F;
    }

    /** Turning parts come to rest square-on: as the machine winds down the angle is drawn to the nearest quarter turn. */
    private static float settle(float v, float w) {
        float q = Mth.HALF_PI;
        float n = Mth.floor(v / q);
        float f = v / q - n;
        if (f <= 0.0F || f >= 1.0F) return v;
        double k = 1.0 + 16.0 * (1.0 - w);
        double a = Math.pow(f, k), b = Math.pow(1.0F - f, k);
        return (float) ((n + a / (a + b)) * q);
    }

    static float value(LabMachineModels.Motion m, float t, float w) {
        boolean turns = m.axis() < 3;
        switch (m.type()) {
            case LabMachineModels.SPIN:
                return turns ? settle(m.amount() * t, w) : m.amount() * t;
            case LabMachineModels.WAVE:
                return m.amount() * w * Mth.sin(Mth.TWO_PI * (t / m.period() + m.start()));
            default:
                float cycles = Mth.floor(t / m.period());
                float f = t / m.period() - cycles;
                if (m.type() == LabMachineModels.TURN) {
                    float v = m.amount() * (cycles + ease((f - m.start()) / (m.end() - m.start())));
                    return turns ? settle(v, w) : v;
                }
                return f >= m.start() && f <= m.end() ? m.amount() * w * pulse((f - m.start()) / (m.end() - m.start())) : 0.0F;
        }
    }

    /** The incubator's eggs on its turning tray (the client knows which eggs from the block entity's update). */
    private void drawEggs(LabMachineBlockEntity be, float yaw, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float h = LabMachineModels.INCUBATOR_TRAY_TOP;
        float tray = settle(be.animTime * LabMachineModels.INCUBATOR_TRAY_SPEED, be.animSpeed);   // the tray's own angle
        for (int i = 0; i < 5; i++) {
            ItemStack egg = be.shownEgg(i);
            if (egg.isEmpty()) continue;
            pose.pushPose();
            pose.translate(0.5F, h, 0.5F);
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            pose.mulPose(Axis.YP.rotation(-tray + i * Mth.TWO_PI / 5.0F));
            pose.translate(0.24F, 0.1F, 0.0F);
            pose.scale(0.4F, 0.4F, 0.4F);
            Minecraft.getInstance().getItemRenderer().renderStatic(egg, ItemDisplayContext.FIXED, light, overlay, pose, buffers,
                    be.getLevel(), (int) be.getBlockPos().asLong() + i);
            pose.popPose();
        }
    }

    /** The incubator stands about 2.5 blocks tall: keep drawing it while any of it is in view. */
    public AABB getRenderBoundingBox(LabMachineBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1.0D, 2.0D, 1.0D);
    }

    /**
     * Model space is Tabula's (y down, the ground at y = 24 px, front towards -z): centre it on the block, turn it to
     * face its way, flip it upright, apply the model's own scale about the ground and draw it.
     */
    static void draw(Baked model, Spec spec, float yaw, float fit, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.scale(fit, fit, fit);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.translate(0.0F, 1.5F, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(180.0F));
        float[] s = spec.scale();
        pose.translate(0.0F, 1.5F, 0.0F);
        pose.scale(s[0], s[1], s[2]);
        pose.translate(0.0F, -1.5F, 0.0F);
        model.render(spec.texture(), pose, buffers, light, overlay);
        pose.popPose();
    }

    /** The machines' items: the same models, shrunk to fit a slot. */
    public static class ItemRenderer extends BlockEntityWithoutLevelRenderer {
        private final Map<String, Baked> models = new HashMap<>();

        public ItemRenderer() {
            super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        }

        @Override
        public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager manager) {
            this.models.clear();
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            if (!(stack.getItem() instanceof BlockItem bi) || !(bi.getBlock() instanceof LabMachineBlock block)) return;
            String name = itemModel(block.kind);
            Spec spec = SPECS.get(name);
            Baked model = this.models.computeIfAbsent(name, k -> new Baked(k, Minecraft.getInstance().getEntityModels().bakeLayer(spec.layer())));
            draw(model, spec, 180.0F, spec.fit(), pose, buffers, light, overlay);
        }
    }
}
