package com.ecommerce.payment.dto;

public record CreatePaymentRequest(
        String orderNo,
        Long userId,
        Double amount,
        String payType) {
}
