
package com.smartcart.product_service.integration;

import com.smartcart.product_service.dto.request.CheckoutDetailsRequest;
import com.smartcart.product_service.dto.request.ProductRequest;
import com.smartcart.product_service.entity.Product;
import com.smartcart.product_service.repository.ProductRepository;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ProductControllerIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:18")
                    .withDatabaseName("smartcart_test")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void cleanDatabase() {
        productRepository.deleteAll();
    }

    @Test
    void createProduct_shouldPersistAndReturnCreatedProduct() throws Exception {
        ProductRequest request = new ProductRequest(
                "Logitech MX Master 3S",
                "Wireless ergonomic mouse",
                new BigDecimal("119.99"),
                "USD"
        );

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Logitech MX Master 3S"))
                .andExpect(jsonPath("$.price").value(119.99));

        assertEquals(1, productRepository.count());
    }

    @Test
    void getProductById_shouldReturnPersistedProduct() throws Exception {
        Product product = createTestProduct();

        mockMvc.perform(get("/api/v1/products/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(product.getId().toString()))
                .andExpect(jsonPath("$.name").value("Test Product"));
    }

    @Test
    void updateProduct_shouldPersistChanges() throws Exception {
        Product product = createTestProduct();

        ProductRequest request = new ProductRequest(
                "Updated Product",
                "Updated description",
                new BigDecimal("99.99"),
                "EUR"
        );

        mockMvc.perform(put("/api/v1/products/{id}", product.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Product"))
                .andExpect(jsonPath("$.currency").value("EUR"));

        Product persisted = productRepository.findById(product.getId())
                .orElseThrow();

        assertEquals("Updated Product", persisted.getName());
        assertEquals(new BigDecimal("99.99"), persisted.getPrice());
    }

    @Test
    void deactivateProduct_shouldPersistInactiveStatus() throws Exception {
        Product product = createTestProduct();

        mockMvc.perform(patch(
                        "/api/v1/products/{id}/deactivate",
                        product.getId()))
                .andExpect(status().isNoContent());

        Product persisted = productRepository.findById(product.getId())
                .orElseThrow();

        assertFalse(persisted.isActive());
    }

    @Test
    void getActiveProducts_shouldExcludeInactiveProducts() throws Exception {
        Product activeProduct = createTestProduct();
        Product inactiveProduct = createTestProduct();

        inactiveProduct.setActive(false);
        productRepository.save(inactiveProduct);

        mockMvc.perform(get("/api/v1/products/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id")
                        .value(activeProduct.getId().toString()));
    }

    @Test
    void checkoutDetails_shouldReturnActiveProduct() throws Exception {
        Product product = createTestProduct();

        CheckoutDetailsRequest request = new CheckoutDetailsRequest(
                List.of(new CheckoutDetailsRequest.Item(product.getId(), 2))
        );

        mockMvc.perform(post("/api/v1/products/checkout-details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$[0].quantity").value(2));
    }

    private Product createTestProduct() {
        Product product = new Product();
        product.setName("Test Product");
        product.setDescription("Test description");
        product.setPrice(new BigDecimal("49.99"));
        product.setCurrency("USD");
        product.setActive(true);

        return productRepository.save(product);
    }

    @Test
    void createProduct_shouldRejectInvalidRequest() throws Exception {
        ProductRequest request = new ProductRequest(
                "",
                "Invalid product",
                new BigDecimal("0.00"),
                "US"
        );

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertEquals(0, productRepository.count());
    }

    @Test
    void checkoutDetails_shouldRejectEmptyItems() throws Exception {
        CheckoutDetailsRequest request = new CheckoutDetailsRequest(
                List.of()
        );

        mockMvc.perform(post("/api/v1/products/checkout-details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void checkoutDetails_shouldRejectInvalidQuantity() throws Exception {
        CheckoutDetailsRequest request = new CheckoutDetailsRequest(
                List.of(new CheckoutDetailsRequest.Item(
                        UUID.randomUUID(), 0
                ))
        );

        mockMvc.perform(post("/api/v1/products/checkout-details")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}