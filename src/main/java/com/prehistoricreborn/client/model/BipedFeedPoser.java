package com.prehistoricreborn.client.model;

import com.prehistoricreborn.entity.IndominusState;
import com.prehistoricreborn.entity.anim.IndominusAnimState;
import com.prehistoricreborn.entity.herbivore.FeedingPose;
import net.minecraft.client.model.geom.ModelPart;

/**
 * The FEEDING layer ({@link FeedingAnimator}) for the two-legged plant-eaters, whose models are generated from the shared
 * biped template (IndominusRexModel.java.tpl, which is left alone): applied by their renderers' Posed models after the
 * template's own setupAnim (GallimimusRenderer, HypsilophodonRenderer, MicroceratusRenderer, PachycephalosaurusRenderer,
 * TherizinosaurusRenderer, ChilesaurusRenderer) and by the anim harness (the template's FEED head-dip is taken out while it aims - the values
 * mirror IndominusRexModel.java.tpl's FEED state). The head goes to the plant - the trunk bowing forward at the hips to
 * crop the ground, straightening up to reach a branch -, the jaws bite, tug, chew, the throat swallows; the
 * Therizinosaurus reaches up with its long arms and drags the branch down to its beak.
 * <p>
 * Each species' {@link Spec} is its mouth point in the head's frame (from its geometry: the front of the lower jaw at the
 * gape, and the underside of its tip - computed the way tools/model_generator/emit_java.py computes MOUTH for the
 * template rigs), whether it chews and how much it uses its arms.
 */
public final class BipedFeedPoser {

    /** A species: its mouth {y, z} and chin {y, z} in the head's frame, whether it chews, how far its arms reach up. */
    public record Spec(float mouthY, float mouthZ, float chinY, float chinZ, boolean chews, float armReach) {
    }

    /** Toothless beak: the food is gulped (an ornithomimid). */
    public static final Spec GALLIMIMUS = new Spec(-0.75F, -19.25F, 2.0F, -19.25F, false, 0.0F);
    public static final Spec HYPSILOPHODON = new Spec(-0.75F, -14.25F, 2.25F, -14.25F, true, 0.0F);
    public static final Spec PACHYCEPHALOSAURUS = new Spec(2.0F, -18.25F, 5.25F, -18.25F, true, 0.0F);
    /** The long-armed browser: it hooks the branches with its claws and pulls them down. */
    public static final Spec THERIZINOSAURUS = new Spec(-0.75F, -17.25F, 2.25F, -17.25F, false, 1.0F);
    /** Leaf-shaped teeth behind a short beak: it crops, then chews. */
    public static final Spec CHILESAURUS = new Spec(-0.75F, -13.75F, 2.0F, -13.75F, true, 0.0F);
    public static final Spec MICROCERATUS = new Spec(1.25F, -23.75F, 4.5F, -23.75F, true, 0.0F);

    private final FeedingAnimator animator;
    private final ModelPart body, neck1, neck2, neck3, head, tail1;

    /** The biped template's parts (the generated models all have these fields). */
    public BipedFeedPoser(Spec spec, ModelPart modelRoot, ModelPart hips, ModelPart body, ModelPart neck1, ModelPart neck2, ModelPart neck3,
                          ModelPart head, ModelPart jaw, ModelPart throat, ModelPart tail1, ModelPart leftUpperArm, ModelPart rightUpperArm,
                          ModelPart leftForearm, ModelPart rightForearm) {
        this.body = body;
        this.neck1 = neck1;
        this.neck2 = neck2;
        this.neck3 = neck3;
        this.head = head;
        this.tail1 = tail1;
        ModelPart[] neck = {neck1, neck2, neck3};
        ModelPart[] path = {modelRoot.getChild("root"), hips, body, neck1, neck2, neck3};
        this.animator = new FeedingAnimator(FeedingAnimator.Body.BIPED, path, neck, head, jaw, body, spec.mouthY(), spec.mouthZ(), spec.chinY(),
                spec.chinZ())
                .throat(throat).tail(tail1).arms(leftUpperArm, rightUpperArm, leftForearm, rightForearm)
                .chews(spec.chews()).armReach(spec.armReach());
    }

    /** After the model's setupAnim: the mouth onto the plant (nothing happens without one). */
    public void pose(FeedingPose f, IndominusAnimState a, float pt, float ageInTicks, boolean dying) {
        if (a == null) return;
        float feed = a.stateWeight(IndominusState.FEED, pt);
        // the template's own FEED pose puts the head down at the ground whatever is eaten: aiming at a plant, that is
        // taken back out (the feeding layer places the head - and lifts it from there to chew)
        float undo = dying ? 0.0F : Math.min(feed, f.feedAim(pt));
        if (undo > 0.0F) {
            this.body.xRot -= 0.12F * undo;
            this.neck1.xRot -= 0.69F * undo;
            this.neck2.xRot -= 0.3F * undo;
            this.neck3.xRot -= 0.2F * undo;
            this.head.xRot -= 0.35F * undo;
            this.tail1.xRot -= 0.15F * undo;
        }
        // (the hatchling's bigger head is already scaled by the template: the kinematics include it)
        this.animator.apply(f, a, pt, ageInTicks, feed, dying ? 0.0F : 1.0F, 1.0F);
    }

    public FeedingAnimator animator() {
        return this.animator;
    }
}
