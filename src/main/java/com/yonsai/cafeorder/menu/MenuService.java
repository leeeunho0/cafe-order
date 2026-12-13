package com.yonsai.cafeorder.menu;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.yonsai.cafeorder.exception.BusinessException;

import lombok.RequiredArgsConstructor;

@Service        // 비즈니스 로직을 담당하는 계층
@RequiredArgsConstructor    // final 필드를 받는 생성자 자동 생성 -> 생성자 주입(DI)
public class MenuService {
  private final MenuRepository menuRepository;

  // 판매 중인 메뉴 목록
  public List<MenuResponse> findAvailable(){
    return menuRepository.findByAvailableTrue().stream()
              .map(MenuResponse::from)
              .toList();
  }

  // 메뉴 등록
  public MenuResponse create(MenuRequest req){
    validate(req);
    Menu menu = new Menu(req.name(), req.price(), req.stock());
    menuRepository.save(menu);    // INSERT
    return MenuResponse.from(menu);
  }

  // 메뉴 수정
  public MenuResponse update(Long id, MenuRequest req){
    validate(req);
    Menu menu = menuRepository.findById(id)
            .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "메뉴를 찾을 수 없습니다."));
    menu.update(req.name(), req.price(), req.stock(), req.available());
    menuRepository.save(menu);      // UPDATE (명시적으로 save 호출)
    return MenuResponse.from(menu);
  }

  // 직접 검증: 잘못된 값이면 400 에러
  private void validate(MenuRequest req){
    if (req.name() == null || req.name().isBlank()){
      throw new BusinessException(HttpStatus.BAD_REQUEST, "메뉴 이름을 입력하세요");
    }
    if (req.price() <= 0){
      throw new BusinessException(HttpStatus.BAD_REQUEST, "가격은 0보다 커야 합니다.");
    }
    if (req.stock() < 0){
      throw new BusinessException(HttpStatus.BAD_REQUEST, "재고는 0 이상이어야 합니다.");
    }
  }
}
