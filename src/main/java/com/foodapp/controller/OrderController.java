package com.foodapp.controller;

import com.foodapp.dto.OrderResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import com.foodapp.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/place")
    public ResponseEntity<OrderResponse> placeOrder(Authentication authentication) {
        return ResponseEntity.ok(
                orderService.placeOrder(authentication.getName())
        );
    }

    @GetMapping("/my")
    public ResponseEntity<Page<OrderResponse>> myOrders(
            Authentication authentication,
            @PageableDefault(
                    page = 0,
                    size = 5,
                    sort = "orderTime"
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(
                orderService.getMyOrders(authentication.getName(), pageable)
        );
    } 
    
}
