package com.yonsai.cafeorder.menu;

// 등록/수정 요청 때 클라이언트가 보내는 JSON을 담는 객체
public record MenuRequest (String name, int price, int stock, boolean available){
  
}
