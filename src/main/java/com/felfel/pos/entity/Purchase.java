package com.felfel.pos.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Purchase represents a completed sale record persisted by the POS.
 *
 * <p>Fields:
 * - id: primary key
 * - total: monetary total of the purchase
 * - PurchaseDate: timestamp when the purchase was recorded
 *
 * This entity is appended to each time a checkout completes and is used to show historical invoices.
 */
@Entity
public class Purchase {
    /**
     * Auto-generated primary key.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    /**
     * Total amount of the purchase (currency units).
     */
    private double total;

    /**
     * Timestamp when the purchase was created. Stored as LocalDateTime.
     */
    private LocalDateTime PurchaseDate;

    /**
     * Gets id.
     *
     * @return the id
     */
    public int getId() {
        return id;
    }

    /**
     * Sets id.
     *
     * @param id the id
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets total.
     *
     * @return the total
     */
    public double getTotal() {
        return total;
    }

    /**
     * Sets total.
     *
     * @param total the total
     */
    public void setTotal(double total) {
        this.total = total;
    }

    /**
     * Gets purchase date.
     *
     * @return the purchase date
     */
    public LocalDateTime getPurchaseDate() {
        return PurchaseDate;
    }

    /**
     * Sets purchase date.
     *
     * @param purchaseDate the purchase date
     */
    public void setPurchaseDate(LocalDateTime purchaseDate) {
        PurchaseDate = purchaseDate;
    }

    @Override
    public String toString() {
        return String.format("Purchase{id=%d, total=%.2f, date=%s}", id, total, PurchaseDate);
    }



}
