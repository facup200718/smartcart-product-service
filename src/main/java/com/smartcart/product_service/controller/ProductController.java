package com.smartcart.product_service.controller;

import com.smartcart.product_service.dto.request.CheckoutDetailsRequest;
import com.smartcart.product_service.dto.request.ProductRequest;
import com.smartcart.product_service.dto.response.CheckoutProductResponse;
import com.smartcart.product_service.dto.response.ProductResponse;
import com.smartcart.product_service.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(
        name = "Products",
        description = "Product catalog management and checkout information"
)
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(
            summary = "Get all products",
            description = "Retrieves all products, including inactive products."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Products retrieved successfully"
    )
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/active")
    @Operation(
            summary = "Get active products",
            description = "Retrieves only products that are currently active."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Active products retrieved successfully"
    )
    public List<ProductResponse> getActiveProducts() {
        return productService.getActiveProducts();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get product by ID",
            description = "Retrieves a product using its UUID."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product found"),
            @ApiResponse(responseCode = "400", description = "Invalid UUID"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ProductResponse getProductById(
            @Parameter(description = "Product UUID", required = true)
            @PathVariable UUID id
    ) {
        return productService.getProductById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create product",
            description = "Creates a new product in the catalog."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Product created"),
            @ApiResponse(responseCode = "400", description = "Invalid product data")
    })
    public ProductResponse createProduct(
            @Valid @RequestBody ProductRequest request
    ) {
        return productService.createProduct(request);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update product",
            description = "Updates product information. Activation status is managed separately."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Product updated"),
            @ApiResponse(responseCode = "400", description = "Invalid product data or UUID"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public ProductResponse updateProduct(
            @Parameter(description = "Product UUID", required = true)
            @PathVariable UUID id,
            @Valid @RequestBody ProductRequest request
    ) {
        return productService.updateProduct(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Deactivate product",
            description = "Marks a product as inactive."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Product deactivated"),
            @ApiResponse(responseCode = "400", description = "Invalid UUID"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public void deactivateProduct(
            @Parameter(description = "Product UUID", required = true)
            @PathVariable UUID id
    ) {
        productService.deactivateProduct(id);
    }

    @PostMapping("/checkout-details")
    @Operation(
            summary = "Get checkout product details",
            description = """
                    Retrieves current product information for checkout.
                    Each item includes its status: ACTIVE, INACTIVE or NOT_FOUND.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Checkout details retrieved"),
            @ApiResponse(responseCode = "400", description = "Invalid checkout request")
    })
    public List<CheckoutProductResponse> getCheckoutDetails(
            @Valid @RequestBody CheckoutDetailsRequest request
    ) {
        return productService.getCheckoutDetails(request);
    }

    @PatchMapping("/{id}/activate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Activate product",
            description = "Marks a product as active."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Product activated"),
            @ApiResponse(responseCode = "400", description = "Invalid UUID"),
            @ApiResponse(responseCode = "404", description = "Product not found")
    })
    public void activateProduct(
            @Parameter(description = "Product UUID", required = true)
            @PathVariable UUID id
    ) {
        productService.activateProduct(id);
    }
}