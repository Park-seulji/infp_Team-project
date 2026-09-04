package com.yse.dev.review.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewRequestDTO {

    private String content;

    private String username;
    
    private String placeId;
    
    // 식당 이름
    private String restaurantName;

    // 식당 주소
    private String restaurantAddress;

    // 카카오맵 URL
    private String restaurantUrl;
}
