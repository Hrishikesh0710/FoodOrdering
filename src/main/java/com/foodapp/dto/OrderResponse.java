package com.foodapp.dto;

import com.foodapp.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
public class OrderResponse {
    private Long orderId;
    private Double totalAmount;
    private OrderStatus status;
    private LocalDateTime orderTime;
    private List<OrderItemResponse> items;
}
