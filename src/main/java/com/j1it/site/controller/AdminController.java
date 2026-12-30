package com.j1it.site.controller;

import com.j1it.site.domain.*;
import com.j1it.site.mapper.*;
import com.j1it.site.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import java.util.*;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final SiteService siteService;
    private final SettingService settingService;
    private final HomeSectionMapper homeSectionMapper;
    private final NavMenuMapper navMenuMapper;
    private final ServiceMapper serviceMapper;
    private final CategoryMapper categoryMapper;
    private final BlogPostMapper blogPostMapper;
    private final BoardPostMapper boardPostMapper;
    private final InquiryMapper inquiryMapper;
    private final AttachmentMapper attachmentMapper;
    private final CompanyHistoryMapper historyMapper;
    private final PdfSettingMapper pdfSettingMapper;
    private final VisitStatMapper visitStatMapper;
    private final FileService fileService;
    private final AdminUserService adminUserService;
    private final BrochurePdfService brochurePdfService;

    @GetMapping
    public String dashboard(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "dashboard");
        model.addAttribute("totalHits", visitStatMapper.totalHits());
        model.addAttribute("todayHits", visitStatMapper.todayHits());
        model.addAttribute("weekHits", visitStatMapper.weekHits());
        model.addAttribute("unansweredCount", inquiryMapper.countUnanswered());
        model.addAttribute("inquiryCount", inquiryMapper.countAll());
        model.addAttribute("serviceCount", serviceMapper.countVisible());
        model.addAttribute("blogCount", blogPostMapper.countVisible());
        model.addAttribute("recentInquiries", inquiryMapper.findUnanswered(5));
        model.addAttribute("recentPosts", boardPostMapper.findRecent(5));
        model.addAttribute("recentBlogs", blogPostMapper.findRecent(3));
        model.addAttribute("sections", homeSectionMapper.findAll());
        model.addAttribute("pdfSetting", pdfSettingMapper.find());
        return "admin/dashboard";
    }

    /* ------------------------------------------------ site settings (brand, hero, effects, company) */
    @GetMapping("/settings")
    public String settings(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "settings");
        model.addAttribute("s", settingService.getAll());
        return "admin/settings";
    }

    @PostMapping("/settings")
    public String saveSettings(@RequestParam Map<String, String> params) {
        Map<String, String> allowed = new HashMap<>(params);
        allowed.remove("_csrf");
        // checkboxes missing from POST are explicitly off
        for (String flag : List.of("effect.particles", "effect.marquee", "effect.tilt", "effect.cursor_glow")) {
            allowed.putIfAbsent(flag, "off");
        }
        settingService.saveAll(allowed);
        return "redirect:/admin/settings?saved=true";
    }

    /* ------------------------------------------------ home builder */
    @GetMapping("/home-builder")
    public String homeBuilder(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "home");
        model.addAttribute("sections", homeSectionMapper.findAll());
        model.addAttribute("menus", navMenuMapper.findAll());
        model.addAttribute("settings", settingService.getAll());
        return "admin/home-builder";
    }

    @PostMapping("/api/sections/{id}/visible")
    @ResponseBody
    public Map<String, Object> sectionVisible(@PathVariable Long id, @RequestParam boolean visible) {
        homeSectionMapper.updateVisible(id, visible);
        return Map.of("ok", true);
    }

    @PostMapping("/api/sections/{id}/settings")
    @ResponseBody
    public Map<String, Object> sectionSettings(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        homeSectionMapper.updateSettings(id, JsonUtil.toJson(body));
        return Map.of("ok", true);
    }

    @PostMapping("/api/sections/reorder")
    @ResponseBody
    public Map<String, Object> sectionReorder(@RequestBody List<Long> ids) {
        int i = 1;
        for (Long id : ids) homeSectionMapper.updateSortOrder(id, i++);
        return Map.of("ok", true);
    }

    @PostMapping("/api/menus/reorder")
    @ResponseBody
    public Map<String, Object> menuReorder(@RequestBody List<Long> ids) {
        int i = 1;
        for (Long id : ids) navMenuMapper.updateSortOrder(id, i++);
        return Map.of("ok", true);
    }

    @PostMapping("/api/menus/{id}")
    @ResponseBody
    public Map<String, Object> menuUpdate(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        NavMenu m = new NavMenu();
        m.setId(id);
        m.setLabel(String.valueOf(body.getOrDefault("label", "")));
        m.setUrl(String.valueOf(body.getOrDefault("url", "/")));
        m.setVisible(Boolean.parseBoolean(String.valueOf(body.getOrDefault("visible", "true"))));
        m.setSortOrder(Integer.parseInt(String.valueOf(body.getOrDefault("sortOrder", "0"))));
        navMenuMapper.update(m);
        return Map.of("ok", true);
    }

    /* ------------------------------------------------ upload API (shared) */
    @PostMapping("/api/upload")
    @ResponseBody
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file) {
        try {
            String stored = fileService.store(file);
            return Map.of("ok", true, "url", "/uploads/" + stored, "name", stored,
                    "originalName", file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        } catch (Exception e) {
            return Map.of("ok", false, "message", e.getMessage() == null ? "업로드 실패" : e.getMessage());
        }
    }

    /* ------------------------------------------------ services / products */
    @GetMapping("/services")
    public String services(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "services");
        model.addAttribute("services", serviceMapper.findAllAdmin());
        model.addAttribute("categories", categoryMapper.findAllWithCount());
        return "admin/services";
    }

    @GetMapping("/services/new")
    public String serviceNew(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "services");
        model.addAttribute("item", new ServiceItem());
        model.addAttribute("categories", categoryMapper.findAllWithCount());
        model.addAttribute("mode", "new");
        model.addAttribute("galleryText", "");
        model.addAttribute("featuresText", "");
        model.addAttribute("specsText", "");
        return "admin/service-form";
    }

    @GetMapping("/services/{id}/edit")
    public String serviceEdit(@PathVariable Long id, Model model) {
        ServiceItem item = serviceMapper.findById(id);
        if (item == null) return "redirect:/admin/services";
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "services");
        model.addAttribute("item", item);
        model.addAttribute("categories", categoryMapper.findAllWithCount());
        model.addAttribute("mode", "edit");
        model.addAttribute("galleryText", TextFormUtil.urlsToText(item.getGallery()));
        model.addAttribute("featuresText", TextFormUtil.featuresToText(item.getFeatures()));
        model.addAttribute("specsText", TextFormUtil.specsToText(item.getSpecs()));
        return "admin/service-form";
    }

    @PostMapping("/services/save")
    public String serviceSave(@RequestParam Long id,
                              @RequestParam(required = false) Long categoryId,
                              @RequestParam String title,
                              @RequestParam(required = false) String slug,
                              @RequestParam(required = false) String summary,
                              @RequestParam(required = false) String content,
                              @RequestParam(required = false) String thumbnail,
                              @RequestParam(required = false) String gallery,
                              @RequestParam(required = false) String featuresText,
                              @RequestParam(required = false) String specsText,
                              @RequestParam(required = false) String price,
                              @RequestParam(required = false) String optionsText,
                              @RequestParam(required = false) String buyUrl,
                              @RequestParam(required = false) String buyLabel,
                              @RequestParam(defaultValue = "false") boolean pdfInclude,
                              @RequestParam(defaultValue = "false") boolean visible,
                              @RequestParam(defaultValue = "0") int sortOrder) {
        ServiceItem item = id != null && id > 0 ? serviceMapper.findById(id) : new ServiceItem();
        if (item == null) item = new ServiceItem();
        item.setCategoryId(categoryId);
        item.setTitle(title);
        item.setSlug(slug == null || slug.isBlank() ? SlugUtil.slugify(title) : SlugUtil.slugify(slug));
        item.setSummary(summary);
        item.setContent(content);
        item.setThumbnail(thumbnail);
        item.setGallery(parseLineList(gallery));
        item.setFeatures(parseFeaturesText(featuresText));
        item.setSpecs(parseSpecsText(specsText));
        item.setPrice(price);
        item.setOptionsText(optionsText);
        item.setBuyUrl(buyUrl);
        item.setBuyLabel(buyLabel);
        item.setPdfInclude(pdfInclude);
        item.setVisible(visible);
        item.setSortOrder(sortOrder);
        if (item.getId() == null) serviceMapper.insert(item); else serviceMapper.update(item);
        return "redirect:/admin/services?saved=true";
    }

    /** Lines of URLs -> JSON array. */
    private String parseLineList(String text) {
        List<String> list = new ArrayList<>();
        if (text != null) {
            for (String line : text.split("\\r?\\n")) {
                String v = line.trim();
                if (!v.isEmpty()) list.add(v);
            }
        }
        return JsonUtil.toJson(list);
    }

    /** Lines "icon|title|desc" -> JSON array of {icon,title,desc}. */
    private String parseFeaturesText(String text) {
        List<Map<String, String>> list = new ArrayList<>();
        if (text != null) {
            for (String line : text.split("\\r?\\n")) {
                String v = line.trim();
                if (v.isEmpty()) continue;
                String[] p = v.split("\\|", 3);
                Map<String, String> m = new LinkedHashMap<>();
                String icon = p[0].trim();
                if (icon.isEmpty()) icon = "fa-solid fa-circle-check";
                else if (!icon.startsWith("fa-")) icon = "fa-solid " + icon;
                m.put("icon", icon);
                m.put("title", p.length > 1 ? p[1].trim() : "");
                m.put("desc", p.length > 2 ? p[2].trim() : "");
                list.add(m);
            }
        }
        return JsonUtil.toJson(list);
    }

    /** Lines "label|value" -> JSON array of {label,value}. */
    private String parseSpecsText(String text) {
        List<Map<String, String>> list = new ArrayList<>();
        if (text != null) {
            for (String line : text.split("\\r?\\n")) {
                String v = line.trim();
                if (v.isEmpty()) continue;
                String[] p = v.split("\\|", 2);
                Map<String, String> m = new LinkedHashMap<>();
                m.put("label", p[0].trim());
                m.put("value", p.length > 1 ? p[1].trim() : "");
                list.add(m);
            }
        }
        return JsonUtil.toJson(list);
    }

    @PostMapping("/services/{id}/delete")
    public String serviceDelete(@PathVariable Long id) {
        serviceMapper.delete(id);
        return "redirect:/admin/services?deleted=true";
    }

    /* ------------------------------------------------ categories */
    @GetMapping("/categories")
    public String categories(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "categories");
        model.addAttribute("categories", categoryMapper.findAllWithCount());
        return "admin/categories";
    }

    @PostMapping("/categories/save")
    public String categorySave(@RequestParam Long id,
                               @RequestParam String name,
                               @RequestParam(required = false) String slug,
                               @RequestParam(required = false) String description,
                               @RequestParam(defaultValue = "0") int sortOrder,
                               @RequestParam(defaultValue = "false") boolean visible) {
        Category c = id != null && id > 0 ? categoryMapper.findById(id) : new Category();
        if (c == null) c = new Category();
        c.setName(name);
        c.setSlug(slug == null || slug.isBlank() ? SlugUtil.slugify(name) : SlugUtil.slugify(slug));
        c.setDescription(description);
        c.setSortOrder(sortOrder);
        c.setVisible(visible);
        if (c.getId() == null) categoryMapper.insert(c); else categoryMapper.update(c);
        return "redirect:/admin/categories?saved=true";
    }

    @PostMapping("/categories/{id}/delete")
    public String categoryDelete(@PathVariable Long id) {
        categoryMapper.delete(id);
        return "redirect:/admin/categories?deleted=true";
    }

    /* ------------------------------------------------ blog */
    @GetMapping("/blogs")
    public String blogs(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "blog");
        model.addAttribute("posts", blogPostMapper.findAllAdmin());
        return "admin/blogs";
    }

    @GetMapping("/blogs/new")
    public String blogNew(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "blog");
        model.addAttribute("post", new BlogPost());
        model.addAttribute("mode", "new");
        return "admin/blog-form";
    }

    @GetMapping("/blogs/{id}/edit")
    public String blogEdit(@PathVariable Long id, Model model) {
        BlogPost post = blogPostMapper.findById(id);
        if (post == null) return "redirect:/admin/blogs";
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "blog");
        model.addAttribute("post", post);
        model.addAttribute("mode", "edit");
        return "admin/blog-form";
    }

    @PostMapping("/blogs/save")
    public String blogSave(@RequestParam Long id,
                           @RequestParam String title,
                           @RequestParam(required = false) String slug,
                           @RequestParam(required = false) String excerpt,
                           @RequestParam(required = false) String content,
                           @RequestParam(required = false) String thumbnail,
                           @RequestParam(required = false) String tags,
                           @RequestParam(required = false, defaultValue = "관리자") String author,
                           @RequestParam(defaultValue = "false") boolean visible) {
        BlogPost post = id != null && id > 0 ? blogPostMapper.findById(id) : new BlogPost();
        if (post == null) post = new BlogPost();
        post.setTitle(title);
        post.setSlug(slug == null || slug.isBlank() ? SlugUtil.slugify(title) : SlugUtil.slugify(slug));
        post.setExcerpt(excerpt);
        post.setContent(content);
        post.setThumbnail(thumbnail);
        post.setTags(tags);
        post.setAuthor(author == null || author.isBlank() ? "관리자" : author);
        post.setVisible(visible);
        if (post.getId() == null) blogPostMapper.insert(post); else blogPostMapper.update(post);
        return "redirect:/admin/blogs?saved=true";
    }

    @PostMapping("/blogs/{id}/delete")
    public String blogDelete(@PathVariable Long id) {
        blogPostMapper.delete(id);
        return "redirect:/admin/blogs?deleted=true";
    }

    /* ------------------------------------------------ board */
    @GetMapping("/boards")
    public String boards(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "board");
        model.addAttribute("posts", boardPostMapper.search(null, null, 200, 0));
        return "admin/boards";
    }

    @GetMapping("/boards/new")
    public String boardNew(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "board");
        model.addAttribute("post", new BoardPost());
        model.addAttribute("mode", "new");
        return "admin/board-form";
    }

    @GetMapping("/boards/{id}/edit")
    public String boardEdit(@PathVariable Long id, Model model) {
        BoardPost post = boardPostMapper.findByIdAdmin(id);
        if (post == null) return "redirect:/admin/boards";
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "board");
        model.addAttribute("post", post);
        model.addAttribute("mode", "edit");
        model.addAttribute("attachments", attachmentMapper.findByTarget("BOARD", id));
        return "admin/board-form";
    }

    @PostMapping("/boards/save")
    public String boardSave(@RequestParam Long id,
                            @RequestParam String boardType,
                            @RequestParam String title,
                            @RequestParam(required = false) String content,
                            @RequestParam(required = false, defaultValue = "관리자") String author,
                            @RequestParam(defaultValue = "false") boolean pinned,
                            @RequestParam(defaultValue = "false") boolean visible) {
        BoardPost post = id != null && id > 0 ? boardPostMapper.findByIdAdmin(id) : new BoardPost();
        if (post == null) post = new BoardPost();
        post.setBoardType(boardType);
        post.setTitle(title);
        post.setContent(content);
        post.setAuthor(author == null || author.isBlank() ? "관리자" : author);
        post.setPinned(pinned);
        post.setVisible(visible);
        if (post.getId() == null) boardPostMapper.insert(post); else boardPostMapper.update(post);
        return "redirect:/admin/boards?saved=true";
    }

    @PostMapping("/boards/{id}/delete")
    public String boardDelete(@PathVariable Long id) {
        boardPostMapper.delete(id);
        return "redirect:/admin/boards?deleted=true";
    }

    /* ------------------------------------------------ inquiries */
    @GetMapping("/inquiries")
    public String inquiries(@RequestParam(required = false) String keyword,
                            @RequestParam(required = false) String answered,
                            @RequestParam(defaultValue = "1") int page, Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "inquiries");
        Boolean answeredFilter = "yes".equals(answered) ? Boolean.TRUE : ("no".equals(answered) ? Boolean.FALSE : null);
        int size = 15;
        int offset = Math.max(0, (page - 1) * size);
        model.addAttribute("inquiries", inquiryMapper.search(keyword, answeredFilter, size, offset));
        model.addAttribute("total", inquiryMapper.countSearch(keyword, answeredFilter));
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("answeredFilter", answered == null ? "" : answered);
        model.addAttribute("page", page);
        model.addAttribute("totalPages", Math.max(1, (int) Math.ceil(inquiryMapper.countSearch(keyword, answeredFilter) / (double) size)));
        return "admin/inquiries";
    }

    @GetMapping("/inquiries/{id}")
    public String inquiryDetail(@PathVariable Long id, Model model) {
        Inquiry inq = inquiryMapper.findById(id);
        if (inq == null) return "redirect:/admin/inquiries";
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "inquiries");
        model.addAttribute("inq", inq);
        return "admin/inquiry-detail";
    }

    @PostMapping("/inquiries/{id}/answer")
    public String inquiryAnswer(@PathVariable Long id, @RequestParam String answer) {
        inquiryMapper.saveAnswer(id, answer != null && !answer.isBlank(), answer);
        return "redirect:/admin/inquiries/" + id + "?saved=true";
    }

    @PostMapping("/inquiries/{id}/delete")
    public String inquiryDelete(@PathVariable Long id) {
        inquiryMapper.delete(id);
        return "redirect:/admin/inquiries?deleted=true";
    }

    /* ------------------------------------------------ company history */
    @GetMapping("/history")
    public String history(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "history");
        model.addAttribute("histories", historyMapper.findAll());
        return "admin/history";
    }

    @PostMapping("/history/save")
    public String historySave(@RequestParam Long id,
                              @RequestParam String year,
                              @RequestParam(required = false) String month,
                              @RequestParam String title,
                              @RequestParam(required = false) String description,
                              @RequestParam(defaultValue = "0") int sortOrder) {
        CompanyHistory h = id != null && id > 0 ? historyMapper.findById(id) : new CompanyHistory();
        if (h == null) h = new CompanyHistory();
        h.setYear(year);
        h.setMonth(month);
        h.setTitle(title);
        h.setDescription(description);
        h.setSortOrder(sortOrder);
        if (h.getId() == null) historyMapper.insert(h); else historyMapper.update(h);
        return "redirect:/admin/history?saved=true";
    }

    @PostMapping("/history/{id}/delete")
    public String historyDelete(@PathVariable Long id) {
        historyMapper.delete(id);
        return "redirect:/admin/history?deleted=true";
    }

    /* ------------------------------------------------ PDF brochure designer */
    @GetMapping("/pdf")
    public String pdf(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "pdf");

        PdfSetting s = pdfSettingMapper.find();
        if (s == null) {
            s = new PdfSetting();
            s.setCoverTitle("기업 소개서");
            s.setPrimaryColor("#1d4ed8");
            s.setAccentColor("#38bdf8");
            s.setCoverSubtitle("");
            s.setFooterText("");
        }
        model.addAttribute("pdf", s);

        Set<String> sections = brochurePdfService.savedSections();
        model.addAttribute("sections", sections);
        model.addAttribute("sectionOptions", BrochurePdfService.ALL_SECTIONS);
        model.addAttribute("sectionLabels", BrochurePdfService.SECTION_LABELS);

        Set<Long> savedIds = brochurePdfService.savedServiceIds();
        model.addAttribute("savedServiceIds", savedIds);
        model.addAttribute("services", serviceMapper.findAllVisible());
        model.addAttribute("contents", brochureContents());
        return "admin/pdf-settings";
    }

    @PostMapping("/pdf/save")
    public String pdfSave(@RequestParam(required = false) String coverTitle,
                          @RequestParam(required = false) String coverSubtitle,
                          @RequestParam(required = false) String coverImage,
                          @RequestParam(required = false) String primaryColor,
                          @RequestParam(required = false) String accentColor,
                          @RequestParam(required = false) String footerText,
                          @RequestParam(required = false) List<String> sections,
                          @RequestParam(required = false) List<Long> serviceIds,
                          @RequestParam(defaultValue = "false") boolean includeGreeting,
                          @RequestParam(defaultValue = "false") boolean includeHistory,
                          @RequestParam(defaultValue = "false") boolean includeServices,
                          @RequestParam(defaultValue = "false") boolean includeContact) {
        PdfSetting s = new PdfSetting();
        s.setId(1L);
        s.setCoverTitle(coverTitle);
        s.setCoverSubtitle(coverSubtitle);
        s.setCoverImage(coverImage);
        s.setPrimaryColor(primaryColor == null || primaryColor.isBlank() ? "#1d4ed8" : primaryColor);
        s.setAccentColor(accentColor == null || accentColor.isBlank() ? "#38bdf8" : accentColor);
        s.setFooterText(footerText);
        s.setIncludeGreeting(includeGreeting);
        s.setIncludeHistory(includeHistory);
        s.setIncludeServices(includeServices);
        s.setIncludeContact(includeContact);
        pdfSettingMapper.upsert(s);

        // section selection (the admin picks which website content goes into the brochure)
        brochurePdfService.saveSections(sections == null ? List.of() : sections);
        brochurePdfService.saveServiceIds(serviceIds == null ? List.of() : serviceIds);
        return "redirect:/admin/pdf?saved=true";
    }

    /** HTML preview — exact A4 landscape page, shown in the admin iframe. */
    @GetMapping(value = "/pdf/preview", produces = "text/html;charset=UTF-8")
    @ResponseBody
    public String pdfPreview(@RequestParam(required = false) Set<String> sections,
                             @RequestParam(required = false) List<Long> serviceIds) {
        return brochurePdfService.renderHtml(
                sections == null ? brochurePdfService.savedSections() : sections,
                serviceIds == null ? new ArrayList<>(brochurePdfService.savedServiceIds()) : serviceIds,
                true, Map.of());
    }

    /** PDF download from the current preview selection (same markup/size as preview). */
    @GetMapping("/pdf/download")
    public ResponseEntity<byte[]> pdfDownload(@RequestParam(required = false) Set<String> sections,
                                              @RequestParam(required = false) List<Long> serviceIds) {
        byte[] pdf = brochurePdfService.generate(
                sections == null ? brochurePdfService.savedSections() : sections,
                serviceIds == null ? new ArrayList<>(brochurePdfService.savedServiceIds()) : serviceIds,
                Map.of(), false);
        return pdfResponse(pdf);
    }

    private ResponseEntity<byte[]> pdfResponse(byte[] pdf) {
        String filename;
        try {
            filename = URLEncoder.encode("회사소개서.pdf", StandardCharsets.UTF_8).replace("+", "%20");
        } catch (Exception e) {
            filename = "brochure.pdf";
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .body(pdf);
    }

    /** Tells the admin what website content exists for each PDF section. */
    private Map<String, String> brochureContents() {
        Map<String, String> c = new LinkedHashMap<>();
        c.put("cover", "회사명 · 주소 · 전화 · 이메일");
        c.put("greeting", siteService.settings().getOrDefault("company.greeting_title", ""));
        c.put("stats", "홈 ABOUT 블록 통계 — " + siteService.settings().getOrDefault("company.vision", ""));
        c.put("cyber", "사이버돔 일러스트 + 보안 설명");
        try {
            c.put("history", historyMapper.findAll().size() + "개 연혁 항목");
        } catch (Exception e) { c.put("history", ""); }
        c.put("services", serviceMapper.findAllVisible().size() + "개 제품·솔루션");
        c.put("partners", "홈 MARQUEE 블록 파트너 목록");
        try {
            c.put("blog", blogPostMapper.countVisible() + "개 블로그 글");
        } catch (Exception e) { c.put("blog", ""); }
        c.put("contact", "주소 · 전화 · 이메일 · 운영시간 · 오시는 길");
        return c;
    }

    /* ------------------------------------------------ account */
    @GetMapping("/account")
    public String account(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("adminMenu", "account");
        return "admin/account";
    }

    @PostMapping("/account/password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 java.security.Principal principal,
                                 Model model) {
        if (newPassword == null || newPassword.length() < 6) {
            siteService.applyCommon(model);
            model.addAttribute("adminMenu", "account");
            model.addAttribute("error", "새 비밀번호는 6자 이상이어야 합니다.");
            return "admin/account";
        }
        boolean changed = adminUserService.changePassword(principal.getName(), currentPassword, newPassword);
        if (!changed) {
            siteService.applyCommon(model);
            model.addAttribute("adminMenu", "account");
            model.addAttribute("error", "현재 비밀번호가 일치하지 않습니다.");
            return "admin/account";
        }
        return "redirect:/admin/account?changed=true";
    }
}
