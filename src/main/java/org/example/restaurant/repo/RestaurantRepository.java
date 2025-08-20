package org.example.restaurant.repo;

import org.example.restaurant.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    List<Restaurant> findByCityIgnoreCase(String city);

    @Query("select r from Restaurant r order by r.averageRating desc")
    List<Restaurant> findAllOrderByAverageRatingDesc();

    @Query("select r from Restaurant r where r.id = :id")
    Restaurant findOneById(@Param("id") Long id);
}
