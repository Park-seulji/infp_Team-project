# infp_Team-project

### 📊 ERD (Entity Relationship Diagram)

<img width="1518" height="888" alt="INFP팀_ERD drawio" src="https://github.com/user-attachments/assets/175bb47b-f48b-4ce6-b35c-72d28bc96c63" />


- **회원 (`member`) 중심 도메인**: 알림(`notification`), 맛집/관광지 리뷰 및 반응, 즐겨찾기(`favorite`) 연계
- **커뮤니티 (`community`) 도메인**: 게시글 기반 댓글(`community_reply`), 좋아요(`community_like`) 1:N 구조
- **독립 도메인**: 실시간 채팅(`chat_message`), 검색어 집계(`search_keyword`), 관리자(`admin`)

---
### 📑 요구사항 명세서
* 📎 [infp 요구사항 명세서 다운로드](https://github.com/user-attachments/files/32881906/infp.xlsx)
