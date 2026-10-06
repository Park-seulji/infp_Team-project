package com.yse.dev.map.Controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.yse.dev.favorite.Entity.Favorite;
import com.yse.dev.favorite.Entity.FavoriteRepository;
import com.yse.dev.review.Entity.RestaurantReaction;
import com.yse.dev.review.Entity.RestaurantReactionRepository;
import com.yse.dev.review.Entity.Review;
import com.yse.dev.review.Entity.ReviewRepository;
import com.yse.dev.map.Service.MapService;

@Controller
public class MapController {

    private final MapService ms;
    private final ReviewRepository reviewRepository;
    private final RestaurantReactionRepository restaurantReactionRepository;
    private final FavoriteRepository favoriteRepository;

    public MapController(
            MapService ms,
            ReviewRepository reviewRepository,
            RestaurantReactionRepository restaurantReactionRepository,
            FavoriteRepository favoriteRepository) {

        this.ms = ms;
        this.reviewRepository = reviewRepository;
        this.restaurantReactionRepository = restaurantReactionRepository;
        this.favoriteRepository = favoriteRepository;
    }

    @GetMapping("/map")
    public String map() {
        return "map";
    }

    @GetMapping("/mobile")
    public String mobileMap() {
        return "mobile";
    }

    @GetMapping("/mobile-mypage")
    public String mobileMypage() {
        return "mobile-mypage";
    }

    @GetMapping("/api/search")
    @ResponseBody
    public String search(
            @RequestParam("keyword") String keyword,
            @RequestParam("type") String type) {

        return ms.search(keyword, type);
    }

    // 선택한 맛집 주변 관광지 검색
    @GetMapping("/api/nearby-tour")
    @ResponseBody
    public String nearbyTour(
            @RequestParam("lat") double lat,
            @RequestParam("lng") double lng) {

        return ms.nearbyTour(lat, lng);
    }

    /*
     * 카카오 검색 결과에 없는
     * 우리 사이트 DB의 맛집을 조회
     *
     * 리뷰 + 좋아요 + 찜에 등록된 맛집을 모두 가져온다.
     */
    @GetMapping("/api/search-db-restaurants")
    @ResponseBody
    public List<Map<String, Object>> searchDbRestaurants(
            @RequestParam("keyword") String keyword) {

        Map<String, Map<String, Object>> restaurantMap = new LinkedHashMap<>();

        // =========================
        // 1. 리뷰가 있는 맛집
        // =========================
        List<Review> reviews = reviewRepository.findAll();

        for (Review review : reviews) {

            if (review.getPlaceId() == null || review.getPlaceId().isBlank()) {
                continue;
            }

            String name = review.getRestaurantName();
            String address = review.getRestaurantAddress();

            if (!matchesKeyword(keyword, name, address)) {
                continue;
            }

            Map<String, Object> restaurant =
                    restaurantMap.computeIfAbsent(
                            review.getPlaceId(),
                            id -> createRestaurant(
                                    id,
                                    name,
                                    address,
                                    review.getRestaurantUrl()
                            )
                    );

            int reviewCount =
                    ((Number) restaurant.getOrDefault("reviewCount", 0)).intValue();

            restaurant.put("reviewCount", reviewCount + 1);
        }

        // =========================
        // 2. 좋아요가 있는 맛집
        // =========================
        List<RestaurantReaction> reactions =
                restaurantReactionRepository.findAll();

        for (RestaurantReaction reaction : reactions) {

            if (reaction.getPlaceId() == null ||
                    reaction.getPlaceId().isBlank()) {
                continue;
            }

            String name = reaction.getRestaurantName();
            String address = reaction.getRestaurantAddress();

            if (!matchesKeyword(keyword, name, address)) {
                continue;
            }

            Map<String, Object> restaurant =
                    restaurantMap.computeIfAbsent(
                            reaction.getPlaceId(),
                            id -> createRestaurant(
                                    id,
                                    name,
                                    address,
                                    reaction.getRestaurantUrl()
                            )
                    );

            /*
             * 일단 reactionType이 LIKE인 데이터를 좋아요로 계산
             *
             * 실제 프로젝트에서 사용하는 값이 다르면
             * 다음 단계에서 수정하면 된다.
             */
            if ("LIKE".equalsIgnoreCase(reaction.getReactionType())) {

                int likeCount =
                        ((Number) restaurant.getOrDefault("likeCount", 0)).intValue();

                restaurant.put("likeCount", likeCount + 1);
            }
        }

        // =========================
        // 3. 찜이 있는 맛집
        // =========================
        List<Favorite> favorites = favoriteRepository.findAll();

        for (Favorite favorite : favorites) {

            if (favorite.getPlaceId() == null ||
                    favorite.getPlaceId().isBlank()) {
                continue;
            }

            String name = favorite.getPlaceName();
            String address = favorite.getAddress();

            if (!matchesKeyword(keyword, name, address)) {
                continue;
            }

            Map<String, Object> restaurant =
                    restaurantMap.computeIfAbsent(
                            favorite.getPlaceId(),
                            id -> createRestaurant(
                                    id,
                                    name,
                                    address,
                                    favorite.getPlaceUrl()
                            )
                    );

            int favoriteCount =
                    ((Number) restaurant.getOrDefault("favoriteCount", 0)).intValue();

            restaurant.put("favoriteCount", favoriteCount + 1);

            // 좌표가 있으면 저장
            Map<String, Object> existing = restaurant;

            if (existing.get("x") == null && favorite.getX() != null) {
                existing.put("x", favorite.getX());
            }

            if (existing.get("y") == null && favorite.getY() != null) {
                existing.put("y", favorite.getY());
            }

            if (existing.get("phone") == null && favorite.getPhone() != null) {
                existing.put("phone", favorite.getPhone());
            }

            if (existing.get("categoryName") == null &&
                    favorite.getCategoryName() != null) {

                existing.put("categoryName", favorite.getCategoryName());
            }
        }

        return new ArrayList<>(restaurantMap.values());
    }

    private Map<String, Object> createRestaurant(
            String placeId,
            String name,
            String address,
            String placeUrl) {

        Map<String, Object> restaurant = new LinkedHashMap<>();

        restaurant.put("placeId", placeId);
        restaurant.put("placeName", name);
        restaurant.put("address", address);
        restaurant.put("placeUrl", placeUrl);

        restaurant.put("likeCount", 0);
        restaurant.put("reviewCount", 0);
        restaurant.put("favoriteCount", 0);

        restaurant.put("x", null);
        restaurant.put("y", null);
        restaurant.put("phone", null);
        restaurant.put("categoryName", "음식점");

        return restaurant;
    }

    /*
     * 검색어가
     * 맛집 이름 또는 주소에 포함되어 있는지 확인
     *
     * 예:
     * "서울"
     * → 서울에 있는 DB 맛집
     *
     * "성심당"
     * → 성심당이 들어간 맛집
     */
    private boolean matchesKeyword(
            String keyword,
            String name,
            String address) {

        if (keyword == null || keyword.isBlank()) {
            return true;
        }

        String search = keyword.trim().toLowerCase();

        String restaurantName =
                name == null ? "" : name.toLowerCase();

        String restaurantAddress =
                address == null ? "" : address.toLowerCase();

        return restaurantName.contains(search)
                || restaurantAddress.contains(search);
    }

    @GetMapping("/trip")
    public String trip() {
        return "trip";
    }

    @GetMapping("/mypage")
    public String mypage() {
        return "mypage";
    }
}
