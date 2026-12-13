package com.yonsai.cafeorder.menu;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController     // 반환값을 JSON으로 응답
@RequiredArgsConstructor
public class MenuController {
  
  private final MenuService menuService;

  // 메뉴 목록(누구나)
  @GetMapping("/menus")
  public List<MenuResponse> list() {
    return menuService.findAvailable();
  }

  // 메뉴 등록(직원) -> 201 Created
  @PostMapping("/staff/menus")
  public ResponseEntity<MenuResponse> create(@RequestBody MenuRequest req){
    return ResponseEntity.status(HttpStatus.CREATED).body(menuService.create(req));
  }

  // 메뉴 수정(직원)
  @PutMapping("/staff/menus/{id}")
  public MenuResponse update(@PathVariable Long id, @RequestBody MenuRequest req){
    return menuService.update(id, req);
  }
}
