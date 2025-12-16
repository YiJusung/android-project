# Roomify AI - 내 방의 멀티버스

AI 기반 인테리어 변환 애플리케이션. 방 사진을 업로드하면 다양한 판타지 테마로 변환된 이미지를 생성합니다.

## 📱 프로젝트 개요

Roomify AI는 Google Vision API, Gemini API, Stability AI를 활용하여 사용자의 방 사진을 판타지 테마로 변환하는 Android 애플리케이션입니다. 원본 방의 구조와 레이아웃을 유지하면서 완전히 다른 세계관으로 변환된 컨셉 아트를 생성합니다.

### 주요 기능

- 📸 **사진 업로드**: 갤러리에서 방 사진 선택
- 🎨 **테마 선택**: 8가지 판타지 테마 중 선택
  - 지브리 애니메이션
  - 사이버펑크 2077
  - 중세 시대 성
  - 마인크래프트
  - 고딕 판타지
  - 레고 블록
  - 애니메/만화
  - 스팀펑크
- ✨ **AI 변환**: 원본 구조를 유지하면서 테마에 맞게 변환
- 🖼️ **결과 확인**: 생성된 이미지 4개를 한 번에 확인

## 🏗️ 프로젝트 구조

```
roomify/
├── app/                          # Android 애플리케이션
│   ├── src/main/
│   │   ├── java/com/roomifyai/
│   │   │   ├── presentation/    # UI 레이어 (Compose)
│   │   │   │   ├── home/         # 홈 화면
│   │   │   │   ├── photo/        # 사진 확인 화면
│   │   │   │   ├── style/        # 스타일 선택 화면
│   │   │   │   ├── result/       # 결과 화면
│   │   │   │   ├── detail/       # 상세 화면
│   │   │   │   ├── loading/      # 로딩 화면
│   │   │   │   └── onboarding/   # 온보딩 화면
│   │   │   ├── domain/           # 도메인 레이어 (비즈니스 로직)
│   │   │   │   ├── model/        # 도메인 모델
│   │   │   │   ├── repository/   # 리포지토리 인터페이스
│   │   │   │   └── usecase/      # 유스케이스
│   │   │   ├── data/             # 데이터 레이어
│   │   │   │   ├── remote/       # API 서비스 및 DTO
│   │   │   │   ├── repository/   # 리포지토리 구현
│   │   │   │   └── util/         # 유틸리티
│   │   │   └── di/               # 의존성 주입 (Hilt)
│   │   └── res/                  # 리소스 파일
│   └── build.gradle.kts
├── roomify-backend-poc/          # Python FastAPI 백엔드
│   ├── main.py                   # 메인 API 서버
│   └── generated_images/         # 생성된 이미지 저장소
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/
    └── libs.versions.toml        # 의존성 버전 관리
```

## 🛠️ 기술 스택

### Android 앱
- **언어**: Kotlin
- **UI**: Jetpack Compose, Material 3
- **아키텍처**: Clean Architecture + MVVM
- **의존성 주입**: Hilt (Dagger)
- **네트워킹**: Retrofit, OkHttp
- **이미지 로딩**: Coil
- **비동기 처리**: Kotlin Coroutines
- **최소 SDK**: 34 (Android 14)
- **타겟 SDK**: 36

### 백엔드 (Python)
- **프레임워크**: FastAPI
- **AI 서비스**:
  - Google Cloud Vision API (이미지 분석)
  - Google Gemini API (프롬프트 생성)
  - Stability AI API (이미지 생성)
- **이미지 처리**: PIL (Pillow)

## 🚀 시작하기

### 사전 요구사항

#### Android 개발
- Android Studio Hedgehog 이상
- JDK 11 이상
- Android SDK 34 이상

#### 백엔드 개발
- Python 3.8 이상
- API 키:
  - Google Cloud Vision API 키
  - Google Gemini API 키
  - Stability AI API 키

### Android 앱 설정

1. 저장소 클론:
```bash
git clone <repository-url>
cd roomify
```

2. Android Studio에서 프로젝트 열기

3. Gradle 동기화 (자동으로 실행됨)

4. 앱 실행:
   - 에뮬레이터 또는 실제 기기 연결
   - Run 버튼 클릭 또는 `Shift + F10`

### 백엔드 설정

1. 백엔드 디렉토리로 이동:
```bash
cd roomify-backend-poc
```

2. 가상 환경 생성 및 활성화:
```bash
# Windows
python -m venv venv
venv\Scripts\activate

# macOS/Linux
python3 -m venv venv
source venv/bin/activate
```

3. 의존성 설치:
```bash
pip install fastapi uvicorn httpx python-dotenv pillow google-cloud-vision google-generativeai
```

4. 환경 변수 설정:
   - `roomify-backend-poc/` 디렉토리에 `.env` 파일 생성:
```env
STABILITY_API_KEY=your_stability_api_key
GEMINI_API_KEY=your_gemini_api_key
GOOGLE_APPLICATION_CREDENTIALS=path/to/your/google-credentials.json
```

5. 서버 실행:
```bash
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

6. API 문서 확인:
   - 브라우저에서 `http://localhost:8000/docs` 접속

### Android 앱에서 백엔드 연결

앱의 API 베이스 URL을 백엔드 서버 주소로 설정해야 합니다. 개발 환경에서는:
- 로컬 서버: `http://10.0.2.2:8000` (에뮬레이터)
- 실제 기기: `http://<your-computer-ip>:8000`

## 📖 API 엔드포인트

### `GET /api/v1/styles`
사용 가능한 테마 목록을 반환합니다.

**응답 예시:**
```json
[
  {
    "id": "theme-01",
    "name": "지브리 애니메이션",
    "description": "내 방이 지브리 애니메이션 속에 있다면?",
    "theme": "Ghibli Style"
  },
  ...
]
```

### `POST /api/v1/generate`
방 사진을 업로드하고 선택한 테마로 변환된 이미지를 생성합니다.

**요청:**
- `style`: 테마 이름 (예: "Ghibli Style", "Cyberpunk")
- `image`: 이미지 파일 (multipart/form-data)

**응답:**
```json
{
  "original_objects": ["Sofa", "Coffee table", "TV"],
  "generated_prompt": "A Ghibli Style concept art of a room...",
  "generated_images_base64": ["base64_image_1", "base64_image_2", ...]
}
```

## 🎨 주요 화면

1. **홈 화면**: 앱 소개 및 사진 업로드 시작
2. **사진 확인 화면**: 선택한 사진 미리보기 및 확인
3. **스타일 선택 화면**: 8가지 테마 중 선택
4. **로딩 화면**: AI 이미지 생성 진행 상황
5. **결과 화면**: 생성된 4개의 이미지 확인

## 🔧 개발 정보

### 빌드 설정
- **AGP**: 8.10.0
- **Kotlin**: 2.0.21
- **Compose BOM**: 2024.09.00
- **Hilt**: 2.52

### 주요 의존성
- `androidx.compose.*`: Jetpack Compose UI
- `com.google.dagger.hilt.*`: 의존성 주입
- `com.squareup.retrofit2.*`: 네트워킹
- `io.coil-kt.coil-compose`: 이미지 로딩

## 📝 라이선스

이 프로젝트는 개인 프로젝트입니다.

## 🤝 기여

이슈 및 개선 사항은 이슈 트래커를 통해 제안해주세요.

## 📧 문의

프로젝트 관련 문의사항이 있으시면 이슈를 생성해주세요.

---

**Note**: 이 프로젝트는 PoC (Proof of Concept) 단계입니다. 프로덕션 환경에서 사용하기 전에 추가적인 최적화와 보안 검토가 필요합니다.

