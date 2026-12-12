package com.yonsai.cafeorder.exception;

// 에러가 났을 때 클라이언트에게 내려주는 JSON 형태
public record ErrorResponse(int status, String message) {
}
