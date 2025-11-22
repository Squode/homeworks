# Lap Timer App

Galaxy S25 Ultra를 위한 안드로이드 랩타임 및 경로 추적 애플리케이션

## 주요 기능

### 랩타임 기능
- ⏱️ 정밀한 랩타임 측정 (밀리초 단위)
- 📊 실시간 랩 기록
- 💾 세션 저장 및 관리
- 📝 저장된 세션 상세 보기
- 🗑️ 세션 삭제 기능

### 경로 추적 기능
- 📍 GPS 기반 실시간 위치 추적
- 📏 거리 자동 계산
- ⏱️ 경과 시간 측정
- 💾 경로 저장 및 이름 지정
- 📊 저장된 경로 상세 정보 조회
- 🗑️ 경로 삭제 기능

## 기술 스택

- **언어**: Kotlin
- **UI**: Jetpack Compose
- **아키텍처**: MVVM (ViewModel + StateFlow)
- **위치 서비스**: Google Play Services Location API
- **권한 관리**: Accompanist Permissions
- **최소 SDK**: Android 15 (API 35)
- **타겟 SDK**: Android 15 (API 35)

## 시스템 요구사항

- **디바이스**: Samsung Galaxy S25 Ultra
- **OS**: Android 15
- **권한**:
  - ACCESS_FINE_LOCATION (정확한 위치)
  - ACCESS_COARSE_LOCATION (대략적 위치)
  - ACCESS_BACKGROUND_LOCATION (백그라운드 위치 - 선택사항)

## 앱 구조

```
com.laptimer/
├── data/
│   ├── DataStore.kt          # 데이터 저장소
│   ├── LapTime.kt            # 랩타임 데이터 모델
│   └── Route.kt              # 경로 데이터 모델
├── ui/
│   ├── LapTimeScreen.kt      # 랩타임 화면
│   ├── LapTimerViewModel.kt  # 랩타임 ViewModel
│   ├── RouteScreen.kt        # 경로 화면
│   ├── RouteViewModel.kt     # 경로 ViewModel
│   └── theme/                # Material 3 테마
├── utils/
│   ├── LocationHelper.kt     # GPS 위치 헬퍼
│   └── TimeFormatter.kt      # 시간/거리 포맷터
└── MainActivity.kt           # 메인 액티비티
```

## 빌드 방법

### Android Studio 사용
1. Android Studio를 실행합니다
2. "Open an Existing Project"를 선택합니다
3. `LapTimerApp` 폴더를 선택합니다
4. Gradle 동기화가 완료될 때까지 기다립니다
5. Galaxy S25 Ultra를 USB로 연결합니다
6. "Run" 버튼을 클릭합니다

### Gradle 명령줄 사용
```bash
cd LapTimerApp
./gradlew assembleDebug
```

APK 위치: `app/build/outputs/apk/debug/app-debug.apk`

## 사용 방법

### 랩타임 기록
1. 하단 네비게이션에서 "랩타임" 탭 선택
2. ▶️ 버튼을 눌러 타이머 시작
3. "랩" 버튼을 눌러 랩 기록
4. ⏹️ 버튼을 눌러 타이머 정지
5. "저장" 버튼을 눌러 세션 이름 입력 후 저장
6. "리셋" 버튼으로 타이머 초기화

### 경로 추적
1. 하단 네비게이션에서 "경로" 탭 선택
2. 위치 권한을 허용합니다
3. ▶️ 버튼을 눌러 추적 시작
4. 실시간으로 거리와 시간이 표시됩니다
5. ⏹️ 버튼을 눌러 추적 중지
6. "경로 저장" 버튼을 눌러 경로 이름 입력 후 저장
7. "리셋" 버튼으로 데이터 초기화

## UI 스크린샷

### 랩타임 화면
- 대형 타이머 디스플레이
- 시작/정지/랩/리셋 버튼
- 현재 랩 목록
- 저장된 세션 목록

### 경로 화면
- 거리 및 시간 디스플레이
- GPS 포인트 수 표시
- 시작/정지/리셋 버튼
- 저장된 경로 목록

## 특징

### Galaxy S25 Ultra 최적화
- Android 15 API 활용
- Material 3 Dynamic Color 지원
- 대형 디스플레이 최적화
- 고해상도 UI 컴포넌트

### 데이터 관리
- StateFlow를 사용한 반응형 UI
- 메모리 내 데이터 저장 (DataStore)
- 향후 Room Database 통합 가능

### 권한 처리
- 런타임 권한 요청
- Accompanist Permissions 라이브러리 사용
- 사용자 친화적 권한 안내

## 향후 개선 사항

- [ ] Room Database를 사용한 영구 저장
- [ ] Google Maps 통합으로 경로 시각화
- [ ] 경로 리마인드 알림 기능
- [ ] 통계 및 분석 화면
- [ ] 데이터 내보내기 (CSV, GPX)
- [ ] 다크 모드 테마 개선
- [ ] 위젯 지원
- [ ] Wear OS 연동

## 라이선스

이 프로젝트는 교육 및 개인 사용 목적으로 제작되었습니다.

## 개발자

Lap Timer App - Galaxy S25 Ultra Edition
