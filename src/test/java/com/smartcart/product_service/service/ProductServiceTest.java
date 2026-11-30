
package com.smartcart.product_service.service;

import com.smartcart.product_service.dto.request.CheckoutDetailsRequest;
import com.smartcart.product_service.dto.request.ProductRequest;
import com.smartcart.product_service.dto.response.CheckoutProductResponse;
import com.smartcart.product_service.dto.response.ProductResponse;
import com.smartcart.product_service.entity.Product;
import com.smartcart.product_service.exception.ResourceNotFoundException;
import com.smartcart.product_service.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;
    private UUID productId;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();

        product = Product.builder()
                .id(productId)
                .name("Logitech MX Master 3S")
                .description("Wireless ergonomic mouse")
                .price(new BigDecimal("119.99"))
                .currency("USD")
                .active(true)
                .build();
    }

    @Test
    void getAllProducts_shouldReturnAllProducts() {
        when(productRepository.findAll()).thenReturn(List.of(product));

        List<ProductResponse> result = productService.getAllProducts();

        assertEquals(1, result.size());
        assertEquals(productId, result.get(0).id());
        assertEquals("Logitech MX Master 3S", result.get(0).name());

        verify(productRepository).findAll();
    }

    @Test
    void getActiveProducts_shouldReturnOnlyActiveProducts() {
        when(productRepository.findAllByActiveTrue())
                .thenReturn(List.of(product));

        List<ProductResponse> result = productService.getActiveProducts();

        assertEquals(1, result.size());
        assertTrue(result.get(0).active());

        verify(productRepository).findAllByActiveTrue();
    }

    @Test
    void getProductById_shouldReturnProductWhenItExists() {
        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        ProductResponse result = productService.getProductById(productId);

        assertEquals(productId, result.id());
        assertEquals("Logitech MX Master 3S", result.name());
        assertEquals(new BigDecimal("119.99"), result.price());
    }

    @Test
    void getProductById_shouldThrowWhenProductDoesNotExist() {
        when(productRepository.findById(productId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(productId)
        );
    }

    @Test
    void createProduct_shouldSaveProduct() {
        ProductRequest request = new ProductRequest(
                "Keyboard",
                "Mechanical keyboard",
                new BigDecimal("89.99"),
                "usd"
        );

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> {
                    Product saved = invocation.getArgument(0);
                    saved.setId(productId);
                    return saved;
                });

        ProductResponse result = productService.createProduct(request);

        assertEquals(productId, result.id());
        assertEquals("Keyboard", result.name());
        assertEquals("USD", result.currency());
        assertTrue(result.active());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void updateProduct_shouldUpdateExistingProduct() {
        ProductRequest request = new ProductRequest(
                "Updated Logitech",
                "Updated description",
                new BigDecimal("129.99"),
                "eur"
        );

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse result =
                productService.updateProduct(productId, request);

        assertEquals("Updated Logitech", result.name());
        assertEquals("EUR", result.currency());
        assertEquals(new BigDecimal("129.99"), result.price());
        assertTrue(result.active());
    }

    @Test
    void deactivateProduct_shouldSetActiveToFalse() {
        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        productService.deactivateProduct(productId);

        assertFalse(product.isActive());
        verify(productRepository).save(product);
    }

    @Test
    void activateProduct_shouldSetActiveToTrue() {
        product.setActive(false);

        when(productRepository.findById(productId))
                .thenReturn(Optional.of(product));

        productService.activateProduct(productId);

        assertTrue(product.isActive());
        verify(productRepository).save(product);
    }

    @Test
    void getCheckoutDetails_shouldReturnActiveAndNotFoundProducts() {
        UUID missingId = UUID.randomUUID();

        CheckoutDetailsRequest request = new CheckoutDetailsRequest(
                List.of(
                        new CheckoutDetailsRequest.Item(productId, 2),
                        new CheckoutDetailsRequest.Item(missingId, 1)
                )
        );

        when(productRepository.findAllById(any()))
                .thenReturn(List.of(product));

        List<CheckoutProductResponse> result =
                productService.getCheckoutDetails(request);

        assertEquals(2, result.size());

        assertEquals("ACTIVE", result.get(0).status());
        assertEquals(2, result.get(0).quantity());

        assertEquals("NOT_FOUND", result.get(1).status());
        assertNull(result.get(1).name());
    }

    @Test
    void getCheckoutDetails_shouldReturnInactiveForDeactivatedProduct() {
        product.setActive(false);

        CheckoutDetailsRequest request = new CheckoutDetailsRequest(
                List.of(
                        new CheckoutDetailsRequest.Item(productId, 1)
                )
        );

        when(productRepository.findAllById(any()))
                .thenReturn(List.of(product));

        List<CheckoutProductResponse> result =
                productService.getCheckoutDetails(request);

        assertEquals("INACTIVE", result.get(0).status());
    }
}