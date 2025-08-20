package org.example.restaurant.dto;

import java.math.BigDecimal;

public record UpdateRatingRequest(String averageRating, Integer votes) {
    public BigDecimal avgAsBigDecimal() {
        try {
            return new BigDecimal(averageRating);
        } catch (Exception e) {
            throw new IllegalArgumentException("averageRating must be a decimal string like 4.5");
        }
    }
}
