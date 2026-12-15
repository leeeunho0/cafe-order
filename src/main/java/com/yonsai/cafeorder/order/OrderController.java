package com.yonsai.cafeorder.order;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> create(@RequestBody OrderRequest req, HttpSession session) {
        Long memberId = LoginCheck.requireLogin(session);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.order(memberId, req));
    }

    // 추가: 내 주문 목록
    @GetMapping("/orders")
    public List<OrderResponse> myOrders(HttpSession session) {
        Long memberId = LoginCheck.requireLogin(session);   // 로그인 안 했으면 401
        return orderService.findMyOrders(memberId);
    }

    // 추가: 주문 상세 (/orders/3 의 3이 id로 들어옴)
    @GetMapping("/orders/{id}")
    public OrderResponse detail(@PathVariable Long id, HttpSession session) {
        Long memberId = LoginCheck.requireLogin(session);
        return orderService.findOne(memberId, id);
    }
}