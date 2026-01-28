package io.arrogantprogrammer.menu.infrastructure;

import io.arrogantprogrammer.menu.application.MenuService;
import io.arrogantprogrammer.menu.domain.Drink;
import io.arrogantprogrammer.menu.domain.Pastry;
import io.arrogantprogrammer.menu.infrastructure.dto.DrinkDTO;
import io.arrogantprogrammer.menu.infrastructure.dto.DtoMapper;
import io.arrogantprogrammer.menu.infrastructure.dto.MenuDTO;
import io.arrogantprogrammer.menu.infrastructure.dto.PastryDTO;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.util.List;

/**
 * JAX-RS resource for public menu API endpoints.
 * Provides read-only access to the coffeeshop menu including drinks and pastries.
 */
@Path("/api/menu")
public class MenuResource {

    private static final Logger LOG = Logger.getLogger(MenuResource.class);

    @Inject
    MenuService menuService;

    /**
     * Retrieves the complete menu with all drinks and pastries.
     *
     * @return MenuDTO containing lists of drinks and pastries
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public MenuDTO getMenu() {
        LOG.debug("GET /api/menu - Retrieving complete menu");
        List<Drink> drinks = menuService.getAllDrinks();
        List<Pastry> pastries = menuService.getAllPastries();
        return DtoMapper.toMenuDto(drinks, pastries);
    }

    /**
     * Retrieves all drinks from the menu.
     *
     * @return List of DrinkDTO objects
     */
    @GET
    @Path("drinks")
    @Produces(MediaType.APPLICATION_JSON)
    public List<DrinkDTO> getDrinks() {
        LOG.debug("GET /api/menu/drinks - Retrieving all drinks");
        List<Drink> drinks = menuService.getAllDrinks();
        return DtoMapper.toDrinkDtoList(drinks);
    }

    /**
     * Retrieves a specific drink by its ID.
     *
     * @param id the drink ID
     * @return DrinkDTO if found, or 404 response if not found
     */
    @GET
    @Path("drinks/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getDrinkById(@PathParam("id") Long id) {
        LOG.debugf("GET /api/menu/drinks/%d - Retrieving drink by ID", id);
        return menuService.getDrinkById(id)
                .map(drink -> Response.ok(DtoMapper.toDto(drink)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    /**
     * Retrieves all pastries from the menu.
     *
     * @return List of PastryDTO objects
     */
    @GET
    @Path("pastries")
    @Produces(MediaType.APPLICATION_JSON)
    public List<PastryDTO> getPastries() {
        LOG.debug("GET /api/menu/pastries - Retrieving all pastries");
        List<Pastry> pastries = menuService.getAllPastries();
        return DtoMapper.toPastryDtoList(pastries);
    }

    /**
     * Retrieves a specific pastry by its ID.
     *
     * @param id the pastry ID
     * @return PastryDTO if found, or 404 response if not found
     */
    @GET
    @Path("pastries/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPastryById(@PathParam("id") Long id) {
        LOG.debugf("GET /api/menu/pastries/%d - Retrieving pastry by ID", id);
        return menuService.getPastryById(id)
                .map(pastry -> Response.ok(DtoMapper.toDto(pastry)).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }
}
