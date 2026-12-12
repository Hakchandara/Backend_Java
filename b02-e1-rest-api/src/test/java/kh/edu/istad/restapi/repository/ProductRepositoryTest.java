package kh.edu.istad.restapi.repository;

import kh.edu.istad.restapi.model.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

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

}
