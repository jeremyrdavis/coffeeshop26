package io.arrogantprogrammer.order.infrastructure.dto;

import io.arrogantprogrammer.menu.domain.Size;
import io.arrogantprogrammer.order.application.CreateOrderLineItemCommand;
import io.arrogantprogrammer.order.domain.ItemType;
import io.arrogantprogrammer.order.domain.Order;
import io.arrogantprogrammer.order.domain.OrderLineItem;
import io.arrogantprogrammer.order.domain.OrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for OrderDtoMapper.
 * Tests conversion between domain entities and DTOs.
 */
class OrderDtoMapperTest {

    @Test
    void testToDtoConvertsOrderLineItemToOrderLineItemDTO() {
        // Given
        OrderLineItem lineItem = new OrderLineItem(
                ItemType.DRINK,
                1L,
                "Latte",
                2,
                Size.MEDIUM,
                new BigDecimal("4.50")
        );
        lineItem.id = 100L;

        // When
        OrderLineItemDTO dto = OrderDtoMapper.toDto(lineItem);

        // Then
        assertEquals(100L, dto.id());
        assertEquals("DRINK", dto.itemType());
        assertEquals(1L, dto.itemId());
        assertEquals("Latte", dto.itemName());
        assertEquals(2, dto.quantity());
        assertEquals("MEDIUM", dto.size());
        assertEquals(new BigDecimal("4.50"), dto.unitPrice());
    }

    @Test
    void testToDtoHandlesNullSizeForPastry() {
        // Given
        OrderLineItem lineItem = new OrderLineItem(
                ItemType.PASTRY,
                5L,
                "Croissant",
                1,
                null,
                new BigDecimal("3.25")
        );
        lineItem.id = 200L;

        // When
        OrderLineItemDTO dto = OrderDtoMapper.toDto(lineItem);

        // Then
        assertEquals(200L, dto.id());
        assertEquals("PASTRY", dto.itemType());
        assertEquals(5L, dto.itemId());
        assertEquals("Croissant", dto.itemName());
        assertEquals(1, dto.quantity());
        assertNull(dto.size());
        assertEquals(new BigDecimal("3.25"), dto.unitPrice());
    }

    @Test
    void testToDtoConvertsOrderToOrderDTO() {
        // Given
        Order order = new Order("Alice");
        OrderLineItem lineItem1 = new OrderLineItem(
                ItemType.DRINK,
                1L,
                "Latte",
                2,
                Size.MEDIUM,
                new BigDecimal("4.50")
        );
        lineItem1.id = 100L;
        OrderLineItem lineItem2 = new OrderLineItem(
                ItemType.PASTRY,
                5L,
                "Croissant",
                1,
                null,
                new BigDecimal("3.25")
        );
        lineItem2.id = 101L;
        order.addLineItem(lineItem1);
        order.addLineItem(lineItem2);
        order.total = order.calculateTotal();

        // When
        OrderDTO dto = OrderDtoMapper.toDto(order);

        // Then
        assertEquals(order.id, dto.id());
        assertEquals("Alice", dto.customerName());
        assertEquals("PENDING", dto.orderStatus());
        assertEquals(new BigDecimal("12.25"), dto.total());
        assertEquals(order.createdAt, dto.createdAt());
        assertEquals(2, dto.lineItems().size());
        assertEquals("Latte", dto.lineItems().get(0).itemName());
        assertEquals("Croissant", dto.lineItems().get(1).itemName());
    }

    @Test
    void testToOrderDtoListConvertsList() {
        // Given
        Order order1 = new Order("Alice");
        order1.total = BigDecimal.ZERO;
        Order order2 = new Order("Bob");
        order2.total = BigDecimal.ZERO;
        List<Order> orders = List.of(order1, order2);

        // When
        List<OrderDTO> dtos = OrderDtoMapper.toOrderDtoList(orders);

        // Then
        assertEquals(2, dtos.size());
        assertEquals("Alice", dtos.get(0).customerName());
        assertEquals("Bob", dtos.get(1).customerName());
    }

    @Test
    void testToCommandConvertsDrinkRequest() {
        // Given
        CreateOrderLineItemRequest request = new CreateOrderLineItemRequest(
                "DRINK",
                1L,
                2,
                "MEDIUM"
        );

        // When
        CreateOrderLineItemCommand command = OrderDtoMapper.toCommand(request);

        // Then
        assertEquals(ItemType.DRINK, command.itemType());
        assertEquals(1L, command.itemId());
        assertEquals(2, command.quantity());
        assertEquals(Size.MEDIUM, command.size());
    }

    @Test
    void testToCommandHandlesNullSizeForPastry() {
        // Given
        CreateOrderLineItemRequest request = new CreateOrderLineItemRequest(
                "PASTRY",
                5L,
                1,
                null
        );

        // When
        CreateOrderLineItemCommand command = OrderDtoMapper.toCommand(request);

        // Then
        assertEquals(ItemType.PASTRY, command.itemType());
        assertEquals(5L, command.itemId());
        assertEquals(1, command.quantity());
        assertNull(command.size());
    }
}
