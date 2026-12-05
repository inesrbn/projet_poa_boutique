package com.boutique.product_service.repository;

import com.boutique.product_service.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Product p SET p.stock = p.stock - :q WHERE p.id = :id AND p.stock >= :q")
    int decrementerStockSiDisponible(@Param("id") Long id, @Param("q") int quantite);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Product p SET p.stock = p.stock + :q WHERE p.id = :id")
    int libererStock(@Param("id") Long id, @Param("q") int quantite);
}