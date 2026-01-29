package io.arrogantprogrammer.history;

import io.quarkus.logging.Log;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Path("/api/history/today")
public class HistoricalEventEndpoint {

    private final List<HistoricalEventDTO> historicalEvents = new ArrayList<>();
    private final Random random = new Random();

    public HistoricalEventEndpoint() {
        historicalEvents.add(new HistoricalEventDTO(474, 1, 29, "Zeno is crowned co-emperor of the Byzantine Empire with his son Leo II (age 6 or 7)"));
        historicalEvents.add(new HistoricalEventDTO(661, 1, 29, "Rashidun Caliphate, then the largest empire in history, ends with the death of its leader, Ali. Succeeded by the Umayyad Caliphate."));
        historicalEvents.add(new HistoricalEventDTO(1595, 1, 29, "William Shakespeare's play \"Romeo and Juliet\" is thought to have been first performed; officially published early 1597"));
        historicalEvents.add(new HistoricalEventDTO(1850, 1, 29, "Senator Henry Clay drafts the Compromise of 1850 to defuse tensions between slave states and free states over territories won during the Mexican–American War"));
        historicalEvents.add(new HistoricalEventDTO(1886, 1, 29, "Karl Benz patents the \"Benz Patent-Motorwagen\" in Karlsruhe, Germany, the world's first automobile with an internal combustion engine"));
        historicalEvents.add(new HistoricalEventDTO(1892, 1, 29, "The Coca-Cola Company is incorporated in Atlanta, Georgia"));
        historicalEvents.add(new HistoricalEventDTO(1896, 1, 29, "American Emile Grubbe is the first doctor to use radiation treatment for breast cancer"));
        historicalEvents.add(new HistoricalEventDTO(1523, 1, 29, "Sermon of Constance: Zwingli defends 67 theses"));
        historicalEvents.add(new HistoricalEventDTO(904, 1, 29, "Sergius III comes out of retirement to take over the papacy from the deposed antipope Christopher"));
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public HistoricalEventDTO getHistoricalEvent() {
        Log.debugf("GET /api/history/today - Returning historical event");
        HistoricalEventDTO selected = historicalEvents.get(random.nextInt(historicalEvents.size()));
        Log.debugf("GET /api/history/today - Selected event: %s", selected);
        return selected;
    }
}
