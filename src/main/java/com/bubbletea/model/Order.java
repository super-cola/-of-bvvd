package com.bubbletea.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * A customer order (table "customer_order", because ORDER is a SQL keyword).
 * Money is always an integer number of fen, like everywhere in the project.
 */
@Entity
@Table(name = "customer_order")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(name = "subtotal_fen", nullable = false)
    private int subtotalFen;

    @Column(name = "discount_fen", nullable = false)
    private int discountFen;

    @Column(name = "total_fen", nullable = false)
    private int totalFen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Promotion promotion;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** No-arg constructor for JPA. */
    protected Order() {
    }

    /**
     * Creates a new order for a customer. The columns created_at, promotion and the
     * money columns have defaults in the database, but JPA sends every field, so a
     * null value would break the NOT NULL rules. We give every field a value here.
     */
    public Order(Long customerId) {
        this.customerId = customerId;
        this.status = OrderStatus.NEW;
        this.subtotalFen = 0;
        this.discountFen = 0;
        this.totalFen = 0;
        this.promotion = Promotion.NONE;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public int getSubtotalFen() {
        return subtotalFen;
    }

    public void setSubtotalFen(int subtotalFen) {
        this.subtotalFen = subtotalFen;
    }

    public int getDiscountFen() {
        return discountFen;
    }

    public void setDiscountFen(int discountFen) {
        this.discountFen = discountFen;
    }

    public int getTotalFen() {
        return totalFen;
    }

    public void setTotalFen(int totalFen) {
        this.totalFen = totalFen;
    }

    public Promotion getPromotion() {
        return promotion;
    }

    public void setPromotion(Promotion promotion) {
        this.promotion = promotion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
