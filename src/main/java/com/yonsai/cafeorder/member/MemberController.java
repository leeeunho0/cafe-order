package com.yonsai.cafeorder.member;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/members")   // 이 클래스의 모든 주소 앞에 /members가 붙음
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    // 회원가입 → 201
    @PostMapping("/signup")
    public ResponseEntity<MemberResponse> signup(@RequestBody SignupRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.signup(req));
    }

    // 로그인: 성공하면 세션에 회원 정보 저장 (브라우저에는 JSESSIONID 쿠키가 전달됨)
    @PostMapping("/login")
    public MemberResponse login(@RequestBody LoginRequest req, HttpSession session) {
        Member member = memberService.login(req);
        session.setAttribute(LoginCheck.LOGIN_ID, member.getId());
        session.setAttribute(LoginCheck.LOGIN_ROLE, member.getRole());
        return MemberResponse.from(member);
    }

    // 로그아웃: 세션을 통째로 무효화
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.noContent().build();   // 204
    }

    // 내 정보: 로그인한 사람만
    @GetMapping("/me")
    public MemberResponse me(HttpSession session) {
        Long id = LoginCheck.requireLogin(session);
        return memberService.findById(id);
    }
}