package io.arrogantprogrammer.menu.domain;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Domain entity representing a drink on the menu.
 * Uses PanacheEntity for active record pattern with auto-generated Long ID.
 * Prices are stored per size using an embedded collection.
 */
@Entity
public class Drink extends PanacheEntity {

    public String name;

    public String description;

    /**
     * Map of size to price for this drink.
     * Each drink must have at least one size/price pair defined.
     */
    @ElementCollection
    @CollectionTable(name = "drink_prices", joinColumns = @JoinColumn(name = "drink_id"))
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "size")
    @Column(name = "price", precision = 10, scale = 2)
    public Map<Size, BigDecimal> prices = new HashMap<>();

    /**
     * Default constructor required by JPA.
     */
    public Drink() {
    }

    /**
     * Constructor with all fields.
     *
     * @param name        the drink name
     * @param description the drink description
     * @param prices      map of size to price
     */
    public Drink(String name, String description, Map<Size, BigDecimal> prices) {
        this.name = name;
        this.description = description;
        this.prices = prices != null ? new HashMap<>(prices) : new HashMap<>();
    }
}
