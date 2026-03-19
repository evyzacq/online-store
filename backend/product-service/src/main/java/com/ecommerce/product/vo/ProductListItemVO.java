package com.ecommerce.product.vo;

import java.math.BigDecimal;

public record ProductListItemVO(
        Long id,
        String name,
        String subtitle,
        Long categoryId,
        String categoryName,
        String brandName,
        BigDecimal price,
        BigDecimal originalPrice,
        int stock,
        int sales,
        String mainImage) {
}
