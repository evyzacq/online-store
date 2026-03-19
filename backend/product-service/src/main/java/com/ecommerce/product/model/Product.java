package com.ecommerce.product.model;

import java.math.BigDecimal;
import java.util.List;

public record Product(
        Long id,
        String name,
        String subtitle,
        Long categoryId,
        String categoryName,
        Long brandId,
        String brandName,
        BigDecimal price,
        BigDecimal originalPrice,
        int stock,
        int sales,
        String mainImage,
        List<String> images,
        String description,
        String detail) {
}
