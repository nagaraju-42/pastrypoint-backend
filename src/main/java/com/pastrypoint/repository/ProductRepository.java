package com.pastrypoint.repository;

import com.pastrypoint.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByAvailableTrue();
    List<Product> findByCategoryAndAvailableTrue(Product.Category category);
    List<Product> findByNameContainingIgnoreCaseAndAvailableTrue(String name);
    List<Product> findByStockQuantityLessThanEqual(int threshold);

    @Query("SELECT p FROM Product p WHERE p.available = true ORDER BY p.name ASC")
    List<Product> findAllActiveProducts();
}
