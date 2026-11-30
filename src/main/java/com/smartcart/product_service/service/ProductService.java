package com.smartcart.product_service.service;

import com.smartcart.product_service.dto.request.CheckoutDetailsRequest;
import com.smartcart.product_service.dto.request.ProductRequest;
import com.smartcart.product_service.dto.response.CheckoutProductResponse;
import com.smartcart.product_service.dto.response.ProductResponse;
import com.smartcart.product_service.entity.Product;
import com.smartcart.product_service.exception.ResourceNotFoundException;
import com.smartcart.product_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ProductResponse> getActiveProducts() {
        return productRepository.findAllByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ProductResponse getProductById(UUID id) {
        Product product = findProductOrThrow(id);
        return toResponse(product);
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Product product = Product.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .currency(request.currency().toUpperCase())
                .active(true)
                .build();

        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateProduct(UUID id, ProductRequest request) {
        Product product = findProductOrThrow(id);

        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCurrency(request.currency().toUpperCase());

        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void deactivateProduct(UUID id) {
        Product product = findProductOrThrow(id);

        product.setActive(false);
        productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public List<CheckoutProductResponse> getCheckoutDetails(
            CheckoutDetailsRequest request
    ) {
        List<UUID> productIds = request.items()
                .stream()
                .map(CheckoutDetailsRequest.Item::productId)
                .distinct()
                .toList();

        Map<UUID, Product> products = productRepository.findAllById(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        return request.items()
                .stream()
                .map(item -> {
                    Product product = products.get(item.productId());

                    if (product == null) {
                        return new CheckoutProductResponse(
                                item.productId(),
                                null,
                                null,
                                null,
                                item.quantity(),
                                "NOT_FOUND"
                        );
                    }

                    return new CheckoutProductResponse(
                            product.getId(),
                            product.getName(),
                            product.getPrice(),
                            product.getCurrency(),
                            item.quantity(),
                            product.isActive() ? "ACTIVE" : "INACTIVE"
                    );
                })
                .toList();
    }

    private Product findProductOrThrow(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found: " + id)
                );
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCurrency(),
                product.isActive()
        );
    }

    @Transactional
    public void activateProduct(UUID id) {
        Product product = findProductOrThrow(id);

        product.setActive(true);
        productRepository.save(product);
    }
}