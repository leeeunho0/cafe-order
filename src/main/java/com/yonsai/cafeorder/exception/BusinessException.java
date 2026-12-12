package com.yonsai.cafeorder.exception;

import org.springframework.http.HttpStatus;
import lombok.Getter;

@Getter   // getStatus() 자동 생성 → 핸들러에서 상태코드를 꺼내 씀
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    // 어디서든 throw new BusinessException(HttpStatus.NOT_FOUND, "메뉴가 없습니다") 로 사용
    public BusinessException(HttpStatus status, String message) {
        super(message);   // 부모(RuntimeException)에 메시지 전달
        this.status = status;
    }
}