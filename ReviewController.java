package com.yse.dev.review;

import java.util.List; // 추가

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping; // 추가
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ReviewController {
    
    private final ReviewService reviewService;
    
    @GetMapping("/map")
    public String mapPage() {
        return "map";
    }
    
    @ResponseBody
    @PostMapping("/api/reviews")
    public ResponseEntity<String> createReview(@RequestBody ReviewRequestDTO requestDTO){
        try {
            String resultMessage = reviewService.createReview(requestDTO.getContent());
            return ResponseEntity.ok(resultMessage);
        }catch(IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
 // 저장된 리뷰 목록을 프론트엔드로 보내주는 조회 API
    @ResponseBody
    @GetMapping("/api/reviews")
    public List<Review> getReviews() {
        return reviewService.findAll(); // 서비스에 구현된 조회 메서드 호출
    }
}
