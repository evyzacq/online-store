package com.ecommerce.payment.service.impl;

import com.ecommerce.common.constants.ErrorCodes;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.payment.dto.CreatePaymentRequest;
import com.ecommerce.payment.dto.PaymentCallbackRequest;
import com.ecommerce.payment.dto.RefundRequest;
import com.ecommerce.payment.service.PaymentService;
import com.ecommerce.payment.vo.PaymentResponse;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class InMemoryPaymentService implements PaymentService {

    private final Map<String, PaymentRecord> records = new ConcurrentHashMap<>();

    @Override
    public PaymentResponse createPayment(CreatePaymentRequest request) {
        String paymentNo = "PAY" + System.currentTimeMillis();
        PaymentRecord record = new PaymentRecord(
                paymentNo,
                request.orderNo(),
                request.userId(),
                request.amount(),
                request.payType() == null || request.payType().isBlank() ? "wechat" : request.payType(),
                "PENDING",
                "https://pay.example.com/" + paymentNo,
                null);
        records.put(paymentNo, record);
        return record.toResponse();
    }

    @Override
    public PaymentResponse getPayment(String paymentNo) {
        return findRecord(paymentNo).toResponse();
    }

    @Override
    public PaymentResponse callback(PaymentCallbackRequest request) {
        PaymentRecord record = findRecord(request.paymentNo());
        record.status = request.status() == null || request.status().isBlank() ? "SUCCESS" : request.status();
        record.transactionId = request.transactionId();
        return record.toResponse();
    }

    @Override
    public PaymentResponse refund(RefundRequest request) {
        PaymentRecord record = findRecord(request.paymentNo());
        record.status = "REFUNDED";
        return record.toResponse();
    }

    private PaymentRecord findRecord(String paymentNo) {
        PaymentRecord record = records.get(paymentNo);
        if (record == null) {
            throw new BusinessException(ErrorCodes.PAYMENT_NOT_FOUND, "Payment record not found");
        }
        return record;
    }

    private static final class PaymentRecord {
        private final String paymentNo;
        private final String orderNo;
        private final Long userId;
        private final Double amount;
        private final String payType;
        private String status;
        private final String payUrl;
        private String transactionId;

        private PaymentRecord(
                String paymentNo,
                String orderNo,
                Long userId,
                Double amount,
                String payType,
                String status,
                String payUrl,
                String transactionId) {
            this.paymentNo = paymentNo;
            this.orderNo = orderNo;
            this.userId = userId;
            this.amount = amount;
            this.payType = payType;
            this.status = status;
            this.payUrl = payUrl;
            this.transactionId = transactionId;
        }

        private PaymentResponse toResponse() {
            return new PaymentResponse(paymentNo, orderNo, userId, amount, payType, status, payUrl, transactionId);
        }
    }
}
