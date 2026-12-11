# infp_Team-project


# 🍽️️ 맛따라 여행따라
> **"관광지 중심의 여행에서 벗어나, 맛집을 중심으로 주변 여행지와 코스를 탐색하는 서비스"**

<br>

## 📌 1. 프로젝트 소개
- **프로젝트명**: 맛따라 여행따라
- **팀명**: INFP (박슬지, 이남규, 장민지, 전은서)
- **진행 기간**: 2026.08.31 ~ 2026.10.15
- **기획 배경 및 목적**: 기존의 여행 서비스들이 '관광지'를 먼저 고르고 그 주변 식당을 찾는 방식이었다면, **'맛따라 여행따라'는 맛집을 우선 선택하고 해당 위치를 기반으로 인근 관광지와 맞춤형 여행 코스를 탐색**할 수 있도록 기획된 음식-관광 연계 여행 웹 플랫폼입니다.

<br>



## 👥 2. 팀원 소개 및 역할 분담 (Team & Roles)

<table width="100%">
  <thead>
    <tr>
      <th width="100">프로필</th>
      <th width="100">이름</th>
      <th width="220">역할</th>
      <th>담당 업무</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center">
        <img src="https://github.com/user-attachments/assets/4e1bf992-6dd5-476e-b7c7-0ff8ca4f58d6" width="80" />
      </td>
      <td align="center" nowrap>
        <strong>박슬지</strong>
      </td>
      <td align="center">
        AI / Community
      </td>
      <td>
        • Google Gemini AI API 연동 (AI 맛집 상담 챗봇)<br/>
        • 맛집/관광지 클린 리뷰 시스템 (1차 금칙어 + 2차 Gemini AI 비동기 검사)<br/>
        • 커뮤니티 게시판 (댓글, 좋아요) 및 Spring WebSocket 실시간 채팅 구현
      </td>
    </tr>
    <tr>
      <td align="center">
        <img src="https://github.com/user-attachments/assets/0b60c44d-19ff-4e8d-ba8d-5f78088d9051" width="80" />
      </td>
      <td align="center" nowrap>
        <strong>이남규</strong>
      </td>
      <td align="center">
        Backend / Database<br/>
        Docker Deployment<br/>
        (DevOps)
      </td>
      <td>
        • 회원가입, 로그인, 마이페이지(회원정보 관리) 구현<br/>
        • DB 모델링 및 서버 인프라 구축, 세션 관리 및 보안 정책 적용<br/>
        • Docker 기반 서버 배포 및 컨테이너 환경 구성<br/>
        • 관리자 페이지(회원 Soft Delete, 불량 리뷰/게시글 관리), YouTube 플레이리스트 연동
      </td>
    </tr>
    <tr>
      <td align="center">
        <img src="https://github.com/user-attachments/assets/6c24dd26-6753-448a-a4d7-a527f81ca7cd" width="80" />
      </td>
      <td align="center" nowrap>
        <strong>장민지</strong>
      </td>
      <td align="center">
        API / Map
      </td>
      <td>
        • Kakao Maps API 연동 (키워드/위치 기반 맛집 및 관광지 검색, 마커/인포윈도우)<br/>
        • 선택 맛집 기준 반경 3km 주변 관광명소 조회 및 상세 정보 연동<br/>
        • OpenWeatherMap API 기반 실시간 날씨 연동 및 날씨별 맞춤 메뉴 추천 로직 구현
      </td>
    </tr>
    <tr>
      <td align="center">
        <img src="https://github.com/user-attachments/assets/8314fef4-70e0-4673-9f5b-0c7205219486" width="80" />
      </td>
      <td align="center" nowrap>
        <strong>전은서</strong>
      </td>
      <td align="center">
        Frontend<br/>
        (Data & API)
      </td>
      <td>
        • 전체 데이터베이스 ERD 모델링 및 관계 설계<br/>
        • 맛집 및 3가지 테마별 추천 코스 UI/UX 구현 및 지도 연동<br/>
        • 카카오·네이버·구글 OAuth2 소셜 간편 로그인 연동<br/>
        • 관심 맛집 찜(Favorite) 중복 방지 및 트랜잭션 로직, Gemini AI 비동기 통신 연동
      </td>
    </tr>
  </tbody>
</table>

## 📅 3. 프로젝트 진행 일정 (WBS)

<img width="850" height="320" alt="화면 캡처 2026-10-14 141409" src="https://github.com/user-attachments/assets/2d506813-ad34-4ea6-abfd-f5ec2d782308" />


<br>

## 🛠️ 4. 기술 스택 (Tech Stack)

**Backend**  
![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white)
![WebSocket](https://img.shields.io/badge/WebSocket-010101?style=flat-square&logo=socketdotio&logoColor=white)

**Frontend**  
![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=flat-square&logo=html5&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=flat-square&logo=css3&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=flat-square&logo=javascript&logoColor=black)
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0E?style=flat-square&logo=thymeleaf&logoColor=white)

**External API & Deployment**  
![Kakao Maps](https://img.shields.io/badge/Kakao_Maps_API-FFCD00?style=flat-square&logo=kakao&logoColor=black)
![OpenWeather](https://img.shields.io/badge/OpenWeather_API-EB6E4B?style=flat-square&logo=openweathermap&logoColor=white)
![YouTube](https://img.shields.io/badge/YouTube_Data_API-FF0000?style=flat-square&logo=youtube&logoColor=white)
![Google Gemini](https://img.shields.io/badge/Gemini_AI_API-8E75C2?style=flat-square&logo=google&logoColor=white)
![Render](https://img.shields.io/badge/Render-46E3B7?style=flat-square&logo=render&logoColor=black)
![Aiven](https://img.shields.io/badge/Aiven_DB-FF3554?style=flat-square&logo=aiven&logoColor=white)



<br/>

## ✨ 5. 핵심 기능 (Key Features)

### 📍 [Core] 맛집 기반 관광지 및 코스 추천

<img width="700" height="455" alt="Animation-ezgif com-resize" src="https://github.com/user-attachments/assets/7efb6ba0-f1a3-4921-b810-437fb597140a" />


- **맛집 검색 & 카카오 지도 연동**: 지역 및 키워드 기반 음식점/관광지 탐색, 마커 및 인포윈도우 길찾기 제공
- **반경 3km 주변 관광지 탐색**: 선택한 맛집의 좌표(위·경도)를 기준으로 카카오 로컬 카테고리 검색(AT4)을 수행해 가까운 거리순으로 최대 10개 관광지 정보 제공
- **자동 여행 코스 구성**: 맛집과 주변 명소를 연계하여 당일 여행에 적합한 3가지 맞춤형 코스 자동 제안

<br>

### ⛅ 부가 추천 & 편의 기능

<img width="700" height="318" alt="Animation-ezgif com-resize (1)" src="https://github.com/user-attachments/assets/24466bf2-7214-4632-baa1-16f29ed43893" />


- **날씨 기반 서브 메뉴 추천**: OpenWeather API로 현재 지역 기온/날씨를 조회하고, 비·눈·기온 조건에 어울리는 추천 음식을 검색창에 즉시 연결
- **여행 테마 플레이리스트**: 오늘 날짜를 기반으로 YouTube API를 연동하여 여행 분위기에 어울리는 음악 플레이리스트 매일 자동 추천
- **AI 맛집 상담 챗봇**: Google Gemini AI를 활용해 24시간 실시간 맞춤형 맛집 질의응답 지원

<br>

### 🔒 안심 리뷰 & 커뮤니티 & 보안
- **2단계 클린 리뷰 시스템**: 1차 키워드 필터링(욕설/비속어 즉시 숨김) + 2차 Gemini AI 비동기 심사로 신뢰도 높은 후기 환경 구축
- **소통 커뮤니티 & 실시간 채팅**: 맛집·여행 후기 게시판(댓글/좋아요) 및 Spring WebSocket 기반 실시간 유저 채팅
- **통합 로그인 & 계정 보안**: 정규식 검증 기반 자체 가입/로그인(보안질문 계정 찾기) 및 카카오·네이버·구글 OAuth2 소셜 간편 로그인 지원


<br/>

## 📊 6. ERD (Entity Relationship Diagram)
<p align="center">
  <img width="1518" height="888" alt="INFP팀_ERD drawio" src="https://github.com/user-attachments/assets/175bb47b-f48b-4ce6-b35c-72d28bc96c63" />
</p>

- **회원 (`member`)**: 알림(`notification`), 맛집/관광지 리뷰 및 반응, 찜(`favorite`) 연계
- **커뮤니티 (`community`)**: 게시글 기반 댓글(`community_reply`), 좋아요(`community_like`) 1:N 구조
- **독립 도메인**: 실시간 채팅(`chat_message`), 검색어 집계(`search_keyword`), 관리자(`admin`)

<br/>

## 📄 7. 프로젝트 산출물
### 📑 요구사항 명세서
* 📎 [infp 요구사항 명세서 다운로드](https://github.com/user-attachments/files/32881906/infp.xlsx)
* 📎 [infp 발표자료 다운로드](https://github.com/user-attachments/files/33417442/_.pdf)
