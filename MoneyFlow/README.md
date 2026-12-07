# MoneyFlow

수입·지출을 기록하고 월 예산, 카테고리별 비중, 월간 캘린더, 6개월 추이를 한눈에 보는 가계부 웹 앱입니다.
**Spring Boot 4 (REST API + JWT)** 백엔드와 **React + TypeScript** 프런트엔드로 이루어져 있습니다.

| 대시보드 | 거래 내역 |
| --- | --- |
| ![대시보드](docs/screenshots/dashboard.jpg) | ![거래 내역](docs/screenshots/transactions.jpg) |
| **월간 캘린더** | **통계 분석** |
| ![월간 캘린더](docs/screenshots/calendar.jpg) | ![통계 분석](docs/screenshots/statistics.jpg) |

## 주요 기능

- **회원가입 / 로그인**: JWT(Access Token, 24시간) 인증. 가입하면 기본 카테고리와 현금 결제수단이 자동 생성됩니다.
- **거래 내역**: 등록·수정·삭제, 유형(수입/지출) 필터, 메모 검색
- **대시보드**: 월 수입·지출·순수익, 월 예산 소진율(여유/주의/초과), 카테고리별 지출 비중 도넛 차트
- **월간 캘린더**: 날짜별 수입·지출 합계, 오늘 강조
- **통계 분석**: 최근 6개월 수입·지출 추이 막대 차트
- **기초 설정**: 월 목표 예산, 카테고리(색상 포함)·결제수단 관리
- **사용자별 데이터 분리**: 다른 사용자의 카테고리·결제수단·거래는 조회·참조할 수 없습니다.
- **일관된 에러 응답**: 400/401/403/404/405/415/500을 `{ success, data, message, errorCode }` JSON으로 반환합니다.

## 기술 스택

| 구분 | 사용 기술 |
| --- | --- |
| Backend | Java 21, Spring Boot 4.0, Spring Security(Stateless JWT), MyBatis(XML 매퍼), H2(메모리, MySQL 모드), Jakarta Validation, Gradle |
| Frontend | React 19, TypeScript, Vite, TanStack Query, Recharts, axios, lucide-react |

## 실행 방법

### 준비물
- JDK 21
- Node.js 20.19 이상 (Vite 8 기준)

### 1) 백엔드 (포트 8080)

```bash
./gradlew bootRun        # Windows: gradlew.bat bootRun
```

- 데이터베이스는 **메모리 H2**라서 서버를 재시작하면 데이터가 초기화되고, 시작할 때 `schema.sql`, `data.sql`이 다시 실행됩니다.
- H2 콘솔: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:moneyflow`, 사용자 `sa`, 비밀번호 없음)

### 2) 프런트엔드 (포트 5173)

```bash
cd moneyflow-front
npm install
npm run dev
```

http://localhost:5173 에 접속하면 됩니다. 백엔드 주소는 `moneyflow-front/src/api/client.ts`의 `baseURL`(`http://localhost:8080/api`)입니다.

### 체험 계정

| 이메일 | 비밀번호 |
| --- | --- |
| `user@example.com` | `12345678` |

### 설정 (JWT 서명 키)

서명 키는 `application.yml`의 `moneyflow.jwt.secret`에서 읽고, **환경변수 `JWT_SECRET`이 있으면 그 값을 우선 사용**합니다(32바이트 이상).
기본값은 로컬 실습용이므로 배포할 때는 반드시 바꾸세요.

```powershell
$env:JWT_SECRET = '충분히-긴-무작위-문자열-32자-이상-........'
.\gradlew.bat bootRun
```

## API

모든 `/api/**`는 `/api/auth/**`를 제외하고 `Authorization: Bearer <token>` 헤더가 필요합니다.
응답은 항상 `{ "success": true|false, "data": ..., "message": "...", "errorCode": null|"..." }` 형식입니다.

| Method | Path | 설명 |
| --- | --- | --- |
| POST | `/api/auth/signup` | 회원가입 |
| POST | `/api/auth/login` | 로그인 (Access Token 발급) |
| GET | `/api/transactions?year&month&type&keyword` | 거래 내역 조회 |
| POST | `/api/transactions` | 거래 등록 |
| PUT | `/api/transactions/{id}` | 거래 수정 |
| DELETE | `/api/transactions/{id}` | 거래 삭제 |
| GET | `/api/categories` | 카테고리 조회 |
| POST | `/api/categories` | 카테고리 등록 |
| DELETE | `/api/categories/{id}` | 카테고리 삭제 (기존 거래는 미분류로 유지) |
| GET | `/api/payment-methods` | 결제수단 조회 |
| POST | `/api/payment-methods` | 결제수단 등록 |
| PATCH | `/api/payment-methods/{id}/toggle` | 결제수단 사용/중지 전환 |
| PUT | `/api/budgets` | 월 목표 예산 저장 (`yearMonth`: `YYYY-MM`) |
| GET | `/api/statistics/summary?year&month` | 월 요약(수입·지출·순수익·예산) |
| GET | `/api/statistics/categories?year&month&type` | 카테고리별 합계 |
| GET | `/api/statistics/calendar?year&month` | 날짜별 합계 |
| GET | `/api/statistics/trends?year&month` | 최근 6개월 추이 |

> 로그인 실패와 이메일 중복은 의도적으로 HTTP 200 + `success: false`로 응답합니다(프런트가 메시지를 그대로 보여 줍니다).

## 폴더 구조

```
MoneyFlow
├─ src/main/java/com/moneyflow
│  ├─ domain/            # auth, transaction, settings, statistics (controller / mapper / dto / service)
│  └─ global/            # common(ApiResponse), exception, security(JWT), config(CORS)
├─ src/main/resources
│  ├─ mapper/*.xml       # MyBatis 매퍼
│  ├─ schema.sql, data.sql
│  └─ application.yml
├─ moneyflow-front/      # React + TypeScript (src/pages, components, api, utils)
└─ docs/screenshots/
```

## 한계와 개선 아이디어

- 메모리 DB라서 재시작하면 데이터가 사라집니다. MySQL 등 영속 DB로 바꾸려면 `application.yml`의 datasource만 교체하면 됩니다.
- Refresh Token이 없어 24시간 뒤에는 다시 로그인해야 합니다.
- 카테고리 수정과 결제수단 삭제 API는 아직 없습니다.
