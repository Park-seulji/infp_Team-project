package com.yse.dev.TourReview.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.yse.dev.TourReview.Entity.TourReview;
import com.yse.dev.TourReview.Entity.TourReviewRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TourReviewService {

    private final TourReviewRepository reviewRepository;

    private final TourprofanityService profanityService;

    @Value("${gemini.api.key}")
    private String apikey;

    private final String GEMINI_API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.6-flash:generateContent?key=";

    private final List<String> forbiddenWords = Arrays.asList(
            "바보",
            "멍청이",
            "존나",
            "씨발",
            "병신",
            "개새끼",
            "쓰레기",
            "죽어",
            "꺼져",
            "지랄"
    );

    // =========================================================
    // 특정 관광지 리뷰 조회
    // =========================================================

    public List<TourReview> getReviewsBySpot(String spotId) {

        List<TourReview> reviews =
                reviewRepository.findBySpotIdOrderByIdDesc(spotId);

        // HIDDEN 상태 리뷰는 사용자에게 보여주지 않음
        reviews.removeIf(review ->
                "HIDDEN".equals(review.getStatus()));

        return reviews;
    }

    // =========================================================
    // 관광지 리뷰 등록
    // =========================================================

    @Transactional
    public TourReview createReview(
            String spotId,
            String spotName,
            String content,
            String writer) {

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "리뷰 내용을 입력해주세요.");
        }

        String actualWriter =
                writer != null ? writer : "익명 사용자";

        // 같은 사용자가 같은 관광지에 이미 리뷰를 작성했는지 확인
        if (!"익명 사용자".equals(actualWriter)
                && reviewRepository.existsBySpotIdAndWriter(
                        spotId,
                        actualWriter)) {

            throw new IllegalArgumentException(
                    "이미 이 관광지에 리뷰를 작성하셨습니다."
            );
        }

        String trimmedContent = content.trim();

        // =====================================================
        // 1. 금칙어 검사
        // =====================================================

        checkForbiddenWords(trimmedContent);

        // =====================================================
        // 2. 리뷰 상태 판정
        // =====================================================

        String initialStatus =
                determineReviewStatus(trimmedContent);

        TourReview review = new TourReview();

        review.setSpotId(spotId);
        review.setSpotName(spotName);
        review.setContent(trimmedContent);
        review.setWriter(actualWriter);
        review.setStatus(initialStatus);

        return reviewRepository.save(review);
    }

    // =========================================================
    // 좋아요 / 싫어요
    // =========================================================

    @Transactional
    public TourReview updateReaction(
            Long reviewId,
            String type) {

        TourReview review =
                reviewRepository.findById(reviewId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "해당 리뷰를 찾을 수 없습니다. ID: "
                                                + reviewId));

        if ("LIKE".equalsIgnoreCase(type)) {

            review.setLikeCount(
                    review.getLikeCount() + 1);

        } else if ("DISLIKE".equalsIgnoreCase(type)) {

            review.setDislikeCount(
                    review.getDislikeCount() + 1);
        }

        return reviewRepository.save(review);
    }

    // =========================================================
    // 내가 작성한 관광지 리뷰 조회
    // =========================================================

    public List<TourReview> getMyTourReviews(
            String writer) {

        return reviewRepository
                .findByWriterOrderByIdDesc(writer);
    }

    // =========================================================
    // 관광지 리뷰 수정
    // =========================================================

    @Transactional
    public TourReview updateTourReview(
            Long reviewId,
            String writer,
            String content) {

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "리뷰 내용을 입력해주세요.");
        }

        TourReview review =
                reviewRepository.findById(reviewId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "해당 리뷰를 찾을 수 없습니다."));

        if (!review.getWriter().equals(writer)) {
            throw new IllegalArgumentException(
                    "본인이 작성한 리뷰만 수정할 수 있습니다.");
        }

        String trimmedContent =
                content.trim();

        // 수정할 때도 금칙어 검사
        checkForbiddenWords(trimmedContent);

        // 수정된 내용도 동일하게 상태 판정
        String updatedStatus =
                determineReviewStatus(trimmedContent);

        review.setContent(trimmedContent);
        review.setStatus(updatedStatus);

        return reviewRepository.save(review);
    }

    // =========================================================
    // 관광지 리뷰 삭제
    // =========================================================

    @Transactional
    public void deleteTourReview(
            Long reviewId,
            String writer) {

        TourReview review =
                reviewRepository.findById(reviewId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "해당 리뷰를 찾을 수 없습니다."));

        if (!review.getWriter().equals(writer)) {
            throw new IllegalArgumentException(
                    "본인이 작성한 리뷰만 삭제할 수 있습니다.");
        }

        reviewRepository.delete(review);
    }

    // =========================================================
    // 리뷰 상태 판정
    //
    // NORMAL  = 정상 리뷰
    // PENDING = 검토가 필요한 리뷰
    // HIDDEN  = 숨김 처리 리뷰
    // =========================================================

    private String determineReviewStatus(
            String content) {

        System.out.println();
        System.out.println(
                "==========================================");
        System.out.println(
                "===== 관광지 리뷰 상태 판정 =====");
        System.out.println(
                "리뷰 내용: " + content);
        System.out.println(
                "==========================================");

        // -----------------------------------------------------
        // 1. 금칙어 검사
        // -----------------------------------------------------

        String cleanedContent =
                content.replaceAll("\\s+", "")
                        .toLowerCase();

        for (String word : forbiddenWords) {

            String cleanedWord =
                    word.replaceAll("\\s+", "")
                            .toLowerCase();

            if (cleanedContent.contains(cleanedWord)) {

                System.out.println(
                        "판정 결과: HIDDEN (금칙어 감지)");
                System.out.println(
                        "감지 단어: " + word);

                return "HIDDEN";
            }
        }

        // -----------------------------------------------------
        // 2. 의미 없는 자음 / 모음만 입력한 경우
        // -----------------------------------------------------

        String meaninglessContent =
                content.replaceAll("\\s+", "");

        if (!meaninglessContent.isEmpty()
                && meaninglessContent.matches(
                        "^[ㄱ-ㅎㅏ-ㅣ]+$")) {

            System.out.println(
                    "판정 결과: PENDING (의미 없는 자음/모음)");

            return "PENDING";
        }

        // -----------------------------------------------------
        // 3. 같은 문자 반복
        //
        // 예:
        // ㅋㅋㅋㅋ
        // ㅎㅎㅎㅎ
        // aaaa
        // !!!! 
        // -----------------------------------------------------

        if (meaninglessContent.length() >= 4
                && meaninglessContent.matches(
                        "^(.)\\1+$")) {

            System.out.println(
                    "판정 결과: PENDING (반복 문자)");

            return "PENDING";
        }

        // -----------------------------------------------------
        // 4. Gemini API Key가 없는 경우
        // -----------------------------------------------------

        if (apikey == null
                || apikey.trim().isEmpty()) {

            System.out.println(
                    "Gemini API Key 없음");
            System.out.println(
                    "판정 결과: NORMAL");

            return "NORMAL";
        }

        // -----------------------------------------------------
        // 5. Gemini를 이용한 부적절한 내용 검사
        //
        // 기존 isContentInappropriate()를 그대로 사용
        // -----------------------------------------------------

        boolean inappropriate =
                isContentInappropriate(content);

        if (inappropriate) {

            System.out.println(
                    "판정 결과: HIDDEN (Gemini 부적절 판정)");

            return "HIDDEN";
        }

        // -----------------------------------------------------
        // 6. Gemini가 정상이라고 판단한 경우
        // -----------------------------------------------------

        System.out.println(
                "판정 결과: NORMAL");

        return "NORMAL";
    }

    // =========================================================
    // 금칙어 검사
    // =========================================================

    private void checkForbiddenWords(
            String content) {

        String cleanedContent =
                content.replaceAll("\\s+", "")
                        .toLowerCase();

        for (String word : forbiddenWords) {

            String cleanedWord =
                    word.replaceAll("\\s+", "")
                            .toLowerCase();

            if (cleanedContent.contains(cleanedWord)) {

                throw new IllegalArgumentException(
                        "부적절한 단어('"
                                + word
                                + "')가 포함되어 있어 리뷰를 등록할 수 없습니다."
                );
            }
        }
    }

    // =========================================================
    // Gemini 부적절한 내용 검사
    //
    // 기존 함수 유지
    // true  = 부적절한 리뷰
    // false = 정상 리뷰
    // =========================================================

    private boolean isContentInappropriate(
            String content) {

        // API Key가 없으면 정상 처리
        if (apikey == null
                || apikey.trim().isEmpty()) {

            return false;
        }

        String url =
                GEMINI_API_URL + apikey.trim();

        RestTemplate restTemplate =
                new RestTemplate();

        HttpHeaders headers =
                new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_JSON);

        String prompt =
                "다음 관광지 리뷰 내용에 "
                + "욕설, 심한 비속어, 성희롱, 혐오 표현, "
                + "광고성 내용 또는 심각하게 유해한 내용이 "
                + "포함되어 있나요?\n\n"
                + "반드시 true 또는 false 중 하나만 답해주세요.\n"
                + "일반적인 관광지 후기, 긍정적인 후기, "
                + "부정적인 후기, 짧은 후기라도 "
                + "욕설이나 유해한 내용이 없다면 false입니다.\n\n"
                + "리뷰 내용: "
                + content;

        Map<String, Object> part =
                new HashMap<>();

        part.put("text", prompt);

        Map<String, Object> contentMap =
                new HashMap<>();

        contentMap.put(
                "parts",
                List.of(part));

        Map<String, Object> requestBody =
                new HashMap<>();

        requestBody.put(
                "contents",
                List.of(contentMap));

        HttpEntity<Map<String, Object>> requestEntity =
                new HttpEntity<>(
                        requestBody,
                        headers);

        try {

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(
                            url,
                            requestEntity,
                            Map.class);

            String aiResponseText =
                    extractTextFromResponse(
                            response.getBody());

            System.out.println(
                    "===== 관광지 Gemini 리뷰 판정 결과 =====");
            System.out.println(
                    "리뷰 내용: " + content);
            System.out.println(
                    "Gemini 응답: " + aiResponseText);
            System.out.println(
                    "========================================");

            if (aiResponseText != null
                    && !aiResponseText.trim().isEmpty()) {

                String result =
                        aiResponseText
                                .trim()
                                .toLowerCase();

                // Gemini가 true라고 판단하면 부적절
                if (result.contains("true")) {

                    return true;
                }
            }

        } catch (Exception e) {

            // -------------------------------------------------
            // Gemini API 오류 / 429 quota 초과
            // -------------------------------------------------
            //
            // 현재 맛집 리뷰와 동일하게
            // Gemini가 오류가 나더라도 정상 리뷰로 처리
            // -------------------------------------------------

            System.err.println(
                    "Gemini 호출 중 오류 (NORMAL 처리): "
                            + e.getMessage());

            return false;
        }

        return false;
    }

    // =========================================================
    // Gemini 응답에서 text 추출
    // =========================================================

    @SuppressWarnings("unchecked")
    private String extractTextFromResponse(
            Map responseBody) {

        try {

            if (responseBody == null) {
                return "";
            }

            List<Map> candidates =
                    (List<Map>) responseBody.get(
                            "candidates");

            if (candidates == null
                    || candidates.isEmpty()) {

                return "";
            }

            Map content =
                    (Map) candidates.get(0)
                            .get("content");

            if (content == null) {
                return "";
            }

            List<Map> parts =
                    (List<Map>) content.get(
                            "parts");

            if (parts == null
                    || parts.isEmpty()) {

                return "";
            }

            Object text =
                    parts.get(0).get("text");

            if (text == null) {
                return "";
            }

            return text.toString();

        } catch (Exception e) {

            System.err.println(
                    "Gemini 응답 파싱 오류: "
                            + e.getMessage());

            return "";
        }
    }
}
