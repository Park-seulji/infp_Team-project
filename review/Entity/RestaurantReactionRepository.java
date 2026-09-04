package com.yse.dev.review.Entity;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RestaurantReactionRepository
        extends JpaRepository<RestaurantReaction, Long> {

    // 해당 사용자가 해당 식당에 남긴 반응 조회
    Optional<RestaurantReaction> findByPlaceIdAndUsername(
            String placeId,
            String username);

    // 좋아요 개수
    long countByPlaceIdAndReactionType(
            String placeId,
            String reactionType);

    // 해당 식당의 좋아요/싫어요 전체 삭제용
    void deleteByPlaceId(String placeId);
}
