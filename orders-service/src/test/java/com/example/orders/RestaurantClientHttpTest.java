package com.example.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.response.MockRestResponseCreators;
import org.springframework.web.client.RestClient;

class RestaurantClientHttpTest {
    @Test
    void requestsItemPriceFromRestaurantOverHttp() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RestaurantClient restaurantClient = new RestaurantClient(builder, "http://restaurant-service");

        server.expect(requestTo("http://restaurant-service/menu/price?item=pizza"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("120.0", MediaType.APPLICATION_JSON));

        assertEquals(120.0, restaurantClient.getPrice("pizza"));
        server.verify();
    }

    @Test
    void translatesRestaurantNotFoundResponse() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        RestaurantClient restaurantClient = new RestaurantClient(builder, "http://restaurant-service");

        server.expect(requestTo("http://restaurant-service/menu/price?item=sushi"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(MockRestResponseCreators.withStatus(HttpStatus.NOT_FOUND));

        assertThrows(MenuItemNotFoundException.class, () -> restaurantClient.getPrice("sushi"));
        server.verify();
    }
}
