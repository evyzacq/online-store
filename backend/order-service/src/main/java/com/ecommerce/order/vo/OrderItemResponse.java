package com.ecommerce.order.vo;

public record OrderItemResponse(
        Long productId,
        Long skuId,
        String productName,
        String productImage,
        String skuDescription,
        Integer quantity,
        Double price,
        Double subtotal) {
}
