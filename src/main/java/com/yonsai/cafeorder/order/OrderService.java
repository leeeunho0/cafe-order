package com.yonsai.cafeorder.order;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.yonsai.cafeorder.discount.DiscountPolicy;
import com.yonsai.cafeorder.exception.BusinessException;
import com.yonsai.cafeorder.member.Member;
import com.yonsai.cafeorder.member.MemberRepository;
import com.yonsai.cafeorder.menu.Menu;
import com.yonsai.cafeorder.menu.MenuRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final MenuRepository menuRepository;
    private final MemberRepository memberRepository;
    private final DiscountPolicy discountPolicy;

    // ===== 주문 생성 (5~6일차, 변경 없음) =====
    @Transactional
    public OrderResponse order(Long memberId, OrderRequest req) {

        if (req.items() == null || req.items().isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "주문할 메뉴를 선택하세요.");
        }
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "회원 정보를 찾을 수 없습니다."));

        List<Menu> menus = new ArrayList<>();
        int total = 0;
        for (OrderItemRequest item : req.items()) {
            if (item.quantity() <= 0) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "수량은 1개 이상이어야 합니다.");
            }
            Menu menu = menuRepository.findById(item.menuId())
                    .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "메뉴를 찾을 수 없습니다."));
            if (!menu.isAvailable()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, menu.getName() + "은(는) 주문할 수 없습니다.");
            }
            if (menu.getStock() < item.quantity()) {
                throw new BusinessException(HttpStatus.CONFLICT, menu.getName() + "의 재고가 부족합니다.");
            }
            menus.add(menu);
            total += menu.getPrice() * item.quantity();
        }

        int discount = discountPolicy.discount(total);
        Order order = orderRepository.save(new Order(member, total, discount));

        List<OrderItemResponse> itemResponses = new ArrayList<>();
        for (int i = 0; i < req.items().size(); i++) {
            OrderItemRequest item = req.items().get(i);
            Menu menu = menus.get(i);

            orderItemRepository.save(new OrderItem(order, menu, item.quantity(), menu.getPrice()));
            menu.decreaseStock(item.quantity());
            menuRepository.save(menu);

            itemResponses.add(new OrderItemResponse(menu.getName(), item.quantity(), menu.getPrice()));
        }

        return new OrderResponse(order.getId(), order.getStatus(), order.getTotalPrice(),
                order.getDiscountAmount(), order.getFinalPrice(), order.getCreatedAt(), itemResponses);
    }

    // ===== 내 주문 목록 (6일차) =====
    @Transactional
    public List<OrderResponse> findMyOrders(Long memberId) {
        List<Order> orders = orderRepository.findByMemberIdOrderByCreatedAtDesc(memberId);
        List<OrderResponse> result = new ArrayList<>();
        for (Order order : orders) {
            result.add(toResponse(order));
        }
        return result;
    }

    // ===== 주문 상세 (6일차, getOrder로 조회 부분만 바뀜) =====
    @Transactional
    public OrderResponse findOne(Long memberId, Long orderId) {
        Order order = getOrder(orderId);   // 수정: 없으면 404를 던지는 공통 메서드 사용

        if (!order.getMember().getId().equals(memberId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "본인의 주문만 조회할 수 있습니다.");
        }
        return toResponse(order);
    }

    // ===== 추가: 주문 취소 + 재고 복구 =====
    @Transactional
    public OrderResponse cancel(Long memberId, Long orderId) {
        Order order = getOrder(orderId);                                    // 없으면 404

        if (!order.getMember().getId().equals(memberId)) {                  // 남의 주문 → 403
            throw new BusinessException(HttpStatus.FORBIDDEN, "본인의 주문만 취소할 수 있습니다.");
        }
        if (!Order.ORDERED.equals(order.getStatus())) {                     // 접수 상태만 취소 가능 → 아니면 409
            throw new BusinessException(HttpStatus.CONFLICT,
                    "접수 상태의 주문만 취소할 수 있습니다. (현재: " + order.getStatus() + ")");
        }

        // 주문 항목마다 수량만큼 재고를 되돌림
        for (OrderItem oi : orderItemRepository.findByOrderId(orderId)) {
            Menu menu = oi.getMenu();
            menu.increaseStock(oi.getQuantity());
            menuRepository.save(menu);
        }
        order.cancel();                    // 상태를 CANCELED로
        orderRepository.save(order);
        return toResponse(order);
    }

    // ===== 추가: 직원 - 전체 주문 목록 =====
    @Transactional
    public List<OrderResponse> findAllOrders() {
        List<OrderResponse> result = new ArrayList<>();
        for (Order order : orderRepository.findAllByOrderByCreatedAtDesc()) {
            result.add(toResponse(order));
        }
        return result;
    }

    // ===== 추가: 직원 - 상태 변경 (ORDERED → PREPARING → COMPLETED) =====
    @Transactional
    public OrderResponse changeStatus(Long orderId, String status) {
        // 직원이 지정할 수 있는 값은 두 가지뿐 (취소는 회원 취소 API로만)
        if (!Order.PREPARING.equals(status) && !Order.COMPLETED.equals(status)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "상태는 PREPARING 또는 COMPLETED만 지정할 수 있습니다.");
        }
        Order order = getOrder(orderId);

        if (!canChange(order.getStatus(), status)) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "현재 상태(" + order.getStatus() + ")에서는 " + status + "(으)로 변경할 수 없습니다.");
        }
        order.changeStatus(status);
        orderRepository.save(order);
        return toResponse(order);
    }

    // ===== 추가: 허용되는 상태 흐름만 true =====
    private boolean canChange(String from, String to) {
        if (Order.ORDERED.equals(from)) return Order.PREPARING.equals(to);     // 접수 → 제조 중
        if (Order.PREPARING.equals(from)) return Order.COMPLETED.equals(to);   // 제조 중 → 완료
        return false;                                                          // 완료/취소는 더 못 바꿈
    }

    // ===== 추가: 주문 조회 공통 (없으면 404) =====
    private Order getOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "주문을 찾을 수 없습니다."));
    }

    // ===== Order → OrderResponse 변환 (6일차) =====
    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = new ArrayList<>();
        for (OrderItem oi : orderItemRepository.findByOrderId(order.getId())) {
            items.add(new OrderItemResponse(oi.getMenu().getName(), oi.getQuantity(), oi.getPrice()));
        }
        return new OrderResponse(order.getId(), order.getStatus(), order.getTotalPrice(),
                order.getDiscountAmount(), order.getFinalPrice(), order.getCreatedAt(), items);
    }
}