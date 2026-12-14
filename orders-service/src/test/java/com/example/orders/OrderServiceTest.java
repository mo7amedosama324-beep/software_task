package com.example.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.web.client.RestClientException;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock
    private RestaurantClient restaurantClient;

    private InMemoryOrderRepository orderRepository;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepository = new InMemoryOrderRepository();
        orderService = new OrderService(restaurantClient, orderRepository);
    }

    @Test
    void fetchesPriceAndSavesSuccessfulOrder() {
        when(restaurantClient.getPrice("pizza")).thenReturn(120.0);

        String response = orderService.createOrder("Ali", "pizza");

        assertEquals("Order for pizza costs 120.0 EGP", response);
        assertEquals(1, orderRepository.count());
        verify(restaurantClient).getPrice("pizza");
    }

    @Test
    void doesNotSaveOrderWhenItemIsMissing() {
        when(restaurantClient.getPrice("sushi")).thenThrow(new MenuItemNotFoundException());

        assertThrows(MenuItemNotFoundException.class, () -> orderService.createOrder("Ali", "sushi"));

        assertEquals(0, orderRepository.count());
    }

    @Test
    void reportsRestaurantCommunicationFailureAndDoesNotSaveOrder() {
        when(restaurantClient.getPrice("pizza")).thenThrow(new RestClientException("connection failed"));

        assertThrows(RestaurantServiceUnavailableException.class,
                () -> orderService.createOrder("Ali", "pizza"));

        assertEquals(0, orderRepository.count());
    }
}
