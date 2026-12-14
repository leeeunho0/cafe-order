package com.yonsai.cafeorder.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.yonsai.cafeorder.member.Member;
import com.yonsai.cafeorder.member.MemberRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    // 서버 시작 직후 한 번 실행: 직원 계정이 없으면 만든다
    @Override
    public void run(String... args) {
        if (!memberRepository.existsByUsername("staff")) {
            memberRepository.save(new Member("staff", passwordEncoder.encode("staff1234"), "직원", Member.STAFF));
        }
    }
}