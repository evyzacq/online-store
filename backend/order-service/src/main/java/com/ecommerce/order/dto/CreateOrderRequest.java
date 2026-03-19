package com.ecommerce.order.dto;

import java.util.List;

public record CreateOrderRequest(
        Long userId,
        Long addressId,
        String paymentMethod,
        String note,
        List<OrderItemRequest> items) {

    public record OrderItemRequest(
            Long productId,
            Long skuId,
            String productName,
            String productImage,
            String skuDescription,
            Integer quantity,
            Double price) {
    }
}
