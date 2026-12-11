# Java_Spring

Java / Spring 실습 프로젝트 모음입니다. 폴더 하나가 프로젝트 하나입니다.

| 폴더 | 내용 | 주요 기술 |
| --- | --- | --- |
| [`MoneyFlow`](MoneyFlow) | **가계부 웹 앱**: 거래 내역, 월 예산, 월간 캘린더, 통계 차트 (REST API + SPA) | Spring Boot 4, Spring Security(JWT), MyBatis, H2 / React, TypeScript, Vite |
| [`demo2`](demo2) | **가계부 단계별 실습**: 로그인부터 통계 차트까지 8단계 ([설명](demo2/README.md)) | Spring Boot 4.1, Thymeleaf, MyBatis, H2/MySQL |
| [`StringBoot`](StringBoot) | **게시판·회원 기능** 기초 (`springboot_basic`): 로그인/회원가입, 마이페이지, 게시글 CRUD, 페이징 | Spring Boot 3.2, Thymeleaf, Spring Security, MyBatis, Oracle |
| [`new_pro27`](new_pro27) | **회원 관리** 예제: 로그인 폼, 회원 목록 (Controller → Service → DAO 구조) | Spring MVC, JSP/JSTL, MyBatis, Oracle, Maven(War) |
| [`pro30`](pro30) | **이미지 첨부 게시판**: 글쓰기·답글·파일 업로드/다운로드, 회원 | Spring MVC, JSP/JSTL, MyBatis, Oracle, Maven(War) |
| [`pro31`](pro31) | **쇼핑몰**(`bookshop01`): 상품, 장바구니, 회원, 주문, 관리자 화면 | Spring MVC, JSP/JSTL, MyBatis, Oracle, Maven(War) |

## 처음 보시는 분께

- 대표 프로젝트는 **[MoneyFlow](MoneyFlow)** 입니다. 실행 방법, API, 스크린샷은 [MoneyFlow/README.md](MoneyFlow/README.md)에 있습니다.
- `new_pro27`, `pro30`, `pro31`은 Oracle DB(`localhost:1521/testdb`)가 필요합니다. 일부 SQL은 `pro30/sql`(이미지 파일 테이블), `pro31/sql`(쇼핑몰 테이블 스키마)에 있습니다. 나머지 테이블은 직접 만들어야 합니다.
- DB 계정(`scott/tiger`)은 **로컬 실습용 기본 계정**입니다. 실제 서비스 계정 정보가 아닙니다.
- 빌드 산출물(`target/`, `build/`), IDE 설정(`.idea/`), `node_modules`는 저장소에 포함하지 않았습니다.

## 실행 환경 메모

| 프로젝트 | 빌드 | 비고 |
| --- | --- | --- |
| MoneyFlow | Gradle (`gradlew`), JDK 21 | 프런트는 `moneyflow-front`에서 `npm run dev` |
| demo2 | Maven (`mvnw`) | JDK 17 이상, 기본은 H2라 DB 설치 불필요 |
| StringBoot | Maven | JDK 17 이상, Oracle 필요 |
| new_pro27 / pro30 / pro31 | Maven (War) | Tomcat 등 서블릿 컨테이너에 배포, Oracle JDBC 드라이버(`ojdbc`) 필요 |
