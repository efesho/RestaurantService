package org.example.restaurant.model;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "restaurant")
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String name;

    @Column(name = "estimated_cost", nullable = false)
    private Integer estimatedCost;

    @JsonSerialize(using = ToStringSerializer.class)
    @Column(name = "average_rating", precision = 3, scale = 1, nullable = false)
    private BigDecimal averageRating;

    @Column(nullable = false)
    private Integer votes;

    public Restaurant() { }

    public Restaurant(String city, String name, Integer estimatedCost, BigDecimal averageRating, Integer votes) {
        this.city = city;
        this.name = name;
        this.estimatedCost = estimatedCost;
        this.averageRating = averageRating;
        this.votes = votes;
    }

    public Long getId() { return id; }
    public String getCity() { return city; }
    public String getName() { return name; }
    public Integer getEstimatedCost() { return estimatedCost; }
    public BigDecimal getAverageRating() { return averageRating; }
    public Integer getVotes() { return votes; }

    public void setId(Long id) { this.id = id; }
    public void setCity(String city) { this.city = city; }
    public void setName(String name) { this.name = name; }
    public void setEstimatedCost(Integer estimatedCost) { this.estimatedCost = estimatedCost; }
    public void setAverageRating(BigDecimal averageRating) { this.averageRating = averageRating; }
    public void setVotes(Integer votes) { this.votes = votes; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Restaurant that = (Restaurant) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
