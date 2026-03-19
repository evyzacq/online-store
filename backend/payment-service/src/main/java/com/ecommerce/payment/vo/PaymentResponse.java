package com.ecommerce.payment.vo;

public record PaymentResponse(
        String paymentNo,
        String orderNo,
        Long userId,
        Double amount,
        String payType,
        String status,
        String payUrl,
        String transactionId) {
}
