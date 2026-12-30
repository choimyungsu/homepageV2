-- =====================================================================
--  Seed data (idempotent: INSERT IGNORE with fixed IDs)
-- =====================================================================

-- ---------------------------------------------------------------- settings
INSERT IGNORE INTO site_setting (setting_key, setting_value) VALUES
('brand.name', '(주)제이원아이티'),
('brand.name_en', 'J1IT'),
('brand.logo', ''),
('brand.primary_color', '#1d4ed8'),
('brand.accent_color', '#38bdf8'),
('brand.favicon', ''),
('hero.badge', 'SECURITY · SOLUTION · IT PARTNER'),
('hero.title', '기업의 내일을 설계하는 IT 파트너'),
('hero.subtitle', '보안 · 솔루션 · 인프라 · 컨설팅까지.\n(주)제이원아이티는 기업이 안심하고 성장할 수 있는 디지털 환경을 함께 만듭니다.'),
('hero.cta1_label', '솔루션 살펴보기'),
('hero.cta1_url', '/services'),
('hero.cta2_label', '회사소개서 다운로드'),
('hero.cta2_url', '/about/brochure'),
('effect.3d_intensity', 'medium'),
('effect.particles', 'on'),
('effect.marquee', 'on'),
('effect.tilt', 'on'),
('effect.cursor_glow', 'on'),
('company.name', '(주)제이원아이티'),
('company.ceo', '김제원'),
('company.biz_no', '123-45-67890'),
('company.address', '서울특별시 강남구 테헤란로 123, 제이원빌딩 10층'),
('company.tel', '02-1234-5678'),
('company.fax', '02-1234-5679'),
('company.email', 'contact@j1it.co.kr'),
('company.hours', '평일 09:00 ~ 18:00 (점심 12:00 ~ 13:00)'),
('company.greeting_title', '안녕하십니까, (주)제이원아이티 대표이사 김제원입니다.'),
('company.greeting', '<p>(주)제이원아이티는 IT·보안·솔루션 전문 기업으로서, 기업의 디지털 전환과 안정적인 IT 운영을 지원해 왔습니다.</p><p>우리는 단순한 장비 납품을 넘어, 고객의 업무 환경을 정확히 이해하고 최적의 보안·인프라·솔루션을 설계합니다. 축적된 기술력과 풍부한 구축 경험을 바탕으로, 고객이 본연의 사업에 집중할 수 있도록 든든한 파트너가 되겠습니다.</p><p>앞으로도 신뢰와 기술을 바탕으로 고객과 함께 성장하는 기업이 되겠습니다. 감사합니다.</p>'),
('company.vision', '신뢰와 기술로 기업의 디지털 내일을 함께 설계합니다.'),
('company.map_label', '(주)제이원아이티'),
('company.map_lat', '37.5007'),
('company.map_lng', '127.0365'),
('company.map_query', '서울 강남구 테헤란로 123'),
('company.transport', '지하철 2호선 역삼역 3번 출구 도보 5분 · 주차 가능(방문 시 사전 연락 요청)'),
('footer.copyright', '© 2026 (주)제이원아이티. All rights reserved.'),
('footer.biz_info', '대표 김제원 · 사업자등록번호 123-45-67890 · 통신판매업신고 제2026-서울강남-0000호'),
('visit.base_counter', '12480');

-- ---------------------------------------------------------------- home sections
INSERT IGNORE INTO home_section (id, code, name, visible, sort_order, settings) VALUES
(1, 'HERO',      '히어로 배너 (3D 인터랙션)', 1, 1, '{"eyebrow":"기업 홈페이지","desc":"첫 화면에 노출되는 메인 배너입니다."}'),
(2, 'HIGHLIGHT', '핵심 서비스 하이라이트',     1, 2, '{"title":"핵심 솔루션", "subtitle":"기업 보안과 IT 인프라를 한 곳에서", "limit":6}'),
(3, 'MARQUEE',   '파트너 / 고객사 마퀴',       1, 3, '{"title":"함께해 온 파트너", "items":"삼성물산,네이버클라우드,KT,현대오토에버,LG CNS,신한은행,카카오엔터프라이즈,롯데정보통신,포스코ICT,SK주식회사"}'),
(4, 'ABOUT',     '회사 소개 요약',             1, 4, '{"title":"함께 성장하는 기업", "subtitle":"2012년 설립 이래 300개 이상의 기업과 함께했습니다.", "btn_label":"회사소개 더보기", "stats":"12|업력,\\u0023300+|고객사,\\u0023500+|구축 프로젝트,\\u002398%|고객 만족도"}'),
(5, 'SERVICES',  '서비스 / 제품 목록',          1, 5, '{"title":"솔루션 & 프로덕트", "subtitle":"카테고리별로 살펴보세요", "limit":6}'),
(6, 'BLOG',      '블로그 최신글',               1, 6, '{"title":"인사이트 & 매거진", "subtitle":"보안 트렌드와 IT 인사이트", "limit":3}'),
(7, 'CTA',       '바로 문의하기 배너',          1, 7, '{"title":"보안 진단이 필요하신가요?", "subtitle":"전문 컨설턴트가 24시간 내에 연락드립니다.", "btn_label":"무료 상담 신청"}');

-- ---------------------------------------------------------------- nav menu
INSERT IGNORE INTO nav_menu (id, code, label, url, visible, sort_order) VALUES
(1, 'HOME',     'HOME',   '/',         1, 1),
(2, 'ABOUT',    '회사소개', '/about',    1, 2),
(3, 'SERVICES', '제품·솔루션', '/services', 1, 3),
(4, 'BLOG',     '블로그',   '/blog',     1, 4),
(5, 'BOARD',    '게시판',   '/board',    1, 5),
(6, 'CONTACT',  '문의하기', '/inquiry',  1, 6);

-- ---------------------------------------------------------------- categories
INSERT IGNORE INTO category (id, name, slug, description, sort_order, visible) VALUES
(1, '보안 솔루션', 'security',   '기업 보안의 기본을 지키는 통합 보안 솔루션', 1, 1),
(2, 'IT 인프라',  'infra',      '서버·네트워크·클라우드 구축 및 운영', 2, 1),
(3, '컨설팅',     'consulting', '보안·IT 거버넌스 진단과 컨설팅', 3, 1),
(4, '판매 제품',  'products',   '기업용 하드웨어 및 소프트웨어', 4, 1);

-- ---------------------------------------------------------------- services
INSERT IGNORE INTO service
(id, category_id, title, slug, summary, content, thumbnail, gallery, features, specs, price, options_text, buy_url, buy_label, brochure_url, pdf_include, visible, sort_order) VALUES
(1, 1, '통합 보안 관제 서비스 (MSS)', 'mss', '24×365 실시간 보안 관제로 랜섬웨어·침해 사고를 사전에 차단합니다.',
 '<h3>왜 통합 보안 관제가 필요할까요?</h3><p>사이버 위협은 점점 정교해지고 있으며, 단 한 번의 침해가 기업의 신뢰와 매출에 치명적인 영향을 줄 수 있습니다. 저희 통합 보안 관제(MSS)는 보안 전문가의 24시간 모니터링과 자동화된 위협 분석을 결합하여 사고를 <strong>사전에 예방</strong>합니다.</p><h4>주요 기능</h4><ul><li>실시간 이상 행위 탐지 및 즉시 대응</li><li>랜섬웨어 / 악성코드 확산 차단</li><li>월간 보안 리포트 및 취약점 점검</li></ul>',
 '/img/samples/service-mss.svg', '["/img/samples/service-mss.svg","/img/samples/gallery-1.svg","/img/samples/gallery-2.svg"]',
 '[{"icon":"fa-shield-halved","title":"24시간 관제","desc":"365일 실시간 모니터링과 즉시 대응"},{"icon":"fa-bell","title":"실시간 알림","desc":"이상 징후 발생 시 즉시 담당자 알림"},{"icon":"fa-file-lines","title":"월간 리포트","desc":"보안 현황을 한눈에 보고서로 제공"}]',
 '[{"label":"관제 대상","value":"서버 / 네트워크 / 엔드포인트"},{"label":"대응 시간","value":"탐지 후 10분 이내 1차 대응"},{"label":"리포트","value":"월간 보안 리포트 제공"},{"label":"도입 기간","value":"약 2주"}]',
 '월 150만원~', '관제 대상 수량 선택 (최소 20대)', '', '견적 문의', '', 1, 1, 1),
(2, 1, '엔드포인트 보안 (EDR/XDR)', 'edr', '단말 단위의 지능형 위협 탐지·분석·대응으로 랜섬웨어를 무력화합니다.',
 '<h3>단말이 첫 번째 방어선입니다</h3><p>EDR/XDR은 PC·서버 등 모든 엔드포인트에서 발생하는 행위를 분석하여 알려지지 않은 위협까지 탐지합니다. 행위 기반 분석과 자동 롤백으로 피해를 최소화합니다.</p><ul><li>행위 기반 위협 탐지 및 자동 차단</li><li>랜섬웨어 파일 자동 복구</li><li>중앙 관리 콘솔을 통한 통합 정책 배포</li></ul>',
 '/img/samples/service-edr.svg', '["/img/samples/service-edr.svg","/img/samples/gallery-2.svg"]',
 '[{"icon":"fa-computer","title":"행위 기반 탐지","desc":"시그니처 없는 신종 위협까지 대응"},{"icon":"fa-rotate-left","title":"자동 롤백","desc":"랜섬웨어 감염 파일 자동 복구"},{"icon":"fa-sliders","title":"중앙 관리","desc":"단일 콘솔에서 전체 정책 관리"}]',
 '[{"label":"지원 OS","value":"Windows / macOS / Linux"},{"label":"관리 콘솔","value":"웹 기반 통합 콘솔"},{"label":"배포 방식","value":"에이전트 설치형"},{"label":"최소 수량","value":"10 라이선스"}]',
 '라이선스당 월 8,000원~', '라이선스 수량 선택', '', '견적 문의', '', 1, 1, 2),
(3, 2, '하이브리드 클라우드 구축', 'hybrid-cloud', '온프레미스와 퍼블릭 클라우드를 최적 비율로 설계·구축합니다.',
 '<h3>클라우드 전환, 설계가 전부입니다</h3><p>워크로드 특성에 맞춘 하이브리드 클라우드 아키텍처를 설계하고, 마이그레이션부터 운영 이관까지 전 과정을 함께합니다.</p><ul><li>현황 진단 및 TCO 분석</li><li>이중화·재해복구(DR) 설계</li><li>마이그레이션 및 무중단 전환</li></ul>',
 '/img/samples/service-cloud.svg', '["/img/samples/service-cloud.svg","/img/samples/gallery-1.svg"]',
 '[{"icon":"fa-cloud","title":"최적 아키텍처","desc":"워크로드별 최적의 클라우드 조합"},{"icon":"fa-arrows-rotate","title":"무중단 전환","desc":"서비스 중단 없는 마이그레이션"},{"icon":"fa-chart-line","title":"비용 최적화","desc":"TCO 분석 기반 비용 절감"}]',
 '[{"label":"지원 클라우드","value":"AWS / Azure / NCP / KT Cloud"},{"label":"구축 기간","value":"8주~16주"},{"label":"DR 구성","value":"Active-Active 가능"},{"label":"운영 이관","value":"선택 지원"}]',
 '프로젝트별 견적', '워크로드 규모에 따라 상이', '', '견적 문의', '', 1, 1, 3),
(4, 2, '네트워크·보안 인프라 구축', 'network-infra', '차세대 방화벽, 스위치, 무선랜 등 기업 네트워크를 통합 구축합니다.',
 '<h3>안정적이고 안전한 사내 네트워크</h3><p>유·무선 네트워크 설계부터 차세대 방화벽(NGFW) 구축, VDI까지. 기업 규모에 맞는 최적의 네트워크·보안 인프라를 제안합니다.</p>',
 '/img/samples/service-network.svg', '["/img/samples/service-network.svg","/img/samples/gallery-2.svg"]',
 '[{"icon":"fa-network-wired","title":"네트워크 설계","desc":"요구사항 분석 기반 최적 설계"},{"icon":"fa-fire","title":"차세대 방화벽","desc":"NGFW 도입·구축·운영"},{"icon":"fa-wifi","title":"무선랜/VDI","desc":"무선 네트워크 및 가상 데스크톱"}]',
 '[{"label":"구축 범위","value":"방화벽 / 스위치 / 무선LAN"},{"label":"장비 브랜드","value":"국내외 주요 제조사"},{"label":"구축 기간","value":"4주~10주"},{"label":"사후 관리","value":"연간 유지보수 계약"}]',
 '프로젝트별 견적', '장비 구성에 따라 상이', '', '견적 문의', '', 1, 1, 4),
(5, 3, '정보보호 컨설팅 및 인증 대응', 'security-consulting', 'ISMS-P, ISO 27001 인증 준비와 정보보호 거버넌스 수립을 지원합니다.',
 '<h3>인증과 규제 대응, 전문가와 함께</h3><p>ISMS · ISMS-P · ISO 27001 인증 취득을 위한 진단, 문서 작성, 모의 심사까지 전 과정을 컨설팅합니다.</p>',
 '/img/samples/service-consulting.svg', '["/img/samples/service-consulting.svg"]',
 '[{"icon":"fa-certificate","title":"인증 대응","desc":"ISMS-P / ISO 27001 / ISO 27701"},{"icon":"fa-clipboard-check","title":"취약점 진단","desc":"내/외부 취약점 점검 및 보완"},{"icon":"fa-scale-balanced","title":"거버넌스 수립","desc":"정보보호 정책 및 절차 수립"}]',
 '[{"label":"지원 인증","value":"ISMS, ISMS-P, ISO 27001, ISO 27701"},{"label":"제공 산출물","value":"정책·지침·절차서 일체"},{"label":"진행 기간","value":"3개월~6개월"},{"label":"사후 지원","value":"인증 심사 동행"}]',
 '프로젝트별 견적', '인증 범위에 따라 상이', '', '견적 문의', '', 1, 1, 5),
(6, 4, '기업용 보안 장비 (방화벽/NAS)', 'security-appliance', '방화벽, NAS, 백업 스토리지 등 기업용 보안 장비를 공급합니다.',
 '<h3>검증된 기업용 보안 장비</h3><p>차세대 방화벽, NAS, 백업 어플라이언스 등 기업 현장에서 검증된 장비를 합리적인 가격에 공급하고 설치·유지보수까지 지원합니다.</p>',
 '/img/samples/service-product.svg', '["/img/samples/service-product.svg","/img/samples/gallery-1.svg"]',
 '[{"icon":"fa-server","title":"방화벽 / NAS","desc":"기업 규모에 맞는 장비 공급"},{"icon":"fa-hard-drive","title":"백업 스토리지","desc":"이중 백업으로 데이터 보호"},{"icon":"fa-screwdriver-wrench","title":"설치·유지보수","desc":"전문 엔지니어 설치 및 사후 지원"}]',
 '[{"label":"공급 품목","value":"방화벽, NAS, 백업 스토리지, 스위치"},{"label":"납기","value":"통상 2~4주"},{"label":"설치","value":"전문 엔지니어 방문 설치"},{"label":"보증","value":"제조사 보증 + 자사 유지보수"}]',
 '도입 문의 시 견적', '모델별 상이 · 옵션 선택 가능', '', '구매 문의', '', 1, 1, 6);

-- ---------------------------------------------------------------- company history
INSERT IGNORE INTO company_history (id, year, month, title, description, sort_order) VALUES
(1, '2012', '03', '주식회사 제이원아이티 설립', 'IT 인프라 구축 및 유지보수 사업 시작', 1),
(2, '2015', '06', '정보보호 솔루션 사업 확대', '통합 보안 관제(MSS) 서비스 런칭', 2),
(3, '2018', '11', 'ISO 9001 / ISO 27001 인증 취득', '품질경영 및 정보보호 국제 인증 획득', 3),
(4, '2021', '04', '클라우드 사업부 신설', '하이브리드 클라우드 구축·운영 서비스 시작', 4),
(5, '2024', '09', '보안 관제 센터(SoC) 확장 이전', '24시간 통합 보안 관제 체계 고도화', 5),
(6, '2026', '01', '고객사 300개 돌파', '누적 구축 프로젝트 500건 달성', 6);

-- ---------------------------------------------------------------- board posts
INSERT IGNORE INTO board_post (id, board_type, title, content, author, pinned, view_count, created_at) VALUES
(1, 'NOTICE', '[공지] 2026년 상반기 보안 점검 서비스 안내', '<p>안녕하세요, (주)제이원아이티입니다.</p><p>2026년 상반기 정기 보안 점검 서비스를 아래와 같이 안내드립니다.</p><ul><li>기간: 2026년 1월 ~ 6월</li><li>대상: 유지보수 계약 고객사</li><li>내용: 취약점 점검, 계정 관리, 백업 정책 확인</li></ul><p>문의사항은 고객센터로 연락 주시기 바랍니다.</p>', '관리자', 1, 128, '2026-01-05 10:00:00'),
(2, 'NOTICE', '[공지] 홈페이지 리뉴얼 및 회사소개서 다운로드 안내', '<p>홈페이지가 새롭게 단장되었습니다. 회사소개 메뉴에서 최신 회사소개서(PDF)를 즉시 다운로드하실 수 있습니다.</p>', '관리자', 1, 342, '2025-12-01 09:30:00'),
(3, 'PRESS', '(주)제이원아이티, 중견기업 보안 관제 계약 수주', '<p>(주)제이원아이티가 국내 중견 제조기업의 통합 보안 관제(MSS) 계약을 수주했습니다. 이번 계약으로 24시간 보안 관제 서비스를 3년간 제공합니다.</p>', '관리자', 0, 87, '2025-11-15 14:00:00'),
(4, 'DOWNLOAD', '제품 카탈로그 (2026년판) 다운로드', '<p>2026년판 제품 카탈로그입니다. 보안 솔루션 및 IT 인프라 제품군의 상세 사양이 포함되어 있습니다.</p>', '관리자', 0, 210, '2026-01-10 11:00:00');

-- ---------------------------------------------------------------- blog
INSERT IGNORE INTO blog_post (id, title, slug, excerpt, content, thumbnail, tags, author, view_count, created_at) VALUES
(1, '2026년 기업 보안, 이것만은 꼭 챙기세요', 'security-trends-2026', '랜섬웨어, 제로트러스트, AI 기반 위협까지. 2026년 기업이 반드시 준비해야 할 보안 트렌드를 정리했습니다.',
 '<h3>1. 제로 트러스트의 대중화</h3><p>경계 기반 보안의 한계가 명확해지면서, 제로 트러스트 아키텍처 도입이 중견기업까지 확산되고 있습니다.</p><h3>2. AI 기반 위협과 AI 기반 방어</h3><p>공격자도 AI를 사용합니다. 이상 행위 탐지와 자동 대응으로 맞서야 합니다.</p><h3>3. 랜섬웨어의 진화</h3><p>이중·삼중 갈취 전략이 등장했습니다. 백업 전략과 침해 대응 체계를 점검해야 합니다.</p>',
 '/img/samples/blog-1.svg', '보안,트렌드,제로트러스트', '관리자', 245, '2026-01-12 09:00:00'),
(2, '하이브리드 클라우드 도입, 실패하지 않는 5단계', 'hybrid-cloud-5-steps', '클라우드 전환이 처음이라면 반드시 확인해야 할 5단계 접근법을 소개합니다.',
 '<h3>STEP 1. 현황 진단</h3><p>먼저 현재 인프라와 워크로드를 정확히 파악해야 합니다.</p><h3>STEP 2. 목표 아키텍처 설계</h3><p>비용, 성능, 보안 요구사항을 기준으로 클라우드 배치 계획을 수립합니다.</p><h3>STEP 3. 파일럿 마이그레이션</h3><h3>STEP 4. 무중단 전환</h3><h3>STEP 5. 운영 이관 및 최적화</h3>',
 '/img/samples/blog-2.svg', '클라우드,인프라,가이드', '관리자', 178, '2025-12-20 10:00:00'),
(3, 'ISMS-P 인증, 준비 기간을 줄이는 방법', 'isms-p-guide', '인증 준비는 어디서부터 시작해야 할까요? 실무 경험을 바탕으로 진행 순서를 정리했습니다.',
 '<h3>인증 준비, 순서가 중요합니다</h3><p>인증 범위를 먼저 명확히 정의하고, 갭 분석 → 정책 수립 → 운영 기록 → 모의 심사 순으로 진행하면 기간을 크게 단축할 수 있습니다.</p>',
 '/img/samples/blog-3.svg', '보안,인증,ISMS-P', '관리자', 132, '2025-11-28 13:00:00');

-- ---------------------------------------------------------------- inquiry
INSERT IGNORE INTO inquiry (id, name, contact, email, title, content, password_hash, is_secret, answered, answer, answered_at, created_at) VALUES
(1, '홍길동', '010-1111-2222', 'hong@example.com', '보안 관제 서비스 견적 문의드립니다', '직원 120명 규모의 제조업체입니다. 통합 보안 관제 도입을 검토 중인데 대략적인 비용과 도입 기간을 알려주실 수 있을까요?', '$2a$10$Qq7Qx4tVg5k1u5fJ9cZ1aO1a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p', 0, 1, '안녕하세요, (주)제이원아이티입니다. 120명 규모 기준 월 약 150만원 수준이며, 도입 기간은 약 2주 소요됩니다. 상세 견적은 유선으로 안내드리겠습니다.', '2026-01-08 10:20:00', '2026-01-07 15:30:00'),
(2, '김민수', '010-3333-4444', 'kim@example.com', '장비 구입 및 설치 문의', '차세대 방화벽 도입을 고려 중입니다. 설치 및 유지보수 비용 포함 견적을 받을 수 있을까요?', '$2a$10$Qq7Qx4tVg5k1u5fJ9cZ1aO1a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p', 1, 0, NULL, NULL, '2026-01-09 11:45:00');

-- ---------------------------------------------------------------- PDF settings
INSERT IGNORE INTO pdf_setting (id, cover_title, cover_subtitle, cover_image, primary_color, accent_color, include_greeting, include_history, include_services, include_contact, footer_text) VALUES
(1, '기업 소개서', '(주)제이원아이티 | SECURITY · SOLUTION · IT PARTNER', '', '#1d4ed8', '#38bdf8', 1, 1, 1, 1, '(주)제이원아이티 · www.j1it.co.kr · 02-1234-5678');

-- ---------------------------------------------------------------- visit stats
INSERT IGNORE INTO visit_stat (visit_date, hit_count) VALUES (CURRENT_DATE, 0);
