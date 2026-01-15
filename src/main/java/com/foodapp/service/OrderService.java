package com.foodapp.service;

import com.foodapp.dto.OrderItemResponse;
import com.foodapp.dto.OrderResponse;
import com.foodapp.entity.*;
import com.foodapp.exception.BadRequestException;
import com.foodapp.exception.ResourceNotFoundException;
import com.foodapp.repository.CartItemRepository;
import com.foodapp.repository.OrderRepository;
import com.foodapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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

    // ===================== PLACE ORDER =====================
    @Transactional
    public OrderResponse placeOrder(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<CartItem> cartItems = cartItemRepository.findByUser(user);

        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cart is empty");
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

        cartItemRepository.deleteByUser(user);

        return mapToOrderResponse(savedOrder);
    }

    // ===================== USER: MY ORDERS (PAGINATED) =====================
    @Transactional(readOnly = true)
    public Page<OrderResponse> getMyOrders(String email, Pageable pageable) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return orderRepository.findByUserWithItems(user, pageable)
                .map(this::mapToOrderResponse);
    }

    // ===================== ADMIN: ALL ORDERS (PAGINATED) =====================
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(Pageable pageable) {

        return orderRepository.findAllWithItems(pageable)
                .map(this::mapToOrderResponse);
    }

    // ===================== ADMIN: UPDATE STATUS =====================
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new BadRequestException("Delivered orders cannot be updated");
        }

        order.setStatus(status);
        return mapToOrderResponse(order);
    }

    // ===================== MAPPER (SINGLE RESPONSIBILITY) =====================
    private OrderResponse mapToOrderResponse(Order order) {

        return new OrderResponse(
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
        );
    }
}
