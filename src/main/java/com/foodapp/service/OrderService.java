package com.foodapp.service;

import com.foodapp.dto.OrderItemResponse;
import com.foodapp.dto.OrderResponse;
import com.foodapp.entity.*;
import com.foodapp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponse placeOrder(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<CartItem> cartItems = cartItemRepository.findByUser(user);

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        double totalAmount = cartItems.stream()
                .mapToDouble(ci -> ci.getMenuItem().getPrice() * ci.getQuantity())
                .sum();

        Order order = Order.builder()
                .user(user)
                .totalAmount(totalAmount)
                .status(OrderStatus.PLACED)
                .orderTime(LocalDateTime.now())
                .build();

        Order savedOrder = orderRepository.save(order);

        List<OrderItem> orderItems = cartItems.stream()
                .map(ci -> OrderItem.builder()
                        .order(savedOrder)
                        .menuItem(ci.getMenuItem())
                        .quantity(ci.getQuantity())
                        .price(ci.getMenuItem().getPrice())
                        .build())
                .toList();

        savedOrder.setOrderItems(orderItems);

        List<OrderItemResponse> itemResponses = orderItems.stream()
                .map(oi -> new OrderItemResponse(
                        oi.getMenuItem().getName(),
                        oi.getQuantity(),
                        oi.getPrice()
                ))
                .toList();

        cartItemRepository.deleteByUser(user);

        return new OrderResponse(
                savedOrder.getId(),
                savedOrder.getTotalAmount(),
                savedOrder.getStatus(),
                savedOrder.getOrderTime(),
                itemResponses
        );
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderRepository.findByUserWithItems(user).stream()
                .map(order -> new OrderResponse(
                        order.getId(),
                        order.getTotalAmount(),
                        order.getStatus(),
                        order.getOrderTime(),
                        order.getOrderItems().stream()
                                .map(oi -> new OrderItemResponse(
                                        oi.getMenuItem().getName(),
                                        oi.getQuantity(),
                                        oi.getPrice()
                                ))
                                .toList()
                ))
                .toList();
    }

}
