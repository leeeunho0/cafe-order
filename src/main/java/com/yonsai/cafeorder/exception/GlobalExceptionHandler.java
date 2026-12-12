package com.yonsai.cafeorder.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice   // 모든 Controller에서 터진 예외를 여기서 한 번에 잡음
public class GlobalExceptionHandler {
  
  // BusinessException이 던져지면 이 메서드가 실행됨
  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e){
      ErrorResponse body = new ErrorResponse(e.getStatus().value(), e.getMessage());
      return ResponseEntity.status(e.getStatus()).body(body);
  }
}
