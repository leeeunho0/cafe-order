package com.yonsai.cafeorder.order;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yonsai.cafeorder.member.LoginCheck;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

// React(5173) 요청 허용 (자세한 설명은 MemberController 참고)
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders")
    public ResponseEntity<OrderResponse> create(@RequestBody OrderRequest req, HttpSession session) {
        Long memberId = LoginCheck.requireLogin(session);
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.order(memberId, req));
    }

    @GetMapping("/orders")
    public List<OrderResponse> myOrders(HttpSession session) {
        Long memberId = LoginCheck.requireLogin(session);
        return orderService.findMyOrders(memberId);
    }

    @GetMapping("/orders/{id}")
    public OrderResponse detail(@PathVariable("id") Long id, HttpSession session) {
        Long memberId = LoginCheck.requireLogin(session);
        return orderService.findOne(memberId, id);
    }

    // 추가: 주문 취소 (본인, 접수 상태만)
    @PutMapping("/orders/{id}/cancel")
    public OrderResponse cancel(@PathVariable("id") Long id, HttpSession session) {
        Long memberId = LoginCheck.requireLogin(session);
        return orderService.cancel(memberId, id);
    }

    // 추가: 직원 - 전체 주문 목록
    @GetMapping("/staff/orders")
    public List<OrderResponse> allOrders(HttpSession session) {
        LoginCheck.requireStaff(session);        // 로그인 안 함 401 / 직원 아님 403
        return orderService.findAllOrders();
    }

    // 추가: 직원 - 주문 상태 변경
    @PutMapping("/staff/orders/{id}/status")
    public OrderResponse changeStatus(@PathVariable("id") Long id, @RequestBody StatusRequest req, HttpSession session) {
        LoginCheck.requireStaff(session);
        return orderService.changeStatus(id, req.status());
    }
}