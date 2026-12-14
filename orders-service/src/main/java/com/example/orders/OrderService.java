package com.example.orders;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

@Service
public class OrderService {
    private final RestaurantClient restaurantClient;
    private final InMemoryOrderRepository orderRepository;

    public OrderService(RestaurantClient restaurantClient, InMemoryOrderRepository orderRepository) {
        this.restaurantClient = restaurantClient;
        this.orderRepository = orderRepository;
    }

    public String createOrder(String customer, String item) {
        final double price;
        try {
            price = restaurantClient.getPrice(item);
        } catch (MenuItemNotFoundException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new RestaurantServiceUnavailableException(exception);
        }

        orderRepository.save(customer, item, price);
        return "Order for " + item + " costs " + price + " EGP";
    }
}
