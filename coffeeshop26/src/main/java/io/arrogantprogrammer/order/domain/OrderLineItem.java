package io.arrogantprogrammer.order.domain;

import io.arrogantprogrammer.menu.domain.Size;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Domain entity representing a line item within an order.
 * Uses PanacheEntity for active record pattern with auto-generated Long ID.
 * Stores denormalized item information for receipt display and price capture at order time.
 */
@Entity
@Table(name = "order_line_items")
public class OrderLineItem extends PanacheEntity {

    /**
     * Type of the item (DRINK or PASTRY).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public ItemType itemType;

    /**
     * Reference to the original Drink or Pastry entity ID.
     */
    @Column(nullable = false)
    public Long itemId;

    /**
     * Denormalized item name for receipt display.
     */
    @Column(nullable = false)
    public String itemName;

    /**
     * Quantity of this item in the order.
     * Must be a positive integer.
     */
    @Column(nullable = false)
    public int quantity;

    /**
     * Size of the drink (only applicable for DRINK items).
     * Must be null for PASTRY items.
     */
    @Enumerated(EnumType.STRING)
    public Size size;

    /**
     * Price per unit captured at order time.
     * Uses precision 10, scale 2 for monetary values.
     */
    @Column(precision = 10, scale = 2, nullable = false)
    public BigDecimal unitPrice;

    /**
     * Back-reference to the parent Order entity.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    public Order order;

    /**
     * Default constructor required by JPA.
     */
    public OrderLineItem() {
    }

    /**
     * Constructor for creating a drink line item.
     *
     * @param itemType  the type of item (DRINK or PASTRY)
     * @param itemId    reference to the Drink or Pastry entity ID
     * @param itemName  denormalized name for receipts
     * @param quantity  quantity ordered (must be positive)
     * @param size      size for drinks (required for DRINK, null for PASTRY)
     * @param unitPrice price per unit at order time
     */
    public OrderLineItem(ItemType itemType, Long itemId, String itemName, int quantity, Size size, BigDecimal unitPrice) {
        this.itemType = itemType;
        this.itemId = itemId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.size = size;
        this.unitPrice = unitPrice;
    }

    /**
     * Calculates the subtotal for this line item.
     *
     * @return unitPrice multiplied by quantity
     */
    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
