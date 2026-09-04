package com.yse.dev.review.Controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.yse.dev.review.DTO.ReviewRequestDTO;
import com.yse.dev.review.Entity.Review;
import com.yse.dev.review.Service.ReviewService;
import com.yse.dev.review.Service.RestaurantReactionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final RestaurantReactionService restaurantReactionService;

    // ==========================================
    // 리뷰 (Review) API
    // ==========================================

    // 1. 리뷰 작성
    @PostMapping("/reviews")
    public ResponseEntity<String> createReview(@RequestBody ReviewRequestDTO requestDTO) {
        try {
            String resultMessage = reviewService.createReview(
                    requestDTO.getPlaceId(),
                    requestDTO.getContent(),
                    requestDTO.getUsername(),
                    requestDTO.getRestaurantName(),
                    requestDTO.getRestaurantAddress(),
                    requestDTO.getRestaurantUrl()
            );
            return ResponseEntity.ok(resultMessage);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 2. 전체 리뷰 조회
    @GetMapping("/reviews")
    public List<Review> getReviews() {
        return reviewService.findAll();
    }

    // 3. 내가 작성한 리뷰 조회
    @GetMapping("/reviews/my/{username}")
    public List<Review> getMyReviews(@PathVariable("username") String username) {
        return reviewService.findMyReviews(username);
    }

    // 4. 특정 식당의 리뷰 조회
    @GetMapping("/reviews/place/{placeId}")
    public List<Review> getReviewsByPlaceId(@PathVariable("placeId") String placeId) {
        return reviewService.getReviewsByplaceId(placeId);
    }

    // 5. 리뷰 수정 (추가)
    @PutMapping("/reviews/{id}")
    public ResponseEntity<String> updateReview(
            @PathVariable("id") Long id,
            @RequestBody Map<String, String> request) {
        try {
            String content = request.get("content");
            reviewService.updateReview(id, content);
            return ResponseEntity.ok("리뷰가 성공적으로 수정되었습니다.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 6. 리뷰 삭제 (추가)
    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<String> deleteReview(@PathVariable("id") Long id) {
        try {
            reviewService.deleteReview(id);
            return ResponseEntity.ok("리뷰가 삭제되었습니다.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ==========================================
    // 좋아요 / 싫어요 (Reaction) API
    // ==========================================

    // 1. 반응 등록 / 변경 / 취소
    @PostMapping("/reactions")
    public ResponseEntity<?> toggleReaction(@RequestBody Map<String, String> request) {
        try {
            String placeId = request.get("placeId");
            String username = request.get("username");
            String reactionType = request.get("reactionType");

            Map<String, Object> result = restaurantReactionService.toggleReaction(
                    placeId,
                    username,
                    reactionType
            );
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 2. 특정 식당의 반응 개수 및 조회
    @GetMapping("/reactions/{placeId}")
    public ResponseEntity<?> getReaction(
            @PathVariable("placeId") String placeId,
            @RequestParam(value = "username", required = false) String username) {

        Map<String, Object> result = restaurantReactionService.getReactionResult(
                placeId,
                username
        );
        return ResponseEntity.ok(result);
    }
}
