package com.temog.notminelegacy.noaddedsugar.entity;

/**
 * Implemented (via mixin) by grafted-ageable hostile mobs whose <em>grown-up</em> form may stay neutral.
 * Used by Twilight Forest's wolves: a baby that grows up with no hostile adult nearby becomes "pacified"
 * (neutral — won't hunt on sight, only retaliates) instead of hostile. Read by the target-event handler.
 */
public interface PacifiableHostile {

    /** True once this mob grew up without an influencing hostile adult — stays neutral rather than hostile. */
    boolean nas$isPacified();
}
