package kh.edu.istad.restapi.repository;

import kh.edu.istad.restapi.model.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void testFindAvailableProductsUsingSQL() {
        List<Product> products = productRepository.findAvailableProductsUsingSQL(true, 0);
        products.forEach(product -> {
            IO.println("Found product: " + product.getName() + " skuCode: " + product.getSkuCode() + " id: " + product.getId());
            IO.println("----------------------");
        });
    }

    @Test
    void testFindAvailableProductsUsingJPQL() {
        List<Product> products = productRepository.findAvailableProductsUsingJPQL(true, 5);
        products.forEach(product -> {
            IO.println("Found product: " + product.getName() + " skuCode: " + product.getSkuCode() + " id: " + product.getId());
            IO.println("----------------------");
        });
    }

    @Test
    @Transactional
    void testUpdateProductQuantity() {
        Product product = new Product();
        product.setSkuCode("TEST-" + UUID.randomUUID().toString().substring(0, 15));
        product.setName("Coffee Ice Latte");
        product.setPrice(BigDecimal.valueOf(5000));
        product.setQuantity(10);
        product.setIsAvailable(true);
        UUID productId = productRepository.save(product).getId();

        int updatedRows = productRepository.updateProductQuantity(productId, 12);

        assertEquals(1, updatedRows);
        assertEquals(12, productRepository.findById(productId).orElseThrow().getQuantity());
    }

}
