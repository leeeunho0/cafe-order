package com.yonsai.cafeorder.discount;

// 할인 규칙을 "약속(interface)"으로만 정의. 구체적인 계산은 구현 클래스가 담당
public interface DiscountPolicy {
  int discount(int totalPrice);     // 합계를 받아 할인 금액을 반환
}
