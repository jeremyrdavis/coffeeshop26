package io.arrogantprogrammer.order.domain;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Domain entity representing an order (aggregate root).
 * Uses PanacheEntityBase for active record pattern with custom UUID primary key.
 * Contains a collection of OrderLineItem child entities with cascade and orphan removal.
 */
@Entity
@Table(name = "orders")
public class Order extends PanacheEntityBase {

    /**
     * Unique identifier for the order using UUID.
     */
    @Id
    public UUID id;

    /**
     * Name of the customer placing the order.
     */
    @Column(nullable = false)
    public String customerName;

    /**
     * Current status of the order.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public OrderStatus orderStatus;

    /**
     * Total price of the order (computed and persisted at creation).
     * Uses precision 10, scale 2 for monetary values.
     */
    @Column(precision = 10, scale = 2)
    public BigDecimal total;

    /**
     * Timestamp when the order was created.
     */
    @Column(nullable = false)
    public LocalDateTime createdAt;

    /**
     * Collection of line items in this order.
     * Cascade ALL ensures line items are persisted/removed with the order.
     * Orphan removal ensures removed line items are deleted.
     */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<OrderLineItem> lineItems = new ArrayList<>();

    /**
     * Default constructor required by JPA.
     */
    public Order() {
    }

    /**
     * Constructor for creating a new order.
     * Generates a new UUID and sets initial status to PENDING with current timestamp.
     *
     * @param customerName the name of the customer
     */
    public Order(String customerName) {
        this.id = UUID.randomUUID();
        this.customerName = customerName;
        this.orderStatus = OrderStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.lineItems = new ArrayList<>();
    }

    /**
     * Adds a line item to this order and sets the back-reference.
     *
     * @param lineItem the line item to add
     */
    public void addLineItem(OrderLineItem lineItem) {
        lineItems.add(lineItem);
        lineItem.order = this;
    }

    /**
     * Calculates the total price of the order by summing all line item subtotals.
     *
     * @return the calculated total as BigDecimal
     */
    public BigDecimal calculateTotal() {
        return lineItems.stream()
                .map(OrderLineItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Checks if a status transition from the current status to the target status is valid.
     *
     * Valid transitions:
     * - PENDING -> CONFIRMED
     * - CONFIRMED -> READY
     * - READY -> COMPLETED
     * - Any state (except COMPLETED) -> CANCELLED
     *
     * @param targetStatus the status to transition to
     * @return true if the transition is valid, false otherwise
     */
    public boolean isValidTransition(OrderStatus targetStatus) {
        if (targetStatus == null) {
            return false;
        }

        // Allow cancellation from any state except COMPLETED
        if (targetStatus == OrderStatus.CANCELLED) {
            return orderStatus != OrderStatus.COMPLETED;
        }

        // Normal state progression
        return switch (orderStatus) {
            case PENDING -> targetStatus == OrderStatus.CONFIRMED;
            case CONFIRMED -> targetStatus == OrderStatus.READY;
            case READY -> targetStatus == OrderStatus.COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
    }

    /**
     * Updates the order status if the transition is valid.
     *
     * @param newStatus the new status to set
     * @throws IllegalStateException if the transition is not valid
     */
    public void updateStatus(OrderStatus newStatus) {
        if (!isValidTransition(newStatus)) {
            throw new IllegalStateException(
                    String.format("Invalid status transition from %s to %s", orderStatus, newStatus)
            );
        }
        this.orderStatus = newStatus;
    }
}
