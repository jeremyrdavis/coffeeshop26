package io.arrogantprogrammer.receipt;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.model.rest.RestBindingMode;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Camel RouteBuilder that defines the receipt service REST endpoint,
 * LangChain4j tool consumer routes for history and weather lookups,
 * and the agentic flow where the LLM decides which tools to invoke.
 */
public class ReceiptRouteBuilder extends RouteBuilder {

    static final String FALLBACK_MESSAGE_TEMPLATE = "Thank you for your order, %s!";

    @Override
    public void configure() throws Exception {

        // REST configuration using platform-http (Quarkus native HTTP server)
        restConfiguration()
                .component("platform-http")
                .bindingMode(RestBindingMode.json);

        // REST endpoint: POST /api/receipt
        rest("/api/receipt")
                .post()
                .type(ReceiptRequest.class)
                .outType(ReceiptResponse.class)
                .to("direct:processReceipt");

        // Tool consumer route: History lookup
        // The LLM agent can invoke this tool to get a historical event for today
        from("langchain4j-tools:historyTool?tags=receipt&description=Get a historical event that happened on this day")
                .routeId("historyTool")
                .log("History tool invoked by LLM agent")
                .setBody(constant(null))
                .removeHeaders("CamelHttp*")
                .to("http://localhost:8086/api/history/today")
                .convertBodyTo(String.class);

        // Tool consumer route: Weather lookup
        // The LLM agent can invoke this tool to get current weather conditions
        from("langchain4j-tools:weatherTool?tags=receipt&description=Get current weather conditions")
                .routeId("weatherTool")
                .log("Weather tool invoked by LLM agent")
                .setBody(constant(null))
                .removeHeaders("CamelHttp*")
                .to("http://localhost:8085/api/weather")
                .convertBodyTo(String.class);

        // Main processing route: receives ReceiptRequest, invokes LLM agent, returns ReceiptResponse
        from("direct:processReceipt")
                .routeId("processReceipt")
                .process(exchange -> {
                    ReceiptRequest request = exchange.getIn().getBody(ReceiptRequest.class);
                    // Store request in exchange properties for later use
                    exchange.setProperty("receiptRequest", request);
                    log.info("Processing receipt for customer: {}", request.customerName());
                })
                .doTry()
                    .process(exchange -> {
                        ReceiptRequest request = exchange.getProperty("receiptRequest", ReceiptRequest.class);

                        // Build item summary for the prompt
                        String itemsSummary = request.items().stream()
                                .map(item -> item.quantity() + "x " + item.name())
                                .collect(Collectors.joining(", "));

                        // Build chat messages for the LLM agent (langchain4j-tools expects List<ChatMessage>)
                        List<ChatMessage> messages = new ArrayList<>();
                        messages.add(new SystemMessage(
                                "You are a friendly coffeeshop assistant. Write a short, warm personalized receipt message (1-2 sentences). " +
                                "Use available tools to get weather and historical facts, then incorporate them naturally into the message."
                        ));
                        messages.add(new UserMessage(
                                "Customer: " + request.customerName() +
                                ". Ordered: " + itemsSummary +
                                ". Total: $" + request.total() +
                                ". Write a personalized message for their receipt."
                        ));

                        exchange.getIn().setBody(messages);
                    })
                    // Send to LLM agent with tool-use support (receipt tag matches tool consumer routes)
                    // Reference the chatModel bean from CDI registry
                    .to("langchain4j-tools:receipt?tags=receipt&chatModel=#chatModel")
                    .process(exchange -> {
                        String llmResponse = exchange.getIn().getBody(String.class);
                        ReceiptRequest request = exchange.getProperty("receiptRequest", ReceiptRequest.class);

                        String personalizedMessage;
                        if (llmResponse != null && !llmResponse.isBlank()) {
                            personalizedMessage = llmResponse.strip();
                        } else {
                            personalizedMessage = String.format(FALLBACK_MESSAGE_TEMPLATE, request.customerName());
                            log.warn("LLM returned empty response, using fallback message");
                        }

                        ReceiptResponse response = new ReceiptResponse(
                                personalizedMessage,
                                request.customerName(),
                                request.items(),
                                request.total()
                        );
                        exchange.getIn().setBody(response);
                    })
                .doCatch(Exception.class)
                    .process(exchange -> {
                        Exception cause = exchange.getProperty(org.apache.camel.Exchange.EXCEPTION_CAUGHT, Exception.class);
                        log.warn("LLM or tool service unavailable, using fallback message: {}",
                                cause != null ? cause.getMessage() : "unknown error");

                        ReceiptRequest request = exchange.getProperty("receiptRequest", ReceiptRequest.class);
                        String fallbackMessage = String.format(FALLBACK_MESSAGE_TEMPLATE, request.customerName());

                        ReceiptResponse response = new ReceiptResponse(
                                fallbackMessage,
                                request.customerName(),
                                request.items(),
                                request.total()
                        );
                        exchange.getIn().setBody(response);
                    })
                .end();
    }
}
