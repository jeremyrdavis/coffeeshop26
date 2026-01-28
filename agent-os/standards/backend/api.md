## API endpoint standards and conventsion for apps built with Domain Driven Design

- **JAX-RS**: Methods should return the JAX-RS Response object.  For example:

```java
    @GET
    @Path("/{id}")
    public Response getOrderById(Long id) {
        OrderDTO order = orderService.getOrderById(id);
        if(order == null) {
            Log.debug("Order with id " + id + " not found.");
            return Response.status(Response.Status.NOT_FOUND).build();
        }else{
            Log.debug("Retrieved order: " + order);
            return Response.ok().entity(order).build();
        }
    }
```

- **Services**: All functionality should be delegated to domain services that are injected.  For example:
```java
package io.arrogantprogrammer.agentos.standards.quarkusddd.orders.infrastructure;

import io.arrogantprogrammer.agentos.standards.quarkusddd.orders.domain.OrderDTO;
import io.arrogantprogrammer.agentos.standards.quarkusddd.orders.domain.OrderService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

import java.util.Collection;

@Path("/orders")
public class OrdersResource {

    @Inject
    OrderService orderService;

    @GET
    public Response allOrders() {
        Collection<OrderDTO> orders = orderService.getAllOrders();
        return Response.ok().entity(orders).build();
    }
}
```

- **Logging**: Reasonable debug logging should be included with all methods.  For example:

```java
    @GET
    public Response allOrders() {
        Collection<OrderDTO> orders = orderService.getAllOrders();
        Log.debug("Returning %s orders: " + orders.size());
        return Response.ok().entity(orders).build();
    }
}
```
```