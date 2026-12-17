package com.yonsai.cafeorder.menu;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.yonsai.cafeorder.member.LoginCheck;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

// React(5173) 요청 허용 (자세한 설명은 MemberController 참고)
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RestController
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/menus")
    public List<MenuResponse> list() {
        return menuService.findAvailable();
    }

    @PostMapping("/staff/menus")
    public ResponseEntity<MenuResponse> create(@RequestBody MenuRequest req, HttpSession session) {
        LoginCheck.requireStaff(session);   // 추가: 직원이 아니면 401/403
        return ResponseEntity.status(HttpStatus.CREATED).body(menuService.create(req));
    }

    @PutMapping("/staff/menus/{id}")
    public MenuResponse update(@PathVariable("id") Long id, @RequestBody MenuRequest req, HttpSession session) {
        LoginCheck.requireStaff(session);   // 추가
        return menuService.update(id, req);
    }
}