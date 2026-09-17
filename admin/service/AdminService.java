package com.yse.dev.admin.service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.yse.dev.TourReview.Entity.TourReview;
import com.yse.dev.TourReview.Entity.TourReviewRepository;
import com.yse.dev.TourReview.Reaction.TourReactionRepository;
import com.yse.dev.admin.Entity.Admin;
import com.yse.dev.admin.Entity.AdminRepository;
import com.yse.dev.Member.Member;
import com.yse.dev.Member.MemberRepository;
import com.yse.dev.review.Restaurant.RestaurantReactionRepository;
import com.yse.dev.review.Review;
import com.yse.dev.review.ReviewRepository;
import com.yse.dev.review.ReviewService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminRepository adminRepository;
    private final MemberRepository memberRepository;
    private final ReviewRepository reviewRepository;
    private final ReviewService reviewService;
    private final RestaurantReactionRepository restaurantReactionRepository;
    private final TourReviewRepository tourReviewRepository;
    private final TourReactionRepository tourReactionRepository;


    // =========================
    // 관리자 로그인
    // =========================

    public boolean login(String username, String password) {

        if (username == null || username.isBlank()) {
            return false;
        }

        if (password == null || password.isBlank()) {
            return false;
        }

        Optional<Admin> admin = adminRepository.findByUsername(username);

        if (admin.isEmpty()) {
            return false;
        }

        return admin.get().getPassword().equals(password);
    }


    // =========================
    // 회원 관리
    // =========================

    // 전체 회원 조회
    public List<Member> findAllMembers() {
        return memberRepository.findByWithdrawnFalse();
    }

    // 탈퇴 회원 조회
    public List<Member> findWithdrawnMembers() {
        return memberRepository.findByWithdrawnTrue();
    }

    // 회원 상세 조회
    public Optional<Member> findMemberById(Long id) {
        return memberRepository.findById(id);
    }

    // 회원 삭제
    public void deleteMember(Long id) {
        memberRepository.deleteById(id);
    }

    // 탈퇴 회원 복구
    public boolean restoreMember(Long id) {

        Optional<Member> memberOpt = memberRepository.findById(id);

        if (memberOpt.isEmpty()) {
            return false;
        }

        Member member = memberOpt.get();

        if (!member.isWithdrawn()) {
            return false;
        }

        member.setWithdrawn(false);
        memberRepository.save(member);

        return true;
    }


    // =========================
    // 리뷰 관리
    // =========================

    // 전체 맛집 리뷰 조회
    public List<Review> findAllReviews() {

        List<Review> reviews = reviewRepository.findAll();

        /*
         * 가장 먼저 등록된 리뷰가 정상 리뷰가 되도록
         * id 기준 오름차순으로 정렬
         */
        reviews.sort(
            Comparator.comparing(
                Review::getId,
                Comparator.nullsLast(Comparator.naturalOrder())
            )
        );

        /*
         * 중복 리뷰 자동 숨김
         *
         * 중복 기준:
         * 1. 같은 username
         * 2. 같은 placeId
         * 3. 같은 content
         *
         * 가장 먼저 등록된 리뷰는 그대로 두고
         * 이후 등록된 동일 리뷰만 HIDDEN 처리
         */
        for (int i = 0; i < reviews.size(); i++) {

            Review current = reviews.get(i);

            // 이미 숨김 처리된 리뷰는 다시 처리하지 않음
            if ("HIDDEN".equals(current.getStatus())) {
                continue;
            }

            for (int j = 0; j < i; j++) {

                Review previous = reviews.get(j);

                // 이미 숨김된 이전 리뷰는 중복 기준에서 제외
                if ("HIDDEN".equals(previous.getStatus())) {
                    continue;
                }

                boolean sameUser =
                    Objects.equals(
                        previous.getUsername(),
                        current.getUsername()
                    );

                boolean samePlace =
                    Objects.equals(
                        previous.getPlaceId(),
                        current.getPlaceId()
                    );

                boolean sameContent =
                    previous.getContent() != null
                    && current.getContent() != null
                    && previous.getContent().trim()
                        .equals(current.getContent().trim());

                if (sameUser && samePlace && sameContent) {

                    current.setStatus("HIDDEN");

                    reviewRepository.save(current);

                    break;
                }
            }
        }

        return reviews;
    }


    // 전체 관광지 리뷰 조회
    public List<TourReview> findAllTourReviews() {
        return tourReviewRepository.findAll();
    }


    // 맛집 리뷰 삭제
    public void deleteReview(Long id) {
        reviewRepository.deleteById(id);
    }


    // 맛집 리뷰 상태 변경
    public void updateReviewStatus(Long id, String status) {

        Review review = reviewRepository.findById(id)
            .orElseThrow(
                () -> new IllegalArgumentException(
                    "리뷰를 찾을 수 없습니다."
                )
            );

        if (!status.equals("NORMAL")
                && !status.equals("PENDING")
                && !status.equals("HIDDEN")) {

            throw new IllegalArgumentException(
                "잘못된 리뷰 상태입니다."
            );
        }

        review.setStatus(status);

        reviewRepository.save(review);
    }


    // 관광지 리뷰 삭제
    public void deleteTourReview(Long id) {
        tourReviewRepository.deleteById(id);
    }


    // 관광지 리뷰 상태 변경
    public void updateTourReviewStatus(Long id, String status) {

        TourReview review = tourReviewRepository.findById(id)
            .orElseThrow(
                () -> new IllegalArgumentException(
                    "관광지 리뷰를 찾을 수 없습니다."
                )
            );

        if (!status.equals("NORMAL")
                && !status.equals("PENDING")
                && !status.equals("HIDDEN")) {

            throw new IllegalArgumentException(
                "잘못된 리뷰 상태입니다."
            );
        }

        review.setStatus(status);

        tourReviewRepository.save(review);
    }


    // =========================
    // 좋아요 / 싫어요
    // =========================

    // 맛집 좋아요
    public long getLikeCount() {
        return restaurantReactionRepository.countByReactionType("LIKE");
    }

    // 맛집 싫어요
    public long getDislikeCount() {
        return restaurantReactionRepository.countByReactionType("DISLIKE");
    }

    // 관광지 좋아요
    public long getTourLikeCount() {
        return tourReactionRepository.countByReactionType("LIKE");
    }

    // 관광지 싫어요
    public long getTourDislikeCount() {
        return tourReactionRepository.countByReactionType("DISLIKE");
    }


    // =========================
    // 관리자 대시보드 통계
    // =========================

    // 전체 회원 수
    public long getMemberCount() {
        return memberRepository.count();
    }

    // 전체 맛집 리뷰 수
    public long getRestaurantReviewCount() {
        return reviewRepository.count();
    }

    // 전체 관광지 리뷰 수
    public long getTourReviewCount() {
        return tourReviewRepository.count();
    }

    // 탈퇴 회원 수
    public long getWithdrawnMemberCount() {
        return memberRepository.findByWithdrawnTrue().size();
    }
}
