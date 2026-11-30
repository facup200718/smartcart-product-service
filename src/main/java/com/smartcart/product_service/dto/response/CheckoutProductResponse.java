package com.smartcart.product_service.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

public record CheckoutProductResponse(
        UUID productId,
        String name,
        BigDecimal unitPrice,
        String currency,
        int quantity,
        String status
) {}