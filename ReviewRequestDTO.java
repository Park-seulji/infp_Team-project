package com.yse.dev.review.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewRequestDTO {

    private String content;

    private String username;
    
    private String placeId;
}
