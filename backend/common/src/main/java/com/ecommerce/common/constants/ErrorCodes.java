package com.ecommerce.common.constants;

public final class ErrorCodes {

    public static final int INVALID_PARAMETER = 10001;
    public static final int MISSING_PARAMETER = 10002;
    public static final int USER_NOT_FOUND = 20001;
    public static final int USER_DISABLED = 20002;
    public static final int INVALID_PASSWORD = 20003;
    public static final int TOKEN_EXPIRED = 20004;
    public static final int TOKEN_INVALID = 20005;
    public static final int ADDRESS_NOT_FOUND = 20006;
    public static final int PRODUCT_NOT_FOUND = 30001;
    public static final int ORDER_NOT_FOUND = 40001;
    public static final int PAYMENT_NOT_FOUND = 50001;

    private ErrorCodes() {
    }
}
