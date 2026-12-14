package com.example.orders;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
class OrderControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void preservesSuccessfulOrderResponse() throws Exception {
        when(orderService.createOrder("Ali", "pizza")).thenReturn("Order for pizza costs 120.0 EGP");

        mockMvc.perform(post("/orders").param("customer", "Ali").param("item", "pizza"))
                .andExpect(status().isOk())
                .andExpect(content().string("Order for pizza costs 120.0 EGP"));
    }

    @Test
    void preservesUnknownItemErrorMessage() throws Exception {
        when(orderService.createOrder(anyString(), anyString())).thenThrow(new MenuItemNotFoundException());

        mockMvc.perform(post("/orders").param("customer", "Ali").param("item", "sushi"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Error: not on the menu"));
    }

    @Test
    void reportsRestaurantServiceOutage() throws Exception {
        when(orderService.createOrder(anyString(), anyString()))
                .thenThrow(new RestaurantServiceUnavailableException(new IllegalStateException("connection failed")));

        mockMvc.perform(post("/orders").param("customer", "Ali").param("item", "pizza"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().string("Error: restaurant service unavailable"));
    }
}
