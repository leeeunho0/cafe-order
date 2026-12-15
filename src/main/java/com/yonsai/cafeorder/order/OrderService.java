package com.yonsai.cafeorder.order;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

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

  // 주문 생성: 중간에 하나라도 실패하면 전부 취소(롤백)되도록 @Transctional
  @Transactional
  public OrderResponse order(Long memberid, OrderRequest req){
    // 1) 입력 검증
    if (req.items() == null || req.items().isEmpty()){
      throw new BusinessException(HttpStatus.BAD_REQUEST, "주문할 메뉴를 선택하세요.");
    }
    Member member = memberRepository.findById(memberid)
            .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "회원 정보를 찾을 수 없습니다."));

    // 2) 항목별 검증 + 합계 계산 (아직 DB에 아무것도 바꾸지 않음)
    List<Menu> menus = new ArrayList<>();
    int total = 0;
    for (OrderItemRequest item : req.items()){
      if (item.quantity() <= 0){
        throw new BusinessException(HttpStatus.BAD_REQUEST, "수량은 1개 이상이어야 합니다.");
      }
      Menu menu = menuRepository.findById(item.menuId())
            .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "메뉴를 찾을수 없습니다."));
      if (!menu.isAvailable()){
        throw new BusinessException(HttpStatus.BAD_REQUEST, menu.getName() + "은(는) 판매 중이 아닙니다.");
      }
      if (menu.getStock() < item.quantity()){
        throw new BusinessException(HttpStatus.CONFLICT, menu.getName() + "의 재고가 부족합니다.");
      }
      menus.add(menu);
      total += menu.getPrice() * item.quantity();
    }

    // 3) 주문 저장 (할인은 6일차에 적용, 지금은 0)
    Order order = new Order(member, total, 0);
    orderRepository.save(order);      // 저장되면 order.id가 생김

    // 4) 항목 저장 + 재고 차감
    List<OrderItemResponse> itemResponses = new ArrayList<>();
    for(int i = 0; i < req.items().size(); i++){
      OrderItemRequest item = req.items().get(i);
      Menu menu = menus.get(i);
      // 주문 당시 가격(menu.getPrice())을 OrderItem에 복사해서 저장
      orderItemRepository.save(new OrderItem(order, menu, item.quantity(), menu.getPrice()));
      menu.decreaseStock(item.quantity());
      menuRepository.save(menu);    // UPDATE: 재고 반영
      itemResponses.add(new OrderItemResponse(menu.getName(), item.quantity(), menu.getPrice()));
    }

    return new OrderResponse(order.getId(), order.getStatus(), order.getTotalPrice(), order.getDiscountAmount(), order.getFinalPrice(), order.getCreatedAt(), itemResponses);
  }
}
