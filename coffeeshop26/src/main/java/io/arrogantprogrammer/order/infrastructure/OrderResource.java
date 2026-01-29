package io.arrogantprogrammer.order.infrastructure;

import io.arrogantprogrammer.order.application.CreateOrderLineItemCommand;
import io.arrogantprogrammer.order.application.OrderService;
import io.arrogantprogrammer.order.domain.Order;
import io.arrogantprogrammer.order.infrastructure.dto.CreateOrderRequest;
import io.arrogantprogrammer.order.infrastructure.dto.OrderDTO;
import io.arrogantprogrammer.order.infrastructure.dto.OrderDtoMapper;
import io.arrogantprogrammer.order.infrastructure.dto.OrderWithReceiptDTO;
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
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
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
    private static final String RECEIPT_SERVICE_URL = "http://localhost:8087/api/receipt";
    private static final String FALLBACK_MESSAGE = "Thank you for your order!";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    @Inject
    OrderService orderService;

    /**
     * Creates a new order and enriches the response with a personalized receipt message.
     *
     * @param request the create order request containing customer name and line items
     * @return Response with 201 status, Location header, and OrderWithReceiptDTO body
     */
    @POST
    public Response createOrder(CreateOrderRequest request) {
        LOG.debugf("POST /api/orders - Creating order for customer: %s", request.customerName());

        List<CreateOrderLineItemCommand> commands = request.lineItems().stream()
                .map(OrderDtoMapper::toCommand)
                .collect(Collectors.toList());

        Order order = orderService.createOrder(request.customerName(), commands);

        LOG.debugf("Created order with ID: %s", order.id);

        // Call receipt service for personalized message
        String personalizedMessage = fetchPersonalizedMessage(order);

        OrderWithReceiptDTO dto = OrderDtoMapper.toOrderWithReceiptDto(order, personalizedMessage);

        URI location = URI.create("/api/orders/" + order.id);
        return Response.status(Response.Status.CREATED)
                .location(location)
                .entity(dto)
                .build();
    }

    /**
     * Calls the receipt service to get a personalized message for the order.
     * Falls back to a generic message if the receipt service is unavailable.
     */
    private String fetchPersonalizedMessage(Order order) {
        try {
            // Build receipt request JSON
            String itemsJson = order.lineItems.stream()
                    .map(item -> String.format(
                            "{\"name\":\"%s\",\"quantity\":%d,\"size\":%s,\"unitPrice\":%s}",
                            escapeJson(item.itemName),
                            item.quantity,
                            item.size != null ? "\"" + item.size.name() + "\"" : "null",
                            item.unitPrice.toPlainString()
                    ))
                    .collect(Collectors.joining(","));

            String requestBody = String.format(
                    "{\"customerName\":\"%s\",\"items\":[%s],\"total\":%s}",
                    escapeJson(order.customerName),
                    itemsJson,
                    order.total.toPlainString()
            );

            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(RECEIPT_SERVICE_URL))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(10))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                String body = response.body();
                // Extract personalizedMessage from JSON response
                int msgStart = body.indexOf("\"personalizedMessage\"");
                if (msgStart >= 0) {
                    int valueStart = body.indexOf(":", msgStart) + 1;
                    // Skip whitespace
                    while (valueStart < body.length() && body.charAt(valueStart) == ' ') {
                        valueStart++;
                    }
                    if (valueStart < body.length() && body.charAt(valueStart) == '"') {
                        valueStart++;
                        StringBuilder sb = new StringBuilder();
                        for (int i = valueStart; i < body.length(); i++) {
                            char c = body.charAt(i);
                            if (c == '\\' && i + 1 < body.length()) {
                                sb.append(body.charAt(i + 1));
                                i++;
                            } else if (c == '"') {
                                break;
                            } else {
                                sb.append(c);
                            }
                        }
                        String message = sb.toString();
                        if (!message.isBlank()) {
                            return message;
                        }
                    }
                }
            }

            LOG.warnf("Receipt service returned unexpected response (status=%d), using fallback message", response.statusCode());
        } catch (Exception e) {
            LOG.warnf("Receipt service unavailable, using fallback message: %s", e.getMessage());
        }
        return FALLBACK_MESSAGE;
    }

    /**
     * Escapes special characters in a string for JSON embedding.
     */
    private static String escapeJson(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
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
