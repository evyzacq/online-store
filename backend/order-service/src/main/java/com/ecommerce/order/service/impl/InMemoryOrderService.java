package com.ecommerce.order.service.impl;

import com.ecommerce.common.constants.ErrorCodes;
import com.ecommerce.common.exception.BusinessException;
import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.dto.CartQuantityUpdateRequest;
import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.service.OrderService;
import com.ecommerce.order.vo.CartItemResponse;
import com.ecommerce.order.vo.OrderItemResponse;
import com.ecommerce.order.vo.OrderResponse;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class InMemoryOrderService implements OrderService {

    private final AtomicLong cartIdGenerator = new AtomicLong(2000);
    private final AtomicLong orderIdGenerator = new AtomicLong(5000);
    private final Map<Long, List<CartLine>> carts = new ConcurrentHashMap<>();
    private final Map<Long, List<OrderSnapshot>> orders = new ConcurrentHashMap<>();

    @Override
    public CartItemResponse addCartItem(CartItemRequest request) {
        Long userId = requireUserId(request.userId());
        CartLine line = new CartLine(
                cartIdGenerator.incrementAndGet(),
                request.productId(),
                request.skuId(),
                defaultText(request.productName(), "Wedding Dress"),
                defaultText(request.productImage(), "https://images.example.com/products/default.jpg"),
                defaultText(request.skuDescription(), "Ivory / M"),
                Math.max(1, Objects.requireNonNullElse(request.quantity(), 1)),
                Objects.requireNonNullElse(request.price(), 12999D),
                true);
        carts.computeIfAbsent(userId, ignored -> new ArrayList<>()).add(line);
        return line.toResponse();
    }

    @Override
    public List<CartItemResponse> listCartItems(Long userId) {
        return carts.getOrDefault(requireUserId(userId), List.of()).stream()
                .sorted(Comparator.comparing(CartLine::id).reversed())
                .map(CartLine::toResponse)
                .toList();
    }

    @Override
    public CartItemResponse updateCartItem(Long itemId, CartQuantityUpdateRequest request) {
        Long userId = requireUserId(request.userId());
        CartLine line = findCartLine(userId, itemId);
        line.quantity = Math.max(1, Objects.requireNonNullElse(request.quantity(), line.quantity));
        return line.toResponse();
    }

    @Override
    public void deleteCartItem(Long userId, Long itemId) {
        List<CartLine> lines = carts.get(requireUserId(userId));
        if (lines == null || !lines.removeIf(line -> Objects.equals(line.id(), itemId))) {
            throw new BusinessException(ErrorCodes.INVALID_PARAMETER, "Cart item not found");
        }
    }

    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {
        Long userId = requireUserId(request.userId());
        List<OrderItemResponse> items = (request.items() == null ? List.<CreateOrderRequest.OrderItemRequest>of() : request.items())
                .stream()
                .map(item -> new OrderItemResponse(
                        item.productId(),
                        item.skuId(),
                        defaultText(item.productName(), "Wedding Dress"),
                        defaultText(item.productImage(), "https://images.example.com/products/default.jpg"),
                        defaultText(item.skuDescription(), "Ivory / M"),
                        Math.max(1, Objects.requireNonNullElse(item.quantity(), 1)),
                        Objects.requireNonNullElse(item.price(), 12999D),
                        Math.max(1, Objects.requireNonNullElse(item.quantity(), 1)) * Objects.requireNonNullElse(item.price(), 12999D)))
                .collect(Collectors.toList());

        if (items.isEmpty()) {
            items = listCartItems(userId).stream()
                    .filter(CartItemResponse::selected)
                    .map(item -> new OrderItemResponse(
                            item.productId(),
                            item.skuId(),
                            item.productName(),
                            item.productImage(),
                            item.skuDescription(),
                            item.quantity(),
                            item.price(),
                            item.price() * item.quantity()))
                    .toList();
        }

        double total = items.stream().mapToDouble(OrderItemResponse::subtotal).sum();
        double freight = total >= 15000 ? 0 : 88;
        double discount = total >= 30000 ? 800 : 0;
        double payable = total + freight - discount;

        OrderSnapshot snapshot = new OrderSnapshot(
                orderIdGenerator.incrementAndGet(),
                "WD" + System.currentTimeMillis(),
                userId,
                "PENDING_PAYMENT",
                request.addressId(),
                total,
                freight,
                discount,
                payable,
                defaultText(request.paymentMethod(), "wechat"),
                defaultText(request.note(), ""),
                new ArrayList<>(items));

        orders.computeIfAbsent(userId, ignored -> new ArrayList<>()).add(0, snapshot);
        return snapshot.toResponse();
    }

    @Override
    public List<OrderResponse> listOrders(Long userId) {
        return orders.getOrDefault(requireUserId(userId), List.of()).stream()
                .map(OrderSnapshot::toResponse)
                .toList();
    }

    @Override
    public OrderResponse getOrder(Long userId, Long orderId) {
        return findOrder(requireUserId(userId), orderId).toResponse();
    }

    @Override
    public OrderResponse cancelOrder(Long userId, Long orderId) {
        OrderSnapshot order = findOrder(requireUserId(userId), orderId);
        order.status = "CANCELLED";
        return order.toResponse();
    }

    private Long requireUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new BusinessException(ErrorCodes.INVALID_PARAMETER, "userId is required");
        }
        return userId;
    }

    private CartLine findCartLine(Long userId, Long itemId) {
        return carts.getOrDefault(userId, List.of()).stream()
                .filter(line -> Objects.equals(line.id(), itemId))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCodes.INVALID_PARAMETER, "Cart item not found"));
    }

    private OrderSnapshot findOrder(Long userId, Long orderId) {
        return orders.getOrDefault(userId, List.of()).stream()
                .filter(order -> Objects.equals(order.id(), orderId))
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCodes.ORDER_NOT_FOUND, "Order not found"));
    }

    private String defaultText(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private static final class CartLine {
        private final Long id;
        private final Long productId;
        private final Long skuId;
        private final String productName;
        private final String productImage;
        private final String skuDescription;
        private int quantity;
        private final Double price;
        private final Boolean selected;

        private CartLine(
                Long id,
                Long productId,
                Long skuId,
                String productName,
                String productImage,
                String skuDescription,
                int quantity,
                Double price,
                Boolean selected) {
            this.id = id;
            this.productId = productId;
            this.skuId = skuId;
            this.productName = productName;
            this.productImage = productImage;
            this.skuDescription = skuDescription;
            this.quantity = quantity;
            this.price = price;
            this.selected = selected;
        }

        private Long id() {
            return id;
        }

        private CartItemResponse toResponse() {
            return new CartItemResponse(id, productId, skuId, productName, productImage, skuDescription, quantity, price, selected);
        }
    }

    private static final class OrderSnapshot {
        private final Long id;
        private final String orderNo;
        private final Long userId;
        private String status;
        private final Long addressId;
        private final Double totalAmount;
        private final Double freightAmount;
        private final Double discountAmount;
        private final Double payAmount;
        private final String paymentMethod;
        private final String note;
        private final List<OrderItemResponse> items;

        private OrderSnapshot(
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
            this.id = id;
            this.orderNo = orderNo;
            this.userId = userId;
            this.status = status;
            this.addressId = addressId;
            this.totalAmount = totalAmount;
            this.freightAmount = freightAmount;
            this.discountAmount = discountAmount;
            this.payAmount = payAmount;
            this.paymentMethod = paymentMethod;
            this.note = note;
            this.items = items;
        }

        private Long id() {
            return id;
        }

        private OrderResponse toResponse() {
            return new OrderResponse(
                    id, orderNo, userId, status, addressId, totalAmount, freightAmount, discountAmount, payAmount, paymentMethod, note, items);
        }
    }
}
