package com.prehistoricreborn.entity.mount;

import com.prehistoricreborn.entity.flight.SnatchingFlier;

/** A big pterosaur that can be tamed and ridden through a {@link FlierTaming} (the Quetzalcoatlus, the Tropeognathus, the Moganopterus). */
public interface TamedFlier extends FlyingMount, SnatchingFlier {
    FlierTaming taming();
}
