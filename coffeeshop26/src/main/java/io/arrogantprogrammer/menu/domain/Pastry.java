package io.arrogantprogrammer.menu.domain;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

/**
 * Domain entity representing a pastry on the menu.
 * Uses PanacheEntity for active record pattern with auto-generated Long ID.
 */
@Entity
public class Pastry extends PanacheEntity {

    public String name;

    public String description;

    /**
     * Price stored with 2 decimal precision.
     */
    @Column(precision = 10, scale = 2)
    public BigDecimal price;

    /**
     * Indicates if the pastry is vegan.
     */
    public boolean isVegan;

    /**
     * Indicates if the pastry is gluten-free.
     */
    public boolean isGlutenFree;

    /**
     * Default constructor required by JPA.
     */
    public Pastry() {
    }

    /**
     * Constructor with all fields.
     *
     * @param name         the pastry name
     * @param description  the pastry description
     * @param price        the price with 2 decimal precision
     * @param isVegan      true if the pastry is vegan
     * @param isGlutenFree true if the pastry is gluten-free
     */
    public Pastry(String name, String description, BigDecimal price, boolean isVegan, boolean isGlutenFree) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.isVegan = isVegan;
        this.isGlutenFree = isGlutenFree;
    }
}
