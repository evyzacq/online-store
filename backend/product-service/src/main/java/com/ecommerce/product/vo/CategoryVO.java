package com.ecommerce.product.vo;

public record CategoryVO(Long id, String name, Long parentId, int level, String image) {
}
