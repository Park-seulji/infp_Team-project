/* =========================================================
   모바일 전용 보조 기능
   ========================================================= */


/* ---------------------------------------------------------
   모바일 메뉴
--------------------------------------------------------- */

function openMobileMenu(){

    const m = document.getElementById('mobile-menu-modal');

    if(m){
        m.classList.add('show');
    }

}

function closeMobileMenu(){

    const m = document.getElementById('mobile-menu-modal');

    if(m){
        m.classList.remove('show');
    }

}


/* ---------------------------------------------------------
   플레이리스트 YouTube 이동
--------------------------------------------------------- */

function openCurrentPlaylistOnYoutube(){

    try{

        if(
            typeof currentTravelPlaylistUrl !== 'undefined' &&
            currentTravelPlaylistUrl
        ){

            window.open(
                currentTravelPlaylistUrl,
                '_blank'
            );

            return;
        }

    }catch(e){

        console.log(e);

    }

    alert('현재 플레이리스트를 불러오는 중입니다.');

}


/* ---------------------------------------------------------
   지도 이동
--------------------------------------------------------- */

function scrollToMap(){

    const m = document.getElementById('map');

    if(m){

        m.scrollIntoView({
            behavior:'smooth',
            block:'center'
        });

    }

}


/* =========================================================
   모바일 관광지 검색
   ========================================================= */

async function mobileSearchTourist(query){

    const input =
        document.getElementById('search-input');

    const list =
        document.getElementById('restaurant-list');

    const empty =
        document.getElementById('empty-state');

    if(input){
        input.value = query;
    }

    if(empty){
        empty.style.display = 'none';
    }

    if(!list){
        return;
    }

    list.style.display = 'flex';

    list.innerHTML =
        '<p style="text-align:center;color:#888;padding:30px">' +
        '관광지를 찾는 중입니다...' +
        '</p>';

    try{

        const keyword =
            (query || '대전 관광지')
            .replace(/관광지/g,'')
            .trim() || '대전';

        const url =
            'https://dapi.kakao.com/v2/local/search/keyword.json' +
            '?query=' +
            encodeURIComponent(keyword + ' 관광지') +
            '&category_group_code=AT4&size=15';

        const res = await fetch(url,{

            headers:{
                Authorization:
                    `KakaoAK ${KAKAO_REST_API_KEY}`
            }

        });

        if(!res.ok){

            throw new Error(
                `관광지 검색 실패: HTTP ${res.status}`
            );

        }

        const data = await res.json();

        const places =
            data.documents || [];

        currentTourPlaces = places;

        currentPlaces = [];

        if(typeof clearMarkers === 'function'){

            clearMarkers(mainMarkers);

        }

        list.innerHTML = '';

        if(!places.length){

            list.innerHTML =
                '<p style="text-align:center;color:#888;padding:30px">' +
                '검색 결과가 없습니다.' +
                '</p>';

            return;
        }


        places.forEach((place,index)=>{

            const card =
                document.createElement('div');

            card.className = 'rest-card';

            card.id =
                `tour-${place.id}`;


            const info =
                document.createElement('div');

            info.className =
                'rest-card-info';

            info.innerHTML = `

                <span class="rest-card-badge">
                    관광명소
                </span>

                <h4>
                    ${index + 1}.
                    ${escapeMobile(place.place_name)}
                </h4>

                <p>
                    📍
                    ${escapeMobile(
                        place.road_address_name ||
                        place.address_name ||
                        '주소 정보 없음'
                    )}
                </p>

                <p>
                    📏
                    ${
                        place.distance
                        ? escapeMobile(place.distance) + 'm'
                        : '거리 정보 없음'
                    }
                </p>

                <div class="reaction-wrap">

                    <button
                        class="reaction-btn like-btn"
                        id="like-btn-${place.id}">

                        👍
                        <span id="like-count-${place.id}">
                            0
                        </span>

                    </button>

                    <button
                        class="reaction-btn dislike-btn"
                        id="dislike-btn-${place.id}">

                        👎
                        <span id="dislike-count-${place.id}">
                            0
                        </span>

                    </button>

                </div>

            `;


            const reviewBtn =
                document.createElement('button');

            reviewBtn.className =
                'heart-btn';

            reviewBtn.style.color =
                '#f59f00';

            reviewBtn.title =
                '관광지 리뷰';

            reviewBtn.innerHTML =
                '<i class="fa-solid fa-comment"></i>';


            reviewBtn.addEventListener(
                'click',
                function(event){

                    event.stopPropagation();

                    selectMobileTourist(place);

                    openTourReviewModal(place);

                }
            );


            card.appendChild(info);

            card.appendChild(reviewBtn);

            list.appendChild(card);


            card.addEventListener(
                'click',
                function(){

                    selectMobileTourist(place);

                }
            );


            const likeBtn =
                document.getElementById(
                    `like-btn-${place.id}`
                );

            const dislikeBtn =
                document.getElementById(
                    `dislike-btn-${place.id}`
                );


            if(likeBtn){

                likeBtn.addEventListener(
                    'click',
                    e =>
                        toggleTourReaction(
                            e,
                            place.id,
                            'LIKE'
                        )
                );

            }


            if(dislikeBtn){

                dislikeBtn.addEventListener(
                    'click',
                    e =>
                        toggleTourReaction(
                            e,
                            place.id,
                            'DISLIKE'
                        )
                );

            }


            if(
                typeof loadTourReactions ===
                'function'
            ){

                loadTourReactions(place.id);

            }


            if(
                typeof kakao !== 'undefined' &&
                mainMap
            ){

                const pos =
                    new kakao.maps.LatLng(
                        parseFloat(place.y),
                        parseFloat(place.x)
                    );

                const marker =
                    new kakao.maps.Marker({

                        position:pos,
                        map:mainMap

                    });

                mainMarkers.push(marker);


                kakao.maps.event.addListener(
                    marker,
                    'click',
                    function(){

                        selectMobileTourist(place);

                    }
                );

            }

        });


        if(mainMap && places[0]){

            mainMap.setCenter(
                new kakao.maps.LatLng(
                    parseFloat(places[0].y),
                    parseFloat(places[0].x)
                )
            );

        }


        document
            .querySelector('.restaurant-section')
            ?.scrollIntoView({
                behavior:'smooth',
                block:'start'
            });


    }catch(e){

        console.error(
            '모바일 관광지 검색 오류:',
            e
        );

        list.innerHTML =
            '<p style="text-align:center;color:#e74c3c;padding:30px">' +
            '관광지 정보를 불러오지 못했습니다.' +
            '<br><small>잠시 후 다시 시도해주세요.</small>' +
            '</p>';

    }

}


/* ---------------------------------------------------------
   HTML escape
--------------------------------------------------------- */

function escapeMobile(v){

    const d =
        document.createElement('div');

    d.textContent =
        v ?? '';

    return d.innerHTML;

}


/* =========================================================
   관광지 선택
   ========================================================= */

function selectMobileTourist(place){

    currentSelectedTourSpot =
        place;

    currentSelectedPlace =
        null;

    currentReviewType =
        'TOUR';


    const name =
        document.getElementById(
            'selected-name'
        );

    const sub =
        document.getElementById(
            'selected-sub'
        );

    const tourBtn =
        document.getElementById(
            'open-modal-btn'
        );

    const reviewBtn =
        document.getElementById(
            'open-review-btn'
        );


    if(name){

        name.innerHTML =
            '<i class="fa-solid fa-camera pin"></i>' +
            escapeMobile(place.place_name);

    }


    if(sub){

        const url =
            place.place_url || '#';

        sub.innerHTML =
            '주소: ' +
            escapeMobile(
                place.road_address_name ||
                place.address_name ||
                ''
            ) +
            ' | ' +
            '<a href="' +
            escapeMobile(url) +
            '" target="_blank" rel="noopener" ' +
            'style="color:#2ba6cf;font-weight:bold;text-decoration:none">' +
            '🔗 카카오맵' +
            '</a>';

    }


    if(tourBtn){

        tourBtn.style.display =
            'none';

    }


    if(reviewBtn){

        reviewBtn.style.display =
            'inline-block';

        reviewBtn.onclick =
            function(){

                openTourReviewModal(place);

            };

    }


    if(
        mainMap &&
        typeof kakao !== 'undefined'
    ){

        mainMap.panTo(
            new kakao.maps.LatLng(
                parseFloat(place.y),
                parseFloat(place.x)
            )
        );

    }


    document
        .getElementById(
            'selected-place-box'
        )
        ?.scrollIntoView({
            behavior:'smooth',
            block:'center'
        });

}


/* =========================================================
   모바일 헤더 상태
   ========================================================= */

function syncMobileHeader(){

    const auth =
        document.getElementById(
            'header-auth-btn'
        );

    const myPage =
        document.getElementById(
            'my-page-btn'
        );

    const notification =
        document.getElementById(
            'notification-btn'
        );


    if(!auth){
        return;
    }


    const loggedIn =
        !!sessionStorage.getItem(
            'currentLoggedInUser'
        );


    const state =
        loggedIn
        ? 'logged-in'
        : 'logged-out';


    if(
        auth.dataset.mobileHeaderState
        !== state
    ){

        auth.classList.toggle(
            'logout-mode',
            loggedIn
        );


        auth.innerHTML =
            loggedIn
            ? '로그아웃'
            : '로그인';


        auth.setAttribute(
            'aria-label',
            loggedIn
            ? '로그아웃'
            : '로그인'
        );


        auth.dataset.mobileHeaderState =
            state;

    }


    /*
     * PC map.js에서는 로그인 후
     * 마이페이지 버튼을 표시하므로
     * 모바일에서는 찜 버튼도 같이 표시.
     */

    if(myPage){

        myPage.style.display =
            loggedIn
            ? 'flex'
            : 'none';

    }


    if(notification){

        notification.style.display =
            loggedIn
            ? 'flex'
            : 'none';

    }


    if(
        loggedIn &&
        typeof checkUnreadNotifications ===
        'function'
    ){

        try{

            const user =
                JSON.parse(
                    sessionStorage.getItem(
                        'currentLoggedInUser'
                    )
                );

            if(
                user &&
                user.username
            ){

                checkUnreadNotifications(
                    user.username
                );

            }

        }catch(e){

            console.log(
                '알림 상태 확인 오류',
                e
            );

        }

    }

}


/* =========================================================
   헤더 감시
   ========================================================= */

function watchMobileHeader(){

    syncMobileHeader();


    const auth =
        document.getElementById(
            'header-auth-btn'
        );

    if(!auth){
        return;
    }


    const observer =
        new MutationObserver(
            function(){

                syncMobileHeader();

            }
        );


    observer.observe(
        auth,
        {
            childList:true,
            characterData:true,
            subtree:true
        }
    );

}


/* =========================================================
   모바일 경로 보정
   ========================================================= */

function forceMobileRoutes(){

    /*
     * 모바일 페이지 내부의 링크에서
     * PC 경로가 사용되는 것을 방지.
     */

    document
        .querySelectorAll(
            'a[href="/map"]'
        )
        .forEach(
            function(a){

                a.setAttribute(
                    'href',
                    '/mobile'
                );

            }
        );


    /*
     * PC 커뮤니티 / 마이페이지 링크가
     * 혹시 DOM에 들어오는 경우 모바일용으로 변경.
     */

    document
        .querySelectorAll(
            'a[href="/mypage"]'
        )
        .forEach(
            function(a){

                a.setAttribute(
                    'href',
                    '/mobile-mypage'
                );

            }
        );


    document
        .querySelectorAll(
            'a[href="/community"]'
        )
        .forEach(
            function(a){

                a.setAttribute(
                    'href',
                    '/mobile-community'
                );

            }
        );

}


/* =========================================================
   DOM 로딩
   ========================================================= */

document.addEventListener(
    'DOMContentLoaded',
    function(){

        const menu =
            document.getElementById(
                'mobile-menu-modal'
            );


        if(menu){

            menu.addEventListener(
                'click',
                function(e){

                    if(
                        e.target === this
                    ){

                        closeMobileMenu();

                    }

                }
            );

        }


        const input =
            document.getElementById(
                'search-input'
            );


        if(input){

            input.addEventListener(
                'focus',
                function(){

                    setTimeout(
                        () =>
                            input.scrollIntoView({
                                behavior:'smooth',
                                block:'center'
                            }),
                        250
                    );

                }
            );

        }


        watchMobileHeader();

        forceMobileRoutes();


        /*
         * 로그인 상태 변경 후에도
         * 모바일 헤더를 유지.
         */

        setTimeout(
            syncMobileHeader,
            300
        );

        setTimeout(
            syncMobileHeader,
            1000
        );


    }
);


/* =========================================================
   화면 크기 변경 시 경로/헤더 확인
   ========================================================= */

window.addEventListener(
    'pageshow',
    function(){

        syncMobileHeader();

        forceMobileRoutes();

    }
);
