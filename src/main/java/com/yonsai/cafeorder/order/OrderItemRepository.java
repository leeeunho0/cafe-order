package com.yonsai.cafeorder.order;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

  // OrderItem.order.id 기준 조회 -> WHERE order_id = ?
  // Order 안에 List를 두지 않고, 항목은 이 메서드로 따로 조회
  List<OrderItem> findByOrderId(Long orderId);
}
