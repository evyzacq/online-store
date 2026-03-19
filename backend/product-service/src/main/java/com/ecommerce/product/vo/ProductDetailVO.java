package com.ecommerce.product.vo;

import java.math.BigDecimal;
import java.util.List;

public record ProductDetailVO(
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
        String mainImage,
        List<String> images,
        String description,
        String detail,
        List<SkuVO> skus,
        List<ProductDetailVO> relatedProducts) {

    public record SkuVO(Long id, String desc, int stock, BigDecimal price) {
    }
}
