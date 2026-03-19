package com.ecommerce.payment.controller;

import com.ecommerce.common.response.ApiResponse;
import com.ecommerce.payment.dto.CreatePaymentRequest;
import com.ecommerce.payment.dto.PaymentCallbackRequest;
import com.ecommerce.payment.dto.RefundRequest;
import com.ecommerce.payment.service.PaymentService;
import com.ecommerce.payment.vo.PaymentResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/create")
    public ApiResponse<PaymentResponse> create(@RequestBody CreatePaymentRequest request) {
        return ApiResponse.success(paymentService.createPayment(request));
    }

    @GetMapping("/{paymentNo}")
    public ApiResponse<PaymentResponse> getPayment(@PathVariable String paymentNo) {
        return ApiResponse.success(paymentService.getPayment(paymentNo));
    }

    @PostMapping("/callback")
    public ApiResponse<PaymentResponse> callback(@RequestBody PaymentCallbackRequest request) {
        return ApiResponse.success(paymentService.callback(request));
    }

    @PostMapping("/refund")
    public ApiResponse<PaymentResponse> refund(@RequestBody RefundRequest request) {
        return ApiResponse.success(paymentService.refund(request));
    }
}
