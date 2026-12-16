package com.yonsai.cafeorder.order;

import java.time.LocalDateTime;

import com.yonsai.cafeorder.member.Member;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "orders")     // order는 SQL 예약어(ORDER BY)라 테이블 이름을 orders로 지정
@Getter
@NoArgsConstructor
public class Order {
  
  // 상태는 enum 대신 문자열 상수로 관리
  public static final String ORDERED = "ORDERED";       // 주문 접수
  public static final String PREPARING = "PREPARING";   // 제조 중
  public static final String COMPLETED = "COMPLETED";   // 완료
  public static final String CANCELED = "CANCELED";     // 취소

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // 주문 한 건은 회원 한 명의 것 (N:1). LAZY: 필요할 때만 회원을 조회
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "member_id")     // orders 테이블의 외래키 컬럼 이름
  private Member member;

  private String status;
  private int totalPrice;         // 할인 전 합계
  private int discountAmount;     // 할인 금액 (6일차에 계산, 지금은 0)
  private int finalPrice;         // 실제 결제 금액
  private LocalDateTime createdAt;

  public Order(Member member, int totalPrice, int discountAmount){
    this.member = member;
    this.status = ORDERED;
    this.totalPrice = totalPrice;
    this.discountAmount = discountAmount;
    this.finalPrice = totalPrice - discountAmount;
    this.createdAt = LocalDateTime.now();
  }
  // 추가: 주문 취소(재고 복구는 Service가 처리)
  public void cancel(){
    this.status = CANCELED;
  }

  // 추가: 상태 변경 (허용 여부 검사는 Service가 먼저 함)
  public void changeStatus(String status){
    this.status = status;
  }
}
