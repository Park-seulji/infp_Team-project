package com.yse.dev.member.Service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.yse.dev.member.DTO.MemberDTO;
import com.yse.dev.member.Entity.Member;
import com.yse.dev.member.Entity.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor // final 붙은 memberRepository를 스프링이 자동으로 연결(주입)해줌
public class MemberService {
	// DB와 대화하는 창구 연결
	private final MemberRepository memberRepository;

	// 1. 회원가입 기능
	public boolean register(MemberDTO dto) {
		// 이미 DB에 같은 아이디가 있다면 가입 실패(false) 처리
		if (memberRepository.existsByUsername(dto.getUsername())) {
			return false;
		}

		// DTO에 담긴 정보를 실제 DB 테이블용 Member 객체로 옮겨 담기
		Member member = new Member();
		member.setUsername(dto.getUsername());
		member.setPassword(dto.getPassword());
		member.setNickname(dto.getNickname());

		// DB에 저장 (JPA의 기본 save 메서드)
		memberRepository.save(member);
		return true;
	}

//2. 로그인 검증 기능
	public boolean login(String username, String password) {
		// DB에서 해당 아이디로 사용자 조회
		Optional<Member> findMember = memberRepository.findByUsername(username);

		// 1) 아이디가 DB에 없으면 로그인 실패
		if (findMember.isEmpty()) {
			return false;
		}

		// 2) 아이디는 존재하므로, 비밀번호가 일치하는지 확인 (일치하면 true, 틀리면 false)
		return findMember.get().getPassword().equals(password);
	}
}
