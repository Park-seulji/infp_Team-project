package com.yse.dev.member.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yse.dev.member.DTO.MemberDTO;
import com.yse.dev.member.Service.MemberService;

import lombok.RequiredArgsConstructor;

@RestController// JSON/텍스트 형태의 데이터를 응답하는 컨트롤러로 등록
@RequestMapping("/api/member") // 공통 주소: http://localhost:8080/api/member
@RequiredArgsConstructor // MemberService 자동 주입 (연결)
public class MemberController {
	private final MemberService memberService;
	
	// 1. 회원가입 요청 통로 (POST /api/member/register)
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody MemberDTO dto) {
        boolean isSuccess = memberService.register(dto);
        
        if (isSuccess) {
            // 성공 시 HTTP 200 (OK)
            return ResponseEntity.ok("회원가입 성공");
        } else {
            // 중복 아이디 등으로 실패 시 HTTP 400 (Bad Request)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("이미 존재하는 아이디입니다.");
        }
    }
    
 // 2. 로그인 요청 통로 (POST /api/member/login)
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody MemberDTO dto) {
        boolean isSuccess = memberService.login(dto.getUsername(), dto.getPassword());
        
        if (isSuccess) {
            // 로그인 성공 시 HTTP 200 (OK)
            return ResponseEntity.ok("로그인 성공");
        } else {
            // 없는 아이디거나 비밀번호 불일치 시 HTTP 401 (Unauthorized)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("다시 입력해주세요.");
        }
    }
    
    
}
