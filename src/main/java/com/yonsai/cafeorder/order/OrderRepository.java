package com.yonsai.cafeorder.order;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // 6일차: 내 주문 최신순
    List<Order> findByMemberIdOrderByCreatedAtDesc(Long memberId);

    // 추가: 전체 주문 최신순 (조건 없이 정렬만: find + By + OrderBy...)
    List<Order> findAllByOrderByCreatedAtDesc();
}