package io.arrogantprogrammer.order.infrastructure;

import io.arrogantprogrammer.order.application.CreateOrderLineItemCommand;
import io.arrogantprogrammer.order.application.OrderService;
import io.arrogantprogrammer.order.domain.Order;
import io.arrogantprogrammer.order.infrastructure.dto.CreateOrderRequest;
import io.arrogantprogrammer.order.infrastructure.dto.OrderDTO;
import io.arrogantprogrammer.order.infrastructure.dto.OrderDtoMapper;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * JAX-RS resource for order API endpoints.
 * Provides endpoints for creating and retrieving orders.
 */
@Path("/api/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderResource {

    private static final Logger LOG = Logger.getLogger(OrderResource.class);

    @Inject
    OrderService orderService;

    /**
     * Creates a new order.
     *
     * @param request the create order request containing customer name and line items
     * @return Response with 201 status, Location header, and OrderDTO body
     */
    @POST
    public Response createOrder(CreateOrderRequest request) {
        LOG.debugf("POST /api/orders - Creating order for customer: %s", request.customerName());

        List<CreateOrderLineItemCommand> commands = request.lineItems().stream()
                .map(OrderDtoMapper::toCommand)
                .collect(Collectors.toList());

        Order order = orderService.createOrder(request.customerName(), commands);
        OrderDTO dto = OrderDtoMapper.toDto(order);

        LOG.debugf("Created order with ID: %s", order.id);

        URI location = URI.create("/api/orders/" + order.id);
        return Response.status(Response.Status.CREATED)
                .location(location)
                .entity(dto)
                .build();
    }

    /**
     * Retrieves an order by its UUID.
     *
     * @param id the order UUID
     * @return Response with 200 status and OrderDTO body, or 404 if not found
     */
    @GET
    @Path("/{id}")
    public Response getOrderById(@PathParam("id") UUID id) {
        LOG.debugf("GET /api/orders/%s - Retrieving order by ID", id);

        return orderService.getOrderById(id)
                .map(order -> {
                    OrderDTO dto = OrderDtoMapper.toDto(order);
                    LOG.debugf("Found order with ID: %s", id);
                    return Response.ok(dto).build();
                })
                .orElseThrow(() -> {
                    LOG.debugf("Order not found with ID: %s", id);
                    return new NotFoundException("Order not found with ID: " + id);
                });
    }

    /**
     * Retrieves all orders.
     *
     * @return Response with 200 status and list of OrderDTOs
     */
    @GET
    public Response getAllOrders() {
        LOG.debug("GET /api/orders - Retrieving all orders");

        List<Order> orders = orderService.getAllOrders();
        List<OrderDTO> dtos = OrderDtoMapper.toOrderDtoList(orders);

        LOG.debugf("Found %d orders", dtos.size());

        return Response.ok(dtos).build();
    }
}
