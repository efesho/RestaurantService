package org.example.restaurant.service;

import org.example.restaurant.dto.UpdateRatingRequest;
import org.example.restaurant.model.Restaurant;
import org.example.restaurant.repo.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class RestaurantServiceTest {

    private RestaurantRepository repository;
    private RestTemplate restTemplate;
    private RestaurantService service;

    @BeforeEach
    void setUp() {
        repository = mock(RestaurantRepository.class);
        restTemplate = mock(RestTemplate.class);
        service = new RestaurantService(repository, restTemplate, "http://localhost:9099/events");
    }

    @Test
    void create_and_findAll() {
        Restaurant r = new Restaurant("Miami", "Byg Company", 1600, new BigDecimal("4.9"), 100);
        when(repository.save(any())).thenReturn(r);
        when(repository.findAll()).thenReturn(List.of(r));

        Restaurant saved = service.create(r);
        assertEquals("Miami", saved.getCity());
        assertEquals(1, service.findAll().size());
    }

    @Test
    void updateRating_updates_and_audits() {
        Restaurant r = new Restaurant("Miami", "Byg Company", 1600, new BigDecimal("4.9"), 100);
        r.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(r));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        UpdateRatingRequest req = new UpdateRatingRequest("4.8", 120);
        Optional<Restaurant> updated = service.updateRating(1L, req);
        assertTrue(updated.isPresent());
        assertEquals(new BigDecimal("4.8"), updated.get().getAverageRating());
        assertEquals(120, updated.get().getVotes());

        verify(restTemplate, atLeastOnce()).postForEntity(anyString(), any(), eq(String.class));
    }

    @Test
    void findByCity_and_sort() {
        when(repository.findByCityIgnoreCase("Miami")).thenReturn(List.of());
        when(repository.findAllOrderByAverageRatingDesc()).thenReturn(List.of());
        assertNotNull(service.findByCity("Miami"));
        assertNotNull(service.sortByRating());
    }
}
