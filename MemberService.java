package com.yse.dev.member.Service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.yse.dev.member.DTO.MemberDTO;
import com.yse.dev.member.Entity.Member;
import com.yse.dev.member.Entity.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    // 회원가입
    public boolean register(MemberDTO dto) {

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
