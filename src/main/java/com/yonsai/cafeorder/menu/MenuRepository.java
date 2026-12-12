package com.yonsai.cafeorder.menu;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

// 구현 코드 없이 인터페이스만 만들면 save, findById, findAll 등을 스프링이 만들어줌
public interface MenuRepository extends JpaRepository<Menu, Long>{

  // 메서드 이름만으로 쿼리 생성: WHERE available = true
  List<Menu> findByAvailableTrue();
}
