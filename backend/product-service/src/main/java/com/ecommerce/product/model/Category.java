package com.ecommerce.product.model;

public record Category(Long id, String name, Long parentId, int level, String image) {
}
