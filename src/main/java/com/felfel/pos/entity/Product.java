package com.felfel.pos.entity;

import jakarta.persistence.*;


/**
 * Product represents an item that can be sold in the POS.
 *
 * <p>Persistence mapping:
 * - id is the auto-generated PK.
 * - name is the display name shown to users.
 * - price is the unit price (double) used to calculate totals.
 * - quantity is the current stock level for this product.
 * - category is the owning category (many-to-one).
 *
 * <p>This entity is used throughout the application for listing, reserving and updating stock.
 */
@SuppressWarnings("ALL")
@Entity
public class Product {
    /**
     * Primary key (database generated).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    /**
     * Product display name.
     */
    private String name;

    /**
     * Unit price of this product in the store's currency.
     */
    private double price;

    /**
     * Available quantity (stock) for this product. Non-negative integer.
     */
    private int quantity;

    /**
     * Category this product belongs to. Nullable if not assigned.
     */
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    /**
     * Gets id.
     *
     * @return the id
     */
    // Getters and Setters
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
     * Gets name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets name.
     *
     * @param name the name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets price.
     *
     * @return the price
     */
    public double getPrice() {
        return price;
    }

    /**
     * Sets price.
     *
     * @param price the price
     */
    public void setPrice(double price) {
        this.price = price;
    }

    /**
     * Gets quantity.
     *
     * @return the quantity
     */
    public int getQuantity() { return quantity; }

    /**
     * Sets quantity.
     *
     * @param quantity the quantity
     */
    public void setQuantity(int quantity) { this.quantity = quantity; }

    /**
     * Gets category.
     *
     * @return the category
     */
    public Category getCategory() { return category; }

    /**
     * Sets category.
     *
     * @param category the category
     */
    public void setCategory(Category category) {
        this.category = category;
    }

    @Override
    public String toString() {
        return String.format("Product{id=%d, name='%s', price=%.2f, quantity=%d, category='%s'}",
                id, name, price, quantity, category != null ? category.getName() : "None");
    }

}
