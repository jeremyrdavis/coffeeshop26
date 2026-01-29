package io.arrogantprogrammer.order.infrastructure.dto;

import io.arrogantprogrammer.menu.domain.Size;
import io.arrogantprogrammer.order.application.CreateOrderLineItemCommand;
import io.arrogantprogrammer.order.domain.ItemType;
import io.arrogantprogrammer.order.domain.Order;
import io.arrogantprogrammer.order.domain.OrderLineItem;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for mapping between Order domain entities and DTOs.
 * Handles enum to String conversion for JSON compatibility.
 */
public final class OrderDtoMapper {

    private OrderDtoMapper() {
        // Utility class - prevent instantiation
    }

    // ========== Entity to DTO Mappings ==========

    /**
     * Converts an OrderLineItem entity to OrderLineItemDTO.
     *
     * @param lineItem the order line item entity
     * @return the corresponding OrderLineItemDTO
     */
    public static OrderLineItemDTO toDto(OrderLineItem lineItem) {
        return new OrderLineItemDTO(
                lineItem.id,
                lineItem.itemType.name(),
                lineItem.itemId,
                lineItem.itemName,
                lineItem.quantity,
                lineItem.size != null ? lineItem.size.name() : null,
                lineItem.unitPrice
        );
    }

    /**
     * Converts an Order entity to OrderDTO.
     *
     * @param order the order entity
     * @return the corresponding OrderDTO
     */
    public static OrderDTO toDto(Order order) {
        List<OrderLineItemDTO> lineItemDTOs = order.lineItems.stream()
                .map(OrderDtoMapper::toDto)
                .collect(Collectors.toList());

        return new OrderDTO(
                order.id,
                order.customerName,
                order.orderStatus.name(),
                order.total,
                order.createdAt,
                lineItemDTOs
        );
    }

    /**
     * Converts an Order entity to OrderWithReceiptDTO, including a personalized message.
     *
     * @param order              the order entity
     * @param personalizedMessage the LLM-generated personalized receipt message
     * @return the corresponding OrderWithReceiptDTO
     */
    public static OrderWithReceiptDTO toOrderWithReceiptDto(Order order, String personalizedMessage) {
        List<OrderLineItemDTO> lineItemDTOs = order.lineItems.stream()
                .map(OrderDtoMapper::toDto)
                .collect(Collectors.toList());

        return new OrderWithReceiptDTO(
                order.id,
                order.customerName,
                order.orderStatus.name(),
                order.total,
                order.createdAt,
                lineItemDTOs,
                personalizedMessage
        );
    }

    /**
     * Converts a list of Order entities to a list of OrderDTOs.
     *
     * @param orders the list of order entities
     * @return the list of OrderDTOs
     */
    public static List<OrderDTO> toOrderDtoList(List<Order> orders) {
        return orders.stream()
                .map(OrderDtoMapper::toDto)
                .collect(Collectors.toList());
    }

    // ========== Request to Command Mappings ==========

    /**
     * Converts a CreateOrderLineItemRequest DTO to CreateOrderLineItemCommand.
     * Converts String values to enum types.
     *
     * @param request the request DTO
     * @return the corresponding CreateOrderLineItemCommand
     */
    public static CreateOrderLineItemCommand toCommand(CreateOrderLineItemRequest request) {
        ItemType itemType = ItemType.valueOf(request.itemType());
        Size size = request.size() != null ? Size.valueOf(request.size()) : null;

        return new CreateOrderLineItemCommand(
                itemType,
                request.itemId(),
                request.quantity(),
                size
        );
    }
}
