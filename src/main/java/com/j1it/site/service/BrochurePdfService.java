package com.j1it.site.service;

import com.j1it.site.domain.CompanyHistory;
import com.j1it.site.domain.PdfSetting;
import com.j1it.site.domain.ServiceItem;
import com.j1it.site.mapper.CompanyHistoryMapper;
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
 * Builds the company brochure PDF from live DB data.
 * HTML is rendered by Thymeleaf, then converted by OpenHTMLtoPDF with embedded NanumGothic (Korean) fonts.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BrochurePdfService {

    private final TemplateEngine templateEngine;
    private final PdfSettingMapper pdfSettingMapper;
    private final SiteSettingMapper siteSettingMapper;
    private final CompanyHistoryMapper historyMapper;
    private final ServiceMapper serviceMapper;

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
    }

    public byte[] generate(Long[] selectedServiceIds) {
        BrochureData data = loadData(selectedServiceIds);

        Context ctx = new Context(Locale.KOREA);
        ctx.setVariable("d", data);
        String html = templateEngine.process("brochure/brochure", ctx);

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

    private BrochureData loadData(Long[] selectedServiceIds) {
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
        d.pdf = pdf;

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
        d.history = historyMapper.findAll();

        List<ServiceItem> services = serviceMapper.findForPdf();
        if (selectedServiceIds != null && selectedServiceIds.length > 0) {
            Set<Long> pick = new HashSet<>(Arrays.asList(selectedServiceIds));
            services = services.stream().filter(s -> pick.contains(s.getId())).toList();
        }
        d.services = services;
        Map<Long, List<Map<String, Object>>> fb = new LinkedHashMap<>();
        for (ServiceItem s : services) {
            List<Map<String, Object>> fl = JsonUtil.parseList(s.getFeatures());
            if (!fl.isEmpty()) fb.put(s.getId(), fl);
        }
        d.featuresByService = fb;
        d.generatedAt = java.time.LocalDate.now().toString();
        return d;
    }
}
