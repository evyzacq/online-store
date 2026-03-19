package com.ecommerce.payment.service.impl;

import com.ecommerce.common.constants.ErrorCodes;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.payment.dto.CreatePaymentRequest;
import com.ecommerce.payment.dto.PaymentCallbackRequest;
import com.ecommerce.payment.dto.RefundRequest;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryPaymentServiceTest {

    private final InMemoryPaymentService service = new InMemoryPaymentService();

    @Test
    void createCallbackAndRefundFlowWorks() {
        var payment = service.createPayment(new CreatePaymentRequest("WD123", 1L, 16800D, "wechat"));
        assertThat(payment.status()).isEqualTo("PENDING");

        var callback = service.callback(new PaymentCallbackRequest(
                payment.paymentNo(),
                payment.orderNo(),
                "TX-001",
                "SUCCESS",
                16800D));

        assertThat(callback.status()).isEqualTo("SUCCESS");
        assertThat(callback.transactionId()).isEqualTo("TX-001");

        var refunded = service.refund(new RefundRequest(payment.paymentNo(), payment.orderNo(), 16800D, "changed mind"));
        assertThat(refunded.status()).isEqualTo("REFUNDED");
    }

    @Test
    void missingPaymentUsesBusinessError() {
        assertThatThrownBy(() -> service.getPayment("missing"))
                .isInstanceOfSatisfying(BusinessException.class,
                        error -> assertThat(error.getCode()).isEqualTo(ErrorCodes.PAYMENT_NOT_FOUND));
    }
}
