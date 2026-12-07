package com.prehistoricreborn.client.model;

import net.minecraft.client.model.geom.ModelPart;

/**
 * The Brontosaurus' own pose, layered over the shared quadruped rig's sauropod animation (BrontosaurusRenderer.Posed):
 * <ul>
 *   <li><b>The neck slam</b> ({@link #slam}, -1 .. 1: the neck swung to its left / right): most of the bend low in the
 *       neck - the blow is struck with the heavy base and the middle, not the head -, the neck rolled a little into the
 *       blow and dropped so the swing is low and level, the head kept turned back along it. In a fight, and in the
 *       males' neck sparring.</li>
 * </ul>
 * Pure ModelPart arithmetic (no Minecraft client classes), so the harness can test it against the real model. It moves
 * only the neck, the head and (a touch) the body's yaw: the legs, and so the planted feet, are left as they are.
 */
public final class BrontosaurusPoser {
    private final BrontosaurusModel<?> m;
    private final ModelPart[] neckChain;

    public BrontosaurusPoser(BrontosaurusModel<?> m) {
        this.m = m;
        this.neckChain = new ModelPart[]{m.neck1, m.neck2, m.neck3, m.neck4, m.neck5, m.neck6, m.neck7, m.neck8};
    }

    public void slam(float slam) {
        if (Math.abs(slam) < 0.001F) return;
        int n = this.neckChain.length;
        for (int i = 0; i < n; i++) {
            float w = (float) (n - i) / (n * (n + 1) / 2.0F);
            this.neckChain[i].yRot += slam * 1.25F * w;
            this.neckChain[i].zRot -= slam * 0.25F * w;
        }
        this.m.neck1.xRot += Math.abs(slam) * 0.12F;
        this.m.head.yRot -= slam * 0.3F;
    }
}
