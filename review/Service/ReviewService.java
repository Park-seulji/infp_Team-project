package com.yse.dev.review.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.yse.dev.review.Entity.Review;
import com.yse.dev.review.Entity.ReviewRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;

    @Value("${gemini.api.key}")
    private String apikey;

    private final String GEMINI_API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=";

    // 1차 방어선: 무조건 차단할 금칙어 목록
    private final List<String> forbiddenWords = Arrays.asList(
        "바보", "멍청이", "존나", "씨발", "병신", "개새끼", "쓰레기", "죽어", "꺼져"
    );


    // 1. 리뷰 작성
    public String createReview(
            String placeId,
            String content,
            String username,
            String restaurantName,
            String restaurantAddress,
            String restaurantUrl) {

        // 1차 방어선 금칙어 검증
        checkForbiddenWords(content);

        if (isContentInappropriate(content)) {
            throw new IllegalArgumentException(
                    "부적절한 내용이 포함되어있어 리뷰를 등록할 수 없습니다.");
        }

        // Review 객체 생성 및 저장
        Review review = Review.builder()
                .placeId(placeId)
                .content(content)
                .username(username)
                .restaurantName(restaurantName)
                .restaurantAddress(restaurantAddress)
                .restaurantUrl(restaurantUrl)
                .build();

        reviewRepository.save(review);

        return "리뷰가 등록되었습니다.";
    }


    // 1차 방어선 검증 메서드
    private void checkForbiddenWords(String content) {

        // 띄어쓰기 제거 및 소문자 변환
        String cleanedContent =
                content.replaceAll(" ", "").toLowerCase();

        for (String word : forbiddenWords) {

            String cleanedWord =
                    word.replaceAll(" ", "").toLowerCase();

            if (cleanedContent.contains(cleanedWord)) {

                throw new IllegalArgumentException(
                        "부적절한 단어('" + word
                        + "')가 포함되어 있어 리뷰를 등록할 수 없습니다.");
            }
        }
    }


    // 부적절한 리뷰인지 확인
    private boolean isContentInappropriate(String content) {

        String url = GEMINI_API_URL + apikey;

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String prompt =
                "다음 리뷰 내용에 욕설, 비속어, 광고성 내용, 또는 유해한 내용이 포함되어 있나요? "
                + "'true' 또는 'false'로만 답해주세요. 내용: "
                + content;

        Map<String, Object> part = new HashMap<>();
        part.put("text", prompt);

        Map<String, Object> contentMap = new HashMap<>();
        contentMap.put("parts", List.of(part));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", List.of(contentMap));

        HttpEntity<Map<String, Object>> requestEntity =
                new HttpEntity<>(requestBody, headers);

        try {

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(
                            url,
                            requestEntity,
                            Map.class
                    );

            String aiResponseText =
                    extractTextFromResponse(response.getBody());

            if (aiResponseText != null &&
                    aiResponseText.toLowerCase().contains("true")) {

                return true;
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return false;
    }


    // Gemini 응답에서 텍스트 추출
    private String extractTextFromResponse(Map responseBody) {

        try {

            List<Map> candidates =
                    (List<Map>) responseBody.get("candidates");

            Map content =
                    (Map) candidates.get(0).get("content");

            List<Map> parts =
                    (List<Map>) content.get("parts");

            return (String) parts.get(0).get("text");

        } catch (Exception e) {

            return "";
        }
    }


    // 전체 리뷰 조회
    public List<Review> findAll() {

        return reviewRepository.findAll();
    }


    // 특정 사용자의 리뷰 조회
    public List<Review> findMyReviews(String username) {

        return reviewRepository.findByUsername(username);
    }


    // 특정 맛집의 리뷰 목록 조회
    public List<Review> getReviewsByplaceId(String placeId) {

        return reviewRepository.findByPlaceId(placeId);
    }


    // 리뷰 수정
    @Transactional
    public void updateReview(
            Long id,
            String username,
            String content) {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("로그인이 필요합니다.");
        }

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException(
                    "리뷰 내용을 입력해주세요.");
        }

        // 기존 리뷰와 동일하게 금칙어 검사
        checkForbiddenWords(content);

        // 기존 리뷰와 동일하게 Gemini 검사
        if (isContentInappropriate(content)) {
            throw new IllegalArgumentException(
                    "부적절한 내용이 포함되어있어 리뷰를 수정할 수 없습니다.");
        }

        // 리뷰 ID + 작성자 확인
        Optional<Review> optionalReview =
                reviewRepository.findByIdAndUsername(
                        id,
                        username
                );

        if (optionalReview.isEmpty()) {
            throw new IllegalArgumentException(
                    "수정할 리뷰를 찾을 수 없습니다.");
        }

        Review review = optionalReview.get();

        // 리뷰 내용만 수정
        review.setContent(content);

        reviewRepository.save(review);
    }

}
