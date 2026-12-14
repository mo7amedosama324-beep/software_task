package com.example.orders;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RestaurantClient {
    private final RestClient restClient;

    public RestaurantClient(RestClient.Builder builder,
                            @Value("${restaurant.service.url:http://localhost:8081}") String restaurantServiceUrl) {
        this.restClient = builder.baseUrl(restaurantServiceUrl).build();
    }

    public double getPrice(String item) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder.path("/menu/price").queryParam("item", item).build())
                .retrieve()
                .onStatus(status -> status.value() == 404,
                        (request, response) -> {
                            throw new MenuItemNotFoundException();
                        })
                .body(Double.class);
    }
}
