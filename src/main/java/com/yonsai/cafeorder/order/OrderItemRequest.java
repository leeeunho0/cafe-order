package com.yonsai.cafeorder.order;

public record OrderItemRequest(Long menuId, int quantity) {
}
