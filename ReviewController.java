package com.yse.dev.review;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ReviewController {
	
	private final ReviewService reviewService;
	
	// 1. 브라우저에서 /map 주소로 들어왔을 때 map.html 화면을 띄워주는 메서드
	@GetMapping("/map")
	public String mapPage() {
		return "map";
	}
	
	// 2. 프론트에서 리뷰 등록 요청을 보낼 때 데이터를 받아 처리하는 메서드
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

}