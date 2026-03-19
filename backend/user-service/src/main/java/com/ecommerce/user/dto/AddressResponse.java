package com.ecommerce.user.dto;

public record AddressResponse(
        Long id,
        Long userId,
        String receiverName,
        String phone,
        String province,
        String city,
        String district,
        String detailAddress,
        String postalCode,
        boolean isDefault) {
}
