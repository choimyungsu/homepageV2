# 올인원(All-in-One) 노코드 관리형 기업 홈페이지 & 카탈로그 솔루션

IT 지식이 없는 관리자도 **마우스 클릭과 드래그만으로** 모든 화면을 수정할 수 있고,
3D·인터랙티브 웹 기술과 **자동 PDF 회사소개서 생성**을 갖춘 판매용 기업 홈페이지 템플릿입니다.

- **기술 스택**: Java 17 · Spring Boot 3.5 (WAR) · Spring Security · MyBatis · MySQL 8 / MariaDB · Thymeleaf · OpenHTMLtoPDF(한글 폰트 임베드) · Vanilla JS(3D 캔버스·틸트·스크롤 인터랙션) · SortableJS(드래그&드롭)
- **배포 대상**: 카페24 Tomcat JSP 호스팅 (`target/ROOT.war` 업로드)

## 1. 주요 기능

### 사용자 화면
| 화면 | 경로 | 설명 |
|---|---|---|
| 홈 | `/` | 관리자가 설정한 **블록(섹션) 순서·노출**대로 동적 렌더링. 3D 파티클 히어로, 틸트 카드, 파트너 마퀴, 스크롤 리빌, **사이버돔(Cyber Dome) 보안 비주얼** |
| 회사소개 | `/about` | CEO 인사말, 비전, **스크롤 타임라인 연혁**, **사이버돔 보안 하이라이트**, 회사소개서(PDF) 다운로드 |
| 오시는 길 | `/about/location` | 주소·교통편 안내 |
| 제품·솔루션 | `/services`, `/services/{slug}` | 무제한 카테고리 필터, 갤러리, 주요 특징(아이콘), 스펙 표, 가격·옵션·구매 링크 |
| 블로그 | `/blog`, `/blog/{slug}` | 카드형 매거진, 해시태그 필터, 검색, 페이지네이션 |
| 게시판 | `/board`, `/board/{id}` | 공지·보도자료·자료실 필터, 검색, 첨부파일 다운로드 |
| 문의게시판 | `/inquiry`, `/inquiry/new`, `/inquiry/{id}` | **비밀글**(비밀번호로 본문 열람), 관리자 답변 표시 |
| 회사소개서 PDF | `/about/brochure` | DB 실데이터로 **즉시 생성**되는 **가로(A4 landscape)** 한글 PDF 다운로드 (관리자가 선택한 섹션·솔루션만 포함) |

### 테마 · 공통 UI
| 기능 | 위치 | 설명 |
|---|---|---|
| **다크 / 화이트 모드** | 헤더 우측 해·달 버튼 | 클릭 시 즉시 전환, 선택값은 `localStorage`에 저장. 첫 방문 기본값은 관리자 설정(`theme.default`: light / dark / system) |
| **사이버돔 이미지** | 홈 ABOUT 블록, `/about` | 모든 공격을 차단하는 사이버돔 일러스트(`/img/samples/cyber-dome.svg`) |
| **관리자 로그인 링크** | 전 페이지 푸터 하단 | 자물쇠 아이콘 + "관리자 로그인" 링크 → `/admin/login` |

### 관리자 화면 (`/admin`, 계정 `admin` / `admin1234!`)
| 메뉴 | 경로 | 기능 |
|---|---|---|
| 대시보드 | `/admin` | 방문자·미답변 문의·콘텐츠 통계, PDF 즉시 생성 |
| **메인 화면 빌더** | `/admin/home-builder` | 블록 **드래그 순서 변경**, **ON/OFF 스위치**, 상단 메뉴 이름·순서·노출 편집 (즉시 저장) |
| 브랜드·디자인 | `/admin/settings` | 브랜드명·로고·대표색, 히어로 문구, **3D·인터랙션 효과 ON/OFF**, **화면 테마 기본값(라이트/다크/시스템)**, 회사 정보, CEO 인사말 |
| **회사소개서(PDF)** | `/admin/pdf` | 홈페이지 콘텐츠 중 **PDF에 넣을 항목만 체크 선택**(표지·CEO인사말·주요지표·사이버돔·연혁·솔루션·파트너·블로그·연락처), 넣을 **솔루션 개별 선택**, 표지 문구·색상, **웹 미리보기(A4 가로 실물 크기)** → 같은 크기 그대로 **PDF 다운로드** |
| 제품·솔루션 | `/admin/services` | 에디터(WYSIWYG)·이미지 업로드·특징/스펙 텍스트 입력 → JSON 자동 변환 |
| 카테고리 | `/admin/categories` | 카테고리 무제한 추가/삭제 |
| 블로그 | `/admin/blogs` | 글 작성·수정, 썸네일 업로드, 태그 |
| 게시판 | `/admin/boards` | 공지/보도/자료 작성, 상단 고정, 노출 |
| 회사 연혁 | `/admin/history` | 연혁 항목 추가/삭제 |
| 문의 관리 | `/admin/inquiries` | 문의 열람(비밀글 비밀번호 불필요), **답변 작성** → 답변완료 상태 |
| 계정 | `/admin/account` | 비밀번호 변경 |

### 회사소개서(PDF) 만들기 — 3단계
1. `/admin/pdf`에서 **회사소개서에 넣을 내용**을 체크박스로 고릅니다(홈페이지 화면에 보이는 실제 콘텐츠만 후보로 표시). 제품·솔루션은 개별 선택 가능(최대 4개가 1페이지에 2×2로 배치).
2. 아래 **웹 미리보기**가 실제 PDF와 **동일한 A4 가로(297×210mm)** 페이지로 즉시 렌더링됩니다. 내용이 1페이지를 넘으면 노란 경고 박스로 알려줍니다.
3. **이대로 PDF 다운로드**를 누르면 미리보기와 같은 HTML·CSS·페이지 크기로 PDF가 만들어집니다(`/admin/pdf/download?sections=...&serviceIds=...`).

- 미리보기·다운로드 URL: `/admin/pdf/preview`(HTML), `/admin/pdf/download`(PDF) — 모두 로그인 필요
- 설정 저장 시 선택값은 `site_setting`의 `pdf.sections`, `pdf.service_ids`에 저장되고, 공개 다운로드 `/about/brochure`도 같은 선택을 따릅니다.
- 사이버돔 이미지는 PDF용으로 PNG 변환본(`/img/samples/cyber-dome.png`, base64 임베드)을 사용합니다.

## 2. 데이터 모델 (MySQL, `src/main/resources/db/schema.sql`)
- `site_setting` — 브랜드·히어로·효과·회사정보 key/value
- `home_section` — 메인 블록(코드·노출·순서·JSON 설정)
- `nav_menu` — 상단 메뉴
- `category` / `service` — 카테고리 / 제품·솔루션 (features·specs·gallery JSON 컬럼)
- `blog_post` — 블로그
- `board_post` / `attachment` — 게시판 / 첨부파일
- `inquiry` — 문의(비밀글·비밀번호 해시·답변)
- `company_history` — 연혁 타임라인
- `pdf_setting` — PDF 표지·포함 항목·색상
- `visit_stat` — 일별 방문자
- `admin_user` — 관리자 계정(BCrypt)

스키마·시드는 앱 기동 시 자동 적용됩니다(`spring.sql.init`).

## 3. 실행 방법 (로컬)

```bash
# 0) MySQL/MariaDB 준비 (DB명 j1it, 계정 j1it / j1it1234!)
# 1) 빌드
mvn -DskipTests package            # -> target/ROOT.war
# 2) 실행 (내장 Tomcat, 포트 3000)
java -jar target/ROOT.war
# 3) 접속
http://localhost:3000            # 사용자 사이트
http://localhost:3000/admin      # 관리자 (admin / admin1234!)
```

환경변수(선택): `PORT`, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `UPLOAD_DIR`, `ADMIN_USERNAME`, `ADMIN_PASSWORD`, `BASE_URL`

## 4. 카페24 배포 가이드 (BYOK)

1. 카페24 **Tomcat JSP 호스팅** 신청 (JDK 17+, Tomcat 9/10, MySQL/MariaDB 포함)
2. 카페24 MySQL에 DB 생성 후 계정 정보를 `DB_URL`/`DB_USERNAME`/`DB_PASSWORD` 환경변수(또는 `application.yml`)에 반영
3. `mvn -DskipTests package` → **`target/ROOT.war`** 생성 (finalName=ROOT, 루트 경로 배포용)
4. FTP/SSH로 `tomcat/webapps/ROOT.war` 업로드 → 자동 전개
5. `UPLOAD_DIR`을 카페24에서 쓰기 가능한 절대경로로 지정 (예: `/home/계정/public_html/uploads`)
6. 첫 기동 시 관리자 계정이 자동 생성됨 → **즉시 `/admin/account`에서 비밀번호 변경**
7. (선택) `compatibility_flags` 없이 표준 WAR이므로 별도 Cloudflare 설정 불필요

> ⚠️ Cloudflare Pages/Workers 등 JS 런타임에는 Java WAR을 실행할 수 없습니다. 이 프로젝트의 운영 배포 대상은 **카페24 Tomcat 호스팅**입니다.

## 5. 보안·운영 참고
- 관리자 경로 `/admin/**`는 Spring Security로 보호, 폼 로그인(BCrypt) + CSRF
- 문의 비밀글은 **비밀번호 일치 시에만** 본문·답변 노출 (목록에는 제목만)
- 업로드는 확장자 화이트리스트 + UUID 저장명, `/uploads/**`로 서빙
- 관리자 API(`/admin/api/**`)는 CSRF 예외(JSON 전용)

## 6. 미구현 / 확장 포인트
- 문의 답변 시 **이메일/알림톡 발송** (현재 상태값만 변경) — SMTP/SendGrid/카카오 비즈톡 연동 지점
- 로고·아이콘 **Lottie(JSON) 업로드** UI (모션 클래스는 CSS로 제공 중: float/spin/heartbeat)
- 이미지 썸네일 자동 생성, S3 전환
- 방문자 통계 그래프, 카카오/네이버 지도 임베드

## 7. 프로젝트 구조
```
src/main/java/com/j1it/site/
  config/      SecurityConfig, WebConfig, DataInitializer, VisitInterceptor
  controller/  Home, About, Service, Blog, Board, Inquiry, Admin, AdminLogin
  domain/      HomeSection, ServiceItem, BlogPost, BoardPost, Inquiry ...
  mapper/      MyBatis (@Select/@Insert) Mapper 12종
  service/     Setting, File, AdminUser, Visit, Site, BrochurePdf, JsonUtil, SlugUtil, TextFormUtil
src/main/resources/
  db/          schema.sql, data.sql
  templates/   public/*, admin/*, brochure/brochure.html, fragments/*
  static/      css/site.css, css/admin.css, js/site.js, js/admin-editor.js, img/samples/*.svg, fonts/
```
