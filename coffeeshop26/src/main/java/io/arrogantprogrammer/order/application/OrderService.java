package io.arrogantprogrammer.order.application;

import io.arrogantprogrammer.menu.application.MenuService;
import io.arrogantprogrammer.menu.domain.Drink;
import io.arrogantprogrammer.menu.domain.Pastry;
import io.arrogantprogrammer.order.domain.ItemType;
import io.arrogantprogrammer.order.domain.Order;
import io.arrogantprogrammer.order.domain.OrderLineItem;
import io.arrogantprogrammer.order.domain.OrderStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Application service for order operations.
 * Provides business logic orchestration for creating and managing orders.
 * Uses Panache active record pattern for data access.
 */
@ApplicationScoped
public class OrderService {

    @Inject
    MenuService menuService;

    // ========== Query Methods ==========

    /**
     * Retrieves an order by its UUID.
     *
     * @param orderId the order UUID
     * @return Optional containing the order if found, empty Optional otherwise
     */
    public Optional<Order> getOrderById(UUID orderId) {
        return Optional.ofNullable(Order.findById(orderId));
    }

    /**
     * Retrieves all orders.
     *
     * @return list of all orders
     */
    public List<Order> getAllOrders() {
        return Order.listAll();
    }

    // ========== Mutation Methods ==========

    /**
     * Creates a new order with the specified customer name and line items.
     * Validates all inputs, looks up menu items, captures current prices, and calculates total.
     *
     * @param customerName the name of the customer
     * @param lineItemCommands the line item details
     * @return the created and persisted order
     * @throws IllegalArgumentException if customer name is null/empty, no line items provided,
     *                                  quantity is not positive, or size requirements are violated
     * @throws IllegalStateException if a menu item is not found
     */
    @Transactional
    public Order createOrder(String customerName, List<CreateOrderLineItemCommand> lineItemCommands) {
        // Validate customer name
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name must not be null or empty");
        }

        // Validate at least one line item
        if (lineItemCommands == null || lineItemCommands.isEmpty()) {
            throw new IllegalArgumentException("Order must have at least one line item");
        }

        // Create the order
        Order order = new Order(customerName.trim());

        // Process each line item command
        for (CreateOrderLineItemCommand command : lineItemCommands) {
            validateAndAddLineItem(order, command);
        }

        // Calculate and set total
        order.total = order.calculateTotal();

        // Persist the order (line items are cascaded)
        order.persist();

        return order;
    }

    /**
     * Updates the status of an order.
     *
     * @param orderId the UUID of the order to update
     * @param newStatus the new status to set
     * @return the updated order
     * @throws IllegalStateException if the order is not found or the transition is invalid
     */
    @Transactional
    public Order updateOrderStatus(UUID orderId, OrderStatus newStatus) {
        Order order = Order.findById(orderId);
        if (order == null) {
            throw new IllegalStateException("Order not found with ID: " + orderId);
        }

        order.updateStatus(newStatus);
        return order;
    }

    /**
     * Validates a line item command and adds the line item to the order.
     * Looks up the menu item, captures the current price, and creates the line item.
     *
     * @param order the order to add the line item to
     * @param command the line item command containing item details
     */
    private void validateAndAddLineItem(Order order, CreateOrderLineItemCommand command) {
        // Validate quantity
        if (command.quantity() <= 0) {
            throw new IllegalArgumentException("Line item quantity must be positive");
        }

        // Validate size requirements based on item type
        if (command.itemType() == ItemType.DRINK && command.size() == null) {
            throw new IllegalArgumentException("Size is required for DRINK items");
        }
        if (command.itemType() == ItemType.PASTRY && command.size() != null) {
            throw new IllegalArgumentException("Size must be null for PASTRY items");
        }

        // Look up menu item and capture price
        String itemName;
        BigDecimal unitPrice;

        if (command.itemType() == ItemType.DRINK) {
            Drink drink = menuService.getDrinkById(command.itemId())
                    .orElseThrow(() -> new IllegalStateException("Drink not found with ID: " + command.itemId()));

            itemName = drink.name;
            unitPrice = drink.prices.get(command.size());

            if (unitPrice == null) {
                throw new IllegalStateException("Price not available for drink " + drink.name + " in size " + command.size());
            }
        } else {
            Pastry pastry = menuService.getPastryById(command.itemId())
                    .orElseThrow(() -> new IllegalStateException("Pastry not found with ID: " + command.itemId()));

            itemName = pastry.name;
            unitPrice = pastry.price;
        }

        // Create and add line item
        OrderLineItem lineItem = new OrderLineItem(
                command.itemType(),
                command.itemId(),
                itemName,
                command.quantity(),
                command.size(),
                unitPrice
        );

        order.addLineItem(lineItem);
    }
}
