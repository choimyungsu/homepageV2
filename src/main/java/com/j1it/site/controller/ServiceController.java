package com.j1it.site.controller;

import com.j1it.site.domain.Category;
import com.j1it.site.domain.ServiceItem;
import com.j1it.site.mapper.CategoryMapper;
import com.j1it.site.mapper.ServiceMapper;
import com.j1it.site.service.JsonUtil;
import com.j1it.site.service.SiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ServiceController {

    private final SiteService siteService;
    private final ServiceMapper serviceMapper;
    private final CategoryMapper categoryMapper;

    @GetMapping("/services")
    public String list(@RequestParam(required = false) String category, Model model) {
        siteService.applyCommon(model);
        model.addAttribute("activeNav", "SERVICES");
        List<Category> categories = categoryMapper.findVisibleWithCount();
        model.addAttribute("categories", categories);
        List<ServiceItem> items;
        Category current = null;
        if (category != null && !category.isBlank()) {
            current = categoryMapper.findBySlug(category);
            items = serviceMapper.findVisibleByCategorySlug(category);
        } else {
            items = serviceMapper.findAllVisible();
        }
        model.addAttribute("currentCategory", current);
        model.addAttribute("services", items);
        return "public/services";
    }

    @GetMapping("/services/{slug}")
    public String detail(@PathVariable String slug, Model model) {
        ServiceItem item = serviceMapper.findBySlug(slug);
        if (item == null) return "redirect:/services";
        serviceMapper.increaseView(item.getId());
        siteService.applyCommon(model);
        model.addAttribute("activeNav", "SERVICES");
        model.addAttribute("item", item);
        model.addAttribute("gallery", JsonUtil.parseStringList(item.getGallery()));
        model.addAttribute("features", JsonUtil.parseList(item.getFeatures()));
        model.addAttribute("specs", JsonUtil.parseList(item.getSpecs()));
        model.addAttribute("related", serviceMapper.findVisibleByCategory(item.getCategoryId()));
        return "public/service-detail";
    }
}
