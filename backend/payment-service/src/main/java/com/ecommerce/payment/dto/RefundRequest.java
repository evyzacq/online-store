package com.ecommerce.payment.dto;

public record RefundRequest(
        String paymentNo,
        String orderNo,
        Double amount,
        String reason) {
}
