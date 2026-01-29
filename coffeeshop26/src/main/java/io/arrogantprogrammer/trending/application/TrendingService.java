package io.arrogantprogrammer.trending.application;

import io.arrogantprogrammer.order.domain.Order;
import io.arrogantprogrammer.order.domain.OrderLineItem;
import io.arrogantprogrammer.trending.infrastructure.TrendingAiService;
import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import io.quarkus.scheduler.Scheduled;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Application service for generating and caching trending order summaries.
 * Aggregates recent order data and uses an LLM (via TrendingAiService) to generate
 * a natural language summary. Falls back to plain-text formatting when the LLM is unavailable.
 * The summary is cached in memory and refreshed every 5 minutes via a scheduled task.
 */
@ApplicationScoped
public class TrendingService {

    private static final String DEFAULT_SUMMARY = "Check out our full menu below!";

    @Inject
    TrendingAiService trendingAiService;

    private volatile String currentSummary = DEFAULT_SUMMARY;

    /**
     * Returns the current cached trending summary.
     *
     * @return the trending summary text
     */
    public String getCurrentSummary() {
        return currentSummary;
    }

    /**
     * Performs the initial summary generation on application startup so the
     * endpoint is immediately available with a meaningful value.
     */
    void onStart(@Observes StartupEvent ev) {
        Log.info("Application starting - generating initial trending summary");
        refreshSummary();
    }

    /**
     * Scheduled task that refreshes the trending summary every 5 minutes.
     * Aggregates recent order data, calls the LLM for a natural language summary,
     * and falls back to plain-text formatting if the LLM is unavailable.
     */
    @Scheduled(every = "5m")
    public void refreshSummary() {
        Log.debug("Refreshing trending summary");
        try {
            Map<String, Integer> aggregation = aggregateRecentOrders();

            if (aggregation.isEmpty()) {
                currentSummary = DEFAULT_SUMMARY;
                Log.debug("No recent orders found, using default summary");
                return;
            }

            String orderData = formatAggregationForLlm(aggregation);

            try {
                String llmSummary = trendingAiService.generateSummary(orderData);
                if (llmSummary != null && !llmSummary.isBlank()) {
                    currentSummary = llmSummary.strip();
                    Log.debugf("LLM generated trending summary: %s", currentSummary);
                } else {
                    currentSummary = buildFallbackSummary(aggregation);
                    Log.warn("LLM returned empty response, using fallback summary");
                }
            } catch (Exception e) {
                currentSummary = buildFallbackSummary(aggregation);
                Log.warnf("LLM call failed, using fallback summary: %s", e.getMessage());
            }
        } catch (Exception e) {
            Log.errorf("Error during trending summary refresh: %s", e.getMessage());
        }
    }

    /**
     * Queries Order entities where createdAt is within the last hour and aggregates
     * line item data grouped by itemName, summing quantities. Returns a map sorted
     * by total count descending.
     *
     * @return a LinkedHashMap of item names to total quantities, sorted descending by count
     */
    public Map<String, Integer> aggregateRecentOrders() {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        List<Order> recentOrders = Order.find("createdAt >= ?1", oneHourAgo).list();

        Map<String, Integer> itemCounts = new java.util.HashMap<>();

        for (Order order : recentOrders) {
            for (OrderLineItem lineItem : order.lineItems) {
                itemCounts.merge(lineItem.itemName, lineItem.quantity, Integer::sum);
            }
        }

        // Sort by count descending and return as LinkedHashMap to preserve order
        return itemCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    /**
     * Formats the aggregation data as a string suitable for the LLM prompt.
     *
     * @param aggregation the item name to count map
     * @return formatted string for LLM input
     */
    public String formatAggregationForLlm(Map<String, Integer> aggregation) {
        return aggregation.entrySet().stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue() + " orders")
                .collect(Collectors.joining(", "));
    }

    /**
     * Builds a plain-text fallback summary from the raw aggregation data.
     * Used when the LLM is unavailable or returns an empty response.
     *
     * @param aggregation the item name to count map
     * @return formatted fallback string
     */
    public String buildFallbackSummary(Map<String, Integer> aggregation) {
        if (aggregation == null || aggregation.isEmpty()) {
            return DEFAULT_SUMMARY;
        }

        String items = aggregation.entrySet().stream()
                .map(entry -> entry.getKey() + " (" + entry.getValue() + " orders)")
                .collect(Collectors.joining(", "));

        return "Popular right now: " + items;
    }
}
