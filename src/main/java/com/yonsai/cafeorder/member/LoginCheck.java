package com.yonsai.cafeorder.member;

import org.springframework.http.HttpStatus;

import com.yonsai.cafeorder.exception.BusinessException;

import jakarta.servlet.http.HttpSession;

public class LoginCheck {

    // 세션에 저장하는 키 이름
    public static final String LOGIN_ID = "loginId";
    public static final String LOGIN_ROLE = "loginRole";

    // 로그인 확인: 안 했으면 401, 했으면 회원 id 반환
    public static Long requireLogin(HttpSession session) {
        Long id = (Long) session.getAttribute(LOGIN_ID);
        if (id == null) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다.");
        }
        return id;
    }

    // 직원 확인: 로그인은 했지만 직원이 아니면 403
    public static void requireStaff(HttpSession session) {
        requireLogin(session);
        String role = (String) session.getAttribute(LOGIN_ROLE);
        if (!Member.STAFF.equals(role)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "직원만 접근할 수 있습니다.");
        }
    }
}