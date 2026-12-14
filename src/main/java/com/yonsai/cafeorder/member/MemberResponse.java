package com.yonsai.cafeorder.member;

// 응답에는 비밀번호를 절대 넣지 않음
public record MemberResponse(Long id, String username, String name, String role) {

  public static MemberResponse from(Member m){
    return new MemberResponse(m.getId(), m.getUsername(), m.getName(), m.getRole());
  }
}
