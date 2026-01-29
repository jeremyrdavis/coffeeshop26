package io.arrogantprogrammer.weather;

import io.quarkus.logging.Log;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Path("/api/weather")
public class WeatherConditionsEndpoint {

    private final List<WeatherConditionsDTO> weatherScenarios = new ArrayList<>();
    private final Random random = new Random();

    public WeatherConditionsEndpoint() {
        weatherScenarios.add(new WeatherConditionsDTO(78, "sunny", "Warm and sunny with clear skies"));
        weatherScenarios.add(new WeatherConditionsDTO(55, "rainy", "Cool and rainy with overcast skies"));
        weatherScenarios.add(new WeatherConditionsDTO(28, "snowy", "Cold and snowy with heavy flurries"));
        weatherScenarios.add(new WeatherConditionsDTO(65, "cloudy", "Mild and cloudy with a light breeze"));
        weatherScenarios.add(new WeatherConditionsDTO(42, "windy", "Brisk and windy with gusty conditions"));
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public WeatherConditionsDTO getWeatherConditions() {
        Log.debugf("GET /api/weather - Returning weather conditions");
        WeatherConditionsDTO selected = weatherScenarios.get(random.nextInt(weatherScenarios.size()));
        Log.debugf("GET /api/weather - Selected weather: %s", selected);
        return selected;
    }
}
