package com.yonsai.cafeorder.order;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yonsai.cafeorder.member.LoginCheck;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class OrderController {
  
  private final OrderService orderService;

  // 주문 생성: 로그인한 회원만 -> 201
  @PostMapping("/orders")
  public ResponseEntity<OrderResponse> order(@RequestBody OrderRequest req, HttpSession session){
    Long memberId = LoginCheck.requireLogin(session);    // 안 했으면 401
    return ResponseEntity.status(HttpStatus.CREATED).body(orderService.order(memberId, req));
  }
}
