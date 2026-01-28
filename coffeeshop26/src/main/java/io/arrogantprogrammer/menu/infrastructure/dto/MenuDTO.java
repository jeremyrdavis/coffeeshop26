package io.arrogantprogrammer.menu.infrastructure.dto;

import java.util.List;

/**
 * Data Transfer Object representing the complete menu.
 * Aggregates all drinks and pastries available on the menu.
 *
 * @param drinks   list of all available drinks
 * @param pastries list of all available pastries
 */
public record MenuDTO(
        List<DrinkDTO> drinks,
        List<PastryDTO> pastries
) {
}
