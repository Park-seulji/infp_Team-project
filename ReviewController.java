package com.yse.dev.review.Controller;


import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import com.yse.dev.review.DTO.ReviewRequestDTO;
import com.yse.dev.review.Entity.Review;
import com.yse.dev.review.Service.ReviewService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    // 리뷰 작성
    @ResponseBody
    @PostMapping("/api/reviews")
    public ResponseEntity<String> createReview(
            @RequestBody ReviewRequestDTO requestDTO) {

        try {

            String resultMessage =
                    reviewService.createReview(
                    		requestDTO.getPlaceId(),
                            requestDTO.getContent(),
                            requestDTO.getUsername(),
                            requestDTO.getRestaurantName(),
                            requestDTO.getRestaurantAddress(),
                            requestDTO.getRestaurantUrl()
                            );

            return ResponseEntity.ok(resultMessage);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    // 전체 리뷰 조회
    @ResponseBody
    @GetMapping("/api/reviews")
    public List<Review> getReviews() {

        return reviewService.findAll();
    }

    // 내가 작성한 리뷰 조회
    @ResponseBody
    @GetMapping("/api/reviews/my/{username}")
    public List<Review> getMyReviews(
            @PathVariable("username") String username) {

        return reviewService.findMyReviews(username);
    }

    // 특정 식당의 리뷰 조회
    @ResponseBody
    @GetMapping("/api/reviews/place/{placeId}")
    public List<Review> getReviewsByPlaceId(
            @PathVariable("placeId") String placeId) {

        return reviewService.getReviewsByplaceId(placeId);
    }
}
