package com.bubbletea.model;

/**
 * Discount applied to an order. NONE means no discount (the required part of the
 * project). STUDENT, DUO and BIG_ORDER are bonus rules.
 * Stored as text in the database; the default value is 'NONE'.
 */
public enum Promotion {
    NONE,
    STUDENT,
    DUO,
    BIG_ORDER
}
