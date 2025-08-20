package org.example.restaurant.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.restaurant.dto.UpdateRatingRequest;
import org.example.restaurant.model.Restaurant;
import org.example.restaurant.service.RestaurantService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RestaurantController.class)
class RestaurantControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private RestaurantService service;

    @Autowired
    private ObjectMapper mapper;

    @Test
    void create_returns201() throws Exception {
        Restaurant r = new Restaurant("Miami", "Byg Company", 1600, new BigDecimal("4.9"), 100);
        r.setId(1L);
        Mockito.when(service.create(any())).thenReturn(r);

        mvc.perform(post("/restaurant")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(r)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void update_put_ok() throws Exception {
        Restaurant r = new Restaurant("Miami", "Byg", 1000, new BigDecimal("4.2"), 10);
        r.setId(1L);
        Mockito.when(service.updateRating(eq(1L), any())).thenReturn(Optional.of(r));

        UpdateRatingRequest req = new UpdateRatingRequest("4.3", 11);
        mvc.perform(put("/restaurant/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
            .andExpect(status().isOk());
    }

    @Test
    void get_all_and_query() throws Exception {
        Mockito.when(service.findAll()).thenReturn(List.of());
        mvc.perform(get("/restaurant")).andExpect(status().isOk());

        Mockito.when(service.findByCity("Miami")).thenReturn(List.of());
        mvc.perform(get("/restaurant/query").param("city", "Miami")).andExpect(status().isOk());
    }
}
