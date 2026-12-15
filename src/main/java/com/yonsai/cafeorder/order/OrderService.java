package com.yonsai.cafeorder.order;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.yonsai.cafeorder.discount.DiscountPolicy;       // 추가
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
    private final DiscountPolicy discountPolicy;   // 추가: interface 타입으로 주입 → @Primary인 RateDiscountPolicy가 들어옴

    // ===== 주문 생성 =====
    @Transactional
    public OrderResponse order(Long memberId, OrderRequest req) {

        if (req.items() == null || req.items().isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "주문할 메뉴를 선택하세요.");
        }
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "회원 정보를 찾을 수 없습니다."));

        // 1단계: 검증 + 합계 (DB는 아직 안 바뀜)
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

        // 수정: 할인 0 고정 → 할인 정책으로 계산
        int discount = discountPolicy.discount(total);   // 어떤 정책인지는 Service가 몰라도 됨
        Order order = orderRepository.save(new Order(member, total, discount));

        // 2단계: 저장 + 재고 차감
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

    // ===== 추가: 내 주문 목록 (최신순) =====
    @Transactional
    public List<OrderResponse> findMyOrders(Long memberId) {
        List<Order> orders = orderRepository.findByMemberIdOrderByCreatedAtDesc(memberId);
        List<OrderResponse> result = new ArrayList<>();
        for (Order order : orders) {
            result.add(toResponse(order));   // 주문마다 항목까지 채워서 응답으로 변환
        }
        return result;
    }

    // ===== 추가: 주문 상세 =====
    @Transactional
    public OrderResponse findOne(Long memberId, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "주문을 찾을 수 없습니다."));

        // 남의 주문은 볼 수 없음: 로그인은 했지만 권한 없음 → 403
        if (!order.getMember().getId().equals(memberId)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "본인의 주문만 조회할 수 있습니다.");
        }
        return toResponse(order);
    }

    // ===== 추가: Order → OrderResponse 변환 (주문 항목 조회 포함) =====
    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = new ArrayList<>();
        for (OrderItem oi : orderItemRepository.findByOrderId(order.getId())) {
            // oi.getMenu()는 LAZY라 이 시점(@Transactional 안)에 메뉴를 조회함
            items.add(new OrderItemResponse(oi.getMenu().getName(), oi.getQuantity(), oi.getPrice()));
        }
        return new OrderResponse(order.getId(), order.getStatus(), order.getTotalPrice(),
                order.getDiscountAmount(), order.getFinalPrice(), order.getCreatedAt(), items);
    }
}