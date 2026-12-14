package com.yonsai.cafeorder.member;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;


public interface MemberRepository extends JpaRepository<Member, Long>{
  
  // 로그인할 때 아이디로 회원 조회
  Optional<Member> findByUsername(String username);
  
  // 회원가입 때 아이디 중복 검사
  boolean existsByUsername(String username);
}
