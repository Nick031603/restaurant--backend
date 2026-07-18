package com.restaurant.reservation.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderFoodRequest {
    private Long customerId;
    private Long reservationId; // optional
    private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest {
        private Long menuItemId;
        private Integer quantity;
    }
}
