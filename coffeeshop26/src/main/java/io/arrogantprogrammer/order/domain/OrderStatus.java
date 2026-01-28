package io.arrogantprogrammer.order.domain;

/**
 * Enum representing the status of an order.
 * Defines the order lifecycle from creation to completion or cancellation.
 *
 * Valid state transitions:
 * - PENDING -> CONFIRMED
 * - CONFIRMED -> READY
 * - READY -> COMPLETED
 * - Any state (except COMPLETED) -> CANCELLED
 */
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    READY,
    COMPLETED,
    CANCELLED
}
