package com.yse.dev.member.Service;

import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.yse.dev.member.DTO.MemberDTO;
import com.yse.dev.member.Entity.Member;
import com.yse.dev.member.Entity.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;

    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9]{4,12}$");

    private static final Pattern PASSWORD_PATTERN =
            Pattern.compile("^[a-zA-Z0-9]{4,16}$");

    private static final Pattern NICKNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9가-힣]{2,20}$");


    // =========================
    // 회원가입
    // =========================
    public boolean register(MemberDTO dto) {

        if (dto.getUsername() == null ||
            dto.getPassword() == null ||
            dto.getNickname() == null) {

            return false;
        }

        if (!USERNAME_PATTERN.matcher(dto.getUsername()).matches()) {
            return false;
        }

        if (!PASSWORD_PATTERN.matcher(dto.getPassword()).matches()) {
            return false;
        }

        if (!NICKNAME_PATTERN.matcher(dto.getNickname()).matches()) {
            return false;
        }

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


    // =========================
    // 로그인
    // =========================
    public boolean login(String username, String password) {

        Optional<Member> findMember =
                memberRepository.findByUsername(username);

        if (findMember.isEmpty()) {
            return false;
        }

        return findMember.get()
                .getPassword()
                .equals(password);
    }


    // =========================
    // 회원정보 조회
    // =========================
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


    // =========================
    // 회원정보 수정
    // =========================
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


    // =========================
    // 프로필 이미지 저장
    // =========================
    public boolean updateProfileImage(
            String username,
            MultipartFile file) {

        try {

            if (file == null || file.isEmpty()) {
                return false;
            }

            // 파일 크기 제한 : 5MB
            if (file.getSize() > 5 * 1024 * 1024) {
                return false;
            }

            // 이미지 파일만 허용
            String contentType = file.getContentType();

            if (contentType == null ||
                !contentType.startsWith("image/")) {

                return false;
            }

            Optional<Member> findMember =
                    memberRepository.findByUsername(username);

            if (findMember.isEmpty()) {
                return false;
            }

            Member member = findMember.get();

            member.setProfileImage(file.getBytes());
            member.setProfileImageType(contentType);

            memberRepository.save(member);

            return true;

        } catch (Exception e) {

            e.printStackTrace();
            return false;
        }
    }


    // =========================
    // 프로필 이미지 조회
    // =========================
    public Member getMemberEntity(String username) {

        Optional<Member> findMember =
                memberRepository.findByUsername(username);

        return findMember.orElse(null);
    }


    // =========================
    // 프로필 이미지 삭제
    // =========================
    public boolean deleteProfileImage(String username) {

        Optional<Member> findMember =
                memberRepository.findByUsername(username);

        if (findMember.isEmpty()) {
            return false;
        }

        Member member = findMember.get();

        member.setProfileImage(null);
        member.setProfileImageType(null);

        memberRepository.save(member);

        return true;
    }


    // =========================
    // 회원탈퇴
    // =========================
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
