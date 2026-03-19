package com.ecommerce.payment.service;

import com.ecommerce.payment.dto.CreatePaymentRequest;
import com.ecommerce.payment.dto.PaymentCallbackRequest;
import com.ecommerce.payment.dto.RefundRequest;
import com.ecommerce.payment.vo.PaymentResponse;

public interface PaymentService {

    PaymentResponse createPayment(CreatePaymentRequest request);

    PaymentResponse getPayment(String paymentNo);

    PaymentResponse callback(PaymentCallbackRequest request);

    PaymentResponse refund(RefundRequest request);
}
