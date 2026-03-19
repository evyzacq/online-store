package com.ecommerce.order.vo;

import java.util.List;

public record OrderResponse(
        Long id,
        String orderNo,
        Long userId,
        String status,
        Long addressId,
        Double totalAmount,
        Double freightAmount,
        Double discountAmount,
        Double payAmount,
        String paymentMethod,
        String note,
        List<OrderItemResponse> items) {
}
