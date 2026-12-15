package com.yonsai.cafeorder.discount;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component    // Spring이 객체를 만들어 관리(Bean 등록)
@Primary      // DiscountPolicy 구현체가 여러 개일 때 "이걸 기본으로 주입"
public class RateDiscountPolicy implements DiscountPolicy {
  
  private static final int MIN_AMOUNT = 10000;    // 이 금액 이상일 때만 할인
  private static final int RATE = 10;             // 10%

  @Override
  public int discount(int totalPrice){
    if (totalPrice < MIN_AMOUNT) return 0;    // 1만원 미만은 할인 없음
    return totalPrice * RATE / 100;     // 15000 -> 1500
  }
}
