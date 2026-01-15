package com.foodapp.dto;

import lombok.Data;

@Data
public class CartRequest {
    private Long menuItemId;
    private Integer quantity;
}
