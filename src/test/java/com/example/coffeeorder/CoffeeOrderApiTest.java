package com.example.coffeeorder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "coffee-order.outbox.fixed-delay-ms=600000")
@AutoConfigureMockMvc
class CoffeeOrderApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsMenuList() throws Exception {
        mockMvc.perform(get("/api/v1/menus"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].menuId").isNumber())
            .andExpect(jsonPath("$[0].name").isString())
            .andExpect(jsonPath("$[0].price").isNumber());
    }

    @Test
    void rejectsInvalidChargeRequestWithConsistentError() throws Exception {
        mockMvc.perform(post("/api/v1/points/charges")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"userId\":\"\",\"amount\":0}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
            .andExpect(jsonPath("$.violations.length()").value(2));
    }
}
