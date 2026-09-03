package com.yse.dev.review.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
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
    
    // MapController와 충돌하는 @GetMapping("/map")은 삭제했습니다.
    
    // 1. 리뷰 등록 API
    @ResponseBody
    @PostMapping("/api/reviews")
    public ResponseEntity<String> createReview(@RequestBody ReviewRequestDTO requestDTO){
        try {
            String resultMessage = reviewService.createReview(requestDTO.getContent());
            return ResponseEntity.ok(resultMessage);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 2. 저장된 리뷰 목록을 프론트엔드로 보내주는 조회 API (팀원 추가 코드 유지)
    @ResponseBody
    @GetMapping("/api/reviews")
    public List<Review> getReviews() {
        return reviewService.findAll();
    }
}
