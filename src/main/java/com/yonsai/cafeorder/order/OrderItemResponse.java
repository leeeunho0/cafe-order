package com.yonsai.cafeorder.order;

public record OrderItemResponse(String menuName, int quantity, int price) {
}
