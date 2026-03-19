package com.ecommerce.order.vo;

public record CartItemResponse(
        Long id,
        Long productId,
        Long skuId,
        String productName,
        String productImage,
        String skuDescription,
        Integer quantity,
        Double price,
        Boolean selected) {
}
