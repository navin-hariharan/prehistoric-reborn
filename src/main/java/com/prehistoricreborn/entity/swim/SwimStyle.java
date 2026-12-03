package com.prehistoricreborn.entity.swim;

/**
 * How a body plan swims (the animation's stroke pattern - see client/model/SwimAnimator - and the stroke rate in
 * IndominusAnimState). Pure data: safe on both sides and in the animation harness. Every animal has one (the animals
 * that are not real swimmers still keep afloat with it); which one is picked by {@link SwimProfile#styleOf}.
 */
public enum SwimStyle {
    /** Two-legged: alternating long strokes of the hind legs, feet spread on the power stroke, the tail sculling, the
     *  arms tucked, the head up (the swim tracks of theropods; Baryonyx, Suchomimus, the T. rex, the small ones). */
    THEROPOD(0.10F, 0.22F, 0.10F),
    /** The Spinosaurus: tail-propelled - a travelling wave down the long finned tail, the legs trailing, the neck
     *  stretched out with the snout skimming the water; it also swims submerged. */
    SPINOSAUR(0.08F, 0.20F, 0.12F),
    /** The duck-billed dinosaurs: the deep tail sculls, all four limbs paddle, the neck held high (the crest above water). */
    HADROSAUR(0.09F, 0.20F, 0.08F),
    /** The long-necked giants: buoyant, floating high; the fore limbs punt and paddle in long slow strokes, the hind
     *  legs trail, the neck is held up and forward like a snorkel, the tail floats. */
    SAUROPOD(0.05F, 0.10F, 0.04F),
    /** A heavy four-legged dog-paddle, the head held up (horned and armoured dinosaurs). */
    QUADRUPED(0.12F, 0.22F, 0.06F),
    /** A big cat's dog-paddle: the fore paws reach and pull, the hind legs kick, the head held high (Smilodon). */
    CAT(0.14F, 0.22F, 0.08F),
    /** Limbs folded back against the flanks, the body and tail sweep from side to side like a crocodile's (Dimetrodon). */
    CROCODILIAN(0.07F, 0.22F, 0.10F),
    /** The fliers (pterosaurs, the Mutadon): they float and take off rather than swim - the plain paddle of before. */
    FLIER(0.16F, 0.33F, 0.15F);

    /** Stroke phase advance per tick (radians) treading water, and the extra at full drive. */
    public final float baseRate, driveRate;
    /** Speed (blocks per tick per unit of body size) that counts as full drive. */
    public final float fullDrive;

    SwimStyle(float baseRate, float driveRate, float fullDrive) {
        this.baseRate = baseRate;
        this.driveRate = driveRate;
        this.fullDrive = fullDrive;
    }
}
