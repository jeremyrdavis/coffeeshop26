package io.arrogantprogrammer.menu.application;

import io.arrogantprogrammer.menu.domain.Drink;
import io.arrogantprogrammer.menu.domain.Pastry;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Application service for menu operations.
 * Provides business logic orchestration for drinks and pastries.
 * Uses Panache active record pattern for data access.
 */
@ApplicationScoped
public class MenuService {

    // ========== Query Methods ==========

    /**
     * Retrieves all drinks from the menu.
     *
     * @return list of all drinks
     */
    public List<Drink> getAllDrinks() {
        return Drink.listAll();
    }

    /**
     * Retrieves all pastries from the menu.
     *
     * @return list of all pastries
     */
    public List<Pastry> getAllPastries() {
        return Pastry.listAll();
    }

    /**
     * Retrieves a drink by its ID.
     *
     * @param id the drink ID
     * @return Optional containing the drink if found, empty Optional otherwise
     */
    public Optional<Drink> getDrinkById(Long id) {
        return Optional.ofNullable(Drink.findById(id));
    }

    /**
     * Retrieves a pastry by its ID.
     *
     * @param id the pastry ID
     * @return Optional containing the pastry if found, empty Optional otherwise
     */
    public Optional<Pastry> getPastryById(Long id) {
        return Optional.ofNullable(Pastry.findById(id));
    }

    // ========== Admin Mutation Methods ==========

    /**
     * Creates a new drink.
     *
     * @param drink the drink to create
     * @return the persisted drink with generated ID
     */
    @Transactional
    public Drink createDrink(Drink drink) {
        drink.persist();
        return drink;
    }

    /**
     * Updates an existing drink.
     *
     * @param id    the ID of the drink to update
     * @param drink the drink data to apply
     * @return Optional containing the updated drink if found, empty Optional otherwise
     */
    @Transactional
    public Optional<Drink> updateDrink(Long id, Drink drink) {
        Drink existing = Drink.findById(id);
        if (existing == null) {
            return Optional.empty();
        }

        existing.name = drink.name;
        existing.description = drink.description;
        existing.prices.clear();
        existing.prices.putAll(drink.prices);

        return Optional.of(existing);
    }

    /**
     * Deletes a drink by its ID.
     *
     * @param id the ID of the drink to delete
     * @return true if the drink was deleted, false if not found
     */
    @Transactional
    public boolean deleteDrink(Long id) {
        return Drink.deleteById(id);
    }

    /**
     * Creates a new pastry.
     *
     * @param pastry the pastry to create
     * @return the persisted pastry with generated ID
     */
    @Transactional
    public Pastry createPastry(Pastry pastry) {
        pastry.persist();
        return pastry;
    }

    /**
     * Updates an existing pastry.
     *
     * @param id     the ID of the pastry to update
     * @param pastry the pastry data to apply
     * @return Optional containing the updated pastry if found, empty Optional otherwise
     */
    @Transactional
    public Optional<Pastry> updatePastry(Long id, Pastry pastry) {
        Pastry existing = Pastry.findById(id);
        if (existing == null) {
            return Optional.empty();
        }

        existing.name = pastry.name;
        existing.description = pastry.description;
        existing.price = pastry.price;
        existing.isVegan = pastry.isVegan;
        existing.isGlutenFree = pastry.isGlutenFree;

        return Optional.of(existing);
    }

    /**
     * Deletes a pastry by its ID.
     *
     * @param id the ID of the pastry to delete
     * @return true if the pastry was deleted, false if not found
     */
    @Transactional
    public boolean deletePastry(Long id) {
        return Pastry.deleteById(id);
    }
}
