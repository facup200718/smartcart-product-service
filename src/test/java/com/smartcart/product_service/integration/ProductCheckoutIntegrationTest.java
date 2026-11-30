
package com.smartcart.product_service.integration;

import com.smartcart.product_service.dto.request.CheckoutDetailsRequest;
import com.smartcart.product_service.dto.request.ProductRequest;
import com.smartcart.product_service.dto.response.CheckoutProductResponse;
import com.smartcart.product_service.dto.response.ProductResponse;
import com.smartcart.product_service.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ProductCheckoutIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:18")
                    .withDatabaseName("smartcart_test")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private ProductService productService;

    @BeforeEach
    void cleanDatabase() {
        productService.getAllProducts()
                .forEach(product ->
                        productService.deactivateProduct(product.id()));
    }

    @Test
    void checkoutDetails_shouldReturnActiveProduct() {
        ProductResponse product = createProduct();

        CheckoutDetailsRequest request = new CheckoutDetailsRequest(
                List.of(new CheckoutDetailsRequest.Item(product.id(), 2))
        );

        List<CheckoutProductResponse> result =
                productService.getCheckoutDetails(request);

        assertEquals(1, result.size());
        assertEquals("ACTIVE", result.get(0).status());
        assertEquals(2, result.get(0).quantity());
    }

    @Test
    void checkoutDetails_shouldReturnInactiveProduct() {
        ProductResponse product = createProduct();
        productService.deactivateProduct(product.id());

        CheckoutDetailsRequest request = new CheckoutDetailsRequest(
                List.of(new CheckoutDetailsRequest.Item(product.id(), 1))
        );

        List<CheckoutProductResponse> result =
                productService.getCheckoutDetails(request);

        assertEquals("INACTIVE", result.get(0).status());
    }

    @Test
    void checkoutDetails_shouldReturnNotFoundForMissingProduct() {
        CheckoutDetailsRequest request = new CheckoutDetailsRequest(
                List.of(new CheckoutDetailsRequest.Item(UUID.randomUUID(), 1))
        );

        List<CheckoutProductResponse> result =
                productService.getCheckoutDetails(request);

        assertEquals("NOT_FOUND", result.get(0).status());
    }

    private ProductResponse createProduct() {
        return productService.createProduct(
                new ProductRequest(
                        "Integration Test Product",
                        "Test description",
                        new BigDecimal("49.99"),
                        "USD"
                )
        );
    }
}
