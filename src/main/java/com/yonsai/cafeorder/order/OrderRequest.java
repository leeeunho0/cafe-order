package com.yonsai.cafeorder.order;

import java.util.List;

public record OrderRequest(List<OrderItemRequest> items) {
}
