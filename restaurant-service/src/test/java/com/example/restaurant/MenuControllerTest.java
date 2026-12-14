package com.example.restaurant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MenuControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsPizzaPrice() throws Exception {
        mockMvc.perform(get("/menu/price").param("item", "pizza"))
                .andExpect(status().isOk())
                .andExpect(content().string("120.0"));
    }

    @Test
    void returnsBurgerPrice() throws Exception {
        mockMvc.perform(get("/menu/price").param("item", "burger"))
                .andExpect(status().isOk())
                .andExpect(content().string("90.0"));
    }

    @Test
    void returnsNotFoundForUnknownItem() throws Exception {
        mockMvc.perform(get("/menu/price").param("item", "sushi"))
                .andExpect(status().isNotFound());
    }
}
