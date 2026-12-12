package kh.edu.istad.restapi.repository;

import kh.edu.istad.restapi.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    @Query(value = "SELECT * FROM e1_products WHERE is_available = ?1 AND quantity > ?2", nativeQuery = true)
    List<Product> findAvailableProductsUsingSQL(Boolean isAvailable, Integer quantity);

    @Query("SELECT p FROM Product p WHERE p.isAvailable = :isAvailable AND p.quantity > :quantity")
    List<Product> findAvailableProductsUsingJPQL(Boolean isAvailable, Integer quantity);

}
