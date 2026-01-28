## Test coverage best practices

- **Do Not Test Frameworks**: Framework code like Hibernate, Jackson, etc. should not be tested.
- **Mock Objects**: Mock objects created with QuarkusMock should be used for dependent classes.  For example:
```java
package io.arrogantprogrammer.agentos.standards.quarkusddd.orders.domain;

import io.arrogantprogrammer.agentos.standards.quarkusddd.orders.api.OrderDTO;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusMock;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.stream.IntStream;

import static io.restassured.RestAssured.when;

@QuarkusTest
public class OrderServiceTest {

    @InjectMock
    OrderService orderService;

    @BeforeEach
    void setup() {
        List<OrderDTO> mockOrderDTOs = IntStream.range(0, 5)
                .mapToObj(i -> new OrderDTO(Long.valueOf(i), "Description for order " + i, Double.valueOf(i * 10 + 0.99)))
                .collect(java.util.stream.Collectors.toList());

        OrderService mockOrderRepository = Mockito.mock(OrderService.class);
        Mockito.when(mockOrderRepository.getAllOrders()).thenReturn(mockOrderDTOs);
        QuarkusMock.installMockForType(mockOrderRepository, OrderService.class);
    }

    @Test
    public void testGetAllOrders() {
        when().get ("/api/orders")
                .then()
                .statusCode(200)
                .body("size()", org.hamcrest.Matchers.equalTo(5));
    }
}
```
