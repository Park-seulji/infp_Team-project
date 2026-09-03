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
	
	@Value("${gemini.api.key}")	// 임포트시 lombok인지
	private String apikey;
	
	private final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=";
	
	public String createReview(String content) {
		if(isContentInappropriate(content)) {
			throw new IllegalArgumentException("부적절한 내용이 포함되어있어 리뷰를 등록할 수 없습니다.");
		}
		Review review = Review.builder()
						.content(content)
						.build();
		
		reviewRepository.save(review);		//- 오류
		return "리뷰가 등록되었습니다.";
	}
	
	private boolean isContentInappropriate(String content) {
		String url = GEMINI_API_URL + apikey;
		RestTemplate restTemplate = new RestTemplate();
		
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		
		// 수정 후 (사용자가 입력한 실제 리뷰 내용이 들어가도록 변수 연결)
		String prompt = "다음 리뷰 내용에 욕설, 비속어, 광고성 내용, 또는 유해한 내용이 포함되어 있나요? 'true' 또는 'false'로만 답해주세요. 내용: " + content;
		
		Map<String, Object> part = new HashMap<>();
		part.put("text", prompt);
		
		Map<String, Object> contentMap = new HashMap<>();
		contentMap.put("parts", List.of(part));
		
		Map<String, Object> requstBody = new HashMap<>();
		requstBody.put("contents", List.of(contentMap));
		
		HttpEntity<Map<String, Object>> requestEmtity = new HttpEntity<>(requstBody, headers);
		
		try {
			ResponseEntity<Map> response = restTemplate.postForEntity(url, requestEmtity, Map.class);
			String aiResponseText = extractTextFromResponse(response.getBody());
			
			if(aiResponseText != null && aiResponseText.toLowerCase().contains("true")) {
				return true;
			}
		} catch(Exception e) {
			e.printStackTrace();
		}
		return false;
	}
	
	private String extractTextFromResponse(Map responseBody) {
		try {
			List<Map> candidates = (List<Map>) responseBody.get("candidates");
			Map content = (Map) candidates.get(0).get("content");
			List<Map> parts = (List<Map>) content.get("parts");
			return (String) parts.get(0).get("text");
		} catch(Exception e) {
			return "";
		}
	}
	public List<Review> findAll() {
	    return reviewRepository.findAll();
	}
	
}
