package com.ecommerce.order.dto;

public record CartItemRequest(
        Long userId,
        Long productId,
        Long skuId,
        String productName,
        String productImage,
        String skuDescription,
        Integer quantity,
        Double price) {
}
