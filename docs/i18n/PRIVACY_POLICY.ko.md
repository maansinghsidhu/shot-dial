# ShotDial 개인정보 처리방침

**시행일:** 2026년 12월  
**개발자:** Northfield Software LTD (Maani Singh)  
**등록 주소:** 89 Queens Head Road, Birmingham, UK  
**문의 이메일:** maanindersinghsidhu@gmail.com  
**전화번호:** +447821354276

## 1. 오프라인 우선 및 로컬 데이터 저장
ShotDial은 오프라인 우선(offline-first) 아키텍처로 구축되었습니다. 원두 볼트, 추출 로그,굴절계 TDS/EY 계산, 그라인더 버 캘리브레이션 및 환경설정은 Android Room과 DataStore를 사용하여 기기에 로컬로 저장됩니다. 핵심 기능은 계정이나 인터넷 연결을 필요로 하지 않습니다.

## 2. 선택적 클라우드 동기화 및 Google 인증
스튜디오 환경설정(`OPTIONAL CLOUD VAULT SYNC`)에서 Google 로그인을 명시적으로 선택하면, ShotDial은 Google Credential Manager 및 테넌트 격리된 Firebase Identity Platform(`shot-dial-8qdbo`)을 사용하여 인증합니다. Cloud Firestore(`shot-dial`)의 비공개 사용자 문서에는 원두 프로필, 그라인더 캘리브레이션, 샷 로그만 동기화됩니다. 언제든지 로그아웃하고 ShotDial을 100% 로컬로 계속 사용할 수 있습니다.

## 3. AI 원두 패키지 스캐너
Pro 잠금 해제 상태에서 **패키지 사진 스캔**을 탭하면, 선택한 이미지가 로스터, 산지, 가공 방식, 로스팅 일자, 커핑 노트를 추출할 목적으로만 Firebase AI Logic(Gemini 2.5 Flash)으로 안전하게 전송됩니다. 백그라운드에서의 상시 카메라 접근이나 데이터 수집은 발생하지 않습니다.

## 4. 결제 및 Google Play Billing
구독 및 평생 Pro 잠금 해제는 Google Play Billing을 통해서만 처리됩니다. Northfield Software LTD는 결제 카드 정보를 수집하거나 저장하지 않습니다.

## 5. 내보내기 및 사용자 제어
언제든지 샷 로그와 원두 볼트를 CSV, JSON 백업, Markdown 레시피 카드, PDF SOP 시트로 내보내거나 앱 내에서 개별 항목을 삭제할 수 있습니다.

## 6. 문의
프라이버시 관련 문의나 데이터 삭제 요청은 **maanindersinghsidhu@gmail.com**으로 연락해 주세요.