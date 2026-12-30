package com.j1it.site.controller;

import com.j1it.site.mapper.CompanyHistoryMapper;
import com.j1it.site.service.BrochurePdfService;
import com.j1it.site.service.SiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/about")
@RequiredArgsConstructor
public class AboutController {

    private final SiteService siteService;
    private final CompanyHistoryMapper historyMapper;
    private final BrochurePdfService brochurePdfService;

    @GetMapping
    public String about(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("histories", historyMapper.findAll());
        model.addAttribute("activeNav", "ABOUT");
        return "public/about";
    }

    /** One-click brochure download. optional service ids filter. */
    @GetMapping("/brochure")
    public ResponseEntity<byte[]> brochure(@RequestParam(required = false) Long[] services) {
        byte[] pdf = brochurePdfService.generate(services);
        String filename = URLEncoder.encode("회사소개서.pdf", StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/location")
    public String location(Model model) {
        siteService.applyCommon(model);
        model.addAttribute("activeNav", "ABOUT");
        return "public/location";
    }
}
