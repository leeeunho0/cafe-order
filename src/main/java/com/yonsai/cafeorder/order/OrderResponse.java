package com.yonsai.cafeorder.order;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, String status, int totalPrice, int discountAmount, int finalPrice, LocalDateTime createdAt, List<OrderItemResponse> items) {

}
