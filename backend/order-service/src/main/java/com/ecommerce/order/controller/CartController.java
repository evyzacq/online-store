package com.ecommerce.order.controller;

import com.ecommerce.common.response.ApiResponse;
import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.CartQuantityUpdateRequest;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.order.vo.CartItemResponse;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    private final OrderService orderService;

    public CartController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/items")
    public ApiResponse<CartItemResponse> addItem(@RequestBody CartItemRequest request) {
        return ApiResponse.success(orderService.addCartItem(request));
    }

    @GetMapping
    public ApiResponse<List<CartItemResponse>> getCart(@RequestParam Long userId) {
        return ApiResponse.success(orderService.listCartItems(userId));
    }

    @PutMapping("/items/{id}")
    public ApiResponse<CartItemResponse> updateItem(@PathVariable Long id, @RequestBody CartQuantityUpdateRequest request) {
        return ApiResponse.success(orderService.updateCartItem(id, request));
    }

    @DeleteMapping("/items/{id}")
    public ApiResponse<Void> deleteItem(@PathVariable Long id, @RequestParam Long userId) {
        orderService.deleteCartItem(userId, id);
        return ApiResponse.success("Deleted", null);
    }
}
