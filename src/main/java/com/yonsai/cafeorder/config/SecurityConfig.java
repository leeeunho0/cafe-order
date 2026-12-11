package com.yonsai.cafeorder.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration    // 설정 클래스: 안의 @Bean 메서드가 반환하는 객체를 스프링이 관리
public class SecurityConfig {

  // 비밀번호 암호화 도구(회원가입 때 암호화, 로그인 때 비교)
  @Bean
  public PasswordEncoder passwordEncoder(){
    return new BCryptPasswordEncoder();
  }

  // Security 기본 동작 끄기
  // - csrf 끔: Postman으로 POST/PUT 요청을 테스트하기 위해
  // - formLogin 끔: 스프링이 기본으로 만들어 주는 로그인 페이지를 사용하지 않음
  // - permitAll: 모든 요청 허용 (권한 체크는 나중에 만드는 LoginCheck가 담당)
  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http.csrf(csrf -> csrf.disable())
        .formLogin(form -> form.disable())
        .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
    return http.build();
  }
}
