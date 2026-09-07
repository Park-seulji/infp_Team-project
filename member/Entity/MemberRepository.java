package com.yse.dev.member.Entity;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

//class 대신 interface 로 변경
public interface MemberRepository extends JpaRepository<Member, Long>{
	Optional<Member> findByUsername(String username);
	// 아이디로 회원 정보 찾기 (로그인 검증용)
	
	boolean existsByUsername(String username);
	// 아이디 중복 확인 (회원가입 검증용)

	boolean existsByNickname(String nickname);
	// 닉네임 중복 확인

}
