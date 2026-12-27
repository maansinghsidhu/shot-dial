# ShotDial (`shot-dial`)

다크룸 스튜디오 감성으로 디자인된 정밀 에스프레소 샷 타이머, 2D 추출 컴퍼스, 그라인더 미크론 환산기 및 원두 볼트.

## 디자인 및 아키텍처 하이라이트
- **디자인 아키타입:** Darkroom Studio (풍부한 차콜 표면 `#11100F`, 따뜻한 페이퍼 하이라이트 `#FBF8F3`, 테라코타 `#8C3B1E`, 포레스트 그린 `#355E4B`).
- **타이포그래피:** Fraunces (디스플레이) + IBM Plex Mono (표 형태 타이머 및 TDS/EY 수치).
- **듀얼 플레이버:** 100% 오픈소스 `foss` 버전(추적기 없음, 오프라인) 및 선택적 Google 로그인과 Firebase Cloud Firestore 동기화가 포함된 `play` 버전.
- **네이티브 안드로이드 슈퍼파워:** 즉시 에스프레소 크로노그래프를 위한 퀵 설정 타일 및 활성 원두 Glance 위젯.

## Free vs Pro 기능
- **Free 티어:** 100% 오프라인 에스프레소 & 푸어오버 타이머, 2D 추출 컴퍼스, 그라인더 클릭 미크론 환산기, 로스팅 일자 신선도 추적.
- **Pro 티어:** AI 커피 패키지 스캐너(Firebase AI Logic Gemini 2.5), 멀티 디바이스 클라우드 볼트 동기화, 카페 SOP PDF 내보내기, 역대 추출 트렌드 차트.

## 빌드 및 테스트
```bash
./gradlew assembleDebug
./gradlew testFossDebugUnitTest
```

## 프라이버시 보장
ShotDial은 강제 회원가입 없이 100% 오프라인으로 작동합니다.
개인정보 처리방침: https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#shot-dial

© 2026 Northfield Software LTD. All rights reserved.