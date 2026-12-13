package com.yonsai.cafeorder.menu;

// 클라이언트에게 내려주는 메뉴 정보 (Entity를 직접 노출하지 않고 필요한 값만 담음)
public record MenuResponse(Long id, String name, int price, int stock, boolean available) {

  // Entity -> Response 변환
  public static MenuResponse from(Menu menu){
    return new MenuResponse(menu.getId(), menu.getName(), menu.getPrice(), menu.getStock(), menu.isAvailable());
  }
}
