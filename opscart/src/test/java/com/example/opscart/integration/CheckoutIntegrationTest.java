package com.example.opscart.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CheckoutIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void checkout_withValidPromo_returnsDiscountedPrice() throws Exception {
        mockMvc.perform(post("/orders/checkout")
                        .queryParam("promoCode", "SAVE10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("total", 100.00))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.finalPrice").value(90.00))
                .andExpect(jsonPath("$.status").value("PLACED"));
    }

    @Test
    void checkout_withInvalidPromo_returnsNoDiscount() throws Exception {
        mockMvc.perform(post("/orders/checkout")
                        .queryParam("promoCode", "INVALID")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("total", 120.00))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.finalPrice").value(120.00));
    }
}
