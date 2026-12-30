package com.j1it.site.service;

import com.j1it.site.domain.BlogPost;
import com.j1it.site.domain.CompanyHistory;
import com.j1it.site.domain.HomeSection;
import com.j1it.site.domain.PdfSetting;
import com.j1it.site.domain.ServiceItem;
import com.j1it.site.mapper.BlogPostMapper;
import com.j1it.site.mapper.CompanyHistoryMapper;
import com.j1it.site.mapper.HomeSectionMapper;
import com.j1it.site.mapper.PdfSettingMapper;
import com.j1it.site.mapper.ServiceMapper;
import com.j1it.site.mapper.SiteSettingMapper;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.*;

/**
 * Builds the company brochure (A4 landscape) from live DB data.
 *
 * The same Thymeleaf template is used twice:
 *  - renderHtml(..., preview = true)  → on-screen preview (exact A4 landscape page size) inside the admin iframe
 *  - generate(...)                    → OpenHTMLtoPDF output with the identical markup/CSS
 *
 * Only the sections the administrator picked from the website content are rendered.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BrochurePdfService {

    /** Selectable brochure sections (content that is also visible on the website). */
    public static final List<String> ALL_SECTIONS = List.of(
            "cover", "greeting", "stats", "cyber", "history", "services", "partners", "blog", "contact");

    /** Human readable labels for the admin picker (order matches ALL_SECTIONS). */
    public static final Map<String, String> SECTION_LABELS = new LinkedHashMap<>();
    static {
        SECTION_LABELS.put("cover", "표지 (제목 · 부제목 · 회사 정보)");
        SECTION_LABELS.put("greeting", "CEO 인사말 · 회사 비전");
        SECTION_LABELS.put("stats", "회사 주요 수치 (홈 화면 통계)");
        SECTION_LABELS.put("cyber", "사이버돔(Cyber Dome) 보안 비전");
        SECTION_LABELS.put("history", "회사 연혁");
        SECTION_LABELS.put("services", "제품 · 솔루션 (선택한 항목만)");
        SECTION_LABELS.put("partners", "파트너 / 고객사 (홈 화면 마퀴)");
        SECTION_LABELS.put("blog", "블로그 최신글 요약");
        SECTION_LABELS.put("contact", "회사 정보 · 연락처 · 오시는 길");
    }

    private static final String SECTIONS_KEY = "pdf.sections";
    private static final String SERVICE_IDS_KEY = "pdf.service_ids";
    private static final int MAX_SERVICES = 6;
    private static final int MAX_HISTORY = 10;
    private static final int MAX_BLOGS = 4;

    private final TemplateEngine templateEngine;
    private final PdfSettingMapper pdfSettingMapper;
    private final SiteSettingMapper siteSettingMapper;
    private final CompanyHistoryMapper historyMapper;
    private final ServiceMapper serviceMapper;
    private final BlogPostMapper blogPostMapper;
    private final HomeSectionMapper homeSectionMapper;

    private static volatile String cyberDomeDataUri;

    /** Data bundle passed to the brochure template. */
    public static class BrochureData {
        public PdfSetting pdf;
        public Map<String, String> site;
        public String companyName;
        public String ceo;
        public String address;
        public String tel;
        public String email;
        public String greetingTitle;
        public String greetingHtml;
        public String vision;
        public List<CompanyHistory> history;
        public List<ServiceItem> services;
        public Map<Long, List<Map<String, Object>>> featuresByService;
        public String generatedAt;
        // ---- round 3: section selection + preview
        public Set<String> sections;
        public boolean preview;
        public String cyberImageSrc;
        public String cyberTitle;
        public String cyberDesc;
        public List<Map<String, String>> stats;
        public List<String> partners;
        public List<BlogPost> blogs;
        // row-chunked views (keeps the 2/4-column PDF grids aligned)
        public List<List<CompanyHistory>> historyRows;
        public List<List<ServiceItem>> serviceRows;
        public List<List<String>> partnerRows;
        public List<List<BlogPost>> blogRows;
        public String transport;
        public String hours;
        public String footerText;
    }

    /* =========================================================== public API */

    /** Used by the public /about/brochure download (stored admin selection). */
    public byte[] generate(Long[] selectedServiceIds) {
        List<Long> ids = (selectedServiceIds != null && selectedServiceIds.length > 0)
                ? Arrays.asList(selectedServiceIds) : null;
        return generate(null, ids, Map.of(), false);
    }

    /** Renders the HTML preview (admin iframe). Same markup that becomes the PDF. */
    public String renderHtml(Set<String> sections, List<Long> serviceIds, boolean preview, Map<String, String> overrides) {
        BrochureData d = loadData(sections, serviceIds, preview, overrides);
        Context ctx = new Context(Locale.KOREA);
        ctx.setVariable("d", d);
        return templateEngine.process("brochure/brochure", ctx);
    }

    /** Generates the PDF (the byte stream printed from the previewed page size). */
    public byte[] generate(Set<String> sections, List<Long> serviceIds, Map<String, String> overrides, boolean previewIgnored) {
        String html = renderHtml(sections, serviceIds, false, overrides == null ? Map.of() : overrides);
        return toPdf(html);
    }

    /** Sections currently saved by the admin (defaults to every section). */
    public Set<String> savedSections() {
        return sectionsFromCsv(siteSettingMapper.findValue(SECTIONS_KEY));
    }

    /** Saves the admin's section selection. */
    public void saveSections(Collection<String> codes) {
        Set<String> norm = normalizeSections(codes);
        siteSettingMapper.upsert(SECTIONS_KEY, String.join(",", norm));
    }

    /** Service ids currently saved (empty set = fall back to each service's pdf_include flag). */
    public Set<Long> savedServiceIds() {
        Set<Long> out = new LinkedHashSet<>();
        String raw = siteSettingMapper.findValue(SERVICE_IDS_KEY);
        if (raw == null || raw.isBlank()) return out;
        for (String t : raw.split(",")) {
            if (t.isBlank()) continue;
            try { out.add(Long.valueOf(t.trim())); } catch (NumberFormatException ignored) { }
        }
        return out;
    }

    public void saveServiceIds(Collection<Long> ids) {
        String csv = ids == null ? "" : ids.stream().filter(Objects::nonNull).map(String::valueOf)
                .distinct().reduce((a, b) -> a + "," + b).orElse("");
        siteSettingMapper.upsert(SERVICE_IDS_KEY, csv);
    }

    /** Keeps only known codes, in the canonical order. */
    public Set<String> normalizeSections(Collection<String> raw) {
        Set<String> picked = new HashSet<>();
        if (raw != null) {
            for (String s : raw) {
                if (s == null) continue;
                for (String part : s.split(",")) {
                    String t = part.trim().toLowerCase();
                    if (ALL_SECTIONS.contains(t)) picked.add(t);
                }
            }
        }
        Set<String> ordered = new LinkedHashSet<>();
        for (String code : ALL_SECTIONS) if (picked.contains(code)) ordered.add(code);
        return ordered;
    }

    /* =========================================================== internals */

    private Set<String> sectionsFromCsv(String raw) {
        // never saved → include every section; saved empty → cover only
        if (raw == null) return new LinkedHashSet<>(ALL_SECTIONS);
        Set<String> s = normalizeSections(List.of(raw));
        return s.isEmpty() ? new LinkedHashSet<>(List.of("cover")) : s;
    }

    private byte[] toPdf(String html) {
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(html, null);
            builder.useFont(() -> fontStream("NanumGothic.ttf"), "NanumGothic");
            builder.useFont(() -> fontStream("NanumGothicBold.ttf"), "NanumGothicBold");
            builder.toStream(os);
            builder.run();
            return os.toByteArray();
        } catch (Exception e) {
            log.error("PDF generation failed", e);
            throw new IllegalStateException("PDF 생성 중 오류가 발생했습니다: " + e.getMessage(), e);
        }
    }

    private InputStream fontStream(String name) {
        try {
            return new ClassPathResource("fonts/" + name).getInputStream();
        } catch (Exception e) {
            throw new IllegalStateException("Font not found: " + name, e);
        }
    }

    private String cyberDomeDataUri() {
        if (cyberDomeDataUri == null) {
            try (InputStream in = new ClassPathResource("static/img/samples/cyber-dome.png").getInputStream()) {
                cyberDomeDataUri = "data:image/png;base64," + Base64.getEncoder().encodeToString(in.readAllBytes());
            } catch (Exception e) {
                log.warn("cyber-dome.png not found: {}", e.getMessage());
                return "";
            }
        }
        return cyberDomeDataUri;
    }

    private List<ServiceItem> resolveServices(List<Long> explicitIds) {
        List<ServiceItem> visible = serviceMapper.findAllVisible();
        if (explicitIds != null) {
            Set<Long> pick = new HashSet<>(explicitIds);
            return visible.stream().filter(s -> pick.contains(s.getId())).limit(MAX_SERVICES).toList();
        }
        Set<Long> saved = savedServiceIds();
        if (!saved.isEmpty()) {
            return visible.stream().filter(s -> saved.contains(s.getId())).limit(MAX_SERVICES).toList();
        }
        return serviceMapper.findForPdf().stream().limit(MAX_SERVICES).toList();
    }

    private Map<String, Object> sectionMap(String code) {
        for (HomeSection hs : homeSectionMapper.findAll()) {
            if (code.equals(hs.getCode())) return JsonUtil.parseMap(hs.getSettings());
        }
        return new LinkedHashMap<>();
    }

    private static <T> List<T> trim(List<T> list, int max) {
        if (list == null) return List.of();
        return list.size() > max ? list.subList(0, max) : list;
    }

    private static <T> List<List<T>> chunk(List<T> list, int size) {
        List<List<T>> rows = new ArrayList<>();
        if (list == null) return rows;
        for (int i = 0; i < list.size(); i += size) {
            rows.add(list.subList(i, Math.min(i + size, list.size())));
        }
        return rows;
    }

    private BrochureData loadData(Set<String> requestedSections, List<Long> serviceIds,
                                  boolean preview, Map<String, String> overrides) {
        BrochureData d = new BrochureData();
        PdfSetting pdf = pdfSettingMapper.find();
        if (pdf == null) {
            pdf = new PdfSetting();
            pdf.setCoverTitle("기업 소개서");
            pdf.setPrimaryColor("#1d4ed8");
            pdf.setAccentColor("#38bdf8");
            pdf.setIncludeGreeting(true);
            pdf.setIncludeHistory(true);
            pdf.setIncludeServices(true);
            pdf.setIncludeContact(true);
        }
        if (overrides != null) {
            if (overrides.containsKey("coverTitle")) pdf.setCoverTitle(overrides.get("coverTitle"));
            if (overrides.containsKey("coverSubtitle")) pdf.setCoverSubtitle(overrides.get("coverSubtitle"));
            if (overrides.containsKey("footerText")) pdf.setFooterText(overrides.get("footerText"));
            if (overrides.containsKey("primaryColor") && !overrides.get("primaryColor").isBlank()) pdf.setPrimaryColor(overrides.get("primaryColor"));
            if (overrides.containsKey("accentColor") && !overrides.get("accentColor").isBlank()) pdf.setAccentColor(overrides.get("accentColor"));
        }
        d.pdf = pdf;
        if (pdf.getPrimaryColor() == null || pdf.getPrimaryColor().isBlank()) pdf.setPrimaryColor("#1d4ed8");
        if (pdf.getAccentColor() == null || pdf.getAccentColor().isBlank()) pdf.setAccentColor("#38bdf8");

        Map<String, String> site = new LinkedHashMap<>();
        for (SiteSettingMapper.SettingRow r : siteSettingMapper.findAll()) {
            site.put(r.getSettingKey(), r.getSettingValue() == null ? "" : r.getSettingValue());
        }
        d.site = site;
        d.companyName = site.getOrDefault("company.name", "");
        d.ceo = site.getOrDefault("company.ceo", "");
        d.address = site.getOrDefault("company.address", "");
        d.tel = site.getOrDefault("company.tel", "");
        d.email = site.getOrDefault("company.email", "");
        d.greetingTitle = site.getOrDefault("company.greeting_title", "");
        d.greetingHtml = site.getOrDefault("company.greeting", "");
        d.vision = site.getOrDefault("company.vision", "");
        d.transport = site.getOrDefault("company.transport", "");
        d.hours = site.getOrDefault("company.hours", "");
        d.footerText = pdf.getFooterText() == null ? "" : pdf.getFooterText();
        d.generatedAt = java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy.MM.dd"));
        d.history = historyMapper.findAll();

        /* ---- sections ---- */
        Set<String> sections;
        if (requestedSections != null) {
            sections = normalizeSections(requestedSections);
        } else {
            sections = savedSections();
        }
        if (sections.isEmpty()) sections = new LinkedHashSet<>(List.of("cover"));
        d.sections = sections;
        d.preview = preview;

        /* ---- services ---- */
        if (sections.contains("services")) {
            List<ServiceItem> services = resolveServices(serviceIds);
            d.services = services;
            Map<Long, List<Map<String, Object>>> fb = new LinkedHashMap<>();
            for (ServiceItem s : services) {
                List<Map<String, Object>> fl = JsonUtil.parseList(s.getFeatures());
                if (!fl.isEmpty()) fb.put(s.getId(), fl.size() > 3 ? fl.subList(0, 3) : fl);
            }
            d.featuresByService = fb;
        } else {
            d.services = List.of();
            d.featuresByService = Map.of();
        }

        /* ---- stats (home ABOUT block) ---- */
        if (sections.contains("stats")) {
            List<Map<String, String>> stats = new ArrayList<>();
            String raw = JsonUtil.str(sectionMap("ABOUT"), "stats", "");
            for (String part : raw.split(",")) {
                String[] kv = part.split("\\|");
                if (kv.length == 2) {
                    Map<String, String> m = new LinkedHashMap<>();
                    m.put("value", kv[0].trim());
                    m.put("label", kv[1].trim());
                    stats.add(m);
                }
            }
            d.stats = stats;
        } else {
            d.stats = List.of();
        }

        /* ---- partners (home MARQUEE block) ---- */
        if (sections.contains("partners")) {
            List<String> partners = new ArrayList<>();
            String raw = JsonUtil.str(sectionMap("MARQUEE"), "items", "");
            for (String part : raw.split(",")) if (!part.isBlank()) partners.add(part.trim());
            d.partners = partners.size() > 18 ? partners.subList(0, 18) : partners;
        } else {
            d.partners = List.of();
        }

        /* ---- blog ---- */
        if (sections.contains("blog")) {
            d.blogs = blogPostMapper.findRecent(MAX_BLOGS);
        } else {
            d.blogs = List.of();
        }

        /* ---- cyber dome ---- */
        if (sections.contains("cyber")) {
            d.cyberImageSrc = preview ? "/img/samples/cyber-dome.png" : cyberDomeDataUri();
            d.cyberTitle = site.getOrDefault("cyber.title", "모든 공격으로부터 안전한 사이버돔(Cyber Dome)");
            d.cyberDesc = site.getOrDefault("cyber.desc",
                    "외부에서 들어오는 모든 사이버 위협을 경계에서 차단하는 다층 방어 아키텍처를 구축합니다.\n" +
                    "DDoS, 랜섬웨어, 악성코드, 무단 침입 시도까지 실시간 모니터링과 자동 대응으로 고객의 핵심 자산을 안전하게 지킵니다.");
        } else {
            d.cyberImageSrc = "";
        }

        /* ---- row chunking for the PDF grids ---- */
        d.historyRows = chunk(trim(d.history, MAX_HISTORY), 2);
        d.serviceRows = chunk(d.services == null ? List.of() : d.services, 2);
        d.partnerRows = chunk(d.partners == null ? List.of() : d.partners, 4);
        d.blogRows = chunk(d.blogs == null ? List.of() : d.blogs, 2);

        /* ---- cover decoration image ---- */
        if (sections.contains("cover") && d.cyberImageSrc.isEmpty()) {
            d.cyberImageSrc = preview ? "/img/samples/cyber-dome.png" : cyberDomeDataUri();
        }
        return d;
    }
}
