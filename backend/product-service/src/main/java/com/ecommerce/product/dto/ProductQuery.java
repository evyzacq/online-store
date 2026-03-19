package com.ecommerce.product.dto;

public record ProductQuery(
        int page,
        int pageSize,
        Long categoryId,
        String keyword,
        String sortBy,
        String sortOrder) {
}
