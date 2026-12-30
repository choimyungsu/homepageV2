package com.j1it.site.controller;

import com.j1it.site.domain.BlogPost;
import com.j1it.site.mapper.BlogPostMapper;
import com.j1it.site.service.SiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class BlogController {

    private final SiteService siteService;
    private final BlogPostMapper blogPostMapper;

    private static final int PAGE_SIZE = 6;

    @GetMapping("/blog")
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") int page,
                       @RequestParam(required = false) String tag, Model model) {
        siteService.applyCommon(model);
        model.addAttribute("activeNav", "BLOG");
        String kw = (tag != null && !tag.isBlank()) ? tag : keyword;
        int offset = Math.max(0, (page - 1) * PAGE_SIZE);
        List<BlogPost> posts = blogPostMapper.search(kw, PAGE_SIZE, offset);
        int total = blogPostMapper.countSearch(kw);
        model.addAttribute("posts", posts);
        model.addAttribute("keyword", kw);
        model.addAttribute("page", page);
        model.addAttribute("totalPages", Math.max(1, (int) Math.ceil(total / (double) PAGE_SIZE)));
        model.addAttribute("allTags", collectTags());
        return "public/blog";
    }

    @GetMapping("/blog/{slug}")
    public String detail(@PathVariable String slug, Model model) {
        BlogPost post = blogPostMapper.findBySlug(slug);
        if (post == null) return "redirect:/blog";
        blogPostMapper.increaseView(post.getId());
        siteService.applyCommon(model);
        model.addAttribute("activeNav", "BLOG");
        model.addAttribute("post", post);
        List<String> tagList = new ArrayList<>();
        if (post.getTags() != null) {
            for (String t : post.getTags().split(",")) if (!t.isBlank()) tagList.add(t.trim());
        }
        model.addAttribute("tagList", tagList);
        model.addAttribute("recentPosts", blogPostMapper.findRecent(4));
        return "public/blog-detail";
    }

    private List<String> collectTags() {
        List<String> out = new ArrayList<>();
        for (String raw : blogPostMapper.findTags()) {
            for (String t : raw.split(",")) if (!t.isBlank() && !out.contains(t.trim())) out.add(t.trim());
        }
        return out;
    }
}
