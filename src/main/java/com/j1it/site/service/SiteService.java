package com.j1it.site.service;

import com.j1it.site.domain.NavMenu;
import com.j1it.site.mapper.NavMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared helpers for building the common view model (brand, nav, settings).
 */
@Service
@RequiredArgsConstructor
public class SiteService {

    private final SettingService settingService;
    private final NavMenuMapper navMenuMapper;

    public Map<String, String> settings() {
        return settingService.getAll();
    }

    public List<NavMenu> nav() {
        return navMenuMapper.findVisible();
    }

    /**
     * Adds common attributes: site (settings map), nav (menus), brandName, primaryColor.
     */
    public void applyCommon(Model model) {
        Map<String, String> site = settings();
        model.addAttribute("site", site);
        model.addAttribute("nav", nav());
        model.addAttribute("brandName", site.getOrDefault("brand.name", "기업 홈페이지"));
        model.addAttribute("primaryColor", site.getOrDefault("brand.primary_color", "#1d4ed8"));
        model.addAttribute("accentColor", site.getOrDefault("brand.accent_color", "#38bdf8"));
    }

    /** Parses "12|업력,300+|고객사" into [{value,label}] for the about-stats block. */
    public List<Map<String, String>> parseStats(String raw) {
        List<Map<String, String>> out = new ArrayList<>();
        if (raw == null) return out;
        for (String part : raw.split(",")) {
            String[] kv = part.split("\\|");
            if (kv.length == 2) {
                Map<String, String> m = new LinkedHashMap<>();
                m.put("value", kv[0].trim());
                m.put("label", kv[1].trim());
                out.add(m);
            }
        }
        return out;
    }

    public List<String> parseCsv(String raw) {
        List<String> out = new ArrayList<>();
        if (raw == null) return out;
        for (String s : raw.split(",")) if (!s.isBlank()) out.add(s.trim());
        return out;
    }
}
