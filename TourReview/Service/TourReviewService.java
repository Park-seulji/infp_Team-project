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
    // 특정 관광지 리뷰 목록 조회
    // =========================================================

    public List<TourReview> getReviewsBySpot(String spotId) {

        List<TourReview> reviews =
                reviewRepository.findBySpotIdOrderByIdDesc(spotId);

        // 관리자에게 숨김 처리된 리뷰는 일반 사용자 화면에서 제외
        reviews.removeIf(review ->
                "HIDDEN".equals(review.getStatus()));

        return reviews;
    }

    // =========================================================
    // 리뷰 등록
    // =========================================================

    @Transactional
    public TourReview createReview(
            String spotId,
            String spotName,
            String content,
            String writer) {

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("리뷰 내용을 입력해주세요.");
        }

        String actualWriter =
                writer != null ? writer : "익명 사용자";

        // 같은 회원이 같은 관광지에 이미 리뷰가 있는지 확인
        if (!"익명 사용자".equals(actualWriter)
                && reviewRepository.existsBySpotIdAndWriter(
                        spotId,
                        actualWriter)) {

            throw new IllegalArgumentException(
                    "이미 이 관광지에 리뷰를 작성하셨습니다."
            );
        }

        String trimmedContent = content.trim();

     // 금칙어가 포함된 리뷰는 DB에 저장하지 않음
     checkForbiddenWords(trimmedContent);

     // Gemini AI 및 의미 없는 내용 검사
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
    // 좋아요 / 싫어요 토글 및 카운트 증가
    // =========================================================

    @Transactional
    public TourReview updateReaction(Long reviewId, String type) {

        TourReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "해당 리뷰를 찾을 수 없습니다. ID: " + reviewId));

        if ("LIKE".equalsIgnoreCase(type)) {

            review.setLikeCount(review.getLikeCount() + 1);

        } else if ("DISLIKE".equalsIgnoreCase(type)) {

            review.setDislikeCount(review.getDislikeCount() + 1);
        }

        return reviewRepository.save(review);
    }

    // =========================================================
    // 특정 사용자가 작성한 관광지 리뷰 목록
    // =========================================================

    public List<TourReview> getMyTourReviews(String writer) {

        return reviewRepository.findByWriterOrderByIdDesc(writer);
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
            throw new IllegalArgumentException("리뷰 내용을 입력해주세요.");
        }

        TourReview review = reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "해당 리뷰를 찾을 수 없습니다."));

        if (!review.getWriter().equals(writer)) {
            throw new IllegalArgumentException(
                    "본인이 작성한 리뷰만 수정할 수 있습니다.");
        }

        String trimmedContent = content.trim();

        // 수정된 내용도 등록할 때와 동일하게 상태 재판정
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
    public void deleteTourReview(Long reviewId, String writer) {

        TourReview review = reviewRepository.findById(reviewId)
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
    // NORMAL / PENDING / HIDDEN
    // =========================================================

    private String determineReviewStatus(String content) {

        // -----------------------------------------------------
        // 1. 기존 금칙어 검사
        // -----------------------------------------------------

        String cleanedContent =
                content.replaceAll(" ", "").toLowerCase();

        for (String word : forbiddenWords) {

            String cleanedWord =
                    word.replaceAll(" ", "").toLowerCase();

            if (cleanedContent.contains(cleanedWord)) {

                System.out.println(
                        "===== 관광지 리뷰 판정 결과 =====");
                System.out.println("리뷰 내용: " + content);
                System.out.println("판정 결과: HIDDEN (금칙어 감지)");
                System.out.println("==============================");

                return "HIDDEN";
            }
        }

        // -----------------------------------------------------
        // 2. 의미 없는 자음 / 모음 / 반복 문자 검사
        // -----------------------------------------------------

        String meaninglessContent =
                content.replaceAll("\\s+", "");

        // -----------------------------------------------------
        // 2-1. 자음 또는 모음만으로 이루어진 내용
        // -----------------------------------------------------
        //
        // 예:
        // ㅏ
        // ㄱ
        // ㅁㄴㅇㄹ
        // ㅁㄴㅇㄹㅈㄷㄱㄹㄷ
        // ㅋㅋㅋㅋ
        // ㅎㅎㅎㅎ
        // ㅠㅠㅠㅠ
        //
        // 한 글자라도 자음/모음만 있다면 PENDING
        // -----------------------------------------------------

        if (!meaninglessContent.isEmpty()
                && meaninglessContent.matches("^[ㄱ-ㅎㅏ-ㅣ]+$")) {

            System.out.println(
                    "===== 관광지 리뷰 판정 결과 =====");
            System.out.println("리뷰 내용: " + content);
            System.out.println("판정 결과: PENDING (의미 없는 자음/모음)");
            System.out.println("==============================");

            return "PENDING";
        }

        // -----------------------------------------------------
        // 2-2. 동일한 문자 하나가 반복되는 경우
        // -----------------------------------------------------
        //
        // 예:
        // aaaa
        // !!!!! 
        // ?????
        // 1111
        //
        // -----------------------------------------------------

        if (meaninglessContent.length() >= 4
                && meaninglessContent.matches("^(.)\\1+$")) {

            System.out.println(
                    "===== 관광지 리뷰 판정 결과 =====");
            System.out.println("리뷰 내용: " + content);
            System.out.println("판정 결과: PENDING (반복 문자)");
            System.out.println("==============================");

            return "PENDING";
        }

        // -----------------------------------------------------
        // 3. Gemini API Key가 없는 경우
        // -----------------------------------------------------

        if (apikey == null || apikey.trim().isEmpty()) {
            return "NORMAL";
        }

        String url = GEMINI_API_URL + apikey.trim();

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // -----------------------------------------------------
        // 4. Gemini에게 리뷰 상태 판별 요청
        // -----------------------------------------------------

        String prompt =
                "당신은 관광지 리뷰를 검토하는 관리자용 AI입니다.\n"
                + "다음 리뷰의 상태를 판단하고 반드시 "
                + "NORMAL, PENDING, HIDDEN 중 하나만 답해주세요.\n\n"

                + "NORMAL: "
                + "정상적이고 의미가 있는 관광지 후기입니다.\n"

                + "PENDING: "
                + "관리자의 검토가 필요한 리뷰입니다. "
                + "특히 ㅋㅋㅋㅋ, ㅎㅎㅎㅎ, ㅠㅠㅠ처럼 "
                + "같은 문자나 자음/모음이 반복되는 내용, "
                + "의미 없는 짧은 내용, 도배성 내용, "
                + "리뷰로서 의미가 불분명한 내용은 PENDING으로 판단하세요.\n"

                + "HIDDEN: "
                + "명백한 욕설, 심한 비속어, 성희롱, "
                + "혐오 표현, 심각하게 유해한 내용 등 "
                + "즉시 숨김 처리가 필요한 내용입니다.\n\n"

                + "리뷰 내용: "
                + content;

        Map<String, Object> part = new HashMap<>();
        part.put("text", prompt);

        Map<String, Object> contentMap = new HashMap<>();
        contentMap.put("parts", List.of(part));

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("contents", List.of(contentMap));

        HttpEntity<Map<String, Object>> requestEntity =
                new HttpEntity<>(requestBody, headers);

        // -----------------------------------------------------
        // 5. Gemini 호출
        // -----------------------------------------------------

        try {

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(
                            url,
                            requestEntity,
                            Map.class
                    );

            String aiResponseText =
                    extractTextFromResponse(response.getBody());

            System.out.println(
                    "===== 관광지 Gemini 리뷰 상태 판정 결과 =====");
            System.out.println("리뷰 내용: " + content);
            System.out.println("Gemini 응답: " + aiResponseText);
            System.out.println("==========================================");

            if (aiResponseText != null) {

                String result =
                        aiResponseText.trim().toUpperCase();

                if (result.contains("HIDDEN")) {
                    return "HIDDEN";
                }

                if (result.contains("PENDING")) {
                    return "PENDING";
                }
            }

        } catch (Exception e) {

            System.err.println(
                    "Gemini 호출 중 오류 (NORMAL 처리): "
                            + e.getMessage());

            return "NORMAL";
        }

        return "NORMAL";
    }

    // =========================================================
    // 기존 금칙어 검사
    // =========================================================

    private void checkForbiddenWords(String content) {

        String cleanedContent =
                content.replaceAll(" ", "").toLowerCase();

        for (String word : forbiddenWords) {

            String cleanedWord =
                    word.replaceAll(" ", "").toLowerCase();

            if (cleanedContent.contains(cleanedWord)) {

                throw new IllegalArgumentException(
                        "부적절한 단어('"
                                + word
                                + "')가 포함되어 있어 리뷰를 등록할 수 없습니다.");
            }
        }
    }

    // =========================================================
    // 기존 관광지 리뷰 수정용 Gemini 검사
    // =========================================================

    private boolean isContentInappropriate(String content) {

        if (apikey == null || apikey.trim().isEmpty()) {
            return false;
        }

        String url = GEMINI_API_URL + apikey.trim();

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String prompt =
                "다음 리뷰 내용에 욕설, 비속어, 광고성 내용, "
                + "또는 유해한 내용이 포함되어 있나요? "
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

            System.out.println(
                    "===== 관광지 Gemini 리뷰 판정 결과 =====");
            System.out.println("리뷰 내용: " + content);
            System.out.println("Gemini 응답: " + aiResponseText);
            System.out.println("====================================");

            if (aiResponseText != null
                    && aiResponseText.toLowerCase().contains("true")) {

                return true;
            }

        } catch (Exception e) {

            System.err.println(
                    "Gemini 호출 중 오류 (통과 처리): "
                            + e.getMessage());

            return false;
        }

        return false;
    }

    // =========================================================
    // Gemini 응답에서 실제 text 추출
    // =========================================================

    @SuppressWarnings("unchecked")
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
}
