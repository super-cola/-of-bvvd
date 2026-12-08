package com.bubbletea.model;

/**
 * Ice level of a cup. Which values are allowed depends on the drink kind:
 * DRINK: HOT/NONE/LESS/NORMAL, FRUIT_TEA: NONE/LESS/NORMAL, SMOOTHIE: NORMAL only.
 * The service layer checks this rule, not the enum.
 */
public enum Ice {
    HOT,
    NONE,
    LESS,
    NORMAL
}
