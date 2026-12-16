package com.yonsai.cafeorder.order;

// 직원이 보내는 상태 변경 요청: {"status":"PREPARING"}
public record StatusRequest(String status) {
}
