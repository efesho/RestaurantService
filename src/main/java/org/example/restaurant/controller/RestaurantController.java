package org.example.restaurant.controller;

import org.example.restaurant.dto.UpdateRatingRequest;
import org.example.restaurant.model.Restaurant;
import org.example.restaurant.service.RestaurantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/restaurant")
public class RestaurantController {

    private final RestaurantService service;

    public RestaurantController(RestaurantService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Restaurant> create(@RequestBody Restaurant r) {
        Restaurant created = service.create(r);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Restaurant> update(@PathVariable("id")  Long id, @RequestBody UpdateRatingRequest req) {
        return service.updateRating(id, req)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<Restaurant> all() {
        return service.findAll();
    }

    @GetMapping("/query")
    public ResponseEntity<?> query(@RequestParam(required = false) String city,
                                   @RequestParam(required = false) Long id) {
        if (city != null) {
            return ResponseEntity.ok(service.findByCity(city));
        } else if (id != null) {
            return service.findById(id)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        }
        return ResponseEntity.badRequest().body("Either city or id must be provided");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/sort")
    public List<Restaurant> sort() {
        return service.sortByRating();
    }
}
