package com.yse.dev.review.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "restaurant_reactions",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"place_id", "username"})
    }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantReaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 카카오 장소 ID
    @Column(name = "place_id", nullable = false)
    private String placeId;

    // 반응한 사용자
    @Column(nullable = false)
    private String username;

    // LIKE 또는 DISLIKE
    @Column(nullable = false)
    private String reactionType;
}
