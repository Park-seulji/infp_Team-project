# infp_Team-project

### 📊 ERD (Entity Relationship Diagram)

<img width="1518" height="888" alt="INFP팀_ERD drawio" src="https://github.com/user-attachments/assets/175bb47b-f48b-4ce6-b35c-72d28bc96c63" />


- **회원 (`member`) 중심 도메인**: 알림(`notification`), 맛집/관광지 리뷰 및 반응, 즐겨찾기(`favorite`) 연계
- **커뮤니티 (`community`) 도메인**: 게시글 기반 댓글(`community_reply`), 좋아요(`community_like`) 1:N 구조
- **독립 도메인**: 실시간 채팅(`chat_message`), 검색어 집계(`search_keyword`), 관리자(`admin`)

---
### 📑 요구사항 명세서
* 📎 [infp 요구사항 명세서 다운로드](https://github.com/user-attachments/files/32881906/infp.xlsx)


# 🍽️ 맛따라 여행따라 (infp_Team-project)
> **"관광지 중심의 여행에서 벗어나, 맛집을 중심으로 주변 여행지와 코스를 탐색하는 서비스"**

<br/>

## 📌 1. 프로젝트 소개
- **프로젝트명**: 맛따라 여행따라
- **팀명**: INFP (박슬지, 이남규, 장민지, 전은서)
- **진행 기간**: 2026.08.31 ~ 2026.10.15
- **기획 배경 및 목적**: 
  기존의 여행 서비스들이 '관광지'를 먼저 고르고 그 주변 식당을 찾는 방식이었다면, **'맛따라 여행따라'는 맛집을 우선 선택하고 해당 위치를 기반으로 인근 관광지와 맞춤형 여행 코스를 탐색**할 수 있도록 기획된 음식-관광 연계 여행 웹 플랫폼입니다.

<br/>


## 🛠️ 3. 기술 스택 (Tech Stack)

### Backend
![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![WebSocket](https://img.shields.io/badge/WebSocket-010101?style=for-the-badge&logo=socketdotio&logoColor=white)

### Frontend
![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=for-the-badge&logo=html5&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=for-the-badge&logo=css3&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0E?style=for-the-badge&logo=thymeleaf&logoColor=white)

### External API & Cloud
![Kakao Maps](https://img.shields.io/badge/Kakao_Maps_API-FFCD00?style=for-the-badge&logo=kakao&logoColor=black)
![OpenWeather](https://img.shields.io/badge/OpenWeather_API-EB6E4B?style=for-the-badge&logo=openweathermap&logoColor=white)
![YouTube](https://img.shields.io/badge/YouTube_Data_API-FF0000?style=for-the-badge&logo=youtube&logoColor=white)
![Google Gemini](https://img.shields.io/badge/Gemini_AI_API-8E75C2?style=for-the-badge&logo=google&logoColor=white)
![Render](https://img.shields.io/badge/Render-46E3B7?style=for-the-badge&logo=render&logoColor=black)
![Aiven](https://img.shields.io/badge/Aiven_DB-FF3554?style=for-the-badge&logo=aiven&logoColor=white)

<br/>

## ✨ 4. 핵심 기능 (Key Features)

### 📍 [Core] 맛집 기반 관광지 및 코스 추천
- **맛집 검색 & 카카오 지도 연동**: 지역 및 키워드 기반 음식점/관광지 탐색, 마커 및 인포윈도우 길찾기 제공
- **반경 3km 주변 관광지 탐색**: 선택한 맛집의 좌표(위·경도)를 기준으로 카카오 로컬 카테고리 검색(AT4)을 수행해 가까운 거리순으로 최대 10개 관광지 정보 제공
- **자동 여행 코스 구성**: 맛집과 주변 명소를 연계하여 당일 여행에 적합한 3가지 맞춤형 코스 자동 제안

### ⛅ 부가 추천 & 편의 기능
- **날씨 기반 서브 메뉴 추천**: OpenWeather API로 현재 지역 기온/날씨를 조회하고, 비·눈·기온 조건에 어울리는 추천 음식을 검색창에 즉시 연결
- **여행 테마 플레이리스트**: 오늘 날짜를 기반으로 YouTube API를 연동하여 여행 분위기에 어울리는 음악 플레이리스트 매일 자동 추천
- **AI 맛집 상담 챗봇**: Google Gemini AI를 활용해 24시간 실시간 맞춤형 맛집 질의응답 지원

### 🔒 안심 리뷰 & 커뮤니티 & 보안
- **2단계 클린 리뷰 시스템**: 1차 키워드 필터링(욕설/비속어 즉시 숨김) + 2차 Gemini AI 비동기 심사로 신뢰도 높은 후기 환경 구축
- **소통 커뮤니티 & 실시간 채팅**: 맛집·여행 후기 게시판(댓글/좋아요) 및 Spring WebSocket 기반 실시간 유저 채팅
- **통합 로그인 & 계정 보안**: 정규식 검증 기반 자체 가입/로그인(보안질문 계정 찾기) 및 카카오·네이버·구글 OAuth2 소셜 간편 로그인 지원

<br/>

## 📊 5. ERD (Entity Relationship Diagram)
<p align="center">
  <img width="1518" height="888" alt="INFP팀_ERD drawio" src="https://github.com/user-attachments/assets/175bb47b-f48b-4ce6-b35c-72d28bc96c63" />
</p>

- **회원 (`member`)**: 알림(`notification`), 맛집/관광지 리뷰 및 반응, 찜(`favorite`) 연계
- **커뮤니티 (`community`)**: 게시글 기반 댓글(`community_reply`), 좋아요(`community_like`) 1:N 구조
- **독립 도메인**: 실시간 채팅(`chat_message`), 검색어 집계(`search_keyword`), 관리자(`admin`)

<br/>

## 📄 6. 프로젝트 산출물
### 📑 요구사항 명세서
* 📎 [infp 요구사항 명세서 다운로드](https://github.com/user-attachments/files/32881906/infp.xlsx)
* 📎 [infp 발표자료 다운로드]()
