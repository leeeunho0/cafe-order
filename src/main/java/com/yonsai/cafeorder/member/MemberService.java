package com.yonsai.cafeorder.member;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.yonsai.cafeorder.exception.BusinessException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MemberService {
  
  private final MemberRepository memberRepository;
  private final PasswordEncoder passwordEncoder;      // SecurityConfig에서 만든 BCrypt Bean

  // 회원가입
  public MemberResponse signup(SignupRequest req){
    if (req.username() == null || req.username().isBlank()){
      throw new BusinessException(HttpStatus.BAD_REQUEST, "아이디를 입력하세요");
    }
    if (req.password() == null || req.password().length() < 4){
      throw new BusinessException(HttpStatus.BAD_REQUEST, "비밀번호는 4자 이상이어야 합니다.");
    }
    if (memberRepository.existsByUsername(req.username())){
      throw new BusinessException(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다.");
    }
    // 비밀번호를 암호화해서 저장 (원문은 DB에 남기지 않음)
    String encoded = passwordEncoder.encode(req.password());
    Member member = new Member(req.username(), encoded, req.name(), Member.USER);
    memberRepository.save(member);
    return MemberResponse.from(member);
  }

  // 로그인 검증 -> 성공하면 Member 반환 (세션 저장은 Controller에서)
  public Member login(LoginRequest req){
    Member member = memberRepository.findByUsername(req.username())
          .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 들렸습니다."));
    // matches(입력 원문, 저장된 암호문) : 암호화된 값끼리 직접 비교하지 않음
    if (!passwordEncoder.matches(req.password(), member.getPassword())){
      throw new BusinessException(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 틀렸습니다.");
    }
     return member;
  }

  // 내 정보 조회
  public MemberResponse findById(Long id){
    Member member = memberRepository.findById(id)
            .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "회원을 찾을 수 없습니다."));
    return MemberResponse.from(member);
  }
}
