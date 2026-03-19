package com.ecommerce.payment.dto;

public record PaymentCallbackRequest(
        String paymentNo,
        String orderNo,
        String transactionId,
        String status,
        Double amount) {
}
