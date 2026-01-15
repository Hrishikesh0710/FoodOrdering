package com.foodapp.controller;

import com.foodapp.dto.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import com.foodapp.dto.UpdateOrderStatusRequest;
import com.foodapp.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    // ADMIN – View all orders
    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getAllOrders(
            @PageableDefault(
                    page = 0,
                    size = 10,
                    sort = "orderTime"
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(
                orderService.getAllOrders(pageable)
        );
    }


    // ADMIN – Update order status
    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @RequestBody UpdateOrderStatusRequest request
    ) {
        return ResponseEntity.ok(
                orderService.updateOrderStatus(orderId, request.getStatus())
        );
    }
}
