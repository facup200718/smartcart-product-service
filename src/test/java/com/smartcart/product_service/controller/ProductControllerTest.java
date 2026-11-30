
package com.smartcart.product_service.controller;

import com.smartcart.product_service.dto.request.ProductRequest;
import com.smartcart.product_service.dto.response.ProductResponse;
import com.smartcart.product_service.exception.GlobalExceptionHandler;
import com.smartcart.product_service.exception.ResourceNotFoundException;
import com.smartcart.product_service.service.ProductService;
import tools.jackson.databind.ObjectMapper;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    @Test
    void getAllProducts_shouldReturn200() throws Exception {
        when(productService.getAllProducts()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void getProductById_shouldReturn200() throws Exception {
        UUID id = UUID.randomUUID();

        when(productService.getProductById(id)).thenReturn(
                new ProductResponse(
                        id, "Logitech MX Master 3S",
                        "Wireless mouse", new BigDecimal("119.99"),
                        "USD", true
                )
        );

        mockMvc.perform(get("/api/v1/products/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Logitech MX Master 3S"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void getProductById_shouldReturn404WhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();

        when(productService.getProductById(id))
                .thenThrow(new ResourceNotFoundException("Product not found"));

        mockMvc.perform(get("/api/v1/products/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProductById_shouldReturn400ForInvalidUuid() throws Exception {
        mockMvc.perform(get("/api/v1/products/abc123"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createProduct_shouldReturn201() throws Exception {
        ProductRequest request = new ProductRequest(
                "Keyboard", "Mechanical keyboard",
                new BigDecimal("89.99"), "USD"
        );

        UUID id = UUID.randomUUID();

        when(productService.createProduct(any(ProductRequest.class)))
                .thenReturn(new ProductResponse(
                        id, "Keyboard", "Mechanical keyboard",
                        new BigDecimal("89.99"), "USD", true
                ));

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void createProduct_shouldReturn400ForInvalidRequest() throws Exception {
        String invalidRequest = """
                {
                    "name": "",
                    "description": "Test",
                    "price": -10,
                    "currency": "US"
                }
                """;

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors").exists());
    }

    @Test
    void deactivateProduct_shouldReturn204() throws Exception {
        UUID id = UUID.randomUUID();

        doNothing().when(productService).deactivateProduct(id);

        mockMvc.perform(patch("/api/v1/products/{id}/deactivate", id))
                .andExpect(status().isNoContent());

        verify(productService).deactivateProduct(id);
    }

    @Test
    void activateProduct_shouldReturn204() throws Exception {
        UUID id = UUID.randomUUID();

        doNothing().when(productService).activateProduct(id);

        mockMvc.perform(patch("/api/v1/products/{id}/activate", id))
                .andExpect(status().isNoContent());

        verify(productService).activateProduct(id);
    }
}