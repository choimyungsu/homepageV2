package com.j1it.site.controller;

import com.j1it.site.domain.HomeSection;
import com.j1it.site.mapper.*;
import com.j1it.site.service.JsonUtil;
import com.j1it.site.service.SiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.*;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final SiteService siteService;
    private final HomeSectionMapper homeSectionMapper;
    private final ServiceMapper serviceMapper;
    private final BlogPostMapper blogPostMapper;
    private final CategoryMapper categoryMapper;
    private final VisitStatMapper visitStatMapper;

    @GetMapping("/")
    public String home(Model model) {
        siteService.applyCommon(model);

        List<HomeSection> sections = homeSectionMapper.findVisible();
        List<Map<String, Object>> blocks = new ArrayList<>();
        for (HomeSection s : sections) {
            Map<String, Object> b = new LinkedHashMap<>();
            b.put("code", s.getCode());
            b.put("name", s.getName());
            b.put("settings", JsonUtil.parseMap(s.getSettings()));
            blocks.add(b);
        }
        model.addAttribute("blocks", blocks);

        // data for sections
        model.addAttribute("categories", categoryMapper.findVisibleWithCount());
        model.addAttribute("highlightServices", serviceMapper.findVisiblePaged(6, 0));
        model.addAttribute("allServices", serviceMapper.findAllVisible());
        model.addAttribute("recentBlogs", blogPostMapper.findRecent(3));
        model.addAttribute("totalHits", visitStatMapper.totalHits());
        model.addAttribute("todayHits", visitStatMapper.todayHits());
        return "public/home";
    }
}
