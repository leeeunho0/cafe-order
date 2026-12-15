package com.yonsai.cafeorder.discount;

import org.springframework.stereotype.Component;

@Component      // @Primary가 없으므로 평소엔 쓰이지 않음 (갈아끼울 수 있다는 걸 보여주는 용도)
public class FixDiscountPolicy implements DiscountPolicy {
  
  private static final int MIN_AMOUNT = 10000;
  private static final int AMOUNT = 1000;

  @Override
  public int discount(int totalPrice){
    if(totalPrice < MIN_AMOUNT) return 0;
    return AMOUNT;
  }
}
