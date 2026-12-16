package com.yonsai.cafeorder.menu;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity     // 이 클래스를 DB 테이블(menu)과 연결
@Getter
@NoArgsConstructor      // JPA는 기본 생성자가 필요함
public class Menu {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)   // MySQL AUTO_INCREMENT
  private Long id;
  private String name;
  private int price;
  private int stock;          // 재고
  private boolean available;   // 판매 여부

  public Menu(String name, int price, int stock){
    this.name = name;
    this.price = price;
    this.stock = stock;
    this.available = true;
  }
  public void update(String name, int price, int stock, boolean available){
    this.name = name;
    this.price = price;
    this.stock = stock;
    this.available = available;
  }
  // 추가: 주문 수량만큼 재고 차감(검사는 Service에서 먼저함)
  public void decreaseStock(int quantity){
    this.stock -= quantity;
  }
  // 추가: 주문 취소 시 재고 복구 (decreaseStock의 반대)
  public void increaseStock(int quantity){
    this.stock += quantity;
  }
}
