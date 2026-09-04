package com.yse.dev.review.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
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

    // 404 방지를 위해 최신 식별자(gemini-1.5-flash-latest) 적용
    private final String GEMINI_API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash-latest:generateContent?key=";

    // 리뷰 작성 (placeId 추가)
    public String createReview(String content, String username, String placeId) {

        if (isContentInappropriate(content)) {
            throw new IllegalArgumentException("부적절한 내용이 포함되어있어 리뷰를 등록할 수 없습니다.");
        }

        Review review = Review.builder()
                .content(content)
                .username(username)
                .placeId(placeId)
                .build();

        reviewRepository.save(review);

        return "리뷰가 등록되었습니다.";
    }

    // 부적절한 리뷰인지 확인
    private boolean isContentInappropriate(String content) {
        String url = GEMINI_API_URL + apikey;
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String prompt = "다음 리뷰 내용에 욕설, 비속어, 광고성 내용, 또는 유해한 내용이 포함되어 있나요? 'true' 또는 'false'로만 답해주세요. 내용: " + content;

        Map<String, Object> part = new HashMap<>();
        part.put("text", prompt);

        Map<String, Object> contentMap = new HashMap<>();
        contentMap.put("parts", List.of(part));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", List.of(contentMap));

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, requestEntity, Map.class);
            String aiResponseText = extractTextFromResponse(response.getBody());

            if (aiResponseText != null && aiResponseText.toLowerCase().contains("true")) {
                return true;
            }
        } catch (Exception e) {
            // API 오류가 나더라도 서버 전체가 죽지 않고 리뷰 저장이 가능하도록 false 반환
            System.err.println("Gemini 검사 예외 발생: " + e.getMessage());
            return false;
        }

        return false;
    }

    // Gemini 응답에서 텍스트 추출
    private String extractTextFromResponse(Map responseBody) {
        try {
            List<Map> candidates = (List<Map>) responseBody.get("candidates");
            Map content = (Map) candidates.get(0).get("content");
            List<Map> parts = (List<Map>) content.get("parts");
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

    // 특정 맛집의 리뷰 조회 (누락되었던 메서드 추가)
    public List<Review> findReviewsByPlaceId(String placeId) {
        return reviewRepository.findByPlaceId(placeId);
    }
}
