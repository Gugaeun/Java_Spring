# demo2 — MoneyFlow 가계부 (단계별 실습)

수업의 단계별 실습 자료를 따라 만든 웹 가계부입니다.
화면은 Thymeleaf + 순수 JavaScript, 서버는 Spring Boot REST API로 구성했습니다.

## 기능

| 화면 | 할 수 있는 것 |
| --- | --- |
| 회원가입 · 로그인 | 세션 로그인, 비밀번호 BCrypt 암호화, 가입 시 기본 카테고리 자동 생성 |
| 대시보드 | 이번 달 수입·지출·순수익, 예산 사용률, 카테고리별 지출 차트, 최근 거래 |
| 거래 내역 | 등록·수정·삭제, 수입/지출·카테고리·결제수단·메모 검색, 페이지 나누기 |
| 캘린더 | 날짜별 수입·지출 합계, 선택한 날의 상세 내역 |
| 통계 분석 | 카테고리별 비중과 순위, 최근 6개월 수입·지출 추이 |
| 설정 | 월 예산, 카테고리 관리, 결제수단 관리 |

## 만든 순서

| 단계 | 내용 | 배운 점 |
| --- | --- | --- |
| 1 | 프로젝트 생성, DB 테이블과 샘플 데이터 | Spring Boot 설정, `schema.sql` |
| 2 | 회원가입 · 로그인 | 세션, 인터셉터, 공통 응답과 예외 처리 |
| 3 | 카테고리 · 결제수단 관리 | CRUD, 내 데이터인지 확인하는 소유권 검사 |
| 4 | 거래 내역 | MyBatis 동적 SQL, 페이징 |
| 5 | 월 예산 · 대시보드 | 합계 SQL, 있으면 수정하고 없으면 등록 |
| 6 | 월간 캘린더 | `GROUP BY`로 날짜별 합계 |
| 7 | 통계 · 차트 | `LEFT JOIN` + `COALESCE`, Chart.js |
| 8 | MySQL로 바꿔 실행 | Spring 프로필 |

## 기술

Java 17 이상 · Spring Boot 4.1 · Thymeleaf · MyBatis · H2 / MySQL · Maven

## 실행 방법 (H2, 설치할 DB 없음)

IntelliJ에서 `demo2` 폴더를 열고 `Demo2Application`을 실행합니다.
터미널에서는 다음 명령을 씁니다.

```powershell
.\mvnw.cmd spring-boot:run
```

- 주소: http://localhost:8080
- 데모 계정: `demo@moneyflow.com` / `password1234` (샘플 데이터용)
- H2 콘솔: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:demo2`, 사용자 `sa`)

H2는 메모리 DB라서 서버를 끄면 데이터가 처음 상태로 돌아갑니다.
통계 차트는 Chart.js를 인터넷(CDN)에서 불러옵니다.

## MySQL로 실행하기

1. 데이터베이스를 준비합니다. Docker가 있으면 `docker compose up -d`, MySQL을 직접 설치했다면 `docs/mysql-setup.sql`을 실행합니다.
2. IntelliJ 실행 목록에서 `MoneyFlow (MySQL)`을 선택해 실행합니다.

설정 파일의 비밀번호는 로컬 실습용 기본값입니다. 환경 변수 `DB_USERNAME`, `DB_PASSWORD`로 바꿀 수 있습니다.

## API

모든 응답은 `{ success, data, message }` 모양입니다.

| 주소 | 메서드 | 설명 |
| --- | --- | --- |
| `/api/auth/signup`, `/login`, `/logout` | POST | 회원가입, 로그인, 로그아웃 |
| `/api/auth/me` | GET | 내 로그인 정보 |
| `/api/categories` | GET, POST | 카테고리 목록, 추가 |
| `/api/categories/{id}` | PUT, DELETE | 카테고리 수정, 삭제 |
| `/api/payment-methods` | GET, POST | 결제수단 목록, 추가 |
| `/api/payment-methods/{id}` | PUT | 결제수단 수정, 숨김 |
| `/api/transactions` | GET, POST | 거래 검색, 등록 |
| `/api/transactions/{id}` | GET, PUT, DELETE | 거래 조회, 수정, 삭제 |
| `/api/budgets` | GET, PUT | 월 예산 조회, 저장 |
| `/api/statistics/summary` | GET | 월 요약 |
| `/api/statistics/calendar` | GET | 날짜별 합계 |
| `/api/statistics/categories` | GET | 카테고리별 합계 |
| `/api/statistics/trends` | GET | 최근 6개월 추이 |

## 폴더 구조

```
src/main/java/com/demo2
├── common       공통 응답, 예외 처리
├── config       로그인 검사 인터셉터
├── controller   화면 컨트롤러 / api: REST API
├── service      업무 규칙
├── mapper       MyBatis 인터페이스
├── domain       테이블 한 줄을 담는 클래스
└── dto          요청·응답 객체
src/main/resources
├── mapper       SQL (XML)
├── static       CSS, JavaScript
└── templates    Thymeleaf 화면
```
