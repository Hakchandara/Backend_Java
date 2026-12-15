package kh.edu.istad.restapi.repository;

import kh.edu.istad.restapi.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    @Query(value = "SELECT * FROM e1_products WHERE is_available = ?1 AND quantity > ?2", nativeQuery = true)
    List<Product> findAvailableProductsUsingSQL(Boolean isAvailable, Integer quantity);

    @Query("SELECT p FROM Product p WHERE p.isAvailable = :isAvailable AND p.quantity > :quantity")
    List<Product> findAvailableProductsUsingJPQL(Boolean isAvailable, Integer quantity);

    @Query("""
            SELECT p FROM Product p
            WHERE p.isAvailable = COALESCE(:available, p.isAvailable)
              AND (:quantityGreaterThan IS NULL OR p.quantity > :quantityGreaterThan)
            """)
    List<Product> findByFilters(@Param("available") Boolean available,
                                @Param("quantityGreaterThan") Integer quantityGreaterThan);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("UPDATE Product p SET p.quantity = :quantity WHERE p.id = :productId")
    int updateProductQuantity(@Param("productId") UUID productId, @Param("quantity") Integer quantity);

}
