package com.yonsai.cafeorder.order;

import com.yonsai.cafeorder.menu.Menu;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class OrderItem {
  
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id")
  private Order order;      // 어느 주문의 항목인지

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "menu_id")
  private Menu menu;      // 어떤 메뉴인지

  private int quantity;   // 수량
  private int price;      // 주문 당시의 단가 (나중에 메뉴 가격이 바뀌어도 유지됨)

  public OrderItem(Order order, Menu menu, int quantity, int price){
    this.order = order;
    this.menu = menu;
    this.quantity = quantity;
    this.price = price;
  }
}
