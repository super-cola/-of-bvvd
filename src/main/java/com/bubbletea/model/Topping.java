package com.bubbletea.model;

import jakarta.persistence.*;

@Entity
public class Topping {
    @Id
    private String code;
    @Column(name = "price_fen")
    private int priceFen;

    protected Topping() {}

    public String getCode() {
        return code;
    }

    public int getPriceFen() {
        return priceFen;
    }
}
