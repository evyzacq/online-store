package com.ecommerce.order.service.impl;

import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.CartQuantityUpdateRequest;
import com.ecommerce.order.dto.CreateOrderRequest;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class InMemoryOrderServiceTest {

    private final InMemoryOrderService service = new InMemoryOrderService();

    @Test
    void cartAndOrderFlowWorks() {
        var item = service.addCartItem(new CartItemRequest(
                1L,
                1001L,
                10011L,
                "Aurora Silk",
                "hero.jpg",
                "Ivory / M",
                1,
                16800D));

        assertThat(service.listCartItems(1L)).hasSize(1);

        service.updateCartItem(item.id(), new CartQuantityUpdateRequest(1L, 2));

        var order = service.createOrder(new CreateOrderRequest(
                1L,
                10L,
                "wechat",
                "please pack carefully",
                java.util.List.of(new CreateOrderRequest.OrderItemRequest(
                        1001L,
                        10011L,
                        "Aurora Silk",
                        "hero.jpg",
                        "Ivory / M",
                        2,
                        16800D))));

        assertThat(order.payAmount()).isGreaterThan(0D);
        assertThat(service.listOrders(1L)).hasSize(1);
        assertThat(service.cancelOrder(1L, order.id()).status()).isEqualTo("CANCELLED");
    }

    @Test
    void deletingCartItemRemovesIt() {
        var item = service.addCartItem(new CartItemRequest(2L, 1002L, 10021L, "Roseline Lace", "hero.jpg", "Pure White / S", 1, 21800D));
        service.deleteCartItem(2L, item.id());
        assertThat(service.listCartItems(2L)).isEmpty();
    }
}
