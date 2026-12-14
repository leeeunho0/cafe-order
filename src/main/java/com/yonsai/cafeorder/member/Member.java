package com.yonsai.cafeorder.member;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
public class Member {
  
  // 권한 값은 enum 대신 문자열 상수로 관리
  public static final String USER = "USER";
  public static final String STAFF = "STAFF";

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @jakarta.persistence.Column(unique = true)    // 아이디 중복 방지 (DB 제약)
  private String username;

  private String password;    // BCrypt로 암호화된 값이 저장됨
  private String name;
  private String role;      // USER 또는 STAFF

  public Member(String username, String password, String name, String role){
    this.username = username;
    this.password = password;
    this.name = name;
    this.role = role;
  }
}
