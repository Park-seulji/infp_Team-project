<!DOCTYPE html>
<html lang="ko" xmlns:th="http://www.thymeleaf.org">

<head>

    <meta charset="UTF-8">

    <title>리뷰 관리</title>

    <style>

        body {
            margin: 0;
            padding: 30px;
            font-family: Arial, sans-serif;
            background-color: #f5f5f5;
        }

        .container {
            max-width: 1200px;
            margin: 0 auto;
        }

        h1 {
            margin-bottom: 20px;
        }

        h2 {
            margin-top: 35px;
            margin-bottom: 12px;
        }

        .top-area {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 20px;
        }

        .back-btn {
            padding: 10px 16px;
            border: none;
            border-radius: 6px;
            background-color: #555;
            color: white;
            cursor: pointer;
        }

        .review-count {
            font-size: 16px;
            color: #555;
        }

        .section-count {
            font-size: 14px;
            color: #666;
            margin-bottom: 10px;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            background-color: white;
        }

        th,
        td {
            border: 1px solid #ddd;
            padding: 12px;
            text-align: center;
        }

        th {
            background-color: #eee;
        }

        .tour-table th {
            background-color: #fff3cd;
        }

        .content {
            text-align: left;
            max-width: 400px;
            word-break: break-word;
        }

        .address {
            text-align: left;
            max-width: 250px;
            word-break: break-word;
        }

        .delete-btn {
            padding: 7px 12px;
            border: none;
            border-radius: 5px;
            background-color: #d9534f;
            color: white;
            cursor: pointer;
        }

        .delete-btn:hover {
            background-color: #c9302c;
        }

        .empty {
            padding: 40px;
            text-align: center;
            color: #777;
            background-color: white;
            border: 1px solid #ddd;
        }

        /* 페이지네이션 */
        .pagination {
            display: flex;
            justify-content: center;
            align-items: center;
            gap: 6px;
            margin-top: 18px;
            margin-bottom: 30px;
        }

        .pagination button {
            min-width: 36px;
            height: 36px;
            padding: 0 10px;
            border: 1px solid #ddd;
            border-radius: 5px;
            background-color: white;
            color: #555;
            cursor: pointer;
            font-size: 14px;
        }

        .pagination button:hover {
            background-color: #f0f0f0;
        }

        .pagination button.active {
            background-color: #555;
            color: white;
            border-color: #555;
        }

        .pagination button:disabled {
            color: #aaa;
            background-color: #f5f5f5;
            cursor: default;
        }

    </style>

</head>

<body>

<div class="container">

    <div class="top-area">

        <div>

            <h1>리뷰 관리</h1>

            <div class="review-count">

                전체 리뷰 수:
                <span th:text="${#lists.size(reviews) + #lists.size(tourReviews)}">0</span>개

            </div>

        </div>

        <button class="back-btn" onclick="goToDashboard()">
            관리자 대시보드
        </button>

    </div>


    <!-- ==================== 맛집 리뷰 ==================== -->

    <h2>🍽️ 맛집 리뷰</h2>

    <div class="section-count">

        맛집 리뷰 수:
        <strong th:text="${#lists.size(reviews)}">0</strong>개

    </div>


    <table th:if="${!#lists.isEmpty(reviews)}">

        <thead>

        <tr>

            <th>번호</th>
            <th>작성자</th>
            <th>식당명</th>
            <th>식당 주소</th>
            <th>리뷰 내용</th>
            <th>관리</th>

        </tr>

        </thead>

        <tbody id="restaurant-review-body">

        <tr th:each="review : ${reviews}">

            <td class="review-number">
                1
            </td>

            <td th:text="${review.username}">
                user
            </td>

            <td th:text="${review.restaurantName}">
                식당 이름
            </td>

            <td class="address"
                th:text="${review.restaurantAddress}">
                식당 주소
            </td>

            <td class="content"
                th:text="${review.content}">
                리뷰 내용
            </td>

            <td>

                <button class="delete-btn"
                        th:onclick="'deleteReview(' + ${review.id} + ')'">

                    삭제

                </button>

            </td>

        </tr>

        </tbody>

    </table>


    <div class="empty"
         th:if="${#lists.isEmpty(reviews)}">

        등록된 맛집 리뷰가 없습니다.

    </div>


    <!-- 맛집 페이지네이션 -->
    <div id="restaurant-pagination"
         class="pagination">
    </div>



    <!-- ==================== 관광지 리뷰 ==================== -->

    <h2>🏞️ 관광지 리뷰</h2>

    <div class="section-count">

        관광지 리뷰 수:
        <strong th:text="${#lists.size(tourReviews)}">0</strong>개

    </div>


    <table class="tour-table"
           th:if="${!#lists.isEmpty(tourReviews)}">

        <thead>

        <tr>

            <th>번호</th>
            <th>작성자</th>
            <th>관광지명</th>
            <th>리뷰 내용</th>
            <th>작성일</th>
            <th>관리</th>

        </tr>

        </thead>

        <tbody id="tour-review-body">

        <tr th:each="review : ${tourReviews}">

            <td class="review-number">
                1
            </td>

            <td th:text="${review.writer}">
                user
            </td>

            <td th:text="${review.spotName}">
                관광지 이름
            </td>

            <td class="content"
                th:text="${review.content}">
                리뷰 내용
            </td>

            <td th:text="${#temporals.format(review.createdAt, 'yyyy-MM-dd HH:mm')}">
                2026-09-15 10:00
            </td>

            <td>

                <button class="delete-btn"
                        th:onclick="'deleteTourReview(' + ${review.id} + ')'">

                    삭제

                </button>

            </td>

        </tr>

        </tbody>

    </table>


    <div class="empty"
         th:if="${#lists.isEmpty(tourReviews)}">

        등록된 관광지 리뷰가 없습니다.

    </div>


    <!-- 관광지 페이지네이션 -->
    <div id="tour-pagination"
         class="pagination">
    </div>

</div>


<script>

    // 한 페이지에 표시할 리뷰 수
    const REVIEWS_PER_PAGE = 10;


    // 현재 페이지
    let restaurantCurrentPage = 1;
    let tourCurrentPage = 1;


    // 대시보드 이동
    function goToDashboard() {

        location.href = "/api/admin/dashboard";

    }


    // ================================
    // 맛집 리뷰 페이지네이션
    // ================================

    function setupRestaurantPagination() {

        const tbody =
            document.getElementById("restaurant-review-body");

        const pagination =
            document.getElementById("restaurant-pagination");

        if (!tbody || !pagination) {
            return;
        }

        const rows =
            Array.from(tbody.querySelectorAll("tr"));

        const totalPages =
            Math.ceil(rows.length / REVIEWS_PER_PAGE);

        if (totalPages <= 1) {

            pagination.innerHTML = "";

            rows.forEach(row => {
                row.style.display = "";
            });

            return;
        }

        renderRestaurantPage(1);

    }


    function renderRestaurantPage(page) {

        const tbody =
            document.getElementById("restaurant-review-body");

        const pagination =
            document.getElementById("restaurant-pagination");

        if (!tbody || !pagination) {
            return;
        }

        const rows =
            Array.from(tbody.querySelectorAll("tr"));

        const totalPages =
            Math.ceil(rows.length / REVIEWS_PER_PAGE);

        restaurantCurrentPage = page;

        // 모든 행 숨기기
        rows.forEach(row => {
            row.style.display = "none";
        });

        // 현재 페이지의 행만 표시
        const start =
            (page - 1) * REVIEWS_PER_PAGE;

        const end =
            start + REVIEWS_PER_PAGE;

			rows.slice(start, end).forEach((row, index) => {
			    row.style.display = "";

			    const numberCell = row.querySelector(".review-number");

			    if (numberCell) {
			        numberCell.textContent = start + index + 1;
			    }
			});

        // 페이지 버튼 생성
        pagination.innerHTML = "";


        // 이전 버튼
        const prevButton =
            document.createElement("button");

        prevButton.textContent = "‹";

        prevButton.disabled =
            page === 1;

        prevButton.onclick = function() {

            if (restaurantCurrentPage > 1) {

                renderRestaurantPage(
                    restaurantCurrentPage - 1
                );

            }

        };

        pagination.appendChild(prevButton);


        // 페이지 번호
        for (let i = 1; i <= totalPages; i++) {

            const button =
                document.createElement("button");

            button.textContent = i;

            if (i === page) {
                button.classList.add("active");
            }

            button.onclick = function() {

                renderRestaurantPage(i);

            };

            pagination.appendChild(button);

        }


        // 다음 버튼
        const nextButton =
            document.createElement("button");

        nextButton.textContent = "›";

        nextButton.disabled =
            page === totalPages;

        nextButton.onclick = function() {

            if (restaurantCurrentPage < totalPages) {

                renderRestaurantPage(
                    restaurantCurrentPage + 1
                );

            }

        };

        pagination.appendChild(nextButton);

    }



    // ================================
    // 관광지 리뷰 페이지네이션
    // ================================

    function setupTourPagination() {

        const tbody =
            document.getElementById("tour-review-body");

        const pagination =
            document.getElementById("tour-pagination");

        if (!tbody || !pagination) {
            return;
        }

        const rows =
            Array.from(tbody.querySelectorAll("tr"));

        const totalPages =
            Math.ceil(rows.length / REVIEWS_PER_PAGE);

        if (totalPages <= 1) {

            pagination.innerHTML = "";

            rows.forEach(row => {
                row.style.display = "";
            });

            return;
        }

        renderTourPage(1);

    }


    function renderTourPage(page) {

        const tbody =
            document.getElementById("tour-review-body");

        const pagination =
            document.getElementById("tour-pagination");

        if (!tbody || !pagination) {
            return;
        }

        const rows =
            Array.from(tbody.querySelectorAll("tr"));

        const totalPages =
            Math.ceil(rows.length / REVIEWS_PER_PAGE);

        tourCurrentPage = page;

        // 모든 행 숨기기
        rows.forEach(row => {
            row.style.display = "none";
        });

        // 현재 페이지의 행만 표시
        const start =
            (page - 1) * REVIEWS_PER_PAGE;

        const end =
            start + REVIEWS_PER_PAGE;

			rows.slice(start, end).forEach((row, index) => {
			    row.style.display = "";

			    const numberCell = row.querySelector(".review-number");

			    if (numberCell) {
			        numberCell.textContent = start + index + 1;
			    }
			});

        // 페이지 버튼 생성
        pagination.innerHTML = "";


        // 이전 버튼
        const prevButton =
            document.createElement("button");

        prevButton.textContent = "‹";

        prevButton.disabled =
            page === 1;

        prevButton.onclick = function() {

            if (tourCurrentPage > 1) {

                renderTourPage(
                    tourCurrentPage - 1
                );

            }

        };

        pagination.appendChild(prevButton);


        // 페이지 번호
        for (let i = 1; i <= totalPages; i++) {

            const button =
                document.createElement("button");

            button.textContent = i;

            if (i === page) {
                button.classList.add("active");
            }

            button.onclick = function() {

                renderTourPage(i);

            };

            pagination.appendChild(button);

        }


        // 다음 버튼
        const nextButton =
            document.createElement("button");

        nextButton.textContent = "›";

        nextButton.disabled =
            page === totalPages;

        nextButton.onclick = function() {

            if (tourCurrentPage < totalPages) {

                renderTourPage(
                    tourCurrentPage + 1
                );

            }

        };

        pagination.appendChild(nextButton);

    }



    // ================================
    // 맛집 리뷰 삭제
    // ================================

    function deleteReview(id) {

        const confirmed =
            confirm("정말 이 맛집 리뷰를 삭제하시겠습니까?");

        if (!confirmed) {
            return;
        }

        fetch("/api/admin/reviews/" + id, {

            method: "DELETE"

        })

        .then(response => {

            if (!response.ok) {
                throw new Error("맛집 리뷰 삭제에 실패했습니다.");
            }

            return response.text();

        })

        .then(message => {

            alert(message);

            location.reload();

        })

        .catch(error => {

            alert(error.message);

        });

    }



    // ================================
    // 관광지 리뷰 삭제
    // ================================

    function deleteTourReview(id) {

        const confirmed =
            confirm("정말 이 관광지 리뷰를 삭제하시겠습니까?");

        if (!confirmed) {
            return;
        }

        fetch("/api/admin/tour-reviews/" + id, {

            method: "DELETE"

        })

        .then(response => {

            if (!response.ok) {
                throw new Error("관광지 리뷰 삭제에 실패했습니다.");
            }

            return response.text();

        })

        .then(message => {

            alert(message);

            location.reload();

        })

        .catch(error => {

            alert(error.message);

        });

    }



    // ================================
    // 페이지 로딩 시 실행
    // ================================

    document.addEventListener("DOMContentLoaded", function() {

        setupRestaurantPagination();

        setupTourPagination();

    });

</script>

</body>

</html>
