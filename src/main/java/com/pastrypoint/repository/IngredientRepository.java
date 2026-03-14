package com.pastrypoint.repository;

import com.pastrypoint.entity.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    List<Ingredient> findByActiveTrue();

    @Query("SELECT i FROM Ingredient i WHERE i.currentStock <= i.minimumStock AND i.active = true")
    List<Ingredient> findLowStockIngredients();

    boolean existsByNameIgnoreCase(String name);
}
