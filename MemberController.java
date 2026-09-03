package com.yse.dev.member.Controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yse.dev.member.DTO.MemberDTO;
import com.yse.dev.member.Service.MemberService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody MemberDTO dto) {

        boolean isSuccess = memberService.register(dto);

        if (isSuccess) {
            return ResponseEntity.ok("회원가입 성공");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("이미 존재하는 아이디입니다.");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody MemberDTO dto) {

        boolean isSuccess =
                memberService.login(dto.getUsername(), dto.getPassword());

        if (isSuccess) {
            return ResponseEntity.ok("로그인 성공");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("다시 입력해주세요.");
        }
    }

    @GetMapping("/{username}")
    public ResponseEntity<MemberDTO> getMember(
            @PathVariable("username") String username) {

        MemberDTO member = memberService.getMember(username);

        if (member == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(member);
    }

    @PutMapping("/{username}")
    public ResponseEntity<String> updateMember(
            @PathVariable("username") String username,
            @RequestBody MemberDTO dto) {

        boolean isSuccess =
                memberService.updateMember(username, dto);

        if (isSuccess) {
            return ResponseEntity.ok("회원정보가 수정되었습니다.");
        }

        return ResponseEntity.badRequest()
                .body("회원정보 수정에 실패했습니다.");
    }

    @DeleteMapping("/{username}")
    public ResponseEntity<String> deleteMember(
            @PathVariable("username") String username) {

        boolean isSuccess =
                memberService.deleteMember(username);

        if (isSuccess) {
            return ResponseEntity.ok("회원탈퇴가 완료되었습니다.");
        }

        return ResponseEntity.badRequest()
                .body("회원탈퇴에 실패했습니다.");
    }
}
