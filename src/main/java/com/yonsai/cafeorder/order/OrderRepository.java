package com.yonsai.cafeorder.order;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long>{
  // 추가: 회원(member.id)의 주문을 최신순(createAt 내림차순)으로 조회
  // 메서드 이름만으로 쿼리 생성: findBy + MemberId + OrderBy + CreatedAt + Desc
  List<Order> findByMemberIdOrderByCreatedAtDesc(Long memberId);
}
