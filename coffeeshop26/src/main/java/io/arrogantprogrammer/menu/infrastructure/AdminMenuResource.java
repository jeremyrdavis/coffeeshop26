package io.arrogantprogrammer.menu.infrastructure;

import io.arrogantprogrammer.menu.application.MenuService;
import io.arrogantprogrammer.menu.domain.Drink;
import io.arrogantprogrammer.menu.domain.Pastry;
import io.arrogantprogrammer.menu.infrastructure.dto.DrinkCreateDTO;
import io.arrogantprogrammer.menu.infrastructure.dto.DrinkDTO;
import io.arrogantprogrammer.menu.infrastructure.dto.DrinkUpdateDTO;
import io.arrogantprogrammer.menu.infrastructure.dto.DtoMapper;
import io.arrogantprogrammer.menu.infrastructure.dto.PastryCreateDTO;
import io.arrogantprogrammer.menu.infrastructure.dto.PastryDTO;
import io.arrogantprogrammer.menu.infrastructure.dto.PastryUpdateDTO;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.util.Optional;

/**
 * Admin REST API resource for managing menu items.
 * Provides CRUD operations for drinks and pastries.
 * Note: Authentication/authorization is out of scope for this spec.
 */
@Path("/api/admin/menu")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AdminMenuResource {

    private static final Logger LOG = Logger.getLogger(AdminMenuResource.class);

    @Inject
    MenuService menuService;

    // ========== Drink CRUD Endpoints ==========

    /**
     * Creates a new drink.
     *
     * @param createDto the drink data
     * @return Response with 201 status and created DrinkDTO
     */
    @POST
    @Path("/drinks")
    public Response createDrink(DrinkCreateDTO createDto) {
        LOG.debugf("Creating drink: %s", createDto.name());

        Drink drink = DtoMapper.toEntity(createDto);
        Drink created = menuService.createDrink(drink);
        DrinkDTO dto = DtoMapper.toDto(created);

        LOG.debugf("Created drink with ID: %d", dto.id());

        return Response.status(Response.Status.CREATED)
                .entity(dto)
                .build();
    }

    /**
     * Updates an existing drink.
     *
     * @param id        the drink ID
     * @param updateDto the drink data to apply
     * @return Response with 200 status and updated DrinkDTO, or 404 if not found
     */
    @PUT
    @Path("/drinks/{id}")
    public Response updateDrink(@PathParam("id") Long id, DrinkUpdateDTO updateDto) {
        LOG.debugf("Updating drink with ID: %d", id);

        Optional<Drink> existingOpt = menuService.getDrinkById(id);
        if (existingOpt.isEmpty()) {
            LOG.debugf("Drink not found with ID: %d", id);
            throw new NotFoundException("Drink not found with ID: " + id);
        }

        Drink existing = existingOpt.get();
        DtoMapper.updateEntity(existing, updateDto);
        Optional<Drink> updatedOpt = menuService.updateDrink(id, existing);

        if (updatedOpt.isEmpty()) {
            throw new NotFoundException("Drink not found with ID: " + id);
        }

        DrinkDTO dto = DtoMapper.toDto(updatedOpt.get());
        LOG.debugf("Updated drink with ID: %d", dto.id());

        return Response.ok(dto).build();
    }

    /**
     * Deletes a drink.
     *
     * @param id the drink ID
     * @return Response with 204 status on success, or 404 if not found
     */
    @DELETE
    @Path("/drinks/{id}")
    public Response deleteDrink(@PathParam("id") Long id) {
        LOG.debugf("Deleting drink with ID: %d", id);

        boolean deleted = menuService.deleteDrink(id);
        if (!deleted) {
            LOG.debugf("Drink not found with ID: %d", id);
            throw new NotFoundException("Drink not found with ID: " + id);
        }

        LOG.debugf("Deleted drink with ID: %d", id);
        return Response.noContent().build();
    }

    // ========== Pastry CRUD Endpoints ==========

    /**
     * Creates a new pastry.
     *
     * @param createDto the pastry data
     * @return Response with 201 status and created PastryDTO
     */
    @POST
    @Path("/pastries")
    public Response createPastry(PastryCreateDTO createDto) {
        LOG.debugf("Creating pastry: %s", createDto.name());

        Pastry pastry = DtoMapper.toEntity(createDto);
        Pastry created = menuService.createPastry(pastry);
        PastryDTO dto = DtoMapper.toDto(created);

        LOG.debugf("Created pastry with ID: %d", dto.id());

        return Response.status(Response.Status.CREATED)
                .entity(dto)
                .build();
    }

    /**
     * Updates an existing pastry.
     *
     * @param id        the pastry ID
     * @param updateDto the pastry data to apply
     * @return Response with 200 status and updated PastryDTO, or 404 if not found
     */
    @PUT
    @Path("/pastries/{id}")
    public Response updatePastry(@PathParam("id") Long id, PastryUpdateDTO updateDto) {
        LOG.debugf("Updating pastry with ID: %d", id);

        Optional<Pastry> existingOpt = menuService.getPastryById(id);
        if (existingOpt.isEmpty()) {
            LOG.debugf("Pastry not found with ID: %d", id);
            throw new NotFoundException("Pastry not found with ID: " + id);
        }

        Pastry existing = existingOpt.get();
        DtoMapper.updateEntity(existing, updateDto);
        Optional<Pastry> updatedOpt = menuService.updatePastry(id, existing);

        if (updatedOpt.isEmpty()) {
            throw new NotFoundException("Pastry not found with ID: " + id);
        }

        PastryDTO dto = DtoMapper.toDto(updatedOpt.get());
        LOG.debugf("Updated pastry with ID: %d", dto.id());

        return Response.ok(dto).build();
    }

    /**
     * Deletes a pastry.
     *
     * @param id the pastry ID
     * @return Response with 204 status on success, or 404 if not found
     */
    @DELETE
    @Path("/pastries/{id}")
    public Response deletePastry(@PathParam("id") Long id) {
        LOG.debugf("Deleting pastry with ID: %d", id);

        boolean deleted = menuService.deletePastry(id);
        if (!deleted) {
            LOG.debugf("Pastry not found with ID: %d", id);
            throw new NotFoundException("Pastry not found with ID: " + id);
        }

        LOG.debugf("Deleted pastry with ID: %d", id);
        return Response.noContent().build();
    }
}
