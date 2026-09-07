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

    @org.springframework.beans.factory.annotation.Value("${gemini.api.key}")
    private String apikey;

    private final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=";

    private final java.util.List<String> forbiddenWords = java.util.Arrays.asList(
        "바보", "멍청이", "존나", "씨발", "병신", "개새끼", "쓰레기", "죽어", "꺼져"
    );	// 비속어 검증 (추가부분)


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

                // 아이디 중복 확인
        if (memberRepository.existsByUsername(dto.getUsername())) {
            return false;
        }

        // 닉네임 중복 확인
        if (memberRepository.existsByNickname(dto.getNickname())) {
            return false;
        }

        // 금지어 리스트 검사
        checkForbiddenWords(dto.getNickname());

        // Gemini AI 비속어 검사
        if (isContentInappropriate(dto.getNickname())) {
            return false;
        }

        // 1차 금지어 리스트 검사
        if (checkForbiddenWords(dto.getNickname())) {
            return false; // 비속어가 감지되면 가입 실패 처리
        }

        // 2차 Gemini AI 비속어 검사
        if (isContentInappropriate(dto.getNickname())) {
            return false;
        }
        
        Member member = new Member();

        member.setUsername(dto.getUsername());
        member.setPassword(dto.getPassword());
        member.setNickname(dto.getNickname());

        memberRepository.save(member);

        return true;
    }

        private boolean checkForbiddenWords(String content) {
        String cleanedContent = content.replaceAll(" ", "").toLowerCase();
        for (String word : forbiddenWords) {
            String cleanedWord = word.replaceAll(" ", "").toLowerCase();
            if (cleanedContent.contains(cleanedWord)) {
                return true; // 비속어 포함됨
            }
        }
        return false; // 정상
    }
    
    //-----
    private String extractTextFromResponse(java.util.Map responseBody) {
        try {
            java.util.List<java.util.Map> candidates = (java.util.List<java.util.Map>) responseBody.get("candidates");
            java.util.Map content = (java.util.Map) candidates.get(0).get("content");
            java.util.List<java.util.Map> parts = (java.util.List<java.util.Map>) content.get("parts");
            return (String) parts.get(0).get("text");
        } catch (Exception e) {
            return "";
        }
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

    // 비속어 검증 메서드 추가 
    private boolean isContentInappropriate(String content) {
        if (apikey == null || apikey.trim().isEmpty()) {
            return false;
        }
        String url = GEMINI_API_URL + apikey.trim();
        org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();
        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

        String prompt = "다음 닉네임에 욕설, 비속어, 또는 유해한 내용이 포함되어 있나요? 'true' 또는 'false'로만 답해주세요. 내용: " + content;

        java.util.Map<String, Object> part = new java.util.HashMap<>();
        part.put("text", prompt);
        java.util.Map<String, Object> contentMap = new java.util.HashMap<>();
        contentMap.put("parts", java.util.List.of(part));
        java.util.Map<String, Object> requestBody = new java.util.HashMap<>();
        requestBody.put("contents", java.util.List.of(contentMap));

        org.springframework.http.HttpEntity<java.util.Map<String, Object>> requestEntity =
                new org.springframework.http.HttpEntity<>(requestBody, headers);

        try {
            org.springframework.http.ResponseEntity<java.util.Map> response =
                    restTemplate.postForEntity(url, requestEntity, java.util.Map.class);

            String aiResponseText = extractTextFromResponse(response.getBody());

            if (aiResponseText != null && aiResponseText.toLowerCase().contains("true")) {
                return true;
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }
}
