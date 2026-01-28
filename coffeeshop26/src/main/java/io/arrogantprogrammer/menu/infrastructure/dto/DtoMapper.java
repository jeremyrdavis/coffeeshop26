package io.arrogantprogrammer.menu.infrastructure.dto;

import io.arrogantprogrammer.menu.domain.Drink;
import io.arrogantprogrammer.menu.domain.Pastry;
import io.arrogantprogrammer.menu.domain.Size;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utility class for mapping between domain entities and DTOs.
 * Handles Size enum to String conversion for JSON compatibility.
 */
public final class DtoMapper {

    private DtoMapper() {
        // Utility class - prevent instantiation
    }

    // ========== Drink Mappings ==========

    /**
     * Converts a Drink entity to DrinkDTO.
     *
     * @param drink the drink entity
     * @return the corresponding DrinkDTO
     */
    public static DrinkDTO toDto(Drink drink) {
        Map<String, BigDecimal> prices = new HashMap<>();
        if (drink.prices != null) {
            for (Map.Entry<Size, BigDecimal> entry : drink.prices.entrySet()) {
                prices.put(entry.getKey().name(), entry.getValue());
            }
        }

        return new DrinkDTO(
                drink.id,
                drink.name,
                drink.description,
                prices
        );
    }

    /**
     * Converts a list of Drink entities to a list of DrinkDTOs.
     *
     * @param drinks the list of drink entities
     * @return the list of DrinkDTOs
     */
    public static List<DrinkDTO> toDrinkDtoList(List<Drink> drinks) {
        return drinks.stream()
                .map(DtoMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Converts a DrinkCreateDTO to a Drink entity.
     *
     * @param dto the create DTO
     * @return the drink entity
     */
    public static Drink toEntity(DrinkCreateDTO dto) {
        Map<Size, BigDecimal> prices = convertStringPricesToSizePrices(dto.prices());
        return new Drink(dto.name(), dto.description(), prices);
    }

    /**
     * Updates a Drink entity from a DrinkUpdateDTO.
     *
     * @param entity the existing drink entity
     * @param dto    the update DTO
     */
    public static void updateEntity(Drink entity, DrinkUpdateDTO dto) {
        entity.name = dto.name();
        entity.description = dto.description();
        entity.prices.clear();
        entity.prices.putAll(convertStringPricesToSizePrices(dto.prices()));
    }

    // ========== Pastry Mappings ==========

    /**
     * Converts a Pastry entity to PastryDTO.
     *
     * @param pastry the pastry entity
     * @return the corresponding PastryDTO
     */
    public static PastryDTO toDto(Pastry pastry) {
        return new PastryDTO(
                pastry.id,
                pastry.name,
                pastry.description,
                pastry.price,
                pastry.isVegan,
                pastry.isGlutenFree
        );
    }

    /**
     * Converts a list of Pastry entities to a list of PastryDTOs.
     *
     * @param pastries the list of pastry entities
     * @return the list of PastryDTOs
     */
    public static List<PastryDTO> toPastryDtoList(List<Pastry> pastries) {
        return pastries.stream()
                .map(DtoMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Converts a PastryCreateDTO to a Pastry entity.
     *
     * @param dto the create DTO
     * @return the pastry entity
     */
    public static Pastry toEntity(PastryCreateDTO dto) {
        return new Pastry(
                dto.name(),
                dto.description(),
                dto.price(),
                dto.isVegan(),
                dto.isGlutenFree()
        );
    }

    /**
     * Updates a Pastry entity from a PastryUpdateDTO.
     *
     * @param entity the existing pastry entity
     * @param dto    the update DTO
     */
    public static void updateEntity(Pastry entity, PastryUpdateDTO dto) {
        entity.name = dto.name();
        entity.description = dto.description();
        entity.price = dto.price();
        entity.isVegan = dto.isVegan();
        entity.isGlutenFree = dto.isGlutenFree();
    }

    // ========== Menu Mappings ==========

    /**
     * Creates a MenuDTO from lists of drinks and pastries.
     *
     * @param drinks   the list of drink entities
     * @param pastries the list of pastry entities
     * @return the MenuDTO containing both lists as DTOs
     */
    public static MenuDTO toMenuDto(List<Drink> drinks, List<Pastry> pastries) {
        return new MenuDTO(
                toDrinkDtoList(drinks),
                toPastryDtoList(pastries)
        );
    }

    // ========== Helper Methods ==========

    /**
     * Converts a Map with String keys to a Map with Size enum keys.
     * Handles the JSON deserialization where Size enum is serialized as String.
     *
     * @param stringPrices the map with String keys
     * @return the map with Size enum keys
     */
    private static Map<Size, BigDecimal> convertStringPricesToSizePrices(Map<String, BigDecimal> stringPrices) {
        Map<Size, BigDecimal> sizePrices = new HashMap<>();
        if (stringPrices != null) {
            for (Map.Entry<String, BigDecimal> entry : stringPrices.entrySet()) {
                Size size = Size.valueOf(entry.getKey());
                sizePrices.put(size, entry.getValue());
            }
        }
        return sizePrices;
    }
}
