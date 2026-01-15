package com.foodapp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderItemResponse {
    private String itemName;
    private Integer quantity;
    private Double price;
}
