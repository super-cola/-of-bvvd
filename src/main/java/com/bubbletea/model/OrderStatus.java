package com.bubbletea.model;

/**
 * Lifecycle of an order: it starts NEW, then becomes PAID or CANCELLED.
 * Stored as text in the database (varchar), never as a number.
 */
public enum OrderStatus {
    NEW,
    PAID,
    CANCELLED
}
