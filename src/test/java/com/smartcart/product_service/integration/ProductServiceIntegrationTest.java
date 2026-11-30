package com.smartcart.product_service.integration;

import com.smartcart.product_service.dto.request.ProductRequest;
import com.smartcart.product_service.dto.response.ProductResponse;
import com.smartcart.product_service.repository.ProductRepository;
import com.smartcart.product_service.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ProductServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:18")
                    .withDatabaseName("smartcart_test")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void cleanDatabase() {
        productRepository.deleteAll();
    }

    @Test
    void createProduct_shouldPersistProductInDatabase() {
        ProductRequest request = new ProductRequest(
                "Logitech MX Master 3S",
                "Wireless ergonomic mouse",
                new BigDecimal("119.99"),
                "USD"
        );

        ProductResponse result = productService.createProduct(request);

        assertNotNull(result.id());
        assertTrue(productRepository.existsById(result.id()));

        var persisted = productRepository.findById(result.id())
                .orElseThrow();

        assertEquals("Logitech MX Master 3S", persisted.getName());
        assertEquals(new BigDecimal("119.99"), persisted.getPrice());
    }

    @Test
    void updateProduct_shouldPersistChangesInDatabase() {
        ProductResponse created = createTestProduct();

        ProductResponse updated = productService.updateProduct(
                created.id(),
                new ProductRequest(
                        "Updated Keyboard",
                        "Updated description",
                        new BigDecimal("99.99"),
                        "EUR"
                )
        );

        assertEquals("Updated Keyboard", updated.name());
        assertEquals("EUR", updated.currency());

        ProductResponse persisted =
                productService.getProductById(created.id());

        assertEquals("Updated Keyboard", persisted.name());
        assertEquals(new BigDecimal("99.99"), persisted.price());
    }

    @Test
    void deactivateProduct_shouldPersistInactiveStatus() {
        ProductResponse created = createTestProduct();

        productService.deactivateProduct(created.id());

        ProductResponse persisted =
                productService.getProductById(created.id());

        assertFalse(persisted.active());
    }

    @Test
    void activateProduct_shouldPersistActiveStatus() {
        ProductResponse created = createTestProduct();

        productService.deactivateProduct(created.id());
        productService.activateProduct(created.id());

        ProductResponse persisted =
                productService.getProductById(created.id());

        assertTrue(persisted.active());
    }

    @Test
    void getActiveProducts_shouldExcludeInactiveProducts() {
        ProductResponse active = createTestProduct();
        ProductResponse inactive = createTestProduct();

        productService.deactivateProduct(inactive.id());

        var result = productService.getActiveProducts();

        assertEquals(1, result.size());
        assertEquals(active.id(), result.get(0).id());
    }

    private ProductResponse createTestProduct() {
        return productService.createProduct(
                new ProductRequest(
                        "Test product",
                        "Test description",
                        new BigDecimal("49.99"),
                        "USD"
                )
        );
    }
}