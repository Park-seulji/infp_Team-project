package com.yse.dev.member.Service;

import java.util.Optional;
import java.util.regex.Pattern; // 1. java.util.regex 패키지 추가

import org.springframework.stereotype.Service;

import com.yse.dev.member.DTO.MemberDTO;
import com.yse.dev.member.Entity.Member;
import com.yse.dev.member.Entity.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    // 2. 정규식 패턴 정의 (필드 영역에 추가)
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9]{4,12}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^[a-zA-Z0-9]{4,16}$");
    private static final Pattern NICKNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9가-힣]{2,20}$");

    // 회원가입
    public boolean register(MemberDTO dto) {

        // 3. 필수값 null 검사
        if (dto.getUsername() == null || dto.getPassword() == null || dto.getNickname() == null) {
            return false;
        }

        // 4. 아이디 유효성 검사 (영문 또는 숫자 4~12자리)
        if (!USERNAME_PATTERN.matcher(dto.getUsername()).matches()) {
            return false;
        }

        // 5. 비밀번호 유효성 검사 (영문 또는 숫자 4~16자리)
        if (!PASSWORD_PATTERN.matcher(dto.getPassword()).matches()) {
            return false;
        }

        // 6. 닉네임 유효성 검사 (한글, 영문, 숫자 2~20자리)
        if (!NICKNAME_PATTERN.matcher(dto.getNickname()).matches()) {
            return false;
        }

        // 중복 아이디 확인
        if (memberRepository.existsByUsername(dto.getUsername())) {
            return false;
        }

        Member member = new Member();

        member.setUsername(dto.getUsername());
        member.setPassword(dto.getPassword());
        member.setNickname(dto.getNickname());

        memberRepository.save(member);

        return true;
    }

    // 로그인
    public boolean login(String username, String password) {

        Optional<Member> findMember =
                memberRepository.findByUsername(username);

        if (findMember.isEmpty()) {
            return false;
        }

        return findMember.get().getPassword().equals(password);
    }

    // 회원정보 조회
    public MemberDTO getMember(String username) {

        Optional<Member> findMember =
                memberRepository.findByUsername(username);

        if (findMember.isEmpty()) {
            return null;
        }

        Member member = findMember.get();

        MemberDTO dto = new MemberDTO();

        dto.setUsername(member.getUsername());
        dto.setPassword(member.getPassword());
        dto.setNickname(member.getNickname());

        return dto;
    }

    // 회원정보 수정
    public boolean updateMember(String username, MemberDTO dto) {

        Optional<Member> findMember =
                memberRepository.findByUsername(username);

        if (findMember.isEmpty()) {
            return false;
        }

        Member member = findMember.get();

        if (dto.getNickname() != null &&
            !dto.getNickname().trim().isEmpty()) {

            member.setNickname(dto.getNickname());
        }

        if (dto.getPassword() != null &&
            !dto.getPassword().trim().isEmpty()) {

            member.setPassword(dto.getPassword());
        }

        memberRepository.save(member);

        return true;
    }

    // 회원탈퇴
    public boolean deleteMember(String username) {

        Optional<Member> findMember =
                memberRepository.findByUsername(username);

        if (findMember.isEmpty()) {
            return false;
        }

        memberRepository.delete(findMember.get());

        return true;
    }
}
