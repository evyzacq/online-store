package com.ecommerce.order.service;

import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.CartQuantityUpdateRequest;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.vo.CartItemResponse;
import com.ecommerce.order.vo.OrderResponse;
import java.util.List;

public interface OrderService {

    CartItemResponse addCartItem(CartItemRequest request);

    List<CartItemResponse> listCartItems(Long userId);

    CartItemResponse updateCartItem(Long itemId, CartQuantityUpdateRequest request);

    void deleteCartItem(Long userId, Long itemId);

    OrderResponse createOrder(CreateOrderRequest request);

    List<OrderResponse> listOrders(Long userId);

    OrderResponse getOrder(Long userId, Long orderId);

    OrderResponse cancelOrder(Long userId, Long orderId);
}
