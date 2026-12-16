package com.yonsai.cafeorder.member;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

// 5173(React)에서 오는 요청 허용 + 세션 쿠키(JSESSIONID) 주고받기 허용
// allowCredentials를 쓰면 origins에 "*"를 못 쓰고 정확한 주소를 적어야 한다
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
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