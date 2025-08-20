package org.example.restaurant.it;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.example.restaurant.model.Restaurant;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.jpa.hibernate.ddl-auto=none",
                "spring.flyway.enabled=true"
        })
@Testcontainers
public class RestaurantIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("restaurant")
            .withUsername("postgres")
            .withPassword("postgres");

    static WireMockServer wireMock;

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    @Autowired
    ObjectMapper mapper;

    @BeforeAll
    static void init() {
        wireMock = new WireMockServer(9099);
        wireMock.start();
        wireMock.stubFor(WireMock.post("/events").willReturn(WireMock.aResponse().withStatus(200)));

        System.setProperty("spring.datasource.url", postgres.getJdbcUrl());
        System.setProperty("spring.datasource.username", postgres.getUsername());
        System.setProperty("spring.datasource.password", postgres.getPassword());
        System.setProperty("audit.url", "http://localhost:9099/events");
    }

    @AfterAll
    static void cleanup() {
        if (wireMock != null) wireMock.stop();
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    @Test
    void full_flow() {
        // Create
        Restaurant toCreate = new Restaurant("Miami", "Byg Company", 1600, new BigDecimal("4.9"), 16203);
        ResponseEntity<Restaurant> created = rest.postForEntity(url("/restaurant"), toCreate, Restaurant.class);
        assertEquals(HttpStatus.CREATED, created.getStatusCode());
        Long id = created.getBody().getId();
        assertNotNull(id);

        // Get by id
        ResponseEntity<Restaurant> byId = rest.getForEntity(url("/restaurant/query?id=" + id), Restaurant.class);
        assertEquals(HttpStatus.OK, byId.getStatusCode());

        // Query by city
        ResponseEntity<String> inCity = rest.getForEntity(url("/restaurant/query?city=Miami"), String.class);
        assertEquals(HttpStatus.OK, inCity.getStatusCode());

        // Update rating
        Map<String,Object> body = Map.of("averageRating","4.8","votes", 17000);
        ResponseEntity<Restaurant> updated = rest.exchange(url("/restaurant/" + id),
                HttpMethod.PUT, new HttpEntity<>(body), Restaurant.class);
        assertEquals(HttpStatus.OK, updated.getStatusCode());
        assertEquals("4.8", updated.getBody().getAverageRating().toString());

        // Sort
        ResponseEntity<String> sorted = rest.getForEntity(url("/restaurant/sort"), String.class);
        assertEquals(HttpStatus.OK, sorted.getStatusCode());

        // Delete
        rest.delete(url("/restaurant/" + id));
        ResponseEntity<Restaurant> afterDelete = rest.getForEntity(url("/restaurant/query?id=" + id), Restaurant.class);
        assertEquals(HttpStatus.NOT_FOUND, afterDelete.getStatusCode());
    }
}
