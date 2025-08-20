package org.example.restaurant.service;

import org.example.restaurant.dto.UpdateRatingRequest;
import org.example.restaurant.model.Restaurant;
import org.example.restaurant.repo.RestaurantRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

@Service
public class RestaurantService {

    private final RestaurantRepository repository;
    private final RestTemplate restTemplate;
    private final String auditUrl;

    public RestaurantService(RestaurantRepository repository,
                             RestTemplate restTemplate,
                             @Value("${audit.url:http://localhost:9099/events}") String auditUrl) {
        this.repository = repository;
        this.restTemplate = restTemplate;
        this.auditUrl = auditUrl;
    }

    public Restaurant create(Restaurant r) {
        return repository.save(r);
    }

    public List<Restaurant> findAll() {
        return repository.findAll();
    }

    public List<Restaurant> findByCity(String city) {
        return repository.findByCityIgnoreCase(city);
    }

    public Optional<Restaurant> findById(Long id) {
        return repository.findById(id);
    }

    public List<Restaurant> sortByRating() {
        return repository.findAllOrderByAverageRatingDesc();
    }

    @Transactional
    public Optional<Restaurant> updateRating(Long id, UpdateRatingRequest req) {
        return repository.findById(id).map(r -> {
            r.setAverageRating(req.avgAsBigDecimal());
            r.setVotes(req.votes());
            Restaurant saved = repository.save(r);
            sendAuditEvent(id, req);
            return saved;
        });
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    private void sendAuditEvent(Long id, UpdateRatingRequest req) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String body = String.format("{\"restaurantId\": %d, \"averageRating\": \"%s\", \"votes\": %d}",
                    id, req.averageRating(), req.votes());
            restTemplate.postForEntity(auditUrl, new HttpEntity<>(body, headers), String.class);
        } catch (Exception ignored) {
        }
    }
}
