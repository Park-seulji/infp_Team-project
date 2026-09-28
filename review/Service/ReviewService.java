package com.yse.dev.review.Service;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import com.yse.dev.member.Entity.MemberRepository;
import com.yse.dev.review.Entity.Review;
import com.yse.dev.review.Entity.ReviewRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MemberRepository memberRepository;

    @Value("${gemini.api.key:}")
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
    // 1. 리뷰 작성
    // =========================================================
    public String createReview(
            String placeId,
            String content,
            String username,
            String restaurantName,
            String restaurantAddress,
            String restaurantUrl) {

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("리뷰 내용을 입력해주세요.");
        }

        // 같은 회원이 같은 맛집에 이미 리뷰를 작성했는지 확인
        if (reviewRepository.existsByPlaceIdAndUsername(placeId, username)) {
            throw new IllegalArgumentException(
                    "이미 이 맛집에 리뷰를 작성하셨습니다."
            );
        }

        String trimmedContent = content.trim();

        // =====================================================
        // 🔎 DEBUG - 리뷰 등록 요청 확인
        // =====================================================
        System.out.println();
        System.out.println("=================================================");
        System.out.println("🔎 [REVIEW DEBUG] 리뷰 등록 요청");
        System.out.println("-------------------------------------------------");
        System.out.println("placeId          = " + placeId);
        System.out.println("restaurantName   = " + restaurantName);
        System.out.println("restaurantAddress= " + restaurantAddress);
        System.out.println("username         = " + username);
        System.out.println("content          = [" + trimmedContent + "]");
        System.out.println("=================================================");

        // 금칙어 / 의미 없는 내용 / Gemini 검사
        String initialStatus =
                determineLocalReviewStatus(trimmedContent);

        // =====================================================
        // 🔎 DEBUG - 로컬 필터 결과
        // =====================================================
        System.out.println("🔎 [REVIEW DEBUG] 로컬 필터 결과");
        System.out.println("-------------------------------------------------");
        System.out.println("placeId        = " + placeId);
        System.out.println("restaurantName = " + restaurantName);
        System.out.println("content        = [" + trimmedContent + "]");
        System.out.println("initialStatus   = " + initialStatus);
        System.out.println("=================================================");
        System.out.println();

        // 회원 닉네임 가져오기
        String nickname = memberRepository.findByUsername(username)
                .map(member -> member.getNickname())
                .orElse(null);

        Review review = Review.builder()
                .placeId(placeId)
                .content(trimmedContent)
                .username(username)
                .nickname(nickname)
                .restaurantName(restaurantName)
                .restaurantAddress(restaurantAddress)
                .restaurantUrl(restaurantUrl)
                .status(initialStatus)
                .hiddenReason(
                        "HIDDEN".equals(initialStatus)
                                ? "AI/금칙어 검사"
                                : null
                )
                .build();

        reviewRepository.save(review);

        // =====================================================
        // 금칙어에 의해 바로 HIDDEN
        // =====================================================
        if ("HIDDEN".equals(initialStatus)) {

            System.out.println();
            System.out.println("🚨 [REVIEW DEBUG] 즉시 HIDDEN 처리");
            System.out.println("placeId        = " + placeId);
            System.out.println("restaurantName = " + restaurantName);
            System.out.println("content        = [" + trimmedContent + "]");
            System.out.println("status         = HIDDEN");
            System.out.println();

            return "부적절한 단어 사용으로 자동 숨김처리 되었습니다.";
        }

        // =====================================================
        // 이미 PENDING인 경우
        // =====================================================
        if ("PENDING".equals(initialStatus)) {

            System.out.println();
            System.out.println("⚠️ [REVIEW DEBUG] PENDING 처리");
            System.out.println("placeId        = " + placeId);
            System.out.println("restaurantName = " + restaurantName);
            System.out.println("content        = [" + trimmedContent + "]");
            System.out.println("status         = PENDING");
            System.out.println();

            return "리뷰가 등록되었습니다. 관리자 검토 후 공개됩니다.";
        }

        // =====================================================
        // NORMAL이면 Gemini 추가 검사
        // =====================================================
        if ("NORMAL".equals(initialStatus)
                && apikey != null
                && !apikey.trim().isEmpty()) {

            review.setStatus("PENDING");
            reviewRepository.save(review);

            Long reviewId = review.getId();

            System.out.println();
            System.out.println("🤖 [REVIEW DEBUG] Gemini 비동기 검사 시작");
            System.out.println("reviewId       = " + reviewId);
            System.out.println("placeId        = " + placeId);
            System.out.println("restaurantName = " + restaurantName);
            System.out.println("content        = [" + trimmedContent + "]");
            System.out.println("현재 상태       = PENDING");
            System.out.println();

            CompletableFuture.runAsync(() ->
                    moderateReviewAsync(
                            reviewId,
                            trimmedContent
                    )
            );

            return "리뷰가 등록되었습니다. 검토 후 공개됩니다.";
        }

        return "리뷰가 등록되었습니다.";
    }


    // =========================================================
    // Gemini 비동기 리뷰 검사
    // =========================================================
    private void moderateReviewAsync(
            Long reviewId,
            String content) {

        try {

            Review review =
                    reviewRepository.findById(reviewId)
                            .orElse(null);

            if (review == null) {
                System.out.println(
                        "❌ [REVIEW DEBUG] 리뷰를 찾을 수 없습니다. reviewId = "
                                + reviewId
                );
                return;
            }

            System.out.println();
            System.out.println("🤖 [REVIEW DEBUG] Gemini 검사 대상");
            System.out.println("-------------------------------------------------");
            System.out.println("reviewId       = " + reviewId);
            System.out.println("placeId        = " + review.getPlaceId());
            System.out.println("restaurantName = " + review.getRestaurantName());
            System.out.println("content        = [" + content + "]");
            System.out.println("-------------------------------------------------");

            String finalStatus =
                    determineReviewStatusWithGemini(content);

            System.out.println();
            System.out.println("🤖 [REVIEW DEBUG] Gemini 검사 결과");
            System.out.println("-------------------------------------------------");
            System.out.println("reviewId       = " + reviewId);
            System.out.println("placeId        = " + review.getPlaceId());
            System.out.println("restaurantName = " + review.getRestaurantName());
            System.out.println("content        = [" + content + "]");
            System.out.println("finalStatus    = " + finalStatus);
            System.out.println("-------------------------------------------------");
            System.out.println();

            Review latestReview =
                    reviewRepository.findById(reviewId)
                            .orElse(null);

            if (latestReview == null) {
                return;
            }

            latestReview.setStatus(finalStatus);

            if ("HIDDEN".equals(finalStatus)) {
                latestReview.setHiddenReason("AI/금칙어 검사");
            } else {
                latestReview.setHiddenReason(null);
            }

            reviewRepository.save(latestReview);

            System.out.println(
                    "✅ [REVIEW DEBUG] 최종 리뷰 상태 저장 완료"
            );
            System.out.println(
                    "reviewId = " + reviewId
                            + ", placeId = " + latestReview.getPlaceId()
                            + ", status = " + finalStatus
            );

        } catch (Exception e) {

            System.err.println();
            System.err.println(
                    "❌ [REVIEW DEBUG] Gemini 비동기 검사 오류"
            );
            System.err.println(
                    "reviewId = " + reviewId
            );
            System.err.println(
                    "error = " + e.getMessage()
            );
            System.err.println();

            try {

                Review review =
                        reviewRepository.findById(reviewId)
                                .orElse(null);

                if (review != null) {

                    review.setStatus("NORMAL");
                    review.setHiddenReason(null);

                    reviewRepository.save(review);

                    System.out.println(
                            "⚠️ [REVIEW DEBUG] Gemini 오류로 NORMAL 처리"
                    );
                }

            } catch (Exception saveException) {

                System.err.println(
                        "❌ [REVIEW DEBUG] 오류 후 NORMAL 저장 실패: "
                                + saveException.getMessage()
                );
            }
        }
    }


    // =========================================================
    // 리뷰 수정
    // =========================================================
    public String updateReview(
            Long reviewId,
            String username,
            String content) {

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("리뷰 내용을 입력해주세요.");
        }

        Review review =
                reviewRepository.findById(reviewId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "리뷰를 찾을 수 없습니다."
                                )
                        );

        if (!review.getUsername().equals(username)) {
            throw new IllegalArgumentException(
                    "본인이 작성한 리뷰만 수정할 수 있습니다."
            );
        }

        String trimmedContent = content.trim();

        // 수정된 내용도 동일한 로컬 검사
        String updatedStatus =
                determineLocalReviewStatus(trimmedContent);

        // =====================================================
        // 🔎 DEBUG - 리뷰 수정 필터 결과
        // =====================================================
        System.out.println();
        System.out.println("🔎 [REVIEW DEBUG] 리뷰 수정");
        System.out.println("-------------------------------------------------");
        System.out.println("reviewId       = " + reviewId);
        System.out.println("placeId        = " + review.getPlaceId());
        System.out.println("restaurantName = " + review.getRestaurantName());
        System.out.println("content        = [" + trimmedContent + "]");
        System.out.println("updatedStatus  = " + updatedStatus);
        System.out.println("-------------------------------------------------");

        review.setContent(trimmedContent);
        review.setStatus(updatedStatus);

        if ("HIDDEN".equals(updatedStatus)) {
            review.setHiddenReason("AI/금칙어 검사");
        } else {
            review.setHiddenReason(null);
        }

        reviewRepository.save(review);

        return "리뷰가 수정되었습니다.";
    }


    // =========================================================
    // 리뷰 삭제
    // =========================================================
    public String deleteReview(
            Long reviewId,
            String username) {

        Review review =
                reviewRepository.findById(reviewId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "리뷰를 찾을 수 없습니다."
                                )
                        );

        if (!review.getUsername().equals(username)) {
            throw new IllegalArgumentException(
                    "본인이 작성한 리뷰만 삭제할 수 있습니다."
            );
        }

        reviewRepository.delete(review);

        return "리뷰가 삭제되었습니다.";
    }


    // =========================================================
    // 관리자 리뷰 상태 변경
    // =========================================================
    public void updateReviewStatus(
            Long reviewId,
            String status) {

        Review review =
                reviewRepository.findById(reviewId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "리뷰를 찾을 수 없습니다."
                                )
                        );

        if (!status.equals("NORMAL")
                && !status.equals("PENDING")
                && !status.equals("HIDDEN")) {

            throw new IllegalArgumentException(
                    "잘못된 리뷰 상태입니다."
            );
        }

        review.setStatus(status);

        /*
         * 관리자가 NORMAL 또는 PENDING으로 변경하면
         * 기존 숨김 사유 제거
         */
        if (!"HIDDEN".equals(status)) {
            review.setHiddenReason(null);
        }

        reviewRepository.save(review);
    }


    // =========================================================
    // 로컬 금칙어 / 의미 없는 내용 검사
    // =========================================================
    private String determineLocalReviewStatus(
            String content) {

        // -----------------------------------------------------
        // 1. 직접 지정한 금칙어 검사
        // -----------------------------------------------------
        String cleanedContent =
                content.replaceAll(" ", "").toLowerCase();

        for (String word : forbiddenWords) {

            String cleanedWord =
                    word.replaceAll(" ", "").toLowerCase();

            if (cleanedContent.contains(cleanedWord)) {

                System.out.println();
                System.out.println(
                        "🚨 [REVIEW FILTER] 금칙어 감지"
                );
                System.out.println(
                        "감지된 단어 = " + word
                );
                System.out.println(
                        "content = [" + content + "]"
                );
                System.out.println();

                return "HIDDEN";
            }
        }


        // -----------------------------------------------------
        // 1-1. 의미 없는 자음 / 모음 / 반복 문자 검사
        // -----------------------------------------------------
        String meaninglessContent =
                content.replaceAll("\\s+", "");

        // 자음 또는 모음만으로 이루어진 내용
        if (!meaninglessContent.isEmpty()
                && meaninglessContent.matches(
                        "^[ㄱ-ㅎㅏ-ㅣ]+$")) {

            return "PENDING";
        }


        // -----------------------------------------------------
        // 1-2. 동일한 문자 하나가 반복되는 경우
        // -----------------------------------------------------
        if (meaninglessContent.length() >= 4
                && meaninglessContent.matches(
                        "^(.)\\1+$")) {

            return "PENDING";
        }


        // -----------------------------------------------------
        // 1-3. 자주 발생하는 짧은 반복 표현
        // -----------------------------------------------------
        if (meaninglessContent.length() >= 3
                && meaninglessContent.matches(
                        "^(ㅋㅋ+|ㅎㅎ+|ㅠㅠ+|ㅜㅜ+|ㅇㅇ+|ㄴㄴ+|ㄱㄱ+)$")) {

            return "PENDING";
        }


        // -----------------------------------------------------
        // 2. Gemini API 키가 없으면 NORMAL
        // -----------------------------------------------------
        if (apikey == null
                || apikey.trim().isEmpty()) {

            return "NORMAL";
        }

        // 로컬 검사 통과
        return "NORMAL";
    }


    // =========================================================
    // Gemini 리뷰 상태 검사
    // =========================================================
    private String determineReviewStatusWithGemini(
            String content) {

        if (apikey == null
                || apikey.trim().isEmpty()) {

            return "NORMAL";
        }

        String url =
                GEMINI_API_URL + apikey.trim();

        RestTemplate restTemplate =
                createRestTemplate();

        HttpHeaders headers =
                new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_JSON
        );


        // -----------------------------------------------------
        // Gemini에게 리뷰 상태 판별 요청
        // -----------------------------------------------------
        String prompt =
                "당신은 리뷰 검토 AI입니다. "
                + "다음 리뷰 내용을 판단하여 반드시 "
                + "[NORMAL, PENDING, HIDDEN] 중 딱 한 단어만 대답하세요.\n"
                + "- NORMAL: 정상적이고 유용한 후기\n"
                + "- PENDING: 무의미한 자음/모음 나열, 짧은 도배, "
                + "비방 의심 등 관리자 확인이 필요한 경우\n"
                + "- HIDDEN: 명백한 욕설, 비속어, 성희롱, "
                + "심한 혐오 표현\n\n"
                + "리뷰 내용: "
                + content;


        Map<String, Object> part =
                new HashMap<>();

        part.put(
                "text",
                prompt
        );


        Map<String, Object> contentMap =
                new HashMap<>();

        contentMap.put(
                "parts",
                List.of(part)
        );


        Map<String, Object> requestBody =
                new HashMap<>();

        requestBody.put(
                "contents",
                List.of(contentMap)
        );


        HttpEntity<Map<String, Object>> requestEntity =
                new HttpEntity<>(
                        requestBody,
                        headers
                );


        try {

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(
                            url,
                            requestEntity,
                            Map.class
                    );

            String aiResponseText =
                    extractTextFromResponse(
                            response.getBody()
                    )
                    .trim()
                    .toUpperCase();


            System.out.println();
            System.out.println(
                    "🤖 [GEMINI DEBUG] AI 응답"
            );
            System.out.println(
                    "content = [" + content + "]"
            );
            System.out.println(
                    "AI response = [" + aiResponseText + "]"
            );
            System.out.println();


            if (aiResponseText.contains("HIDDEN")) {
                return "HIDDEN";
            }

            if (aiResponseText.contains("PENDING")) {
                return "PENDING";
            }

        } catch (Exception e) {

            System.err.println(
                    "Gemini 호출 중 오류 (NORMAL 처리): "
                            + e.getMessage()
            );

            return "NORMAL";
        }

        return "NORMAL";
    }


    // =========================================================
    // RestTemplate 생성
    // 연결 2초 / 읽기 3초
    // =========================================================
    private RestTemplate createRestTemplate() {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);

        return new RestTemplate(factory);
    }


    // =========================================================
    // Gemini 응답에서 텍스트 추출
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
                            "candidates"
                    );

            Map content =
                    (Map) candidates.get(0).get(
                            "content"
                    );

            List<Map> parts =
                    (List<Map>) content.get(
                            "parts"
                    );

            return (String) parts.get(0).get(
                    "text"
            );

        } catch (Exception e) {

            return "";
        }
    }


    // =========================================================
    // 전체 리뷰 조회
    // 탈퇴 회원 마스킹 적용
    // =========================================================
    public List<Review> findAll() {

        List<Review> reviews =
                reviewRepository.findAll();

        reviews.forEach(review -> {

            memberRepository
                    .findByUsername(
                            review.getUsername()
                    )
                    .ifPresentOrElse(
                            member -> {

                                review.setNickname(
                                        member.getNickname()
                                );

                                if (member.isWithdrawn()) {

                                    review.setUsername(
                                            "탈퇴한 회원"
                                    );
                                }

                            },
                            () -> {

                                review.setUsername(
                                        "탈퇴한 회원"
                                );
                            }
                    );
        });

        return reviews;
    }


    // =========================================================
    // 특정 사용자의 리뷰 조회
    // =========================================================
    public List<Review> findMyReviews(
            String username) {

        List<Review> reviews =
                reviewRepository.findByUsername(
                        username
                );

        reviews.forEach(review -> {

            memberRepository
                    .findByUsername(
                            review.getUsername()
                    )
                    .ifPresent(member ->
                            review.setNickname(
                                    member.getNickname()
                            )
                    );
        });

        return reviews;
    }


    // =========================================================
    // 특정 맛집 리뷰 조회
    // HIDDEN 리뷰는 사용자 화면에서 제외
    // =========================================================
    public List<Review> getReviewsByplaceId(
            String placeId) {

        System.out.println();
        System.out.println(
                "🔎 [REVIEW DEBUG] 맛집 리뷰 조회"
        );
        System.out.println(
                "조회 placeId = " + placeId
        );

        List<Review> reviews =
                reviewRepository.findByPlaceId(
                        placeId
                );

        System.out.println(
                "조회된 전체 리뷰 수 = " + reviews.size()
        );

        reviews.forEach(review -> {

            System.out.println(
                    "  reviewId=" + review.getId()
                            + " / placeId=" + review.getPlaceId()
                            + " / status=" + review.getStatus()
                            + " / content=[" + review.getContent() + "]"
            );
        });

        // 사용자 화면에서는 HIDDEN 리뷰를 보여주지 않음
        reviews.removeIf(
                review ->
                        "HIDDEN".equals(
                                review.getStatus()
                        )
        );

        System.out.println(
                "HIDDEN 제거 후 리뷰 수 = " + reviews.size()
        );

        reviews.forEach(review -> {

            memberRepository
                    .findByUsername(
                            review.getUsername()
                    )
                    .ifPresentOrElse(
                            member -> {

                                review.setNickname(
                                        member.getNickname()
                                );

                                if (member.isWithdrawn()) {

                                    review.setUsername(
                                            "탈퇴한 회원"
                                    );
                                }

                            },
                            () -> {

                                review.setUsername(
                                        "탈퇴한 회원"
                                );
                            }
                    );
        });

        System.out.println(
                "==============================================="
        );
        System.out.println();

        return reviews;
    }
}
