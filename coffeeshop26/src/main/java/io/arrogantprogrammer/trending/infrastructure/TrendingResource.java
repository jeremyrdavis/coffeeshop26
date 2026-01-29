package io.arrogantprogrammer.trending.infrastructure;

import io.arrogantprogrammer.trending.application.TrendingService;
import io.quarkus.logging.Log;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.jboss.logging.Logger;

/**
 * JAX-RS resource for the trending API endpoint.
 * Serves the current cached trending summary as plain text.
 */
@Path("/api/trending")
public class TrendingResource {

    @Inject
    TrendingService trendingService;

    /**
     * Returns the current trending summary as plain text.
     *
     * @return the cached trending summary string
     */
    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String getTrendingSummary() {
        Log.debugf("GET /api/trending - Returning trending summary");
        String summary = trendingService.getCurrentSummary();
        Log.debugf("GET /api/trending - Returning trending summary - %s", summary);
        return summary;
    }
}
