package com.bubbletea.model;

import jakarta.persistence.*;

/**
 * One cup inside an order. The toppings are stored as one comma-separated text
 * (like "PEARL,PUDDING") or an empty string when the cup has no topping.
 */
@Entity
public class Cup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "drink_id", nullable = false)
    private String drinkId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Size size;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Ice ice;

    @Column(nullable = false)
    private String toppings;

    @Column(name = "price_fen", nullable = false)
    private int priceFen;

    /** No-arg constructor for JPA. */
    protected Cup() {
    }

    /**
     * Creates a cup for an order. The price is computed by the server (service
     * layer) and must never be trusted from the frontend.
     */
    public Cup(Long orderId, String drinkId, Size size, Ice ice, String toppings, int priceFen) {
        this.orderId = orderId;
        this.drinkId = drinkId;
        this.size = size;
        this.ice = ice;
        this.toppings = toppings;
        this.priceFen = priceFen;
    }

    public Long getId() {
        return id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getDrinkId() {
        return drinkId;
    }

    public Size getSize() {
        return size;
    }

    public Ice getIce() {
        return ice;
    }

    public String getToppings() {
        return toppings;
    }

    public int getPriceFen() {
        return priceFen;
    }
}
